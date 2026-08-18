#pragma once

namespace jmos {
namespace vortex {

enum class PowerState {
    SCREEN_ON_PERFORMANCE,
    SCREEN_OFF_BATTERY
};

class CpuOptimizer {
public:
    CpuOptimizer();
    ~CpuOptimizer() = default;

    // Apply the chosen CPU scaling governor profile
    bool applyProfile(PowerState state);

private:
    bool writeToFile(const char* path, const char* value);
    void setGovernor(const char* governor);
    void dropCaches();
};

} // namespace vortex
} // namespace jmos
