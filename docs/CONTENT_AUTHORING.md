# Arrays content

Edit app/src/main/assets/arrays.json. Each lesson has an id, title, intro and ordered tasks. A task has a prompt, code, visible values, choices, answer, hint and reasoning. Empty choices turns the array into tappable answers. Use unique values for that mode. Answers match one exact displayed string.

Keep existing lesson IDs and task order stable. The prototype identifies questions by lesson and ordinal. Append only until explicit question IDs and a migration exist. Verify the examples manually and run ContentTest. It checks IDs, answer membership and explanations. It does not prove the teaching is correct.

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

The first build samples these topics. Count only playable lessons as delivered.
