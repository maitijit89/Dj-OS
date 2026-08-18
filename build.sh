#!/bin/bash
# JM OS Build Automation Script

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}=======================================${NC}"
echo -e "${GREEN}      JM OS - Build Command Center     ${NC}"
echo -e "${BLUE}=======================================${NC}"

# Check if repo is initialized
if [ ! -d ".repo" ]; then
    echo "Error: .repo directory not found. Please run repo init first."
    exit 1
fi

# Source environment
echo -e "${BLUE}[1/3] Sourcing environment...${NC}"
source build/envsetup.sh

# Select target
echo -e "${BLUE}[2/3] Select the target Brand / Device for JM OS Compilation:${NC}"
echo -e "  1) Google Pixel (Pixel 6/7/8 - jmos_pixel-userdebug)"
echo -e "  2) Xiaomi / POCO (Poco F3, etc. - jmos_xiaomi-userdebug)"
echo -e "  3) OnePlus (OnePlus 8/9/10 - jmos_oneplus-userdebug)"
echo -e "  4) Samsung Galaxy (S20/S21/S22 - jmos_samsung-userdebug)"
echo -e "  5) Motorola (Edge series - jmos_motorola-userdebug)"
echo -e "  6) Realme (GT series - jmos_realme-userdebug)"
echo -e "  7) Asus ROG (ROG Phone - jmos_asus-userdebug)"
echo -e "  8) Generic / Emulator (Default AOSP - lineage_generic-userdebug)"
read -p "Enter selection [1-8, default 8]: " BRAND_CHOICE

case $BRAND_CHOICE in
    1)
        export JMOS_BRAND="google"
        DEVICE="jmos_pixel"
        ;;
    2)
        export JMOS_BRAND="xiaomi"
        DEVICE="jmos_xiaomi"
        ;;
    3)
        export JMOS_BRAND="oneplus"
        DEVICE="jmos_oneplus"
        ;;
    4)
        export JMOS_BRAND="samsung"
        DEVICE="jmos_samsung"
        ;;
    5)
        export JMOS_BRAND="motorola"
        DEVICE="jmos_motorola"
        ;;
    6)
        export JMOS_BRAND="realme"
        DEVICE="jmos_realme"
        ;;
    7)
        export JMOS_BRAND="asus"
        DEVICE="jmos_asus"
        ;;
    *)
        export JMOS_BRAND="emulator"
        DEVICE="sdk_phone_x86_64"
        echo -e "${GREEN}Selected Emulator Target (Goldfish AVD x86_64)${NC}"
        ;;
esac

# Select Variant (Standard vs Lite)
echo -e "${BLUE}[2.5/3] Select the ROM Variant for Compilation:${NC}"
echo -e "  1) Standard Edition (Android 15 Premium Custom OS)"
echo -e "  2) Lite Edition (Android 15 Lightweight, Low-RAM Optimized)"
read -p "Enter selection [1-2, default 1]: " VARIANT_CHOICE

if [ "$VARIANT_CHOICE" = "2" ]; then
    export JMOS_LITE_MODE="true"
    echo -e "${GREEN}Variant set to: LITE EDITION (Android 15 Go Optimizations)${NC}"
else
    export JMOS_LITE_MODE="false"
    echo -e "${GREEN}Variant set to: STANDARD EDITION (Android 15 Custom OS)${NC}"
fi

BUILD_TYPE="userdebug"
echo -e "${GREEN}Target Brand set to: ${JMOS_BRAND}${NC}"
echo -e "${BLUE}Lunching target: ${DEVICE}-${BUILD_TYPE}${NC}"
lunch ${DEVICE}-${BUILD_TYPE}

# Start Build
echo -e "${BLUE}[3/3] Starting compilation...${NC}"
# Use -j$(nproc) to use all available CPU cores
mka bacon -j$(nproc --all)

if [ $? -eq 0 ]; then
    echo -e "${GREEN}Build Completed Successfully!${NC}"
else
    echo "Build Failed. Check logs above."
    exit 1
fi
