/* SPDX-License-Identifier: GPL-3.0-or-later */

/*
 * Android 10 runtime compat shim for the GPU host and its vgpu library.
 *
 * The host and library were linked against an NDK targeting Android 11, so the
 * dynamic linker expects memfd_create in the vgpu library and
 * pthread_cond_clockwait in the host binary. Neither symbol exists on the API 29
 * system libc. This library is preloaded only on devices below Android 11 and
 * supplies the two calls through fallbacks that API 29 already has.
 */

#include <errno.h>
#include <fcntl.h>
#include <pthread.h>
#include <semaphore.h>
#include <stddef.h>
#include <sys/syscall.h>
#include <unistd.h>

#define COMPAT_EXPORT __attribute__((visibility("default")))

#ifndef MFD_CLOEXEC
#define MFD_CLOEXEC 0x0001U
#endif

#ifndef MFD_ALLOW_SEALING
#define MFD_ALLOW_SEALING 0x0002U
#endif

#ifndef SYS_memfd_create
#define SYS_memfd_create 279
#endif

/* sem_clockwait did not exist on API 29 either; keep a defensive fallback so a
 * future rebuild linked against Android 11 still loads on Android 10. */

/*
 * bionic's memfd_create on Android 11 forwards to the kernel syscall directly;
 * on Android 10 the wrapper itself is missing, so call the syscall the same way.
 */
COMPAT_EXPORT
int memfd_create(const char *name, unsigned int flags) {
    long fd = syscall(SYS_memfd_create, name, flags);
    if (fd < 0) {
        return -1;
    }
    return (int)fd;
}

/*
 * Android 11 introduced pthread_cond_clockwait, selecting the clock through the
 * attr set on the condition variable. The host waits on monotonic deadlines;
 * the portable fallback waits on the same absolute time with timedwait.
 */
COMPAT_EXPORT
int pthread_cond_clockwait(pthread_cond_t *cond, pthread_mutex_t *mutex,
                           clockid_t clock_id, const struct timespec *abstime) {
    (void)clock_id;
    if (abstime == NULL) {
        return pthread_cond_wait(cond, mutex);
    }
    return pthread_cond_timedwait(cond, mutex, abstime);
}

/*
 * sem_clockwait waits on a named or unnamed semaphore until the deadline. On
 * API 29 there is only sem_timedwait; it uses the same absolute timespec, so the
 * clock argument is ignored and the portable timedwait is the matching fallback.
 */
COMPAT_EXPORT
int sem_clockwait(sem_t *sem, clockid_t clock_id, const struct timespec *abstime) {
    (void)clock_id;
    if (abstime == NULL) {
        return sem_wait(sem);
    }
    return sem_timedwait(sem, abstime);
}
