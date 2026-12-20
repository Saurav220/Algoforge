# Verification

## Advanced Linked Lists & Linked Lists Mastery

Run with JDK 17, Android SDK 37 and Python 3:

```powershell
.\gradlew.bat --offline testDebugUnitTest assembleDebug lintDebug --rerun-tasks
python tools/check_advanced_linked_lists.py
python tools/check_linked_mastery.py
```

`AdvancedLinkedTest` checks the 110-lesson / 443-question / 54-model catalog, `recommend` continuity, immutable frames and `rows(capacity)`, edge cases, input validation, 2-round `advancedLinkSprint` coverage, 64 deterministic `Opponent.WEAVER` runs, rematch XP invariance and independent merges, and exports 30 examples to `app/build/adv-link-examples/`. `LinkedMasteryTest` verifies `progress-v14.json` compatibility, 100 rounds per `LinkMode`, 12 distinct Python blanks, restart/stale-submission safety, 5 independent Linked Lists stars, exact-millisecond 7-day retention gating, and multi-device partial merge, exporting 2,000 cases to `app/build/linked-assessment-cases.json`.

`tools/linked_lists_v15.py` exercises Advanced Linked Lists on an onboarded development emulator only (`--labs`, `--weaver`, `--mastery`) and refuses WSA. For WSA upgrades, install in place with `adb -s 127.0.0.1:58526 install -r dist/AlgoForge-1.5.0-debug.apk`, confirm `firstInstallTime` and matching SHA-256, and perform read-only UI checks without submitting answers.

## Linked Lists

Run the full build with JDK 17 and Android SDK 37. The Python checker reads only generated development examples under `app/build/link-examples`.

```powershell
.\gradlew.bat --offline testDebugUnitTest assembleDebug lintDebug --rerun-tasks
python tools/check_linked_lists.py
```

`LinkedTrackTest` restores a v1.3 backup with a partial Strings exam, exercises the recall deck and checks independent model verification, Hydra retries, rematches, XP and merges. `LinkTraceTest` checks reference identity, graph snapshots, diagram wrapping, input validation, exercise coverage, every legal insertion gap and removal rank on small lists, stable merges, self-loops and shared tails. The Python checker runs the examples, replays the instructions shown on each frame, checks all displayed links and pointers, and compares the functions against independently constructed node sequences.

On an onboarded Pixel 5 development emulator, set `FORGE_EMULATOR=emulator-5554` or the emulator’s actual serial. These checks use test progress and refuse WSA. Run them from the project root.

- `python tools/linked_lists.py` checks all ten default results, a wrong prediction and correction, reverse stepping, a self-loop, copying Python and starting a second practice round.
- `python tools/linked_lists.py --editor` checks play, pause, editing negative and repeated values, replay and switching off a cycle.
- `python tools/linked_lists.py --reference` searches for Floyd’s model, completes its check, restarts and visits Profile and its Linked Lists shortcut.
- `python tools/linked_lists.py --battle` assumes no prior Hydra attempt. It checks targeted practice, retry, resume after restart, both typed answers, victory and rematch XP.
- `python tools/linked_lists.py --lesson` assumes an unstarted Nodes lesson. It checks a miss, retry, restart, completion, XP and the next recommendation.

For an upgrade, record XP, due reviews and mastery before installing in place. Check the old tracks again afterwards. Verify that the new cards appear after the first Linked Lists lesson, a model check survives restart and the trophy appears in Profile.

## Strings Mastery

Run from the repository root with JDK 17, Android SDK 37 and Python 3.

```powershell
.\gradlew.bat --offline testDebugUnitTest assembleDebug lintDebug --rerun-tasks
python tools/check_string_mastery.py
```

`StringsMasteryTest` checks the v1.2 backup fixture, question validity and coverage, a restart after each answer, stale submissions, accepted Python tokens, separate stars, the exact millisecond boundary, repeated exams, failed checks, merges and invalid archives. The development JSON produced in `app/build` contains only generated cases. The Python checker uses direct enumeration, syntax trees and independently specified conceptual answers for 100 rounds of each mode. It never evaluates learner code.

On an onboarded Pixel 5 test emulator with no prior Strings attempts, use `python tools/strings_mastery.py` to exercise the mixed exam and three recognition rounds. For a separate eligible test profile with no previous retention attempts, use `python tools/strings_mastery.py --retention`. These scripts submit answers and change the development profile. They reject WSA and never change the clock. The v1.3 release was also checked with a temporary, independently packaged development build initialized with a synthetic eight-day-old result. This build and its fixture are excluded from the distributed APK.

