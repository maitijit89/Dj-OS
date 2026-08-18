# JM OS Common Configuration

# Set default brand/device properties based on target selection
ifeq ($(JMOS_BRAND),google)
    PRODUCT_BRAND := Google
    PRODUCT_MANUFACTURER := Google
    PRODUCT_DEVICE := pixel
    JMOS_MODEL := JM-Vortex-Pixel
    JMOS_DEVICE_NAME := JM-Vortex-Pixel
else ifeq ($(JMOS_BRAND),xiaomi)
    PRODUCT_BRAND := Xiaomi
    PRODUCT_MANUFACTURER := Xiaomi
    PRODUCT_DEVICE := xiaomi
    JMOS_MODEL := JM-Vortex-Mi
    JMOS_DEVICE_NAME := JM-Vortex-Mi
else ifeq ($(JMOS_BRAND),oneplus)
    PRODUCT_BRAND := OnePlus
    PRODUCT_MANUFACTURER := OnePlus
    PRODUCT_DEVICE := oneplus
    JMOS_MODEL := JM-Vortex-OnePlus
    JMOS_DEVICE_NAME := JM-Vortex-OnePlus
else ifeq ($(JMOS_BRAND),samsung)
    PRODUCT_BRAND := Samsung
    PRODUCT_MANUFACTURER := Samsung
    PRODUCT_DEVICE := samsung
    JMOS_MODEL := JM-Vortex-Galaxy
    JMOS_DEVICE_NAME := JM-Vortex-Galaxy
else ifeq ($(JMOS_BRAND),motorola)
    PRODUCT_BRAND := Motorola
    PRODUCT_MANUFACTURER := Motorola
    PRODUCT_DEVICE := motorola
    JMOS_MODEL := JM-Vortex-Moto
    JMOS_DEVICE_NAME := JM-Vortex-Moto
else ifeq ($(JMOS_BRAND),realme)
    PRODUCT_BRAND := Realme
    PRODUCT_MANUFACTURER := Realme
    PRODUCT_DEVICE := realme
    JMOS_MODEL := JM-Vortex-Realme
    JMOS_DEVICE_NAME := JM-Vortex-Realme
else ifeq ($(JMOS_BRAND),asus)
    PRODUCT_BRAND := Asus
    PRODUCT_MANUFACTURER := Asus
    PRODUCT_DEVICE := asus
    JMOS_MODEL := JM-Vortex-ROG
    JMOS_DEVICE_NAME := JM-Vortex-ROG
else
    # Default Generic configuration
    PRODUCT_BRAND := JM_OS
    PRODUCT_MANUFACTURER := JM_OS
    PRODUCT_DEVICE := generic
    JMOS_MODEL := JM-Vortex-One
    JMOS_DEVICE_NAME := JM-Vortex-One
endif

# ROM edition check
ifeq ($(JMOS_LITE_MODE),true)
    # Lightweight Android 15 Go-optimization parameters
    ro.jmos.version=2.0.0-Lite
    ro.config.low_ram=true
    ro.jmos.bootsound.enabled=false
    JMOS_BOOT_AUDIO_VAL=0
    
    # Lightweight HWUI rendering configurations to reduce RAM usage
    JMOS_HWUI_TEXTURE_CACHE_SIZE=24
    JMOS_HWUI_LAYER_CACHE_SIZE=16
    JMOS_HWUI_PATH_CACHE_SIZE=8
    JMOS_HWUI_TEXT_IMAGE_CACHE_WIDTH=1024
    JMOS_HWUI_TEXT_IMAGE_CACHE_HEIGHT=1024
    JMOS_SF_WIDE_COLOR=false
    JMOS_SF_HDR=false
    JMOS_HYPEROS_FLUIDITY=false
else
    # Standard Premium Android 15 parameters
    ro.jmos.version=2.0.0
    ro.config.low_ram=false
    ro.jmos.bootsound.enabled=true
    JMOS_BOOT_AUDIO_VAL=1
    
    # High Performance HWUI rendering configurations
    JMOS_HWUI_TEXTURE_CACHE_SIZE=72
    JMOS_HWUI_LAYER_CACHE_SIZE=48
    JMOS_HWUI_PATH_CACHE_SIZE=32
    JMOS_HWUI_TEXT_IMAGE_CACHE_WIDTH=2048
    JMOS_HWUI_TEXT_IMAGE_CACHE_HEIGHT=2048
    JMOS_SF_WIDE_COLOR=true
    JMOS_SF_HDR=true
    JMOS_HYPEROS_FLUIDITY=true
endif

PRODUCT_NAME := jmos

# Inherit from common AOSP product configuration
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64bit.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base.mk)

# JM OS Specific Properties
PRODUCT_PROPERTY_OVERRIDES += \
    ro.jmos.version=$(ro.jmos.version) \
    ro.jmos.android.version=15 \
    ro.jmos.build.type=official \
    ro.jmos.release=stable \
    ro.config.ringtone=JM_Ringtone.ogg \
    ro.config.notification_sound=JM_Notification.ogg \
    ro.config.alarm_alert=JM_Alarm.ogg \
    ro.jmos.kernel=JM-Vortex-Kernel \
    ro.config.bootsound=$(JMOS_BOOT_AUDIO_VAL) \
    ro.boot.bootsound=$(JMOS_BOOT_AUDIO_VAL)

# Boot Animation & Audio
PRODUCT_COPY_FILES += \
    vendor/jmos/prebuilt/common/media/bootanimation.zip:system/media/bootanimation.zip \
    vendor/jmos/prebuilt/common/media/audio/ui/PowerOn.ogg:system/media/audio/ui/PowerOn.ogg

# Audio Prebuilts
PRODUCT_COPY_FILES += \
    $(call find-copy-subdir-files,*,vendor/jmos/prebuilt/common/media/audio,system/media/audio)

