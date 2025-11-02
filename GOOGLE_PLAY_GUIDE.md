# Publishing to Google Play Store

## Overview

**Cost:** $25 one-time registration fee
**Time:** 1-2 weeks for first app review
**Difficulty:** Medium (lots of paperwork and requirements)

## Important Warning for Your App

⚠️ **Your app uses Accessibility Services**, which Google scrutinizes HEAVILY. Many apps get rejected for:
- Unclear justification for Accessibility Service
- Privacy policy issues
- Not demonstrating legitimate use case

You'll need to be very thorough in explaining why you need this permission.

---

## Step 1: Create Google Play Developer Account

1. Go to: https://play.google.com/console/signup
2. Sign in with your Google account
3. Pay the $25 registration fee (one-time, lifetime)
4. Fill out account details
5. Accept the Developer Distribution Agreement

---

## Step 2: Prepare Your App

### A. Create a Signed Release APK/Bundle

Use Android Studio:
- **Build → Generate Signed Bundle / APK**
- Choose **Android App Bundle** (AAB) - Google prefers this over APK
- Create your signing key (see CREATE_RELEASE.md)
- Save the Bundle (.aab file)

### B. Create Privacy Policy (REQUIRED)

You MUST have a privacy policy URL. Create a simple webpage or use GitHub Pages:

**Sample Privacy Policy:**

```markdown
# Privacy Policy for App Blocker

Last updated: [Today's Date]

## Overview
App Blocker is designed to temporarily block access to specified applications on your Android device.

## Data Collection
- **We do NOT collect any data**
- **We do NOT transmit any data**
- **We do NOT track usage**
- All functionality happens locally on your device

## Permissions

### Camera Permission
- Used solely for scanning QR codes to activate/deactivate app blocking
- No photos are stored or transmitted
- Camera access only occurs when you tap "Scan QR Code"

### Accessibility Service
- **Purpose:** To detect when blocked apps are launched
- **What it does:** Monitors app launch events only
- **What it does NOT do:**
  - Does not read screen content
  - Does not log or store any data
  - Does not transmit information
  - Does not interact with other apps' content
- **How to disable:** Settings → Accessibility → App Blocker → Turn OFF

## Data Storage
- Only stores activation state (on/off) locally on your device
- Uses Android SharedPreferences (standard Android storage)
- No cloud storage or external servers involved

## Third-Party Services
- We do not use any third-party analytics, ads, or tracking services
- We do not integrate with any external APIs

## Children's Privacy
- This app does not knowingly collect information from children under 13
- No personal information is collected from any user

## Changes to This Policy
- We may update this policy occasionally
- Changes will be posted on this page
- Continued use of the app constitutes acceptance of changes

## Contact
For questions about this privacy policy, contact: [your-email@example.com]

## Your Rights
- You can uninstall the app at any time
- All local data is deleted upon uninstall
- You can disable permissions at any time in Android Settings
```

**Host this on:**
- GitHub Pages (free): Create a repo, add privacy-policy.md, enable Pages
- Your website
- Google Sites (free)
- Notion (public page)

---

## Step 3: Prepare Store Listing Assets

You need:

### Screenshots (Required)
- Minimum 2 screenshots
- Recommended size: 1080x1920 or 1440x2560
- Take screenshots of:
  - Main screen showing INACTIVE status
  - Main screen showing ACTIVE status
  - QR code scanning screen
  - Settings screen (if you add one)

### Feature Graphic (Required)
- Size: 1024 x 500 pixels
- A banner image for your app's Play Store page

### App Icon (Already have!)
- 512 x 512 pixels high-res icon
- You can upscale your existing icon

### Optional but Recommended
- Promo video (YouTube link)
- Demo showing how the app works

---

## Step 4: Fill Out Store Listing

In Google Play Console:

1. **App Details:**
   - App name: "App Blocker"
   - Short description (80 chars): "Block distracting apps with QR code control"
   - Full description (4000 chars): Explain features, how it works, benefits

2. **Category:** Tools or Productivity

3. **Contact Details:**
   - Email (visible to users)
   - Privacy policy URL (REQUIRED)

4. **Graphics:**
   - Upload screenshots
   - Upload feature graphic
   - Upload app icon

---

## Step 5: Complete Content Rating Questionnaire

- Age ratings (ESRB, PEGI, etc.)
- Answer questions honestly about your app
- Your app will likely get "Everyone" rating

---

## Step 6: Justify Accessibility Service Usage

**This is the CRITICAL part for your app.**

Google will ask why you need Accessibility Service. You must provide:

### Written Justification
```
App Blocker requires Accessibility Service to monitor app launch events
for the sole purpose of blocking specified apps (Chrome, YouTube) when
activated by the user via QR code.

The service:
- Only monitors app launch events (TYPE_WINDOW_STATE_CHANGED)
- Does not read, store, or transmit screen content
- Does not interact with other apps' data
- Does not collect any user information
- Can be disabled by the user at any time

This is the only Android API that allows detection of app launches
for blocking purposes. Alternative APIs (UsageStatsManager) do not
provide real-time notifications needed for immediate blocking.
```

### Demo Video (REQUIRED)
Create a video showing:
1. Opening the app
2. Enabling Accessibility Service
3. Scanning QR code to activate
4. Attempting to open Chrome/YouTube (being blocked)
5. Scanning QR code to deactivate
6. Successfully opening Chrome/YouTube

Upload to YouTube (can be unlisted) and provide link.

### Declaration Form
- Google has a specific form for apps using sensitive permissions
- You'll need to fill out the "Accessibility Service" section
- Be honest and thorough

---

## Step 7: Set Pricing & Distribution

- **Free** or **Paid** (your choice)
- Select countries where available
- Target audience (age rating)

---

## Step 8: Upload APK/Bundle

1. Go to **Release → Production**
2. Click **Create new release**
3. Upload your signed AAB file
4. Fill in release notes (what's new)
5. Click **Review release**

---

## Step 9: Submit for Review

- Review all information
- Click **Start rollout to Production**
- Wait for Google review (1-7 days typically)

---

## Common Rejection Reasons (and How to Avoid)

### 1. Accessibility Service Not Justified
**Solution:** Provide detailed explanation and demo video

### 2. Missing Privacy Policy
**Solution:** Have a public URL with clear privacy policy

### 3. Misleading Description
**Solution:** Be clear about what app does and doesn't do

### 4. Permission Issues
**Solution:** Only request Camera and Accessibility, explain both clearly

---

## Alternative: F-Droid (Easier for Open Source)

If Google rejects you due to Accessibility Service concerns:

**F-Droid** is an open-source app store:
- No fees
- No extensive review process
- BUT requires your app to be open source
- Smaller audience (privacy-conscious users)

Steps:
1. Open source your code on GitHub
2. Submit to F-Droid: https://f-droid.org/docs/Submitting_to_F-Droid/
3. They build and distribute it

---

## Recommendation

For your app specifically:

1. **Start with direct APK sharing** - easiest, no hassle
2. **If you want wider distribution**, try F-Droid first (if you're willing to open source)
3. **Google Play as last option** - be prepared for potential rejection and appeals

The Accessibility Service requirement makes Google Play challenging. Many legitimate apps get rejected, and the appeals process can be lengthy.

---

## Questions to Consider

Before submitting to Google Play, ask yourself:

- Are you willing to make your code open source? (helps with approval)
- Can you create a compelling demo video?
- Do you have time for potential rejections and resubmissions?
- Is your use case clearly legitimate and beneficial?

For a personal/friends&family app, **direct APK sharing** is often the best choice!
