package com.algoforge.app

import com.algoforge.app.AdvancedLinkTopic.*
import kotlin.random.Random

// Stage and run are persisted. Keep the deck deterministic across restarts.
internal fun weaverBattle(run: Int): List<Challenge> {
    val rng = Random(run + 911)
    fun ask(phase: String, topic: AdvancedLinkTopic, prompt: String, code: String, why: String,
            answer: String, vararg distractors: String) =
        Challenge(phase, topic.id, prompt, code, answer, (listOf(answer) + distractors).shuffled(rng), why, distractors.isEmpty())

    val first = if (run % 2 == 0) {
        ask("Recognise", SUBLIST, "Which technique flips positions left..right in one pass with O(1) space?",
            "dummy = Node(0, head)\n# reverse positions 2..4",
            "Head-insertion pulls each next node straight after prev while keeping cur anchored.",
            "head-insertion", "merge sort", "tail rotation")
    } else {
        ask("Recognise", KGROUP, "What happens to a final group of 2 nodes when reversing in groups of k = 3?",
            "# 1 → 2 → 3 → 4 → 5, k = 3",
            "Only complete groups of size k are reversed; the short trailing pair stays 4 → 5.",
            "Keep 4 → 5 unchanged", "Reverse to 5 → 4", "Drop the tail nodes")
    }
    val debug = if ((run / 2) % 2 == 0) {
        ask("Debug", PARTITION, "Which line prevents a cycle when joining the low and high chains?",
            "lo.next = hi_dummy.next\n___",
            "The last node in high may still point back to an older node now in low.",
            "high.next = None", "lo.next = None", "cur.next = lo")
    } else {
        ask("Debug", REORDER, "Which step stops folding a list from looping forever?",
            "slow = first_middle(head)\nsecond = reverse(slow.next)",
            "Cutting the bridge between the two halves ensures the interleaved list ends at None.",
            "slow.next = None", "head.next = None", "second.next = head")
    }
    val third = when (run % 3) {
        0 -> {
            val k = if (run == 0) 2 else rng.nextInt(1, 5)
            val n = 4
            val shifted = (n - (k % n)) % n
            ask("Position", ROTATE, "Rotating a 4-node list right by k = $k moves which original index to head?",
                "# A(0) → B(1) → C(2) → D(3), k = $k",
                "Right shift by $k moves index (4 − $k) % 4 = $shifted to the front.",
                "$shifted", "${(shifted + 1) % n}", "${(shifted + 2) % n}")
        }
        1 -> ask("Parity", ODDEVEN, "Which node follows 2 after odd-even position grouping?",
            "# 2 → 7 → 8 → 3",
            "Positions 1 and 3 are 2 and 8. Position parity ignores the numeric values.",
            "8", "7", "3")
        else -> ask("Stable", SORT, "Which comparison keeps equal keys in their original relative order?",
            "if ___:\n    tail.next = left",
            "Taking from left on ties ensures earlier equal nodes stay ahead.",
            "left.val <= right.val", "left.val < right.val", "left.val > right.val")
    }
    val fourth = if (run % 2 == 0) {
        ask("Complete", ADD, "Type the missing variable in the loop guard so 99 + 1 keeps the final digit.",
            "while a or b or ___:\n    total = da + db + carry",
            "When both input lists end with a non-zero carry, one extra node is still required.",
            "carry")
    } else {
        ask("Trace", PALINDROME, "On a 5-node list, how many nodes are in slow.next after stopping at the first middle?",
            "# A → B → C → D → E\n# slow stops at C",
            "Only D and E sit after the middle node C, giving 2 nodes.",
            "2")
    }
    val fifth = if (run == 0) {
        ask("Evict", LRU, "Capacity is 2. After accessing 1, 2, 1, 3, enter the key that gets evicted.",
            "cap = 2\naccess = [1, 2, 1, 3]",
            "Touching 1 again moves it ahead of 2. Inserting 3 evicts the least recent key: 2.",
            "2")
    } else {
        val a = rng.nextInt(1, 5)
        val b = a + 1
        val c = b + 1
        val listLen = rng.nextInt(3, 6)
        if (run % 2 == 1) {
            ask("Count", SUBLIST, "Reversing positions 1 through $listLen performs how many head-insertions?",
                "left = 1, right = $listLen",
                "Node 1 stays anchored as cur; the remaining ${listLen - 1} nodes move ahead of it.",
                "${listLen - 1}")
        } else {
            ask("Evict", LRU, "Capacity is 2. After accessing $a, $b, $a, $c, enter the evicted key.",
                "cap = 2\naccess = [$a, $b, $a, $c]",
                "Re-accessing $a keeps it fresh; inserting $c evicts $b.",
                "$b")
        }
    }
    return listOf(first, debug, third, fourth, fifth)
}
