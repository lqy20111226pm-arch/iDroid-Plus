// SPDX-License-Identifier: GPL-3.0-or-later

// IOSurface, as IOSurface.framework's client sees the kernel (IOSurfaceRootUserClient):
// surfaces are files beside the guest root that every process maps by id, a table of them
// sits in the shared arena. Each file starts with one page of state shared by all clients
// (seed, use count, ...) followed by the pixels.
//
// With a GPU whose host has a surface RAM (kernel/gpu.h), a surface is a part of that one file
// instead, laid out the same, so the GPU works on its pixels in place: the host's device keeps
// its own copy of a surface it draws into, and a CPU's lock of the surface (the lock trap) is
// where that copy reaches the pixels.
#pragma once
#include <cstdint>
#include <string>
#include <vector>

namespace idroid::iosurface {

// GPU placement lifecycle of an IOSurface. Recorded so a surface the host refused is not
// still treated as GPU-backed after the rejection; each transition logs the reason and the
// diagnostic category (Device, Surface, Memory, Pipeline, Present, Fallback).
enum class GpuSurfaceStatus : uint8_t {
  CpuSurface = 0,  // created on the CPU; not handed to the GPU yet
  GpuPending = 1,  // submitted to the GPU host; awaiting the host's confirmation
  GpuActive = 2,   // the host accepted the surface; the GPU works on its pages
  CpuFallback = 3,  // GPU placement refused or dropped; back to the CPU render path
};

struct Plane {
  uint64_t width, height, offset, bytes_per_row, size;
  uint16_t bytes_per_element;
  uint8_t element_width, element_height;
  uint64_t base = 0;  // IOSurfacePlaneBase: byte offset of plane backing start (<= offset when extended pixels exist)
  bool has_base = false;
  bool has_offset = false;
  uint32_t ext_left = 0, ext_right = 0, ext_top = 0, ext_bottom = 0;
};

// The creation properties that decide a surface's layout (0: derive it).
struct Props {
  uint64_t width, height, bytes_per_row, alloc_size;
  uint32_t pixel_format, plane_count, cache_mode;
  uint16_t bytes_per_element;
  uint8_t element_width, element_height;
  Plane planes[4];
  uint64_t offset = 0;  // IOSurfaceOffset: byte offset of visible pixel (0, 0) for single-plane surfaces
  // The pixel format is not in the known table: row bytes cannot be derived from a guessed
  // element size, so an explicit stride is required rather than assuming one byte per element.
  bool format_unknown = false;
  // The known format carries a straight or premultiplied alpha channel; planar YUV formats do not.
  bool has_alpha = false;
  // The matrix its Y'CbCr was made with, as hold() found it: a code of the CICP video standard
  // (ITU-T H.273, table 4), 0 where the surface does not say.
  uint8_t matrix = 0;
};

// Derives missing stride/size fields and checks that explicit strides and sizes hold every row's elements.
bool layout(Props& p);

// A surface's bulk attachments (colour description, alpha, ...): every client reads them from the
// surface's shared state page. Puts those of `changed` (IOSurface.framework's mask) from `from`,
// which has the first `have` bytes of them, into the ones at `at`; with no `from` takes them away,
// which leaves zeros.
constexpr uint64_t kBulkAttachments = 0x84;
void set_bulk_attachments(uint8_t* at, const uint8_t* from, uint64_t have, uint64_t changed);

// Creates the shared table (first process, before any fork).
void init();
// Forgets this process's mappings and returns its references (exec: the address space is gone).
void reset();
// Keep this process's local mapping table stable across the host fork.
void before_fork();
void after_fork(bool child);
// In a fork's child: a lock a thread of the parent's held is not held here.
void reset_after_fork();
// Releases orphaned mappings captured across fork once VM and memobj locks are reset.
void finish_fork_cleanup();
void port_gone(uint32_t id);
// Returns the references process `pid` (a guest's) ended with. Nothing of it may run any more: the
// memory of its surfaces can be another surface's from here on.
void process_gone(int32_t pid);

// A user-client method (io_connect_method on IOSurfaceRoot). props is set for selector 0.
// Returns an IOReturn; struct_out is resized to the bytes produced.
int32_t method(uint32_t selector, const std::vector<uint64_t>& in, const std::string& struct_in,
               const Props* props, std::vector<uint64_t>& out, std::vector<uint8_t>& struct_out);

// iokit_user_client_trap on IOSurfaceRoot: index and its arguments. Returns an IOReturn.
uint64_t trap(uint32_t index, const uint64_t* p);

// For the framebuffer: takes a reference to the surface (as the display does to the
// buffer it shows) and gives its layout and its pixels in this process, which stay mapped
// until unhold. False if there is no such surface.
bool hold(uint32_t id, Props* layout, void** base);
void unhold(uint32_t id);

// For the GPU (the bundle's ask for a surface's block in place): where the pixels of surface
// `id`, which this process maps at `base` and asks `length` bytes of, lie in the surface RAM,
// as whole pages. False for a surface that lies in none, or is not that. The surface's CPU
// locks go to the GPU's host from here on. On success call registration_done
// when the exchange ends, including on failure.
bool pages_for_gpu(uint32_t id, uint64_t base, uint64_t length, uint64_t* at, uint64_t* pages_length);

// ---- GPU lifecycle diagnostics --------------------------------------------------------------
// The surface was handed to the host and awaits confirmation (CpuSurface -> GpuPending).
void gpu_status_pending(uint32_t id);
// The host accepted the surface; the GPU works on its pages (GpuPending -> GpuActive).
void gpu_status_active(uint32_t id);
// The surface leaves the GPU path for the CPU copy/CPU-compositing fallback. `reason` names the
// category and why, e.g. "Memory: offset/length out of surface RAM range".
void gpu_status_fallback(uint32_t id, const char* reason);
// The host refused the placement or frame submit; the surface must not be read as GPU-backed.
void gpu_status_refused(uint32_t id, const char* reason);
// A fallback/refused surface keeps its previous valid frame rather than being cleared or covered
// by a forced replacement layer. This records the retained-frame diagnostic state; it does not
// copy pixels itself.
void gpu_status_retained(uint32_t id, const char* reason);
// Records the surface's synchronization state at Present/swap time: 0 unsynced, 1 awaiting the
// host's completion, 2 the prior frame's writes are observed before the compositor reads,
// 3 the fence wait timed out and the prior valid frame was retained.
void gpu_sync_recorded(uint32_t id, uint8_t state);
// Records which double-buffer slot this surface frame occupies: 0 front, 1 back. Diagnostic
// state only; the actual buffer swap belongs to the host runtime, not this kernel.
void gpu_slot_recorded(uint32_t id, uint8_t slot);
// Records the compositor layer tag for a surface, e.g. wallpaper, blur, control-center UI,
// app-switcher layer, alongside its format and layout diagnostics. Diagnostic state only.
void gpu_layer_recorded(uint32_t id, const char* layer);
// Records a BGRA8/RGBA8 channel-order conversion decision: source FourCC, target FourCC and
// whether the Alpha channel was rechecked. The kernel does not convert pixels; this logs the
// source format, target format, channel order and Alpha check result for the report.
void gpu_format_conversion(uint32_t id, uint32_t src_fourcc, uint32_t dst_fourcc, bool alpha_ok);
// Records that the per-frame fence/SYNC_FD wait timed out: the prior valid frame is retained,
// and no empty or black frame is submitted to the compositor. Diagnostic state only.
void gpu_fence_timeout(uint32_t id, uint32_t timeout_ms);
// Texture-import audit for a black/purple frame report. `issue` classifies the suspected cause:
// "uninitialized-texture", "channel-order", "alpha-missing", "sync-race", "surface-reclaimed"
// or "none". `premult` records whether the alpha channel is premultiplied, `color_space` the
// recorded color-space tag, and `reason` the fallback reason. The kernel does not import or
// convert the texture; this records the import decision and retained-frame fallback state only.
void gpu_import_audit(uint32_t id, const char* issue, bool premult, const char* color_space,
                      const char* reason);

// Complete the pin taken by pages_for_gpu. If a submitted call lost its
// reply, the shared range must also outlive that GPU client.
void registration_done(uint32_t id, uint64_t unconfirmed_client);
// A locked pixel range already mapped by this process. Unlike pages_for_gpu
// this is a CPU write, and must not mark the surface as GPU-backed.
bool ram_pixels(uint32_t id, uint64_t base, uint64_t length, uint64_t* at);
// Takes a reference that is no process's, for pages someone outside iOS writes, who may go on after
// this process is killed: they are then no other surface's. let_go returns it. False if there is no
// such surface.
bool keep(uint32_t id);
void let_go(uint32_t id);
// Before this process reads the pixels of surface `id` without a lock of the client's (the
// panel link's scan of the front buffer): they hold what the GPU drew.
void cpu_reads(uint32_t id);
// Before this process writes the pixels of surface `id` without a lock of the client's (the
// scaler's copy into it): the GPU reads them at its next use, and the seed changes as at a
// writer's unlock.
void cpu_writes(uint32_t id);

}  // namespace idroid::iosurface
