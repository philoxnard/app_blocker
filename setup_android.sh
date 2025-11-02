#!/bin/bash
# Android Build Environment Setup Script

set -e  # Exit on error

echo "========================================"
echo "Android App Builder Setup"
echo "========================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if running with sudo
if [ "$EUID" -eq 0 ]; then
   echo -e "${RED}Please do NOT run this script with sudo${NC}"
   echo "Run it as: ./setup_android.sh"
   echo "You'll be prompted for password when needed"
   exit 1
fi

echo -e "${BLUE}Step 1: Installing Java Development Kit...${NC}"
sudo apt update
sudo apt install -y openjdk-17-jdk unzip wget

echo ""
echo -e "${GREEN}✓ Java installed${NC}"
java -version

echo ""
echo -e "${BLUE}Step 2: Installing Android SDK Command Line Tools...${NC}"

# Create Android SDK directory
ANDROID_HOME="$HOME/android-sdk"
mkdir -p "$ANDROID_HOME/cmdline-tools"
cd "$ANDROID_HOME/cmdline-tools"

# Download command line tools
echo "Downloading Android command line tools..."
wget -q --show-progress https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip

# Extract
echo "Extracting..."
unzip -q commandlinetools-linux-11076708_latest.zip
mv cmdline-tools latest
rm commandlinetools-linux-11076708_latest.zip

echo ""
echo -e "${GREEN}✓ Android SDK tools installed${NC}"

# Set up environment variables temporarily
export ANDROID_HOME="$HOME/android-sdk"
export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"

echo ""
echo -e "${BLUE}Step 3: Installing Android SDK components...${NC}"
echo "This may take a few minutes..."

# Install required SDK packages
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platform-tools" "platforms;android-34" "build-tools;34.0.0"

echo ""
echo -e "${GREEN}✓ Android SDK components installed${NC}"

# Add environment variables to .bashrc if not already there
if ! grep -q "ANDROID_HOME" "$HOME/.bashrc"; then
    echo "" >> "$HOME/.bashrc"
    echo "# Android SDK" >> "$HOME/.bashrc"
    echo "export ANDROID_HOME=\$HOME/android-sdk" >> "$HOME/.bashrc"
    echo "export PATH=\$PATH:\$ANDROID_HOME/cmdline-tools/latest/bin:\$ANDROID_HOME/platform-tools" >> "$HOME/.bashrc"
    echo ""
    echo -e "${GREEN}✓ Environment variables added to .bashrc${NC}"
fi

echo ""
echo -e "${BLUE}Step 4: Installing ADB (Android Debug Bridge)...${NC}"
sudo apt install -y adb

echo ""
echo -e "${GREEN}✓ ADB installed${NC}"

echo ""
echo "========================================"
echo -e "${GREEN}Setup Complete!${NC}"
echo "========================================"
echo ""
echo "Next steps:"
echo "1. Close and reopen your terminal (or run: source ~/.bashrc)"
echo "2. Connect your Android phone via USB"
echo "3. Enable USB Debugging on your phone:"
echo "   - Settings → About Phone"
echo "   - Tap 'Build Number' 7 times"
echo "   - Go back → Developer Options"
echo "   - Enable 'USB Debugging'"
echo "4. Run: ./build_and_install.sh"
echo ""
