package com.algoforge.app

import com.algoforge.app.LinkMode.*
import kotlin.random.Random

internal fun linkQuestions(mode: LinkMode, run: Int): List<StringQuestion> {
    require(run >= 0)
    return when (mode) {
        MIXED -> mixedLinks(run)
        PATTERNS -> linkRecognitionRound(run)
        RETENTION -> linkRetentionRound(run)
    }
}

internal class LinkBank(val rng: Random) {
    fun choice(skill: String, prompt: String, code: String, why: String, answer: String, b: String, c: String) =
        StringQuestion("linked.$skill", prompt, code, why, answer, listOf(answer, b, c).shuffled(rng))

    fun number(skill: String, prompt: String, code: String, why: String, answer: Int): StringQuestion {
        val others = listOf(answer - 2, answer - 1, answer + 1, answer + 2).filter { it >= 0 }.shuffled(rng)
        return choice(skill, prompt, code, why, "$answer", "${others[0]}", "${others[1]}")
    }

    fun typed(skill: String, prompt: String, code: String, why: String, answer: String, vararg aliases: String) =
        StringQuestion("linked.$skill", prompt, code, why, answer, alternatives = aliases.toSet())

    fun pick(vararg words: String) = words.random(rng)
}

private val linkCodeTasks = with(LinkBank(Random(0))) {
    listOf(
        listOf(
            typed("insert", "Fill the blank so the new node saves the old successor before prev.next changes.",
                "___\nprev.next = new",
                "Point new.next to prev.next first so the suffix stays reachable.", "new.next=prev.next"),
            typed("sublist", "Fill the blank with the right expression for head-insertion into the reversed prefix.",
                "tmp = cur.next\ncur.next = tmp.next\n___\nprev.next = tmp",
                "Attach tmp ahead of the current front stored in prev.next.", "tmp.next=prev.next")
        ),
        listOf(
            typed("delete", "Fill the blank to bypass the matching node at prev.next.",
                "if prev.next:\n    prev.next = ___",
                "Skip one node by pointing prev.next to prev.next.next.", "prev.next.next"),
            typed("partition", "Fill the blank to close the high chain so no stale edge forms a cycle.",
                "___\nlow.next = high_dummy.next",
                "Terminate high.next with None before joining low to high.", "high.next=None")
        ),
        listOf(
            typed("reverse", "Fill the blank to reverse the current node’s outgoing arrow.",
                "nxt = cur.next\n___\nprev, cur = cur, nxt",
                "Flip cur.next back toward prev while nxt keeps the suffix safe.", "cur.next=prev"),
            typed("oddeven", "Fill the blank to stitch the saved even-position chain after odd.",
                "odd.next = ___\nreturn head",
                "even_head preserved the start of the even-position nodes.", "even_head")
        ),
        listOf(
            typed("cycle", "Fill the blank with the identity test that confirms two runners met on the same node.",
                "if ___:\n    return slow",
                "Use Python’s is operator so duplicate values never trigger a false hit.", "slow is fast", "fast is slow"),
            typed("rotate", "Fill the blank to reduce k modulo list length n.",
                "k = ___\nif k == 0:\n    return head",
                "Every n right shifts restore the original order.", "k%n")
        ),
        listOf(
            typed("merge", "Fill the blank with the condition that takes from left on ties for a stable merge.",
                "if ___:\n    tail.next = left\n    left = left.next",
                "Use <= so equal keys from left stay ahead of right.", "left.val<=right.val", "right.val>=left.val"),
            typed("add", "Fill the blank with the loop condition that keeps any leftover carry digit.",
                "while ___:\n    total = da + db + carry",
                "Keep running while a, b or carry is non-empty/non-zero.",
                "a or b or carry", "b or a or carry", "carry or a or b", "a or carry or b", "b or carry or a", "carry or b or a")
        ),
        listOf(
            typed("intersection", "Fill the blank to advance p, switching to b when p reaches None.",
                "p = ___",
                "Switching to the opposite head equalizes both path lengths.", "p.next if p else b"),
            typed("sort", "Fill the blank to initialize fast so a 2-node list splits into 1 and 1.",
                "slow, fast = head, ___",
                "Starting fast one step ahead puts slow on the first middle.", "head.next")
        )
    )
}

internal fun linkImplementationSkills(scores: List<Int>) = linkCodeTasks.filterIndexed { slot, _ ->
    (slot until scores.size step linkCodeTasks.size).any { scores[it] > 0 }
}.flatten().map { it.lesson }.toSet()

private fun mixedLinks(run: Int): List<StringQuestion> = with(LinkBank(Random(23751 + run))) {
    val group = run % linkCodeTasks.size
    val reserved = linkCodeTasks.drop(group - group % 2).take(2).flatten().map { it.lesson }.toSet()
    val order = Random(17129 + run / 2)
    fun half(ids: List<String>) = ids.filterNot { it in reserved }.shuffled(order)
        .drop((run % 2) * 4).take(4).map { it.removePrefix("linked.") }
    val skills = half(LinkTopic.entries.map { it.id }) + half(AdvancedLinkTopic.entries.map { it.id })
    (skills.map { mixedChoice(it) } + linkCodeTasks[group]).shuffled(rng)
}

