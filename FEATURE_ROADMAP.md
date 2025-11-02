# Feature Roadmap

This document outlines the planned features for App Blocker with implementation details.

---

## Feature 1: Customizable App Blocking ⭐ Priority: HIGH

**Goal:** Let users choose which apps to block instead of hardcoding Chrome and YouTube.

### Implementation Tasks

#### 1.1 Create Settings/Configuration Screen
**Files to create:**
- `app/src/main/java/com/example/appblocker/SettingsActivity.kt`
- `app/src/main/res/layout/activity_settings.xml`

**What to add:**
- RecyclerView to show list of installed apps
- Checkboxes next to each app
- Search bar to filter apps
- "Save" button

**Code snippet for getting installed apps:**
```kotlin
val packageManager = packageManager
val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
    .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
    .sortedBy { packageManager.getApplicationLabel(it).toString() }
```

#### 1.2 Store Selected Apps
**File to modify:** `MainActivity.kt`

**Add SharedPreferences storage:**
```kotlin
// Save blocked apps
val blockedApps = setOf("com.android.chrome", "com.google.android.youtube")
prefs.edit().putStringSet("blocked_apps", blockedApps).apply()

// Retrieve blocked apps
val blockedApps = prefs.getStringSet("blocked_apps", emptySet()) ?: emptySet()
```

#### 1.3 Update AppBlockerService
**File to modify:** `AppBlockerService.kt:13`

**Change from hardcoded to dynamic:**
```kotlin
// OLD:
private val blockedApps = setOf("com.android.chrome", ...)

// NEW:
private fun getBlockedApps(): Set<String> {
    val prefs = getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getStringSet("blocked_apps", emptySet()) ?: emptySet()
}
```

#### 1.4 Add Settings Button to Main Screen
**File to modify:** `activity_main.xml`

Add a settings icon/button that opens SettingsActivity.

**Complexity:** Medium (4-6 hours)

---

## Feature 2: Persistent Notification When Active ⭐ Priority: HIGH

**Goal:** Show a notification in the status bar when blocker is active.

### Implementation Tasks

#### 2.1 Create Notification Channel
**File to modify:** `MainActivity.kt`

**Add in onCreate:**
```kotlin
private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            "app_blocker_status",
            "App Blocker Status",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when app blocking is active"
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }
}
```

#### 2.2 Show/Hide Notification Based on State
**File to modify:** `MainActivity.kt`

**Add functions:**
```kotlin
private fun showActiveNotification() {
    val intent = Intent(this, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

    val notification = NotificationCompat.Builder(this, "app_blocker_status")
        .setSmallIcon(R.drawable.ic_notification)  // Need to create this icon
        .setContentTitle("App Blocker Active")
        .setContentText("Tap to manage")
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setOngoing(true)  // Can't be swiped away
        .setContentIntent(pendingIntent)
        .addAction(R.drawable.ic_stop, "Deactivate", createDeactivateIntent())
        .build()

    NotificationManagerCompat.from(this).notify(1, notification)
}

private fun hideActiveNotification() {
    NotificationManagerCompat.from(this).cancel(1)
}
```

#### 2.3 Update Notification When State Changes
**File to modify:** `MainActivity.kt`

In `handleScannedCode()` and `updateStatusDisplay()`, add calls to show/hide notification.

#### 2.4 Create Notification Icon
**Files to create:**
- `app/src/main/res/drawable/ic_notification.xml` (vector drawable)

**Complexity:** Easy (1-2 hours)

---

## Feature 3: Limit Phone Unlocks Per Hour ⭐ Priority: MEDIUM

**Goal:** Block phone from unlocking more than X times per hour.

### Implementation Tasks

#### 3.1 Track Screen Unlocks
**File to create:** `UnlockCounterService.kt`

**Use BroadcastReceiver:**
```kotlin
class UnlockCounterService : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_USER_PRESENT) {
            // Phone was unlocked
            recordUnlock(context)
            checkUnlockLimit(context)
        }
    }

    private fun recordUnlock(context: Context) {
        val prefs = context.getSharedPreferences("unlock_tracker", Context.MODE_PRIVATE)
        val unlocks = prefs.getStringSet("unlock_times", mutableSetOf()) ?: mutableSetOf()

        // Add current time
        unlocks.add(System.currentTimeMillis().toString())

        // Remove unlocks older than 1 hour
        val oneHourAgo = System.currentTimeMillis() - (60 * 60 * 1000)
        val recentUnlocks = unlocks.filter { it.toLong() > oneHourAgo }.toSet()

        prefs.edit().putStringSet("unlock_times", recentUnlocks.toMutableSet()).apply()
    }

    private fun checkUnlockLimit(context: Context) {
        val prefs = context.getSharedPreferences("unlock_tracker", Context.MODE_PRIVATE)
        val unlocks = prefs.getStringSet("unlock_times", emptySet()) ?: emptySet()
        val limit = prefs.getInt("unlock_limit", 20)  // Default 20 per hour

        if (unlocks.size >= limit) {
            // Show warning or lock screen
            showUnlockLimitWarning(context)
        }
    }
}
```

