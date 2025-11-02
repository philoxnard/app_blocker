# Creating a Release APK for Distribution

## Step 1: Generate a Signing Key (One-Time Only)

```bash
cd /home/philoxnard/personal/phoneapp

# Generate keystore
keytool -genkey -v -keystore app-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias appblocker

# You'll be asked for:
# - Keystore password (create one and SAVE IT!)
# - Key password (can be same as keystore password)
# - Your name, organization, etc. (can use defaults)
```

**IMPORTANT:** Save your passwords! You'll need them every time you release an update.

## Step 2: Configure Signing in build.gradle

Edit `app/build.gradle` and add this inside the `android` block:

```gradle
android {
    // ... existing config ...

    signingConfigs {
        release {
            storeFile file('../app-release-key.jks')
            storePassword 'YOUR_KEYSTORE_PASSWORD'
            keyAlias 'appblocker'
            keyPassword 'YOUR_KEY_PASSWORD'
        }
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            signingConfig signingConfigs.release  // Add this line
        }
    }
}
```

## Step 3: Build Release APK

```bash
./gradlew assembleRelease
```

The signed APK will be at: `app/build/outputs/apk/release/app-release.apk`

This APK is ready to share with anyone!

## Better Approach: Use Android Studio

1. **Build → Generate Signed Bundle / APK**
2. Select **APK**
3. Click **Next**
4. Click **Create new...** to create keystore
5. Fill in the details
6. Choose **release** build variant
7. Click **Finish**

Android Studio will create the signed APK for you!

---

# Security Note

**Never commit your keystore file or passwords to version control!**

Add to `.gitignore`:
```
*.jks
keystore.properties
```