private fun LinkBank.mixedChoice(skill: String): StringQuestion = when (skill) {
    "nodes" -> {
        val v = rng.nextInt(2, 9)
        choice(skill, "Both nodes store the same integer. What does p is q print?",
            "p = Node($v)\nq = Node($v)\nprint(p is q)",
            "Separate Node calls allocate distinct objects, so identity comparison returns False.",
            "False", "True", "$v")
    }
    "search" -> {
        val v = rng.nextInt(3, 9)
        choice(skill, "Which node label stops a first-match scan for $v?",
            "# A(1) → B($v) → C($v) → None",
            "B already holds $v, so the scan stops without hopping to C.", "B", "C", "None")
    }
    "insert" -> {
        val n = rng.nextInt(2, 6)
        number(skill, "For a list of length $n, which zero-based insertion gap appends at the end?",
            "# length = $n\n# valid gaps: 0..$n",
            "Appending uses gap index $n, right after the current tail.", n)
    }
    "delete" -> choice(skill, "A single node matches the target value. What should delete_first return?",
        "# A(5) → None, target = 5\ndummy = Node(0, head)",
        "Bypassing the sole node sets dummy.next to None.", "None", "dummy", "A")
    "reverse" -> choice(skill, "After flipping A → B → C in place, where does A.next point?",
        "# original: A → B → C → None",
        "The old head becomes the new tail, so A.next points to None.", "None", "B", "C")
    "middle" -> {
        val n = listOf(4, 5, 6, 7).random(rng)
        number(skill, "Starting both slow and fast at head, what zero-based index does slow reach on $n nodes?",
            "# length = $n\nwhile fast and fast.next:",
            "slow advances floor($n / 2) = ${n / 2} times.", n / 2)
    }
    "nth" -> {
        val n = rng.nextInt(3, 7)
        val k = rng.nextInt(1, n + 1)
        number(skill, "Removing node $k from the end (1 = tail) on length $n targets which zero-based index?",
            "# length = $n, k = $k",
            "Index from the front is $n − $k = ${n - k}.", n - k)
    }
    "cycle" -> choice(skill, "Why reset slow to head after both runners collide inside a loop?",
        "# slow is fast inside loop\nslow = head",
        "The first collision may occur after the entry. Walking at equal speed meets at the entry.",
        "To meet again at the loop entry", "To break the loop in place", "To count the list length")
    "merge" -> choice(skill, "When the left chain runs out early during a sorted merge, why is tail.next = right safe?",
        "tail.next = left or right",
        "Every remaining node in right is already sorted and >= the last attached node.",
        "right is already sorted and in order", "right has only one node", "The dummy sorts right automatically")
    "intersection" -> choice(skill, "What happens if p and q both start at the exact same non-empty node?",
        "p, q = a, b\nwhile p is not q: ...",
        "The loop condition is immediately False, so it returns the shared head.",
        "Returns the shared head immediately", "Returns None", "Loops forever")
    "sublist" -> {
        val l = rng.nextInt(1, 3)
        val r = l + rng.nextInt(1, 4)
        number(skill, "How many head-insertions reverse 1-based positions $l through $r?",
            "for _ in range(right - left): ...",
            "The first node stays anchored as cur; right − left = ${r - l} nodes move ahead.", r - l)
    }
    "kgroup" -> choice(skill, "On 1 → 2 → 3 → 4 → 5 with group size 4, which nodes keep their original order?",
        "# reverse full blocks of 4 only",
        "Only 1 node remains after the first block of 4, so node 5 stays unchanged.",
        "5 only", "4 → 5", "None — all 5 reverse")
    "palindrome" -> {
        val n = listOf(4, 5, 6, 7).random(rng)
        number(skill, "After stopping at the first middle of a $n-node list, how many nodes sit in slow.next?",
            "while fast.next and fast.next.next:\n    slow = slow.next",
            "The second half holds floor($n / 2) = ${n / 2} nodes.", n / 2)
    }
    "reorder" -> choice(skill, "Which order results from folding 1 → 2 → 3 → 4?",
        "# first=1→2, reversed second=4→3",
        "Interleaving alternates from first and reversed second: 1 → 4 → 2 → 3.",
        "1 → 4 → 2 → 3", "1 → 3 → 2 → 4", "4 → 1 → 3 → 2")
    "partition" -> choice(skill, "With pivot x = 4, which chain gets a node holding value 4?",
        "if cur.val < x:\n    lo.next = cur\nelse:\n    hi.next = cur",
        "Only strictly smaller values enter low; equal values preserve order in high.",
        "high", "low", "Neither")
    "oddeven" -> choice(skill, "What is the result of grouping 1st, 3rd… positions before 2nd, 4th… on 8 → 5 → 2 → 7?",
        "# positions: 1=8, 2=5, 3=2, 4=7",
        "Odd positions are 8 and 2; even positions are 5 and 7.",
        "8 → 2 → 5 → 7", "2 → 8 → 5 → 7", "5 → 7 → 8 → 2")
    "add" -> {
        val d = rng.nextInt(12, 19)
        choice(skill, "When the digit sum total is $d, what do carry, digit = divmod($d, 10) yield?",
            "total = $d",
            "$d // 10 = 1 carries forward and $d % 10 = ${d % 10} is the emitted digit.",
            "carry=1, digit=${d % 10}", "carry=${d % 10}, digit=1", "carry=1, digit=10")
    }
    "rotate" -> {
        val n = rng.nextInt(3, 6)
        val k = n + rng.nextInt(1, n)
        number(skill, "Rotating a $n-node list right by $k steps equals how many effective right shifts?",
            "k = $k\nn = $n",
            "Compute $k % $n = ${k % n}.", k % n)
    }
    "sort" -> choice(skill, "What is the worst-case time complexity of top-down merge sort on a singly-linked list?",
        "# halve at mid, sort halves, linear merge",
        "log n halving levels each perform O(n) merging work.",
        "O(n log n)", "O(n²)", "O(n)")
    "lru" -> choice(skill, "With a sentinel-bounded doubly-linked list and hash map, which entry is evicted on overflow?",
        "# head <-> MRU ... LRU <-> tail",
        "tail.prev always holds the least recently used entry.",
        "tail.prev", "head.next", "head")
    else -> error("Unknown Linked Lists question $skill")
}