#### 3.2 Register Receiver in Manifest
**File to modify:** `AndroidManifest.xml`

```xml
<receiver android:name=".UnlockCounterService" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.USER_PRESENT" />
    </intent-filter>
</receiver>
```

#### 3.3 Add UI for Setting Limit
**File to modify:** `SettingsActivity.kt`

Add NumberPicker or SeekBar to set unlock limit per hour.

#### 3.4 Block Unlocking (Advanced)
**Note:** Blocking the actual unlock is very difficult and may require Device Admin permissions or Kiosk mode.

**Alternative:** Show a full-screen overlay after unlock with a warning, making the phone difficult to use.

**Complexity:** Hard (6-10 hours, may need research)

---

## Feature 4: Notification Filtering ⭐ Priority: HARD

**Goal:** Only allow notifications from whitelisted apps/contacts.

### Implementation Tasks

#### 4.1 Add NotificationListenerService Permission
**File to modify:** `AndroidManifest.xml`

```xml
<service
    android:name=".NotificationFilterService"
    android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
    android:exported="true">
    <intent-filter>
        <action android:name="android.service.notification.NotificationListenerService" />
    </intent-filter>
</service>
```

#### 4.2 Create Notification Filter Service
**File to create:** `NotificationFilterService.kt`

```kotlin
class NotificationFilterService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val prefs = getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
        val isActive = prefs.getBoolean(MainActivity.KEY_IS_ACTIVE, false)

        if (!isActive) return

        // Get whitelisted apps
        val whitelistedApps = prefs.getStringSet("whitelisted_notification_apps", emptySet()) ?: emptySet()

        // If not whitelisted, cancel the notification
        if (packageName !in whitelistedApps) {
            cancelNotification(sbn.key)
        }

        // For messaging apps, check contact whitelist
        if (isMessagingApp(packageName)) {
            if (!isFromWhitelistedContact(sbn)) {
                cancelNotification(sbn.key)
            }
        }
    }

    private fun isMessagingApp(packageName: String): Boolean {
        return packageName in setOf(
            "com.whatsapp",
            "com.android.messaging",
            "com.google.android.apps.messaging",
            "com.facebook.orca"  // Messenger
        )
    }

    private fun isFromWhitelistedContact(sbn: StatusBarNotification): Boolean {
        // Extract phone number or contact from notification
        // This is complex and varies by app
        val extras = sbn.notification.extras
        val title = extras.getString("android.title")
        val text = extras.getString("android.text")

        // Match against whitelisted contacts
        val whitelistedContacts = getWhitelistedContacts()

        // Implementation depends on how you store contacts
        return whitelistedContacts.any { contact ->
            title?.contains(contact, ignoreCase = true) == true
        }
    }
}
```

#### 4.3 Request Notification Access Permission
**File to modify:** `MainActivity.kt`

```kotlin
private fun requestNotificationAccess() {
    val intent = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
    startActivity(intent)
}
```

#### 4.4 Create Contact Whitelist UI
**File to create:** `ContactWhitelistActivity.kt`

- Show contact picker
- Display selected contacts
- Save to SharedPreferences

#### 4.5 Outgoing Message Filtering
**WARNING:** This is very difficult and may not be possible without:
- Root access
- System-level permissions
- Becoming the default SMS app

**Alternative approaches:**
- Show a warning overlay when opening messaging apps
- Remind user not to message non-whitelisted contacts
- Monitor sent messages (requires SMS permissions, may not work for WhatsApp)

**Complexity:** Very Hard (10-20 hours, may hit technical limitations)

---

## Feature 5: Better Blocking Feedback ⭐ Priority: MEDIUM

**Goal:** Show a dialog explaining why the app was blocked instead of just going home.

### Implementation Tasks

#### 5.1 Create Blocking Dialog Activity
**File to create:** `BlockedAppActivity.kt`

```kotlin
class BlockedAppActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blocked_app)

        // Get blocked app info from intent
        val blockedAppName = intent.getStringExtra("app_name") ?: "This app"

        findViewById<TextView>(R.id.blockedAppName).text = blockedAppName

        findViewById<Button>(R.id.okButton).setOnClickListener {
            // Go to home screen
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(homeIntent)
            finish()
        }

        findViewById<Button>(R.id.deactivateButton).setOnClickListener {
            // Open main app to scan deactivation code
            val mainIntent = Intent(this, MainActivity::class.java)
            startActivity(mainIntent)
            finish()
        }
    }
}
```