## Advanced Strings
Run these from the repository root after editing v1.2 code. The Python check executes only the project’s generated examples on the development computer.

```powershell
.\gradlew.bat --offline testDebugUnitTest assembleDebug --rerun-tasks
python tools/check_string_examples.py
```

The unit tests compare the traces with direct enumeration, including overlaps, empty text, hash collisions and duplicate target counts. The v1.1 fixture was exported with the old serializer before the new boss field was added. The Python test runs each sample, tricky case and quoted input, compares their printed results with the generated Kotlin expectations, then checks the functions against 27,352 reference results.

On an onboarded development emulator with the default Pixel 5 display, run `python tools/advanced_strings.py` to check the ten lab results, prediction, reverse stepping, the collision, method switching and two practice rounds. The script saves screenshots under `build/`. Run `python tools/advanced_strings.py --battle` on an emulator that has never challenged Phantom to check retries, practice, restart, victory, XP and rematch. These scripts use a test profile and never clear it.

For a manual upgrade check, inspect the pre-upgrade XP, due count and mastery before installing over v1.1. Resume after the second question, finish a lesson and confirm the four new cards. Search Library for `rabin`, open the matching card and verify it. Check the profile trophy and confirm a rematch adds no XP.

## Strings
Run tools/strings.py from Home on the Pixel 5 development emulator after onboarding. It checks the Strings tab, final window, backward and forward stepping and opening Echo Bard. Screenshots go in build/. For the first run, miss a stage, retry, restart after two correct answers and resume from Arena. Verify that a first victory adds 250 XP and a rematch retains it.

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

## Version 0.9 checks
With an emulator upgraded from v0.8 (1295 XP, four due cards and five boss victories), run `python tools/sovereign.py` from Home before starting Sovereign (`FORGE_EMULATOR=emulator-5554`). The script verifies a wrong answer, retry, forced restart, typed answers, victory, rematch and 1545 XP while capturing `docs/screenshots/sovereign.png`. Run `python tools/patterns.py` from Home to scroll to the Patterns chip and exercise Dutch flag, Missing #, Merge, Greedy end, Diff array, Spiral / 90°, XOR / vote, Pick pattern, Profile Matrix Sovereign badge and Home state while capturing v0.9 screenshots. JVM tests in PatternTest.kt cover the 10 new lessons, Dutch flag randomized checks, duplicate-safe cyclic placement and missing/duplicate detection, interval merge and greedy end-vs-start checks, difference-array randomized cross-checks, matrix neighbours/spiral/rotation, XOR/Boyer-Moore, 50 deterministic Sovereign runs, a v0.8 JSON backup fixture without `sovereign` and independent six-boss merge/backup checks.

## Version 1.0 checks
With an emulator upgraded from v0.9 (1545 XP, four due cards and six boss victories), run `python tools/mastery.py` from Home (`FORGE_EMULATOR=emulator-5554`). It verifies Home retains 1545 XP and `0 / 5` mastery stars, searches `"kadane"` in Library → Mental models and verifies the assumption check, runs the full unlabelled 10-question Mastery Exam (`10 / 10 (100%)`, `EXAM PASSED`), verifies the 7-day Delayed Transfer countdown, checks `MASTERY STARS / 2 OF 5` and Profile independent evidence, and confirms Home stays at 1545 XP with `Mastery 2 / 5 stars`. JVM tests in MasteryTest.kt cover all 14 mental models, 50 seeds for both exams, non-inference from 4,650 XP, independent earning of all 5 stars, 7-day delayed gating, clean vs mistaken simulations, symmetric mastery merge and corruption rejection, and a v0.9 backup fixture without `mastery`.

## Offline Python feasibility
The optional :probe project is a separate test application with a fixed sum and no external source input. Run `./gradlew -Pprobe :probe:assembleDebug` to build it. The ordinary app build excludes the module.

The combined x86_64 and arm64 probe APK was 36,892,262 bytes. Chaquopy 17.2 with Python 3.11 compiled. Android 15 x86_64 raised IllegalStateException during AndroidPlatform construction. SharedPreferences requires UserManager, which is unavailable inside the isolated service. Python did not run. This rules out the default startup path for this design. The app continues to use curated questions. Evaluate a separately sandboxed runtime before accepting arbitrary source. Verify cancellation, resource limits, clean state and storage separation first.
