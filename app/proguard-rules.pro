# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep ZXing classes for QR code scanning
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
