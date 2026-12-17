#pragma once

#include <vulkan/vulkan.h>

#include <Android/hardware/hardware.h>

#define HWVULKAN_MODULE_API_VERSION_0_1 HARDWARE_MAKE_API_VERSION(0, 1)
#define HWVULKAN_DEVICE_API_VERSION_0_1 HARDWARE_MAKE_API_VERSION(0, 1)
#define HWVULKAN_HARDWARE_MODULE_ID "hwvulkan"
#define HWVULKAN_DEVICE_0 "vulkan0"

typedef struct hwvulkan_device_t
{
	hw_device_t common;
	PFN_vkEnumerateInstanceExtensionProperties EnumerateInstanceExtensionProperties;
	PFN_vkCreateInstance CreateInstance;
	PFN_vkGetInstanceProcAddr GetInstanceProcAddr;
	void *reserved[4];
} hwvulkan_device_t;

typedef struct hwvulkan_module_t
{
	hw_module_t common;
	void *dso;
} hwvulkan_module_t;
