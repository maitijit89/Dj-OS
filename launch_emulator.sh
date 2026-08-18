#!/bin/bash
# JM OS Emulator Launch Script
# Run this after a successful build to boot JM OS in the Android AVD

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "$BLUE=======================================$NC"
echo -e "$GREEN      JM OS - Emulator Launcher        $NC"
echo -e "$BLUE=======================================$NC"

if [ -z "$ANDROID_BUILD_TOP" ]; then
    echo "Error: Build environment not set up. Run 'source build/envsetup.sh' first."
    exit 1
fi

if [ -z "$ANDROID_PRODUCT_OUT" ]; then
    echo "Error: Target not selected. Run 'lunch sdk_phone_x86_64-userdebug' first."
    exit 1
fi

echo -e "$BLUEChecking for generated OS images...$NC"
if [ ! -f "$ANDROID_PRODUCT_OUT/system.img" ]; then
    echo "Error: system.img not found. Did the build complete successfully?"
    exit 1
fi

echo -e "$GREENAll images found! Booting JM OS in the emulator...$NC"
echo -e "Starting Android Goldfish Emulator with 4GB RAM and HW GPU rendering..."

# Launch the emulator using the newly built system, vendor, and userdata images
emulator \
    -kernel $ANDROID_PRODUCT_OUT/kernel-ranchu \
    -sysdir $ANDROID_PRODUCT_OUT \
    -system $ANDROID_PRODUCT_OUT/system.img \
    -vendor $ANDROID_PRODUCT_OUT/vendor.img \
    -ramdisk $ANDROID_PRODUCT_OUT/ramdisk.img \
    -data $ANDROID_PRODUCT_OUT/userdata.img \
    -gpu host \
    -memory 4096 \
    -partition-size 4096 \
    -show-kernel
