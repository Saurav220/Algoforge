# AlgoForge progress

## 1.1.0 • Strings
- Added a separate Strings path with ten lessons and 40 recall questions. Topics include slicing, building immutable strings, normalization, counting, palindrome checks, anagrams, subsequences, distinct windows, anagram windows and run-length encoding.
- Added ten editable labs, ten searchable mental models and Echo Bard. Home prefers the active track. The Arrays exam and delayed transfer prompts are unchanged.
- Verified 72 JVM tests with zero failures or skips. Tests cover randomized traces against brute force, edge cases, card unlocking, topic continuity, boss retries and rematches, restore and merge.
- On Android 15, upgrading the v1.0.0 emulator preserved 1,545 XP, four due cards and two mastery stars. Checked Strings navigation, the abba trace, a wrong answer and retry, resuming stage three after reinstall, both typed stages and the first victory at 1,795 XP. Verified APK v2 signature for dist/AlgoForge-1.1.0-debug.apk (version code 12). The Strings emulator smoke test passed. WSA upgraded from 1.0.0 in place and launched 1.1.0 successfully.
- Limits include printable ASCII lab inputs, guided Python examples without arbitrary execution, and no physical-device or exhaustive UI testing.

## 1.0.1 • Midnight Forge UI Redesign (Stitch-guided)
- **Full Material 3 color system & offline variable fonts** (`Design.kt`): Populated complete `dark` (Midnight Forge `#0B0F17`), `oled` (`#000000`), and `light` (`Paper` `#F5F4EF`) color schemes to eliminate default M3 purple across chips, buttons, outlines, and tracks. Wired `FontVariation.Settings(FontVariation.weight(...))` for bundled variable `Plus Jakarta Sans` and `JetBrains Mono` (API 26+, safe fallback on API 24–25) plus full `forgeTypography`.
- **Upgraded shared components** (`Design.kt`): Bordered `Panel` cards with subtle semantic accent rims, theme-adaptive recessed `Code(..., header = "PYTHON")` terminal blocks (readable in both dark and Paper light modes), recessed `Cells` array wells, `StatusPill`, `ChoiceButton` with `A`/`B`/`C`/`D` keycaps, `ForgeChip`, `MetricRow`, `SecondaryAction`, and dotless `ForgeProgressBar` (replacing M3 `LinearProgressIndicator` stop-indicator artifacts in lessons, exams, and `Labs.kt`/`MapLab.kt`/`PointerLab.kt`/`RangeLab.kt`/`SearchLab.kt`).
- **Screen-level layout polish** (`Forge.kt`, `Guardian.kt`, `ExamScreen.kt`, `Practice.kt`, `Backups.kt`):
  - **Home**: Compact Byte badge + bordered `XP` pill, hero lesson card with amber accent rim, balanced `RECALL`/`ARENA` cards, and unified `Arrays` progress panel integrating `Mastery / 5 stars` above the fold.
  - **Learn**: Cyan-tinted chapter chips, compact 2-column recessed lab grid tiles (`LabGridPanel`), and numbered lesson cards with `COMPLETED ✓` / `RESUME` / challenge count pills.
  - **Arena & Mastery Hub**: Calm secondary actions for already-cleared bosses (single dominant amber CTA per view), recessed 2-column stat strip on Mastery Exam, semantic borders on the Evidence Checklist, and `NO HINTS` pill + keycap choices on active exams.
  - **Library & Profile**: Color-coded FSRS rating buttons, structured `MetricRow` Independent Evidence panel, 2-column boss Trophy Grid, and 2×2 theme selector cards with live color swatches.
- No changes were made to `Study.kt`, `Mastery.kt`, `Portability.kt`, `ReviewScheduler.kt`, `arrays.json`, IDs, or persistence schemas.
- Signed debug APK in `dist/AlgoForge-1.0.1-debug.apk` (`versionCode = 11`, `versionName = "1.0.1"`). Install over v1.0.0 with the same key. Export progress before uninstalling.

