# AlgoForge

An offline Android trainer for learning Python algorithms through short, interactive challenges. Version 1.5 covers Arrays, Strings and Linked Lists with 110 lessons, 443 recall questions, ten mini-bosses and 54 searchable mental models. Arrays, Strings and Linked Lists each have separate mastery exams, results and seven-day retention checks.

## Try Advanced Linked Lists & Linked Lists Mastery

Open **Learn → Linked Lists → Advanced** for lessons 11–20: sublist reversal, reverse in k-groups, O(1)-space palindrome check, reorder/fold, stable partition, odd-even position grouping, reverse-digit addition, rotate right by `k % n`, top-down stable merge sort and a sentinel-bounded doubly-linked LRU cache. Each lab supports Play/Pause, Step/Back, `Your turn` link prediction, editable inputs, tricky cases and copyable Python examples.

Challenge **Link Weaver** in **Arena** or **Learn → Linked Lists → Advanced** for five deterministic stages (three multiple-choice + two typed answers), targeted lab practice on misses, a trophy and a one-time 250 XP reward. Open **Arena → Linked Lists Mastery** or **Learn → Linked Lists → Mastery** to earn five independent stars (**Explain**, **Recognize**, **Exam**, **Code**, **Retain**), tracked separately from Arrays and Strings stars.

[Advanced Linked Lists](docs/screenshots/linked-advanced.png) · [Predict a link](docs/screenshots/adv-link-predict.png) · [Stable partition](docs/screenshots/adv-link-partition.png) · [Link Weaver](docs/screenshots/weaver.png) · [Linked Lists Mastery](docs/screenshots/linked-mastery.png) · [Profile](docs/screenshots/profile-v15.png)

## Try Linked Lists

Open **Learn → Linked Lists → Reverse**. Tap **Step** once to save the successor, then **Your turn**. Where will A.next point after `cur.next = prev`? Try an answer and watch the two chains separate. Use **Back** to inspect the previous links, **Play** and **Pause** to watch the trace, or **Finish** to see the result.

Letters identify objects and numbers show their values. **Edit nodes** accepts up to eight integers from −99 to 99 per list. Leave a list blank for an empty chain. In **Cycle entry**, choose which node the tail points to. In **Intersection**, choose where the second list joins the first. **Tricky case** in Intersection uses equal values on completely separate nodes.

| Lessons | What to practise |
| --- | --- |
| 1–2 | Follow next links, distinguish object identity from value and find the first match. |
| 3–5 | Insert into a gap, bypass a node with a dummy predecessor and reverse a chain in place. |
| 6–8 | Find the second middle, remove the nth node from the end and locate a cycle entry. |
| 9–10 | Merge sorted lists with stable ties and find a shared tail by switching heads. |

Each lesson unlocks four recall cards and 45 XP on first completion. **Show Python → Copy code** copies a runnable example with the current inputs. The app itself uses Kotlin traces offline. Search **Library → Mental models** for `linked lists` to check your understanding of each method. Profile tracks these checks separately from Arrays and Strings stars.

Play **Spot the pattern** twice in a row to cover all ten methods. A miss links to the corresponding lab. When you’re ready, open **Arena → Challenge Hydra**. Chain Hydra has three multiple-choice challenges and two typed answers. Clear all five for a trophy and a one-time 250 XP. You can leave, resume a saved stage or play a rematch.

[Chapter](docs/screenshots/linked-lists.png) · [Predict a link](docs/screenshots/linked-predict.png) · [Cycle entry](docs/screenshots/linked-cycle.png) · [Intersection](docs/screenshots/linked-intersection.png) · [Chain Hydra](docs/screenshots/hydra.png)

## Try Strings Mastery

Open **Arena → Strings Mastery** or **Learn → Strings → Mastery**. No prerequisite blocks the exam. Submitted answers survive a restart. Review each completed round from the same screen, see missed questions first and open the matching lab to practise.

| Star | What earns it |
| --- | --- |
| Explain | Verify five different Strings mental models. |
| Recognize | Finish three perfect five-question rounds. Each has three method choices and two state predictions. |
| Exam | Score at least 8/10 on an unlabelled mix of five Foundations and five Advanced questions. |
| Code | Complete two distinct Python expression blanks correctly in finished mixed exams. |
| Retain | After seven full days, score at least 4/5 on a fresh check. |

Each mixed exam has eight choices and two short Python expressions. Only the requested blanks are checked. They accept listed alternatives and optional spaces around symbols. AlgoForge does not run arbitrary Python. New rounds rotate the skills. Two mixed exams or four pattern rounds visit all 20 lessons.

