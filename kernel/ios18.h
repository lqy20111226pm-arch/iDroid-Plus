// SPDX-License-Identifier: GPL-3.0-or-later
// Modified for OpenDroid, 2026-12 (see NOTICE.md).

// What ikernel18 is built for: an iOS 18.x firmware's root, whose shared cache and whose
// frameworks are not the ones the 27.x kernel was read out of (its symbols sit at other
// addresses, its CoreDisplay asks its display node for attributes a 27 one already has).
// The differences are compile-time, so one binary carries none of the other's addresses or
// answers: the app starts libikernel18.so for an 18 root and libikernel.so otherwise.
#pragma once

#if defined(IDROID_IOS18)
inline constexpr bool kIOS18 = true;
#else
inline constexpr bool kIOS18 = false;
#endif
