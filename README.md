# AlgoForge

An offline Android trainer for learning Python algorithms through short, interactive challenges. Version 0.3 has ten Array Fundamentals lessons and two practice previews. Its 51 challenges include five interactive labs, a hint ladder, a mistake notebook and FSRS recall. Pointer Pilot is in Arena.

## Try it
Open Home and tap Start lesson. Tap a score in the array, then use Continue to save your place. Finish all five questions to earn 45 XP and unlock five recall cards in Library. Open Arena to steer the two pointers. Try explaining why the discarded number cannot be part of any remaining solution.

## Array labs
Open Learn and choose Insert, Delete, Slice, Copy or Cost. Change the index before playback, or use Step and Back to inspect individual shifts. Each lab uses a small example independent of the question below. Close the lab to focus on the exercise. For guided practice choose “I don’t know where to start” and ask for one clue at a time. Revisit assisted prompts in Profile.

## Build
Use JDK 17 and Android SDK 37. Set ANDROID_HOME or sdk.dir in local.properties. On Windows run

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat installDebug
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`. Requires Android 7 or newer. A debug build is intended for local testing. Keep the same signing key to install upgrades. Progress is local and uninstalling erases it. Use Profile → Backup and restore before uninstalling. Export saves a plain JSON file. Import verifies its checksum and shows a preview. Merge retains your profile settings, combines completed lessons and study dates, keeps the highest counters and furthest position, and chooses the latest review per card. Replace loads the whole backup. Both keep the immediately preceding profile for recovery on this installation. The checksum detects accidental changes and does not prove who created a file.

See [progress](PROGRESS.md), [product decisions](docs/DECISIONS.md), [testing](docs/TESTING.md) and [content](docs/CONTENT_AUTHORING.md).

## Attribution
The Gradle setup, FSRS scheduler and review model are adapted from [KanjiForge](https://github.com/Saurav220/Kanji-learning-app/tree/5de2723) under the [MIT license](KANJIFORGE-LICENSE). Plus Jakarta Sans and JetBrains Mono are bundled with their OFL licenses under app/src/main/assets/licenses.
