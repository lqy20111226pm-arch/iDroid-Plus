// SPDX-License-Identifier: GPL-3.0-or-later

// System-call number fallbacks for older NDK headers / lower Android API targets.
// The numbers below are the arm64 (aarch64) generic Linux values; each SYS_* macro is only
// filled in when <sys/syscall.h> left it undefined. Runtime use still degrades gracefully
// where the host kernel lacks the call (pidfd and memfd paths already check errno).
#pragma once
#include <sys/syscall.h>

#ifndef SYS_memfd_create
#define SYS_memfd_create 279
#endif

#ifndef SYS_pidfd_open
#define SYS_pidfd_open 434
#endif

#ifndef SYS_pidfd_getfd
#define SYS_pidfd_getfd 438
#endif

#ifndef SYS_copy_file_range
#define SYS_copy_file_range 285
#endif

#ifndef SYS_getdents64
#define SYS_getdents64 61
#endif

#ifndef SYS_renameat2
#define SYS_renameat2 276
#endif
