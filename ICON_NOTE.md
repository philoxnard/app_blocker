# App Icon Note

The app currently references the default launcher icon (`@mipmap/ic_launcher`) in the AndroidManifest.

## Adding a Custom Icon

To add a custom app icon:

1. **Using Android Studio** (Easiest):
   - Right-click on `res` folder
   - New → Image Asset
   - Choose "Launcher Icons (Adaptive and Legacy)"
   - Upload your icon image
   - Android Studio will generate all required sizes

2. **Manual Method**:
   - Create icon images in these sizes:
     - mdpi: 48x48 px
     - hdpi: 72x72 px
     - xhdpi: 96x96 px
     - xxhdpi: 144x144 px
     - xxxhdpi: 192x192 px

   - Place them in:
     - `app/src/main/res/mipmap-mdpi/ic_launcher.png`
     - `app/src/main/res/mipmap-hdpi/ic_launcher.png`
     - `app/src/main/res/mipmap-xhdpi/ic_launcher.png`
     - `app/src/main/res/mipmap-xxhdpi/ic_launcher.png`
     - `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png`

3. **Using Online Tools**:
   - Visit: https://romannurik.github.io/AndroidAssetStudio/icons-launcher.html
   - Upload your icon
   - Download the generated zip
   - Extract to `app/src/main/res/`

For now, Android Studio will use a default icon when you build the app.
