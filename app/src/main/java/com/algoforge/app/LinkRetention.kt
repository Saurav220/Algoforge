package com.algoforge.app

import kotlin.random.Random

/** Separate transfer bank for the 7-day Linked Lists retention check.
 * Prompts do not overlap the mixed exam. */
internal fun linkRetentionRound(run: Int): List<StringQuestion> = with(LinkBank(Random(19053 + run))) {
    val items = if (run % 2 == 0) {
        val k = rng.nextInt(2, 5)
        val len = 6
        val breakIdx = len - k - 1
        val cap = 2
        val a = rng.nextInt(1, 5)
        val b = a + 2
        val c = b + 2
        listOf(
            choice("rotate", "A circular carousel of $len seats rotates right by $k positions. Which original 0-based seat becomes the new tail?",
                "# seats 0..${len - 1}, shift right by $k",
                "Break the ring after index $len − $k − 1 = $breakIdx.",
                "$breakIdx", "${(breakIdx + 1) % len}", "${(breakIdx + len - 1) % len}"),
            choice("partition", "A queue holds [7, 2, 5, 1, 6]. Moving items < 4 ahead stably leaves which order?",
                "pivot = 4\nqueue = [7, 2, 5, 1, 6]",
                "Low keeps [2, 1] and high keeps [7, 5, 6].",
                "2 → 1 → 7 → 5 → 6", "1 → 2 → 5 → 6 → 7", "2 → 1 → 5 → 6 → 7"),
            choice("cycle", "A redirect chain loops back to its third node. What distinguishes the entry test from collision detection?",
                "# Phase 2 after slow is fast",
                "Reset one pointer to head and advance both at 1 hop per step until they meet.",
                "Reset one to head, step both by 1", "Step fast by 3", "Compare node values only"),
            typed("sublist", "Flipping positions 2 through 6 in a single linked train requires how many head-insertions? Enter the number.",
                "left = 2, right = 6",
                "Position 2 stays anchored as cur; right − left = 4 nodes move ahead.", "4"),
            typed("lru", "With capacity $cap, accessing keys $a, $b, $a, $c evicts which key? Enter the number.",
                "cap = $cap\naccess = [$a, $b, $a, $c]",
                "Touching $a promotes it ahead of $b. Inserting $c evicts $b.", "$b")
        )
    } else {
        val x = rng.nextInt(1, 5)
        val y = x + 3
        val oddStart = rng.nextInt(10, 20)
        listOf(
            choice("oddeven", "Reordering stops by 1st/3rd/5th before 2nd/4th turns $oddStart → 1 → ${oddStart + 2} → 3 into:",
                "# split by stop position, not value",
                "Positions 1 and 3 are $oddStart and ${oddStart + 2}; positions 2 and 4 are 1 and 3.",
                "$oddStart → ${oddStart + 2} → 1 → 3", "1 → 3 → $oddStart → ${oddStart + 2}", "$oddStart → 1 → ${oddStart + 2} → 3"),
            choice("merge", "Two sorted streams start with $x (left) and $x (right). Which node attaches first for a stable merge?",
                "# left: $x → $y, right: $x → ${y + 1}",
                "Using <= prefers the left stream on ties.",
                "The left stream’s $x node", "The right stream’s $x node", "Create a brand new node"),
            choice("sort", "Why does recursive list sorting fail if you split a 2-node list using the second middle?",
                "slow = fast = head\n# input: A → B",
                "The left half keeps length 2 forever, causing infinite recursion.",
                "Left half stays size 2 forever", "Values become unsorted", "It skips the head node"),
            typed("add", "Reverse-digit lists 9 → 9 and 1 add up to how many output nodes? Enter the number.",
                "a = 9 → 9\nb = 1",
                "99 + 1 = 100 needs 0 → 0 → 1 (3 nodes).", "3"),
            typed("nth", "A 6-event log drops the 2nd event from the end (1 = last). Enter the zero-based index removed.",
                "length = 6, n = 2",
                "Index from the front is 6 − 2 = 4.", "4")
        )
    }
    items.shuffled(rng)
}
