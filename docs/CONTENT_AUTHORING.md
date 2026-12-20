# AlgoForge content

## Advanced Linked Lists & Linked Lists Mastery

Keep `advanced_linked_lists.json` in `AdvancedLinkTopic` order (`sublist`, `kgroup`, `palindrome`, `reorder`, `partition`, `oddeven`, `add`, `rotate`, `sort`, `lru`). Each `linked.<skill>` ID connects its lesson, lab, practice link, `model.linked.<skill>` mental model (`chapter = "Advanced Linked Lists"`) and mastery exam references. Never assign node IDs `>= 18` because `DUMMY = -1` renders as `"S"`.

Keep Linked Lists Mastery prompts separate from lesson questions, mental-model checks and boss decks. Mixed exam prompts must not leak chapter or algorithm names before submission. Preserve deterministic generators (`LinkExamBank.kt`, `LinkRecognition.kt`, `LinkRetention.kt`) and `Weaver.kt` for saved run/stage compatibility. Run `AdvancedLinkedTest`, `LinkedMasteryTest`, `tools/check_advanced_linked_lists.py` and `tools/check_linked_mastery.py` after content changes.

## Linked Lists

Keep `linked_lists.json` in `LinkTopic` order. The permanent `linked.<skill>` key connects each lesson, lab, practice link and `model.linked.<skill>` reference card. Write standalone questions because a learner may see them later in Library. Letters name objects. Two nodes with the same number may be distinct.

In `LinkedLists.kt`, use the original index as a node ID throughout each trace. The second input starts after the first input’s IDs. A null reference means None. The extra node S is the dummy predecessor. Record new maps for each step and attach the prediction to the state after the move. A cycle or shared tail must reuse existing IDs. Never follow an unbounded cyclic walk to display a result.

Keep the Python model and its generated example in `LinkModels.kt` consistent with the lab. Add samples, edge cases and independent checks when changing either. Changes to the Hydra deck must preserve the question a saved run and stage refer to.

## Strings Mastery

Keep assessment prompts separate from lesson cards, model checks and boss stages. Use stable `strings.*` lesson IDs for targeted practice. A mixed or retention prompt must not announce the chapter or algorithm. The answer, explanation and pattern name are only shown after submission. Multiple-choice answers must be distinct. For code blanks, specify the allowed form in the prompt and add equivalent expressions to the accepted alternatives. Never evaluate learner input.

The run seed, shuffle order and eligible items determine the meaning of persisted answers. Preserve the v1.3 generators for existing records or migrate them explicitly before changing the order, choices or answers. Run `StringsMasteryTest` and the development reference checker after content changes.

## Advanced Strings
Keep `advanced_strings.json` aligned with the ten entries in `AdvancedTopic`. The ID identifies the question set, the lab, the corresponding `model.<lesson ID>` and the boss practice link. Keep the original ten Strings lessons in `strings.json` and preserve task IDs when revising text. Write separate guiding questions, hints and explanations.

`AdvancedModels.kt` supplies the Python shown in Library and in the interactive lab. Use the same alphabet, indices and edge-case rules in Kotlin and Python. `AdvancedStringsTest` checks algorithm results, permanent IDs, the first v1.1 backup fixture and rematches. Run the Python checks documented in TESTING.md after changing templates.

## Strings
Keep strings.json lesson IDs in stringModes order and give every task a permanent strings.<skill>.<task> ID. Array IDs and ordering stay intact. Each lab looks up its Python example by model.<lesson ID> in StringModels.kt. Include a counterexample and a separate verification question. Test the combined catalog in StringTrackTest.

## Arrays
Edit app/src/main/assets/arrays.json. Each lesson has an id, title, intro and ordered tasks. A task has a permanent id, a guiding question in guide, a prompt, code, visible values, choices, answer, hint and reasoning. Empty choices turns the array into tappable answers. Use unique values for that mode. Answers match one exact displayed string.

Keep existing lesson IDs and task order stable. The 18 original IDs retain their v0.2 lesson and ordinal strings for compatibility. New questions have explicit semantic IDs. Never reuse a retired ID. If you change the original order, preserve the v0.2 position migration for users upgrading directly. Verify the examples manually and run ContentTest. It checks IDs, answer membership and explanations. It does not prove the teaching is correct.

## Full path
1. Array anatomy, operations, traversal, aggregation, in-place manipulation, subarrays and subsequences.
2. Hashing, two pointers, sliding window, prefix sums, prefix sums with hashing, prefix and suffix.
3. Kadane, greedy array problems, sorting, binary search, binary search on answer, cyclic placement.
4. Dutch national flag, intervals, difference arrays, matrices, mathematical and bitwise patterns, combined challenges.

## First 36 planned lessons
- Foundations (6) cover reading problems, examples, edge cases, brute force, complexity and repeated work.
- Arrays (10) cover indexed storage, lists, zero-based and negative indices, access, insertion, deletion, slicing, references and complexity.
- Traversal (10) covers directions, indices, enumerate, running totals, extrema, counting, search, second largest and boundaries.
- Two pointers (10) covers motivation, opposite ends, reversal, pairs, correctness, duplicates, read and write pointers, moving zeroes, recognition and an unfamiliar challenge.

Version 0.5 includes ten lessons per chapter. The original arrays.pairs ID and five questions now sit alongside nine in-place and pointer lessons. Keep pointerModes and the lab shortcuts in the same order. Running totals retains arrays.traversal and all four original keys. The nine additional lessons use explicit question IDs. Use the order in Traversal.kt for lab shortcuts. Both mini-bosses have challenges separate from the 123 recall cards.

Version 0.6 adds a fourth chapter of ten lessons for subarrays, subsequences and subsets (40 lessons and 163 questions total). Keep `rangeModes` in Ranges.kt aligned with the Range Labs shortcut labels in Forge.kt. All 40 new tasks use explicit semantic IDs (`arrays.<lesson>.<task>`). All three mini-bosses keep their challenges separate from the 163 recall cards.

Version 0.7 adds a fifth chapter of ten lessons for hashing, sliding windows and prefix maps (50 lessons and 203 questions total). Keep `mapModes` in Maps.kt aligned with the Map & Window Labs shortcut labels in Forge.kt. All 40 new tasks use explicit semantic IDs (`arrays.<lesson>.<task>`). All four mini-bosses keep their challenges separate from the 203 recall cards.

Version 0.8 adds a sixth chapter of ten lessons for prefix/suffix products, Kadane, sorting and binary search (60 lessons and 243 questions total). Keep `searchModes` in Search.kt aligned with the Search & Order Labs shortcut labels in Forge.kt. All 40 new tasks use explicit semantic IDs (`arrays.<lesson>.<task>`). All five mini-bosses keep their challenges separate from the 243 recall cards.

Version 0.9 adds a seventh chapter of ten lessons for Dutch national flag, cyclic placement, intervals, difference arrays, matrices and XOR/majority vote (70 lessons and 283 questions total). Keep `patternModes` in Patterns.kt aligned with the Advanced Pattern Labs shortcut labels in Forge.kt. All 40 new tasks use explicit semantic IDs (`arrays.<lesson>.<task>`). All six mini-bosses keep their challenges separate from the 283 recall cards.

Version 1.0 keeps all 70 lessons and 283 recall card IDs unchanged, adding 14 searchable `mentalModels` (two per chapter), the 10-question unlabelled `mixedExam` and the 5-question 7-day `delayedTransferExam` in Mastery.kt. Keep Mental Model IDs stable because `Progress.mastery.explained` stores them directly and backup validation verifies membership.
