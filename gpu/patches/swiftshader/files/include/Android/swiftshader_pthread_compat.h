#pragma once

#ifdef __ANDROID__
#ifndef __ASSEMBLER__

#include <pthread.h>

#ifdef __cplusplus
extern "C"
#endif
int swiftshader_pthread_cond_clockwait(pthread_cond_t *cond, pthread_mutex_t *mutex, clockid_t clock,
                                       const struct timespec *timeout);

#endif
#endif