The first passing exam starts the clock. Retakes keep that date. Check the opening time in Strings Mastery. If a retention attempt falls short, retry with different questions without another seven-day wait. **Profile** separates the two tracks and reports exam accuracy, perfect rounds, model checks and code solves. Neither lesson XP nor the practice drill grants mastery stars.

[Mastery](docs/screenshots/strings-mastery.png) · [Python blank](docs/screenshots/strings-code.png) · [Recognition](docs/screenshots/strings-recognition.png) · [Results](docs/screenshots/strings-results.png) · [Countdown](docs/screenshots/strings-countdown.png)

## Try Advanced Strings

Open **Learn → Strings → Advanced**. Start with **Prefix table**, then try **KMP search**. Predict how many times `aba` appears in `abababa`. Step past the first hit to see how one letter carries over. Finish the trace and tap **Compare searches** to try Z search or Rabin–Karp on the same text.

- **Lessons 11–15** cover borders, KMP, repeat units, Z-box reuse and Z search.
- **Lessons 16–17** cover rolling hashes and Rabin–Karp. In the example `baad`, the windows `ba` and `ad` have the same small hash. Comparing their letters eliminates the false hit.
- **Lessons 18–20** cover minimum windows with duplicate requirements, counting substrings with exactly K distinct letters and uniform runs after replacements.

Each lab accepts up to 12 printable ASCII characters for text and six for a pattern or target. **Show Python → Copy code** copies a standalone example using your inputs. The Android app runs Kotlin traces offline. To run the Python itself, use a Python editor. Tap **Go to question** to start or resume the lesson's own exercises.

**Spot the pattern** gives you five problems without telling you which method to use. Play another five to cover the remaining methods. Missed choices link to their labs. The drill leaves XP and mastery unchanged.

Open **Arena → Challenge Phantom** to take on the eighth mini-boss. Clear five stages for a one-time 250 XP and a Profile trophy. You can retry a miss, practise the related lesson or leave and resume later.

[Chapter](docs/screenshots/advanced-strings.png) · [KMP](docs/screenshots/advanced-kmp.png) · [Compare methods](docs/screenshots/search-comparison.png) · [Pattern Phantom](docs/screenshots/phantom.png)

## Try Strings

Open **Learn → Strings → Foundations → Distinct**. In the example `abba`, predict where the left edge will land after the final `a`. Tap Step to check each move. Replace the source with `dvdf`, then use Show Python to compare your reasoning with the code. Lab inputs accept up to eight printable ASCII characters. Lesson questions use their own examples.

Finish a lesson to unlock four spaced reviews and earn 45 XP. Search **Library → Mental models** for Strings to see assumptions, counterexamples and Python templates. Challenge **Echo Bard** in Arena for a one-time 250 XP reward.

## Try it
Open Home and tap Start lesson. Tap a score in the array, then use Continue to save your place. Finish all five questions to earn 45 XP and unlock five recall cards in Library. Open Arena → Pointer Pilot to steer the two pointers. Try explaining why the discarded number cannot be part of any remaining solution.

## Array labs
Open Learn and choose Insert, Delete, Slice, Copy or Cost. Change the index before playback, or use Step and Back to inspect individual shifts. Each lab uses a small example independent of the question below. Close the lab to focus on the exercise. For guided practice choose “I don’t know where to start” and ask for one clue at a time. Revisit assisted prompts in Profile.

## Traversal and aggregation
Open Learn → Traversal. Select Sum for the running-total animation, then use Edit input to try a different list. Each of the ten labs accepts one to five integers from −9 to 99. Count and Search also accept a target. The player traces the displayed example. The lesson questions below it have their own inputs. Close lab to focus on the questions.

## In-place changes and two pointers
Open Learn → Pointers. Start with Swap and Reversal. Try Rotate with a shift larger than the array length. In Pair sum, switch between Brute force and Two pointers. Both use the same sorted input and stop on the first match. The bars show total checks for each complete run. The default example takes six checks with nested loops and three with opposite pointers. Try target 3 to see enumeration win on an early match.

For compaction, R reads the next candidate and W marks the write destination. Kept shows the valid prefix. In Move zeroes, every slot in the final list matters. In Deduplicate and Remove, the leftover suffix is unspecified. The examples accept one to five integers from −9 to 99. Sorted labs require nondecreasing order. Right shift accepts 0 through 999. Use Step, Back or Play. Each lab is separate from its quiz.

## First mini-boss
Open Arena → Challenge Guardian. Clear five stages without a timer. Wrong answers offer a retry or a related lesson. Return via Arena → Resume battle. The last two stages require typing a Python keyword and a number. Clearing all five awards a badge and 250 XP once. Rematches change the inputs and keep the award. The app uses checked answers and built-in traces. There is no free-form Python execution.

