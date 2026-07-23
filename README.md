# Live TV (Android TV IPTV App)

A minimal, single-purpose native Android TV IPTV player (Kotlin + Media3 ExoPlayer).
Home Grid of channel tiles grouped by category, full D-pad/remote navigation,
full-screen auto-play, Up/Down channel switching with an on-screen OSD, and
graceful "Channel unavailable" handling.

Package: `com.mytv.livetv` · minSdk 21 · targetSdk 34

## Categories
1. Bangladesh (~37 channels)
2. Indian Entertainment (Star Jalsha, Zee Bangla, Sony, Sangeet Bangla)
3. Sports (Star Sports 1, Star Sports 2)
4. News (BBC News; CNN International is a "not available" placeholder)

Stream + logo URLs come from the public iptv-org project. If a channel stops
working, update its `streamUrl` in `app/src/main/java/com/mytv/livetv/data/Channels.kt`.

---

## Option A — Build the APK in the cloud (no install needed)
1. Create a new GitHub repository.
2. Upload this entire `LiveTVApp` folder to it (keep the structure).
3. Go to the repo's **Actions** tab and let **Build LiveTV APK** run
   (or trigger it manually via "Run workflow").
4. Open the finished run, download the **LiveTV-debug-apk** artifact, unzip it.
5. Copy `app-debug.apk` to a USB drive / send to your TV box and install it.

## Option B — Build locally with Android Studio
1. Install Android Studio (Hedgehog or newer).
2. **File > Open** this `LiveTVApp` folder and let Gradle sync.
3. **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Option C — Build locally from the command line
Requires JDK 17 and the Android SDK (with `ANDROID_HOME`/`local.properties` set).
```
gradlew.bat assembleDebug
```
APK output: `app\build\outputs\apk\debug\app-debug.apk`

---

## Installing on your Android TV box
1. On the TV: **Settings > Device Preferences > Security** and enable
   "Unknown sources" for your file manager / USB installer.
2. Copy `app-debug.apk` to a USB stick, plug into the box, open it with a file
   manager app (e.g. "X-plore" or "Send files to TV"), and install.
3. Launch **Live TV** from the TV home screen.

## Controls
- **D-pad arrows** — move between channel tiles on the Home Grid.
- **OK** — open the selected channel full screen (auto-plays).
- In the player: **Up/Down** — previous/next channel (whole list, instant).
- **Back** — return to the Home Grid.

## Customizing
- App name: `app/src/main/res/values/strings.xml` (`app_name`).
- App icon: replace `app/src/main/res/drawable/ic_launcher.xml`.
- TV banner (320x180): replace `app/src/main/res/drawable/app_banner.xml`
  with a `app_banner.png` of the same name.
