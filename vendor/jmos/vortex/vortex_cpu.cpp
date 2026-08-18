#include "vortex_cpu.h"
#include <fcntl.h>
#include <unistd.h>
#include <string.h>
#include <log/log.h>

#define LOG_TAG "VortexOptimizer"

namespace jmos {
namespace vortex {

CpuOptimizer::CpuOptimizer() {
    ALOGI("CpuOptimizer initialized.");
}

bool CpuOptimizer::writeToFile(const char* path, const char* value) {
    int fd = open(path, O_WRONLY);
    if (fd < 0) {
        ALOGE("Failed to open %s", path);
        return false;
    }
    ssize_t written = write(fd, value, strlen(value));
    close(fd);
    return written == (ssize_t)strlen(value);
}

void CpuOptimizer::setGovernor(const char* governor) {
    // In a real device, iterate over all online CPUs
    // For simplicity, writing to policy0 and policy4 (big.LITTLE)
    const char* paths[] = {
        "/sys/devices/system/cpu/cpufreq/policy0/scaling_governor",
        "/sys/devices/system/cpu/cpufreq/policy4/scaling_governor"
    };

    for (const char* path : paths) {
        if (writeToFile(path, governor)) {
            ALOGI("Set %s to %s", path, governor);
        }
    }
}

void CpuOptimizer::dropCaches() {
    ALOGI("Dropping pagecache to free memory for deep sleep...");
    writeToFile("/proc/sys/vm/drop_caches", "1");
}

bool CpuOptimizer::applyProfile(PowerState state) {
    if (state == PowerState::SCREEN_ON_PERFORMANCE) {
        ALOGI("Applying SCREEN_ON_PERFORMANCE profile");
        setGovernor("schedutil");
        // Could also boost GPU freq here
    } else if (state == PowerState::SCREEN_OFF_BATTERY) {
        ALOGI("Applying SCREEN_OFF_BATTERY profile");
        setGovernor("powersave");
        dropCaches();
    }
    return true;
}

} // namespace vortex
} // namespace jmos
