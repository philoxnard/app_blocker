#!/bin/bash
# One-time setup: Create signing key for release APKs

set -e

GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo "========================================"
echo "Create Signing Key (One-Time Setup)"
echo "========================================"
echo ""

KEYSTORE_FILE="app-release-key.jks"

# Check if keystore already exists
if [ -f "$KEYSTORE_FILE" ]; then
    echo -e "${YELLOW}Keystore already exists: $KEYSTORE_FILE${NC}"
    echo "If you want to create a new one, delete the old one first."
    exit 0
fi

echo -e "${BLUE}Creating signing key...${NC}"
echo ""
echo "You'll be asked for:"
echo "1. Keystore password (create a strong password)"
echo "2. Key password (can be same as keystore password)"
echo "3. Your name, organization, etc. (can use defaults by pressing Enter)"
echo ""
echo -e "${YELLOW}IMPORTANT: Save your passwords! You'll need them for every release.${NC}"
echo ""
read -p "Press Enter to continue..."

# Generate keystore
keytool -genkey -v \
    -keystore "$KEYSTORE_FILE" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -alias appblocker

echo ""
echo -e "${GREEN}✓ Signing key created: $KEYSTORE_FILE${NC}"
echo ""
echo -e "${YELLOW}NOW SAVE YOUR PASSWORDS!${NC}"
echo ""
echo "Create a file to store them (keep it safe, don't commit to git):"
echo ""

# Prompt for passwords to save
read -sp "Enter the keystore password you just created: " KEYSTORE_PASS
echo ""
read -sp "Enter the key password you just created: " KEY_PASS
echo ""

# Create keystore.properties file
cat > keystore.properties <<EOF
storePassword=$KEYSTORE_PASS
keyPassword=$KEY_PASS
keyAlias=appblocker
storeFile=../app-release-key.jks
EOF

echo ""
echo -e "${GREEN}✓ Passwords saved to keystore.properties${NC}"
echo ""
echo "Next step: Run ./build_release.sh to create your first release APK!"
echo ""
