# AlgoForge

An offline Android trainer for learning Python algorithms through short, interactive challenges. This first build has four starter lessons, Pointer Pilot, a mistake notebook and scheduled recall.

## Try it
Open Home and tap Start lesson. Tap a score in the array, then use Continue to save your place. Finish all five questions to earn 45 XP and unlock five recall cards in Library. Open Arena to steer the two pointers. Try explaining why the discarded number cannot be part of any remaining solution.

## Build
Use JDK 17 and Android SDK 37. Set ANDROID_HOME or sdk.dir in local.properties. On Windows run

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat installDebug
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`. Requires Android 7 or newer. A debug build is intended for local testing. Keep the same signing key to install upgrades. Progress is local and uninstalling erases it. Export is pending.

See [progress](PROGRESS.md), [product decisions](docs/DECISIONS.md), [testing](docs/TESTING.md) and [content](docs/CONTENT_AUTHORING.md).

## Attribution
The Gradle setup, FSRS scheduler and review model are adapted from [KanjiForge](https://github.com/Saurav220/Kanji-learning-app/tree/5de2723) under the [MIT license](KANJIFORGE-LICENSE). Plus Jakarta Sans and JetBrains Mono are bundled with their OFL licenses under app/src/main/assets/licenses.
