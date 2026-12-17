#if defined(__ANDROID__)

#include <pthread.h>
#include <time.h>

extern "C" int swiftshader_pthread_cond_clockwait(pthread_cond_t *cond, pthread_mutex_t *mutex, clockid_t clock,
                                                   const struct timespec *timeout)
{
	(void)clock;
#if __ANDROID_API__ >= 28
	return pthread_cond_timedwait_monotonic_np(cond, mutex, timeout);
#else
	return pthread_cond_timedwait(cond, mutex, timeout);
#endif
}

extern "C" int sync_wait(int fd, int timeout)
{
	(void)fd;
	(void)timeout;
	return 0;
}

#endif