## Verified on 1.0.1
- After fixing a missing `FontWeight` import in `Guardian.kt` and uppercase `Rating` enum entries in `Practice.kt`, `.\gradlew.bat testDebugUnitTest compileDebugKotlin assembleDebug` passed with **67 JVM tests (0 failures, 0 errors)** and **0 Kotlin compiler warnings** (including after the final `labelLarge`, Home spacing polish, and `1.0.1` version bump).
- Installed `app\build\outputs\apk\debug\app-debug.apk` over existing data on `emulator-5554` (retained 1545 XP, 4 due cards, 1 of 70 lessons complete, 6 boss victories, and 2/5 mastery stars) and installed/launched cleanly in Windows Subsystem for Android (`127.0.0.1:58526`, cold launch `Status: ok`, PID verified).
- Saved and visually inspected screenshots (`home-v101.png`, `learn-v101.png`, `lab-v101.png`, `arena-v101.png`, `mastery-v101.png`, `exam-v101.png`, `profile-v101.png`, `trophies-v101.png`, `paper-v101.png`) plus Library `Mental models` and `Paper` theme Profile/Lesson views. APK v2 signature verified (`apksigner verify --verbose`, 1 signer). Physical devices, other API levels, screen readers, and exhaustive checks of every lesson remain untested.

## 1.0.0 • Arrays Mixed Mastery Exam, Mental Models and Delayed Mastery
- **Unlabelled Mixed Mastery Exam** (Arena → Mastery Exam): 10 unlabelled questions across all seven Arrays chapters (8 MC + 2 typed) with chapter tags, pattern labels and Byte hints hidden until completion. Scoring ≥ 8/10 (80%) earns the Mixed Exam star and starts the 7-day Delayed Transfer clock.
- **7-Day Delayed Transfer Check**: 5 unfamiliar unassisted variation problems (3 MC + 2 typed, ≥ 4/5 to pass), locked behind an exact countdown until 7 full days after the first ≥ 80% Mixed Exam pass.
- **Searchable Mental Models** (Library → Mental models): 14 permanent pattern cards covering all 7 chapters with Cue, Assumption, Counterexample, Complexity, Python template and an interactive verification check (≥ 5 verified earns the Explain star).
- **Five Mastery Stars & Separate Metrics**: Explain, Simulate (3 zero-mistake Pointer Pilot rounds), Mixed Exam (≥ 8/10), Implement (≥ 2 unassisted typed exam solves) and Delayed Transfer (≥ 4/5 after 7 days) — tracked separately from lesson XP and displayed alongside Independent exam rate, FSRS recall stats and lesson mistakes in Profile.
- **Zero-warning Kotlin compile**: Replaced deprecated `Icons.Default.List` with `Icons.AutoMirrored.Filled.List` in `Forge.kt`. `Progress.mastery` defaults cleanly so v0.3–v0.9 backup checksums remain valid.
- Signed debug APK in dist/AlgoForge-1.0.0-debug.apk. Install over v0.9 with the same key. Export progress before uninstalling.

## Verified on 1.0.0
TDD red phase ran first with `MasteryTest` failing to compile before production code. After implementation, **67 JVM tests passed on the first run** (0 failures, 0 errors) and `compileDebugKotlin` emitted zero warnings. Tests include proof that 4,650 lesson/boss XP still grants 0 mastery stars, independent earning of all 5 stars, 7-day delayed gating and 80% threshold, zero-mistake vs total Pointer Pilot tracking, symmetric mastery merge and corruption rejection, 50 deterministic seeds for both exams and a v0.9 JSON backup fixture without `mastery`. The Android 15 AlgoForge35 emulator retained 1545 XP, four due cards, all six boss victories and `0 / 5` mastery stars on upgrade from v0.9. Emulator verification exercised Mental models search (`kadane`) + check verification, the full unlabelled 10-question exam (`8` MC + `2` typed `6`, `3` → `10 / 10 (100%)`, `EXAM PASSED`), delayed transfer countdown (`Unlocks in 7d 0h`), `MASTERY STARS / 2 OF 5`, Profile independent evidence panel (`10/10 (100%)`, `1 / 14` mental models) and Home retaining 1545 XP (unchanged by mastery stars) with `Mastery 2 / 5 stars`. All six screenshots (`mental-models.png`, `mastery-hub.png`, `mastery-exam.png`, `exam-result.png`, `mastery-stars.png`, `profile-v10.png`) were visually checked. APK v2 signature verified. Physical devices, other API levels, screen readers and exhaustive checks of every lesson remain untested.

