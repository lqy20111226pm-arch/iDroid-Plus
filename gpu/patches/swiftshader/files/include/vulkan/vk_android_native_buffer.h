#pragma once

#include <vulkan/vulkan.h>

#include <Android/cutils/native_handle.h>

#ifndef VK_ANDROID_native_buffer
#define VK_ANDROID_native_buffer 1
#endif

#ifndef VK_STRUCTURE_TYPE_NATIVE_BUFFER_ANDROID
#define VK_STRUCTURE_TYPE_NATIVE_BUFFER_ANDROID ((VkStructureType)1000020000)
#endif

#ifndef VK_STRUCTURE_TYPE_SWAPCHAIN_IMAGE_CREATE_INFO_ANDROID
#define VK_STRUCTURE_TYPE_SWAPCHAIN_IMAGE_CREATE_INFO_ANDROID ((VkStructureType)1000020001)
#endif

#ifndef VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_PRESENTATION_PROPERTIES_ANDROID
#define VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_PRESENTATION_PROPERTIES_ANDROID ((VkStructureType)1000020002)
#endif

#ifndef VK_ANDROID_NATIVE_BUFFER_EXTENSION_NAME
#define VK_ANDROID_NATIVE_BUFFER_EXTENSION_NAME "VK_ANDROID_native_buffer"
#endif

typedef enum VkSwapchainImageUsageFlagBitsANDROID
{
	VK_SWAPCHAIN_IMAGE_USAGE_SHARED_BIT_ANDROID = 0x00000001,
} VkSwapchainImageUsageFlagBitsANDROID;

typedef VkFlags VkSwapchainImageUsageFlagsANDROID;

typedef struct VkNativeBufferANDROID
{
	VkStructureType sType;
	const void *pNext;
	int fd;
	VkDeviceSize stride;
	VkDeviceSize format;
	VkDeviceSize usage;
	uint32_t reserved[4];
	buffer_handle_t handle;
} VkNativeBufferANDROID;

typedef struct VkSwapchainImageCreateInfoANDROID
{
	VkStructureType sType;
	const void *pNext;
	VkSwapchainImageUsageFlagsANDROID usage;
} VkSwapchainImageCreateInfoANDROID;

typedef struct VkPhysicalDevicePresentationPropertiesANDROID
{
	VkStructureType sType;
	const void *pNext;
	VkBool32 sharedImage;
} VkPhysicalDevicePresentationPropertiesANDROID;

#ifdef __cplusplus
extern "C" {
#endif
VKAPI_ATTR VkResult VKAPI_CALL vkGetSwapchainGrallocUsageANDROID(VkDevice device, VkFormat format, VkImageUsageFlags imageUsage, int *grallocUsage);
VKAPI_ATTR VkResult VKAPI_CALL vkGetSwapchainGrallocUsage2ANDROID(VkDevice device, VkFormat format, VkImageUsageFlags imageUsage, VkSwapchainImageUsageFlagsANDROID swapchainUsage, uint64_t *grallocConsumerUsage, uint64_t *grallocProducerUsage);
VKAPI_ATTR VkResult VKAPI_CALL vkAcquireImageANDROID(VkDevice device, VkImage image, int nativeFenceFd, VkSemaphore semaphore, VkFence fence);
VKAPI_ATTR VkResult VKAPI_CALL vkQueueSignalReleaseImageANDROID(VkQueue queue, uint32_t waitSemaphoreCount, const VkSemaphore *pWaitSemaphores, VkImage image, int *pNativeFenceFd);
#ifdef __cplusplus
}
#endif
