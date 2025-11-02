# Release Process - Building APKs for Distribution

## First Time Setup (Do Once)

Run this command to create your signing key:

```bash
./create_signing_key.sh
```

You'll be asked to create passwords. **SAVE THEM!** You'll need them forever.

This creates two files:
- `app-release-key.jks` - Your signing key (keep safe!)
- `keystore.properties` - Your passwords (keep secret!)

**Both files are in .gitignore so they won't be committed to git.**

---

## Every Time You Want to Release

After making changes to your app:

```bash
./build_release.sh
```

That's it! This will:
1. Clean previous builds
2. Build a signed release APK
3. Show you where the APK is
4. Optionally copy it to ~/Downloads

The APK will be at: `app/build/outputs/apk/release/app-release.apk`

---

## Typical Workflow

### 1. Make Changes
Edit code in Android Studio or any text editor

### 2. Test on Your Phone
- Plug in phone
- In Android Studio, click Run (green button)
- Tests the debug version

### 3. Create Release APK
```bash
./build_release.sh
```

### 4. Share the APK
Email it, upload to Drive, send via messaging app, etc.

---

## Version Management

When you release a new version, update these in `app/build.gradle`:

```gradle
defaultConfig {
    versionCode 2        // Increment this for each release (1, 2, 3...)
    versionName "1.1"    // User-visible version (1.0, 1.1, 2.0...)
}
```

**versionCode** must increase with each release (Android requirement)
**versionName** is what users see (can be anything)

---

## File Sizes

Typical APK sizes:
- Debug APK: ~5-8 MB (includes debugging info)
- Release APK: ~3-5 MB (optimized and smaller)

---

## Troubleshooting

### "Keystore not found"
Run `./create_signing_key.sh` first

### "Wrong password"
Your keystore password changed or was entered incorrectly
You may need to delete `app-release-key.jks` and `keystore.properties` and start over

### Build fails
Try: `./gradlew clean` then `./build_release.sh` again

---

## Security Notes

**NEVER share these files publicly:**
- `app-release-key.jks` (your signing key)
- `keystore.properties` (your passwords)

**Why?** Anyone with these can release fake updates of your app.

**Safe to share:**
- The APK file itself
- All source code
- Everything else in the project

---

## Quick Reference

```bash
# One-time setup
./create_signing_key.sh

# Every release
./build_release.sh

# Testing during development
# (In Android Studio: click green Run button)
```

That's it! Building releases is now a single command.