# App Inclusion
PRODUCT_PACKAGES += \
    JM_FileManager \
    JM_Launcher \
    JM_Settings

# Setup Wizard & Support
PRODUCT_PROPERTY_OVERRIDES += \
    ro.jmos.setupwizard.mode=custom \
    ro.jmos.support.url=https://jmos.dev \
    ro.jmos.community.url=https://t.me/jmos_official

# Performance & RAM Management
PRODUCT_PROPERTY_OVERRIDES += \
    persist.sys.zram_enabled=true \
    ro.vendor.qti.config.zram=true \
    ro.zram.mark_idle_delay_mins=60 \
    ro.zram.first_wb_delay_mins=180 \
    ro.config.low_ram=$(ro.config.low_ram) \
    ro.lmk.kill_heaviest_task=true \
    ro.lmk.kill_timeout_ms=100

# Next-Level HyperOS Fluidity & SurfaceFlinger Graphics Engine
PRODUCT_PROPERTY_OVERRIDES += \
    debug.sf.disable_backpressure=1 \
    debug.hwui.renderer=skiavk \
    persist.sys.composition.type=gpu \
    ro.surface_flinger.max_frame_buffer_acquired_buffers=3 \
    ro.surface_flinger.use_color_management=true \
    ro.surface_flinger.has_wide_color_display=$(JMOS_SF_WIDE_COLOR) \
    ro.surface_flinger.has_HDR_display=$(JMOS_SF_HDR) \
    ro.hwui.texture_cache_size=$(JMOS_HWUI_TEXTURE_CACHE_SIZE) \
    ro.hwui.layer_cache_size=$(JMOS_HWUI_LAYER_CACHE_SIZE) \
    ro.hwui.r_buffer_cache_size=8 \
    ro.hwui.gradient_cache_size=1 \
    ro.hwui.path_cache_size=$(JMOS_HWUI_PATH_CACHE_SIZE) \
    ro.hwui.text_image_cache_width=$(JMOS_HWUI_TEXT_IMAGE_CACHE_WIDTH) \
    ro.hwui.text_image_cache_height=$(JMOS_HWUI_TEXT_IMAGE_CACHE_HEIGHT) \
    ro.jmos.hyperos.fluidity=$(JMOS_HYPEROS_FLUIDITY)

# Privacy & Advanced Features
PRODUCT_PROPERTY_OVERRIDES += \
    persist.sys.call_recording=true \
    persist.sys.reboot.advanced=true \
    ro.reboot.advanced=true \
    persist.sys.privacy_guard=true \
    ro.jmos.privacy.enabled=true

# Android 15 Advanced Integrations
PRODUCT_PROPERTY_OVERRIDES += \
    persist.wm.debug.predictive_back=1 \
    pm.dexopt.shared=quicken \
    ro.backup.archiving.enabled=true \
    ro.sys.private_space.supported=true

# Device Layout & Geometry Adaptation Profile
PRODUCT_PROPERTY_OVERRIDES += \
    ro.sys.display.rounded_corner_radius=40 \
    ro.sys.display.notch_type=punchhole \
    ro.sys.display.adaptation_enabled=true

# Status Bar & UI Customization
PRODUCT_PROPERTY_OVERRIDES += \
    persist.sys.network_traffic.enabled=1 \
    persist.sys.network_traffic.unit=1 \
    persist.sys.network_traffic.period=1000 \
    persist.sys.statusbar.clock_center=true \
    persist.sys.statusbar.battery_percent=true \
    ro.jmos.statusbar.custom=true \
    persist.sys.double_tap_to_sleep=true \
    persist.sys.double_tap_to_wake=true \
    ro.jmos.audio.steps_custom=true \
    persist.sys.spoofing_enabled=1 \
    ro.jmos.spoofing=true \
    persist.sys.custom_carrier=JM OS \
    ro.jmos.parallel_space=true \
    ro.product.model=$(JMOS_MODEL) \
    ro.product.brand=$(PRODUCT_BRAND) \
    ro.product.manufacturer=$(PRODUCT_MANUFACTURER) \
    ro.jmos.device_name=$(JMOS_DEVICE_NAME) \
    ro.config.lock_sound=/system/media/audio/ui/Lock.ogg \
    ro.config.unlock_sound=/system/media/audio/ui/Unlock.ogg \
    ro.config.low_battery_sound=/system/media/audio/ui/LowBattery.ogg \
    ro.config.trusted_sound=/system/media/audio/ui/Trusted.ogg \
    ro.config.charging_started_sound=/system/media/audio/ui/ChargingStarted.ogg

# Signature Spoofing Permissions
PRODUCT_COPY_FILES += \
    vendor/jmos/prebuilt/common/etc/permissions/android.privileged.fake_signature.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/android.privileged.fake_signature.xml

# Performance Init Script
PRODUCT_COPY_FILES += \
    vendor/jmos/prebuilt/common/etc/init/jmos-sysinit.rc:$(TARGET_COPY_OUT_SYSTEM)/etc/init/jmos-sysinit.rc

# Fonts
PRODUCT_COPY_FILES += \
    vendor/jmos/prebuilt/common/etc/fonts.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/fonts.xml \
    $(call find-copy-subdir-files,*,vendor/jmos/prebuilt/common/fonts,$(TARGET_COPY_OUT_SYSTEM)/fonts)

PRODUCT_PROPERTY_OVERRIDES += \
    ro.jmos.font_custom=true

# SELinux (Default to Enforcing for security, uncomment to set permissive)
# PRODUCT_PROPERTY_OVERRIDES += \
#    ro.selinux.state=permissive

# Resource Overlays
DEVICE_PACKAGE_OVERLAYS += vendor/jmos/overlay
