# Verification

## Local checks
Use JDK 17 with the Gradle wrapper and Android SDK 37. Run `./gradlew testDebugUnitTest assembleDebug`. The unit tests exercise missed answers, restart serialization and XP deduplication, review lapses, catalogue integrity and generated pointer rounds.

## Android
Install the debug APK on a fresh Android emulator. The Windows UI check reads the emulator UI hierarchy and taps controls with ADB. It requires one running emulator with English labels, default font size, a tall phone display and no existing AlgoForge profile. Run `python tools/smoke.py`. It writes study data on that emulator. Use a disposable test profile.

It covers onboarding, a wrong answer, retry, process restart after Continue, completion, 45 XP, rating Good, opening Arena, creating a new round, viewing the notebook, theme switching and four remaining cards. Manual checks include tracing a sorted pair, reviewing layout in both themes and inspecting screenshots. Test large fonts, landscape and physical devices before a public release.

## Version 0.3 checks
After onboarding, start on Home and run python tools/labs.py on the test emulator. For upgrade testing, finish Meet the array on v0.2, rate one card Good, finish one step in Count from the end and install v0.3 over it. Verify 45 XP, four cards due and challenge two of lesson four. For backup testing, export to Downloads, import the same document and merge. Verify the recovery copy is available and opens a second preview.

## Version 0.4 checks
Use a disposable emulator upgraded from v0.3 with one completed lesson, four due cards, 45 XP and no boss history. Start on Home. Run python tools/guardian.py to exercise the first encounter, intentional miss, forced restart, two typed answers, victory and rematch. Run python tools/traversal.py from Home to test Sum, Search and Second. Other profile states can use the ordinary app directly. JVM tests include the previous emulator backup, repeated and negative extrema, 50 generated challenge sets and two victories across serialisation.

## Version 0.5 checks
On an emulator with a single completed lesson, four due cards and a Guardian victory, upgrade in place and run python tools/sentinel.py from Home before starting Sentinel. The script exercises a wrong answer, restart, typed answers, victory, rematch and combined 545 XP. Run python tools/pointers.py from Home on a Pixel 5 emulator for comparison, rotation and compaction. JVM tests include empty inputs, duplicate values, negative targets, modulo rotations and both boss awards across merge and backup.

## Version 0.6 checks
With an emulator upgraded from v0.5 (545 XP, four due cards, Guardian and Sentinel victories), run `python tools/warden.py` from Home before starting Warden. Set `FORGE_EMULATOR` when multiple ADB devices are attached. The script verifies a wrong answer, retry, forced restart, typed answers, victory, rematch and 795 XP. Run `python tools/ranges.py` from Home to check Prefix sums, Enumerate step/back, Bitmask selection, Mixed drill and Growth counts. JVM tests in RangeTest.kt cover the 10 new lessons, unique non-empty intervals, invalid interval and prefix bounds, duplicate-value bitmasks, prefix/cost summation invariants, 50 deterministic Warden runs, a v0.5 JSON backup fixture without `warden` and independent three-boss merge/backup checks.

## Version 0.7 checks
With an emulator upgraded from v0.6 (795 XP, four due cards, Guardian, Sentinel and Warden victories), run `python tools/arbiter.py` from Home before starting Arbiter. Set `FORGE_EMULATOR` when multiple ADB devices are attached. The script verifies a wrong answer, retry, forced restart, typed answers, victory, rematch and 1045 XP while capturing `docs/screenshots/arbiter.png`. Run `python tools/maps.py` from Home to scroll to the Maps chapter chip and exercise Two sum, Grow window, Window trap, Zero seed toggle, Sum = k, Pick tool, Profile badges and Home state while capturing v0.7 screenshots. JVM tests in MapTest.kt cover the 10 new lessons, hash-set and frequency counts, Two Sum without self-pairing and upper-bound checks, negative-modulo grouping, brute-force cross-checks for sliding windows, distinct-value windows and prefix-sum counting, 50 deterministic Arbiter runs, a v0.6 JSON backup fixture without `arbiter` and independent four-boss merge/backup checks.

## Version 0.8 checks
With an emulator upgraded from v0.7 (1045 XP, four due cards and four boss victories), run `python tools/breaker.py` from Home before starting Breaker (`FORGE_EMULATOR=emulator-5554`). The script verifies a wrong answer, retry, forced restart, typed answers, victory, rematch and 1295 XP while capturing `docs/screenshots/breaker.png`. Run `python tools/search.py` from Home to scroll to the Search chip and exercise Zeroes, Kadane, All negative, Sort key, Binary search, Bounds, On answer, Pick pass, Profile Bound Breaker badge and Home state while capturing v0.8 screenshots. JVM tests in SearchTest.kt cover the 10 new lessons, product-except-self with zeroes, Kadane brute-force cross-checks including all-negative initialization, stable key sorting, binary search and bounds, binary search on the answer, 50 deterministic Breaker runs, a v0.7 JSON backup fixture without `breaker` and independent five-boss merge/backup checks.

## Offline Python feasibility
The optional :probe project is a separate test application with a fixed sum and no external source input. Run `./gradlew -Pprobe :probe:assembleDebug` to build it. The ordinary app build excludes the module.

The combined x86_64 and arm64 probe APK was 36,892,262 bytes. Chaquopy 17.2 with Python 3.11 compiled. Android 15 x86_64 raised IllegalStateException during AndroidPlatform construction. SharedPreferences requires UserManager, which is unavailable inside the isolated service. Python did not run. This rules out the default startup path for this design. The app continues to use curated questions. Evaluate a separately sandboxed runtime before accepting arbitrary source. Verify cancellation, resource limits, clean state and storage separation first.