## Next
The full Arrays curriculum and mastery system (v1.0.0) are complete. Next tracks can expand into Strings, Linked Lists, Stacks & Queues, Trees, or revisit sandboxed free-form Python execution (see docs/TESTING.md).

## 0.9.0 • Dutch national flag, cyclic placement, intervals, diff arrays and matrices
- Learn → Patterns adds ten lessons and ten interactive labs, completing the 70-lesson Arrays path (283 questions total). All 60 earlier lessons and 243 question IDs remain intact.
- Three-way Dutch national flag partitioning, cyclic placement with duplicate-safe home checks, missing/duplicate detection, visual interval merging timelines, end-time vs start-time greedy interval selection, difference-array range updates with prefix recovery, interactive 3×3 grid neighbour/scan exploration, spiral walk and 90° clockwise rotation (transpose + row reverse), XOR cancellation / Boyer-Moore majority vote and an eight-prompt master pattern drill.
- Matrix Sovereign adds a sixth mini-boss with a sapphire crowned 3×3 crest, five independent stages, practice links, rematches and a one-time 250 XP reward. All six encounters persist and merge independently in backups.
- Signed debug APK in dist/AlgoForge-0.9.0-debug.apk. Install over v0.8 with the same key. Export progress before uninstalling.

## Verified on 0.9.0
TDD red phase ran first with `PatternTest` failing to compile before production code. After implementation, 58 JVM tests passed on the first run (0 failures, 0 errors), including a v0.8 backup fixture without `sovereign`, 50 deterministic Sovereign runs, randomized Dutch flag and difference-array cross-checks, duplicate-safe cyclic placement, interval merge and greedy counterexample checks, rectangular spiral and 4×90° rotation checks, XOR/Boyer-Moore checks and independent six-boss merge checks. The Android 15 AlgoForge35 emulator retained 1295 XP, four due cards and all five prior boss victories on upgrade from v0.8. `tools/sovereign.py` verified a mistake, retry, forced restart, typed answers, first win, rematch and 1545 XP. `tools/patterns.py` passed end-to-end from Home (Patterns chip scroll, Dutch flag sorted `[0, 0, 1, 1, 2, 2]`, Missing # `5` / duplicate `3`, Merge `[[1, 6], [8, 12]]`, Greedy end `3` vs start bug `1`, Diff array `[-1, 1, 4, 5, 3]`, Spiral order and Rotate 90° CW, XOR `4` and Majority vote `2`, Pick pattern mixed drill, Profile Matrix Sovereign badge and Home retaining 1545 XP, four due cards and 1 of 70 lessons complete). All seven screenshots (`sovereign.png`, `patterns.png`, `dutch-flag.png`, `intervals.png`, `diff-array.png`, `matrix.png`, `profile-v9.png`) were visually checked. APK v2 signature verified. Physical devices, other API levels, screen readers and exhaustive checks of every lesson remain untested.

## 0.8.0 • Prefix/suffix products, Kadane, sorting and binary search
- Learn → Search adds ten lessons and ten interactive labs. The catalogue now has 60 lessons and 243 questions. All 50 earlier lessons and 203 question IDs remain intact.
- Two-pass prefix/suffix products, division-by-zero handling (with one/multiple zeroes), Kadane extend-or-restart playback, the all-negative initialization bug toggle, sort-first cost bars, stable key-sort index tracking, 7-cell binary search with dimmed discarded halves and check-count bars, half-open `bisect_left`/`bisect_right` bounds, binary search on the answer (package shipping capacity) and an eight-prompt mixed contrast drill.
- Bound Breaker adds a fifth mini-boss with a gold diamond bisection crest, five independent stages, practice links, rematches and a one-time 250 XP reward. All five encounters persist and merge independently in backups.
- Signed debug APK in dist/AlgoForge-0.8.0-debug.apk. Install over v0.7 with the same key. Export progress before uninstalling.

## Verified on 0.8.0
TDD red phase ran first with `SearchTest` failing to compile before production code. After implementation, 49 JVM tests passed on the first run (0 failures, 0 errors), including a v0.7 backup fixture without `breaker`, 50 deterministic Breaker runs, brute-force cross-checks for Kadane and binary search on the answer, zero/multi-zero product-except-self checks, stable sort tie-order checks, binary search and bound invariants and independent five-boss merge checks. The Android 15 AlgoForge35 emulator retained 1045 XP, four due cards and all four prior boss victories on upgrade from v0.7. `tools/breaker.py` verified a mistake, retry, forced restart, typed answers, first win, rematch and 1295 XP. `tools/search.py` passed end-to-end from Home (Search chip scroll, Zeroes/Division, Kadane best 6, All negative `-2` vs buggy `0`, Sort key stability, Binary search 6 vs 2 checks, Bounds count `4 − 1 = 3`, On answer minimum capacity 5, Pick pass mixed drill, Profile Bound Breaker badge and Home retaining 1295 XP, four due cards and 1 of 60 lessons complete). All six screenshots (`breaker.png`, `search.png`, `kadane.png`, `binary-search.png`, `binary-answer.png`, `profile-v8.png`) were visually checked. APK v2 signature verified. Physical devices, other API levels, screen readers and exhaustive checks of every lesson remain untested.

## 0.7.0 • Hashing, sliding windows and prefix maps
- Learn → Maps adds ten lessons and ten interactive labs. The catalogue now has 50 lessons and 203 questions. All 40 earlier lessons and 163 question IDs remain intact.
- Hash-set duplicate checks versus linear scans, frequency maps, unsorted Two Sum complement lookup (with brute-force check-count bars), modulo bucketing, variable non-negative sliding windows, distinct-value frequency windows, the negative-value window trap counterexample, prefix-sum + map `{0: 1}` seeding toggle, exact subarray sum counting and a nine-prompt mixed contrast drill.
- Hash Arbiter adds a fourth mini-boss with a rose octagonal `#` crest, five independent stages, practice links, rematches and a one-time 250 XP reward. All four encounters persist and merge independently in backups.
- Hoisted the Learn chapter chip row's horizontal scroll state out of the content `key(...)` in `Forge.kt` so tapping `Maps` keeps the chip row scrolled in view.
- Signed debug APK in dist/AlgoForge-0.7.0-debug.apk. Install over v0.6 with the same key. Export progress before uninstalling.

## Verified on 0.7.0
TDD red phase ran first with `MapTest` failing to compile before production code. After implementation, 40 JVM tests passed (0 failures, 0 errors), including a v0.6 backup fixture without `arbiter`, 50 deterministic Arbiter runs, brute-force cross-checks for sliding windows, distinct-value windows and prefix-sum counting, negative-number window trap comparisons and independent four-boss merge checks. The Android 15 AlgoForge35 emulator retained 795 XP, four due cards and all three prior boss victories on upgrade from v0.6. `tools/arbiter.py` verified a mistake, retry, forced restart, typed answers, first win, rematch and 1045 XP. After hoisting `chipScroll` in `Forge.kt`, rebuilding and reinstalling the APK with signature verified, `tools/maps.py` passed from Home (Maps chip scroll, Two sum 4 vs 3 checks, Grow window best 3, Window trap 0 vs 1 match, Zero seed 2 vs 1 matches, Sum = k 3 matches, Pick tool mixed drill, Profile with four badges and Home retaining 1045 XP, four due cards and 1 of 50 lessons complete). All six screenshots (`arbiter.png`, `maps.png`, `twosum.png`, `window-trap.png`, `prefix-hash.png`, `profile-v7.png`) were visually checked. APK v2 signature verified. Physical devices, other API levels, screen readers and exhaustive checks of every lesson remain untested.

## 0.6.0 • Subarrays, subsequences and subsets
- Learn → Ranges adds ten lessons and ten interactive labs. The catalogue now has 40 lessons and 163 questions. All original questions and IDs remain intact.
- Endpoint highlighting, subarray enumeration, fixed-width sliding windows, running-sum versus rescanning work counts, subsequences and subsets with duplicate collapse, bitmask toggling, a nine-prompt mixed contrast drill, prefix-sum table queries and O(n²)/O(n³)/O(2ⁿ) growth comparison.
- Range Warden adds a third mini-boss with a violet bracket-diamond badge, five independent stages, practice links, rematches and a one-time 250 XP reward. All three encounters persist and merge independently in backups.
- Signed debug APK in dist/AlgoForge-0.6.0-debug.apk. Install over v0.5 with the same key. Export progress before uninstalling.

## Verified on 0.6.0
32 JVM tests passed, including v0.3 and v0.5 backup fixtures, 50 deterministic Warden runs, invalid interval and prefix bounds, prefix/cost invariants and independent three-boss merge checks. The Android 15 AlgoForge35 emulator retained 545 XP, four due cards and the Guardian and Sentinel victories on upgrade from v0.5. `tools/warden.py` verified a mistake, retry, forced restart, typed answers, first win, rematch and 795 XP. After reinstalling the rebuilt APK over v0.6, Home retained 795 XP, four due cards and 1 of 40 lessons complete; `tools/ranges.py` passed (prefix sums, enumeration step/back, bitmask selection, mixed drill and growth counts); Subsets duplicate-collapse copy and Running sum singular/plural labels were verified; and six screenshots plus the Warden battle screen were visually checked. APK v2 signature verified. Physical devices, other API levels, screen readers and exhaustive checks of every lesson remain untested.

## 0.5.0 • In-place manipulation and two pointers
- Learn → Pointers contains ten lessons and ten interactive labs. The updated catalogue has 30 lessons and 123 questions. All original questions and IDs remain intact.
- Animated swap, reversal and rotation, side-by-side check counts on shared sorted inputs, read/write compaction, moving zeroes, sorted deduplication, removing values and pattern selection.
- Shift Sentinel adds five independent stages, practice links, rematches, a second badge and a one-time 250 XP reward. Both encounter records are preserved in backups.
- Signed debug APK in dist/AlgoForge-0.5.0-debug.apk. Install over v0.4 with the same key. Export progress before uninstalling.

## Verified on 0.5.0
24 JVM tests passed. The Android 15 emulator retained 295 XP, four due cards and the Guardian victory on upgrade. The Sentinel test covered a mistake, retry, forced restart, typed responses, first win and rematch at 545 XP. The final pointer test verified 6 versus 3 checks, a match at indices 1 and 3, rotation, stable zero movement and the unique prefix. The APK signature verified. No physical device testing or exhaustive screen coverage.

## 0.4.0 • Traversal and aggregation
- 21 lessons and 87 questions. Running totals retains its original IDs and joins nine additional traversal lessons. Ten labs show loop state with step, rewind, play and editable examples.
- Array Guardian offers recognition, tracing, debugging, keyword completion and a distinct runner-up problem. Stage progress persists. The first victory grants a badge and 250 XP. Arena still includes Pointer Pilot.
- The signed debug build is in dist/AlgoForge-0.4.0-debug.apk. Install over v0.3 with the same signing key. Export a backup before changing devices.

## Verified on 0.4.0
All 20 JVM tests passed, including a v0.3 JSON fixture. Android 15 emulator upgrade retained 45 XP and four cards due. The boss smoke test covered a wrong answer, retry, process restart, typed answers, a 295 XP victory total and rematch. The traversal smoke test checked stepping, rewind, playback, first-match search and duplicate highs. Custom input [-8, -3, -3, -5] returned high −3 and second −5. APK v2 signature verified. Physical devices and exhaustive UI checks of every lesson remain untested.

## 0.3.0 • Array Fundamentals
- 10 fundamentals lessons plus Running totals and Two pointers. The 51 checked questions unlock matching recall cards.
- Learn shortcuts open five labs. Insert and Delete support index selection, animated steps, pause, replay and back. Slice has range controls, Copy compares shared and separate outer lists, and Cost displays operation counts.
- Byte offers a question, clue and worked answer. The highest level requested is recorded by stable question ID. Profile offers retry prompts alongside the mistake notebook.
- Local Room state migrates v0.2 positions. Profile supports JSON export, validation, preview, merge, replacement and a single recovery copy.
- The signed debug build is in dist/AlgoForge-0.3.0-debug.apk. Install over v0.2 with the same debug key. Uninstalling erases local state.

## Verified
13 JVM tests passed. The Android 15 AlgoForge35 emulator retained 45 XP, four due reviews and the second question of Count from the end after the v0.2 upgrade. Verified step playback, assistance, export through Downloads, merge and recovery. The final lab smoke test entered all five labs, played deletion and confirmed mutating a copy leaves the source unchanged. APK v2 signature verified. Physical hardware, screen readers and other API levels remain untested.

## 0.2.0 • Previous milestone
Four starter lessons, 18 questions, profile and four themes, local progress, mistake notebook, FSRS recall and Pointer Pilot. Five unit tests and the original emulator smoke test passed.
