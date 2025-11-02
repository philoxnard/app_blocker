#!/bin/bash
# Simplified setup - shows you exactly what to do

set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "========================================"
echo "Android App Builder - Simple Setup"
echo "========================================"
echo ""

echo -e "${YELLOW}I'll need you to run ONE command with your password first:${NC}"
echo ""
echo "Please copy and paste this command:"
echo ""
echo -e "${BLUE}sudo apt update && sudo apt install -y openjdk-17-jdk unzip wget adb${NC}"
echo ""
read -p "Press Enter after you've run that command..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo -e "${YELLOW}Java not found. Please run the sudo command above first.${NC}"
    exit 1
fi

echo ""
echo -e "${GREEN}✓ Java found!${NC}"
java -version

echo ""
echo -e "${BLUE}Now installing Android SDK (no password needed)...${NC}"

# Create Android SDK directory
ANDROID_HOME="$HOME/android-sdk"
mkdir -p "$ANDROID_HOME/cmdline-tools"
cd "$ANDROID_HOME/cmdline-tools"

# Download command line tools
if [ ! -f "commandlinetools-linux-11076708_latest.zip" ]; then
    echo "Downloading Android SDK tools..."
    wget -q --show-progress https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
fi

# Extract if not already done
if [ ! -d "latest" ]; then
    echo "Extracting..."
    unzip -q commandlinetools-linux-11076708_latest.zip
    mv cmdline-tools latest
fi

echo -e "${GREEN}✓ Android SDK tools installed${NC}"

# Set up environment
export ANDROID_HOME="$HOME/android-sdk"
export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"

echo ""
echo -e "${BLUE}Installing Android SDK components...${NC}"
echo "This may take a few minutes..."

# Install SDK packages
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1 || true
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platform-tools" "platforms;android-34" "build-tools;34.0.0" 2>&1 | grep -v "^Warning:"

echo ""
echo -e "${GREEN}✓ Android SDK components installed${NC}"

# Add to .bashrc if not there
if ! grep -q "ANDROID_HOME" "$HOME/.bashrc"; then
    echo "" >> "$HOME/.bashrc"
    echo "# Android SDK" >> "$HOME/.bashrc"
    echo "export ANDROID_HOME=\$HOME/android-sdk" >> "$HOME/.bashrc"
    echo "export PATH=\$PATH:\$ANDROID_HOME/cmdline-tools/latest/bin:\$ANDROID_HOME/platform-tools" >> "$HOME/.bashrc"
    echo -e "${GREEN}✓ Environment variables added to .bashrc${NC}"
fi

echo ""
echo "========================================"
echo -e "${GREEN}Setup Complete!${NC}"
echo "========================================"
echo ""
echo -e "${YELLOW}IMPORTANT: Close this terminal and open a new one${NC}"
echo ""
echo "Then run: ./build_and_install.sh"
echo ""
