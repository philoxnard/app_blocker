#!/bin/bash
# Build and Install App

set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "========================================"
echo "Building and Installing App Blocker"
echo "========================================"
echo ""

# Check if Android SDK is set up
if [ -z "$ANDROID_HOME" ]; then
    echo -e "${YELLOW}ANDROID_HOME not set. Loading from .bashrc...${NC}"
    export ANDROID_HOME="$HOME/android-sdk"
    export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"
fi

# Check if SDK exists
if [ ! -d "$ANDROID_HOME" ]; then
    echo -e "${RED}Error: Android SDK not found!${NC}"
    echo "Please run ./setup_android.sh first"
    exit 1
fi

echo -e "${BLUE}Step 1: Building APK...${NC}"
echo "This may take a few minutes on first run (downloading Gradle)..."
echo ""

cd /home/philoxnard/personal/phoneapp
./gradlew assembleDebug

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

if [ ! -f "$APK_PATH" ]; then
    echo -e "${RED}Error: APK not found at $APK_PATH${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}✓ APK built successfully!${NC}"
echo "Location: $APK_PATH"
echo ""

# Check if phone is connected
echo -e "${BLUE}Step 2: Checking for connected devices...${NC}"
DEVICES=$(adb devices | grep -v "List" | grep "device" | wc -l)

if [ "$DEVICES" -eq 0 ]; then
    echo -e "${YELLOW}No device detected!${NC}"
    echo ""
    echo "Please:"
    echo "1. Connect your phone via USB"
    echo "2. Make sure USB Debugging is enabled"
    echo "3. Accept the 'Allow USB Debugging' prompt on your phone"
    echo ""
    echo "The APK has been built at: $APK_PATH"
    echo "You can copy it to your phone and install it manually."
    exit 0
fi

echo -e "${GREEN}✓ Device connected${NC}"
echo ""

echo -e "${BLUE}Step 3: Installing app on phone...${NC}"
adb install -r "$APK_PATH"

echo ""
echo "========================================"
echo -e "${GREEN}Installation Complete!${NC}"
echo "========================================"
echo ""
echo "The app is now installed on your phone!"
echo ""
echo "Next steps:"
echo "1. Open 'App Blocker' on your phone"
echo "2. Tap 'Enable Accessibility Service'"
echo "3. Enable the service in Android settings"
echo "4. Return to the app"
echo "5. Scan the QR code (toggle_qr_code.png) to activate!"
echo ""
echo "The QR code is in this directory: toggle_qr_code.png"
echo "You can open it on another device or print it to scan."
echo ""
