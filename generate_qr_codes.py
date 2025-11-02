#!/usr/bin/env python3
"""
Generate QR code for toggling the App Blocker on/off
"""

try:
    import qrcode
except ImportError:
    print("Installing qrcode library...")
    import subprocess
    subprocess.check_call(["pip3", "install", "qrcode[pil]"])
    import qrcode

# QR code value (must match MainActivity.kt)
TOGGLE_CODE = "APP_BLOCKER_TOGGLE_2024"

def generate_qr_code(data, filename):
    """Generate a QR code and save it as a PNG file"""
    qr = qrcode.QRCode(
        version=1,
        error_correction=qrcode.constants.ERROR_CORRECT_H,
        box_size=10,
        border=4,
    )
    qr.add_data(data)
    qr.make(fit=True)

    img = qr.make_image(fill_color="black", back_color="white")
    img.save(filename)
    print(f"✓ Generated: {filename}")

if __name__ == "__main__":
    print("Generating QR code for App Blocker...\n")

    generate_qr_code(TOGGLE_CODE, "toggle_qr_code.png")

    print("\nQR code generated successfully!")
    print("- toggle_qr_code.png: Scan this to TOGGLE app blocking on/off")