## Second mini-boss
Open Arena → Challenge Sentinel. Identify stable movement, discard a pair endpoint, repair the reversal guard, predict a rotated value and count a compacted prefix. A miss offers practice in the related lab. Use Arena → Resume Sentinel to continue.

## Subarrays, subsequences and subsets
Open Learn → Ranges. Start with Highlight to tap two endpoints and inspect Python half-open slices `a[start:stop]`. Use Enumerate and Fixed width to step through intervals and sliding-window updates, and Running sum to compare additions against rescanning reads. Subsequence, Subsets and Bitmask map positions to bits (`0b...`, rightmost bit controls index 0) and show how repeated values collapse in a set. Mixed drill quizzes nine prompts across all three concepts, Prefix sums builds the `P` table with `P[stop] − P[start]`, and Growth compares quadratic intervals, cubic rescanning and exponential masks. Labs accept one to five integers from −9 to 9.

## Third mini-boss
Open Arena → Challenge Warden. Classify a prompt, pick a Python slice range, choose the prefix-sum formula, count non-empty contiguous ranges and count set bits in a mask. A miss offers practice in the related lab. Use Arena → Resume Warden to continue.

## Hashing, sliding windows and prefix maps
Open Learn → Maps. Use Seen set and Frequencies to trace `set` and `dict` lookups, and Two sum to compare unsorted hash-map lookup against nested loops. Grouping buckets numbers by `x mod m`. Grow window and Distinct step through expanding/shrinking windows on non-negative inputs and distinct-value frequency maps. Window trap demonstrates why monotonic shrinking misses matches when negatives appear, Zero seed toggles `counts = {0: 1}` versus `{}`, Sum = k counts repeated prefix matches, and Pick tool drills nine mixed prompts. Numeric labs accept one to five integers (`0..9` for Grow window, `−9..9` otherwise).

## Fourth mini-boss
Open Arena → Challenge Arbiter. Classify a pattern, identify the complement needed before storing `x`, pick the `{0: 1}` initial map, find the longest distinct subarray length and count subarrays summing to `k` with negatives allowed. A miss offers practice in the related lab. Use Arena → Resume Arbiter to continue.

## Prefix/suffix products, Kadane, sorting and binary search
Open Learn → Search. Step through Left × right prefix/suffix passes and compare Zeroes against `ZeroDivisionError`. Kadane highlights the active and best subarrays, and All negative contrasts `a[0]` initialization against the `0` bug. Sort cost compares `n log n` against `n²`, and Sort key displays original `#index` tags to reveal stable sorting. Binary search supports up to seven sorted values with dimmed discarded halves and check bars, Bounds traces `bisect_left` and `bisect_right` to count copies, On answer finds the minimum shipping capacity over `[max(w), sum(w)]`, and Pick pass drills eight mixed prompts.

## Fifth mini-boss
Open Arena → Challenge Breaker. Classify an approach, compute `out[1]` with a zero in the array, fix all-negative Kadane initialization, solve Kadane's sum and find `bisect_left`. A miss offers practice in the related lab. Use Arena → Resume Breaker to continue.

## Advanced array patterns
Open Learn → Patterns. Step through Dutch flag 3-way partitioning, Cyclic sort and Missing # duplicate detection. Merge renders visual timeline bars across Overlapping, Nested and Disjoint presets, while Greedy end contrasts sorting by end time (`3`) against start time (`1`). Diff array marks `+d` / `-d` endpoints before a single prefix pass. Grid scan lets you tap any cell to inspect valid 4-neighbours, Spiral / 90° animates wall-shrinking traversal and transpose-plus-reverse rotation, XOR / vote demonstrates XOR cancellation and Boyer-Moore majority vote, and Pick pattern drills eight mixed prompts.

## Sixth mini-boss
Open Arena → Challenge Sovereign. Classify an advanced pattern, keep `mid` fixed after swapping a `2` in Dutch flag, compute a nested interval merge end, find an updated value from a difference array and solve an unpaired XOR value. A miss offers practice in the related lab. Use Arena → Resume Sovereign to continue. All nine bosses have independent badges, saved stages and a one-time 250 XP award each.

## Mastery Exam, Delayed Transfer and Mental Models
Open **Arena → Arrays Mastery** to take the 10-question unlabelled Arrays Mixed Mastery Exam across all seven chapters (no pattern tags or Byte hints until you finish). Scoring 8/10 (80%) earns the Mixed Exam star and starts a 7-day countdown for the 5-question Delayed Transfer variation check. Open **Library → Mental models** to search 44 permanent pattern cards covering cues, assumptions, counterexamples, complexity, Python templates and verification checks. **Profile → Independent Evidence** tracks all five mastery stars separately from lesson XP, FSRS delayed recall and lesson mistakes.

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
