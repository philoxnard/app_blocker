#!/bin/bash
# Build Release APK - Run this every time you want to create a release

set -e

GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo "========================================"
echo "Building Release APK"
echo "========================================"
echo ""

# Check if keystore exists
if [ ! -f "app-release-key.jks" ]; then
    echo -e "${RED}Error: Signing key not found!${NC}"
    echo "Run ./create_signing_key.sh first to create your signing key."
    exit 1
fi

# Check if keystore.properties exists
if [ ! -f "keystore.properties" ]; then
    echo -e "${RED}Error: keystore.properties not found!${NC}"
    echo "Run ./create_signing_key.sh to create it."
    exit 1
fi

echo -e "${BLUE}Step 1: Cleaning previous builds...${NC}"
./gradlew clean

echo ""
echo -e "${BLUE}Step 2: Building release APK...${NC}"
echo "This may take a few minutes..."
./gradlew assembleRelease

APK_PATH="app/build/outputs/apk/release/app-release.apk"

if [ ! -f "$APK_PATH" ]; then
    echo -e "${RED}Error: Release APK not found!${NC}"
    exit 1
fi

# Get APK info
APK_SIZE=$(ls -lh "$APK_PATH" | awk '{print $5}')
APK_DATE=$(date)

echo ""
echo "========================================"
echo -e "${GREEN}✓ Release APK Built Successfully!${NC}"
echo "========================================"
echo ""
echo "Location: $APK_PATH"
echo "Size: $APK_SIZE"
echo "Built: $APK_DATE"
echo ""
echo -e "${YELLOW}This APK is ready to share!${NC}"
echo ""
echo "To share with friends/family:"
echo "1. Email the APK file"
echo "2. Upload to Google Drive/Dropbox"
echo "3. Send via messaging apps"
echo ""
echo "Recipients need to:"
echo "1. Enable 'Install Unknown Apps' in Android Settings"
echo "2. Open the APK file"
echo "3. Tap 'Install'"
echo ""

# Optional: Copy to a convenient location
read -p "Copy APK to ~/Downloads for easy sharing? (y/n) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    cp "$APK_PATH" ~/Downloads/AppBlocker-release.apk
    echo -e "${GREEN}✓ Copied to ~/Downloads/AppBlocker-release.apk${NC}"
fi

echo ""