#### 5.2 Create Blocking Dialog Layout
**File to create:** `activity_blocked_app.xml`

```xml
<LinearLayout>
    <ImageView (large X or block icon)

    <TextView
        android:id="@+id/blockedAppName"
        text="Chrome is blocked" />

    <TextView
        text="This app is currently blocked by App Blocker. Scan the QR code to disable blocking." />

    <Button
        android:id="@+id/okButton"
        text="OK" />

    <Button
        android:id="@+id/deactivateButton"
        text="Deactivate Blocker" />
</LinearLayout>
```

#### 5.3 Update AppBlockerService to Show Dialog
**File to modify:** `AppBlockerService.kt`

```kotlin
private fun blockApp(packageName: String) {
    // NEW: Show dialog instead of just going home
    val appName = getAppName(packageName)
    val dialogIntent = Intent(this, BlockedAppActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        putExtra("app_name", appName)
    }
    startActivity(dialogIntent)
}

private fun getAppName(packageName: String): String {
    return try {
        val appInfo = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(appInfo).toString()
    } catch (e: Exception) {
        when (packageName) {
            "com.android.chrome" -> "Chrome"
            "com.google.android.youtube" -> "YouTube"
            else -> "This app"
        }
    }
}
```

#### 5.4 Make Dialog Full-Screen and Persistent
**File to modify:** `BlockedAppActivity.kt`

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Make full screen
    window.setFlags(
        WindowManager.LayoutParams.FLAG_FULLSCREEN,
        WindowManager.LayoutParams.FLAG_FULLSCREEN
    )

    // Prevent back button from dismissing
    // User must tap a button to proceed
}

override fun onBackPressed() {
    // Do nothing - force user to use buttons
}
```

**Complexity:** Medium (3-4 hours)

---

## Implementation Order Recommendation

### Phase 1 (Start Here)
1. **Feature 5** - Better blocking feedback (easiest, most visible improvement)
2. **Feature 2** - Persistent notification (easy, very useful)
3. **Feature 1** - Customizable app blocking (most requested feature)

### Phase 2 (Medium Difficulty)
4. **Feature 3** - Unlock limiting (requires research, may have limitations)

### Phase 3 (Advanced)
5. **Feature 4** - Notification filtering (hardest, many technical challenges)

---

## Additional Permissions Needed

Add to `AndroidManifest.xml` as you implement features:

```xml
<!-- For notification listener -->
<uses-permission android:name="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE" />

<!-- For reading contacts (if implementing contact whitelist) -->
<uses-permission android:name="android.permission.READ_CONTACTS" />

<!-- For SMS filtering (if attempting outgoing message control) -->
<uses-permission android:name="android.permission.READ_SMS" />
<uses-permission android:name="android.permission.SEND_SMS" />

<!-- For screen unlock detection -->
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

---

## Testing Tips

### For Each Feature:
1. Test with blocker inactive (should not interfere)
2. Test with blocker active
3. Test edge cases (e.g., what if user uninstalls a blocked app?)
4. Test after phone reboot
5. Test with accessibility service disabled

### Common Pitfalls:
- Accessibility service gets killed by Android - use foreground service
- Permissions get revoked - check permissions before using features
- SharedPreferences not updating - call `.apply()` after edits
- Notification channel not created - create on app first launch

---

## Resources & Documentation

### Android Documentation:
- Accessibility Services: https://developer.android.com/guide/topics/ui/accessibility/service
- Notification Listener: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- Broadcast Receivers: https://developer.android.com/guide/components/broadcasts

### Code Examples:
- App Blocker apps on GitHub (search for "android app blocker")
- Focus/Wellbeing apps (similar functionality)

### Stack Overflow Topics:
- "Android detect app launch"
- "Android notification listener filter"
- "Android limit screen unlocks"

---

## Current Architecture

```
MainActivity.kt - Main UI, QR scanning, status display
├── AppBlockerService.kt - Accessibility service, blocks apps
├── QRCodeGenerator.kt - QR code utility
└── (Future) SettingsActivity.kt - Configuration UI
    ├── BlockedAppsAdapter.kt - RecyclerView adapter
    └── ContactWhitelistAdapter.kt - Contact selection
```

---

## Version Planning

**v1.0** (Current) - Basic QR code toggle for Chrome/YouTube
**v1.1** - Add features 5 & 2 (better feedback, notification)
**v1.2** - Add feature 1 (customizable apps)
**v2.0** - Add feature 3 (unlock limiting)
**v2.5** - Add feature 4 (notification filtering)

Remember to increment `versionCode` and `versionName` in `app/build.gradle` with each release!
