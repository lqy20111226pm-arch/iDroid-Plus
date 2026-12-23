// SPDX-License-Identifier: GPL-3.0-or-later

#include "identity.h"
#include "ios18.h"

#include <fcntl.h>
#include <unistd.h>

#include <cstdio>
#include <initializer_list>
#include <cstdlib>
#include <cstring>

#include "path.h"

namespace idroid::identity {
namespace {

Identity g_id;
bool g_loaded = false;
unsigned g_scale = 3;

void set(char* dst, size_t cap, const char* v) { snprintf(dst, cap, "%s", v); }

void apply(const char* k, const char* v) {
  if (!*v) return;
  if (!strcmp(k, "machine")) set(g_id.machine, sizeof g_id.machine, v);
  else if (!strcmp(k, "board")) set(g_id.board, sizeof g_id.board, v);
  else if (!strcmp(k, "target_type")) set(g_id.target_type, sizeof g_id.target_type, v);
  else if (!strcmp(k, "hostname")) set(g_id.hostname, sizeof g_id.hostname, v);
  else if (!strcmp(k, "os_build")) set(g_id.os_build, sizeof g_id.os_build, v);
  else if (!strcmp(k, "os_version")) set(g_id.os_version, sizeof g_id.os_version, v);
  else if (!strcmp(k, "kern_version")) set(g_id.kern_version, sizeof g_id.kern_version, v);
  else if (!strcmp(k, "panel_width")) g_id.panel_width = static_cast<uint32_t>(atoi(v));
  else if (!strcmp(k, "panel_height")) g_id.panel_height = static_cast<uint32_t>(atoi(v));
  else if (!strcmp(k, "panel_ppi")) g_id.panel_ppi = static_cast<uint32_t>(atoi(v));
}

}  // namespace

const Identity& get() {
  if (g_loaded) return g_id;
  g_loaded = true;
  char hp[path::kMax];
  if (path::resolve("/System/Library/Caches/idroid/identity", true, hp) != 0) return g_id;
  int fd = open(hp, O_RDONLY | O_CLOEXEC);
  if (fd < 0) return g_id;
  char buf[2048];
  ssize_t n = read(fd, buf, sizeof buf - 1);
  close(fd);
  if (n <= 0) return g_id;
  buf[n] = 0;
  for (char* line = buf; line && *line;) {
    char* nl = strchr(line, '\n');
    if (nl) *nl = 0;
    if (char* eq = strchr(line, '=')) {
      *eq = 0;
      apply(line, eq + 1);
    }
    line = nl ? nl + 1 : nullptr;
  }
  if (!g_id.panel_width || !g_id.panel_height || !g_id.panel_ppi) {
    Identity phone;
    g_id.panel_width = phone.panel_width, g_id.panel_height = phone.panel_height, g_id.panel_ppi = phone.panel_ppi;
  }
  return g_id;
}

unsigned display_scale() { return g_scale; }

// kern.osrelease: the kernel's Darwin version, which the root's os_version gives a build
// of (27.2.1 -> 27.2.0, 18.6.1 -> 18.6.0). A root without the identity file is the
// phone's, and its release is the one this kernel was written for.
const char* release() {
  static char rel[32];
  if (*rel) return rel;
  const char* v = get().os_version;
  if (kIOS18) {
    // iOS 18's Darwin is 24.x, not 18.x: its XNU reports 24.6.0 for 18.6.1, and the
    // frameworks that read uname's release expect that. (The 27 kernel keeps the project's
    // own 27.2.0 for 27.2.1, which is what everything read out of that firmware expects.)
    int major = atoi(v), minor = 0;
    const char* dot = strchr(v, '.');
    if (dot) minor = atoi(dot + 1);
    snprintf(rel, sizeof rel, "%d.%d.0", major + 6, minor);
    return rel;
  }
  const char* dot = strchr(v, '.');
  dot = dot ? strchr(dot + 1, '.') : nullptr;
  snprintf(rel, sizeof rel, "%.*s.0", dot ? static_cast<int>(dot - v) : static_cast<int>(strlen(v)), v);
  return rel;
}

bool configure_display(const char* spec) {
  if (!phone()) return false;
  // PhoneDisplay rounds to even points from the stock aspect through 21:9, or 22.5:9
  // when the app's Immersive setting is on. Its WIDTHS are these
  // (PhoneDisplayTest and tests/host/identitytest.cpp check both sides).
  unsigned w, h, scale;
  if (sscanf(spec, "%4ux%4u@%1u", &w, &h, &scale) != 3) return false;
  for (unsigned points : {320u, 346u, 360u, 390u, 406u, 460u, 520u}) {
    if ((scale == 2 || scale == 3) && w == points * scale && h % (2 * scale) == 0 &&
        h >= 2 * ((points * 422 + 195) / 390) * scale && h <= 2 * ((points * 5 + 2) / 4) * scale) {
      char mode[32];
      snprintf(mode, sizeof mode, "%ux%u@%u", w, h, scale);
      if (strcmp(spec, mode)) continue;
      g_id.panel_width = w;
      g_id.panel_height = h;
      g_id.panel_ppi = (460 * w + 585) / 1170;
      g_scale = scale;
      return true;
    }
  }
  return false;
}

bool phone() { return strncmp(get().machine, "iPhone", 6) == 0; }
bool homeview() { return strcmp(get().machine, "HomeAccessory17,1") == 0; }
bool tv() {
  return strncmp(get().machine, "AppleTV", 7) == 0 || homeview();
}
bool watch() { return strncmp(get().machine, "Watch", 5) == 0; }
bool mac() { return strncmp(get().machine, "Mac", 3) == 0; }

bool ios() { return phone() || strncmp(get().machine, "iPad", 4) == 0; }

}  // namespace idroid::identity
