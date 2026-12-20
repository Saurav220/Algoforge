package com.algoforge.app

import kotlin.random.Random

private val basicLinkMethods = listOf("nodes", "search", "insert", "delete", "reverse", "merge")
private val advLinkMethods = listOf("sublist", "kgroup", "partition", "oddeven", "rotate", "lru")
private val basicLinkStates = listOf("middle", "nth", "cycle", "intersection")
private val advLinkStates = listOf("palindrome", "reorder", "add", "sort")

/** Four consecutive rounds visit all 20 Linked Lists skills once.
 * Each round has 3 method-selection prompts and 2 pointer-state predictions. */
internal fun linkRecognitionRound(run: Int): List<StringQuestion> {
    val rng = Random(16131 + run / 4)
    val index = run % 4
    val basic = basicLinkMethods.shuffled(rng)
    val adv = advLinkMethods.shuffled(rng)
    val share = index / 2 * 3
    val methods = if (index % 2 == 0)
        basic.subList(share, share + 2) + adv[share]
    else adv.subList(share + 1, share + 3) + basic[share + 2]
    val states = listOf(basicLinkStates.shuffled(rng)[index], advLinkStates.shuffled(rng)[index])
    val bank = LinkBank(Random(23071 + run))
    return (methods + states).map { bank.linkDecision(it) }.shuffled(bank.rng)
}

private fun LinkBank.linkDecision(id: String): StringQuestion = when (id) {
    "nodes" -> choice(id, "Two separate nodes hold the same number. Which check confirms they are the very same object?",
        "p = Node(4)\nq = Node(4)",
        "Use identity comparison (is) rather than value equality (==).",
        "p is q", "p.val == q.val", "id(p.val) == id(q.val)")
    "search" -> choice(id, "Find the earliest matching entry in an unsorted singly-linked queue without altering head.",
        "cur = head",
        "Walk with a separate cursor cur and stop on the first match.",
        "Cursor scan stopping at first hit", "Sort first then binary search", "Reverse then scan")
    "insert" -> choice(id, "Insert a node at index 0 or in the middle without writing separate head logic.",
        "dummy = Node(0, head)",
        "A dummy predecessor lets every insertion gap use the same two-line splice.",
        "Dummy predecessor + splice", "Overwrite head.val only", "Reverse before inserting")
    "delete" -> choice(id, "Remove the first matching node even when it is at the front of the list.",
        "prev = dummy",
        "Inspect prev.next and bypass the match via prev.next = prev.next.next.",
        "Dummy + bypass prev.next", "Rebind cur = cur.next", "Set head = None")
    "reverse" -> choice(id, "Reverse every edge in a singly-linked list using O(1) extra memory.",
        "prev, cur = None, head",
        "Save nxt = cur.next, flip cur.next = prev, then advance both pointers.",
        "Iterative three-pointer flip", "Copy values to a new list", "Sort descending")
    "merge" -> choice(id, "Combine two ordered chains stably using the original nodes.",
        "dummy = tail = Node(0)",
        "Compare the two front values and attach left on ties with <=.",
        "Two-front relink with left <= right", "Concatenate then scan twice", "Build a hash set")
    "sublist" -> choice(id, "Reverse only positions left..right inside one list without a second pass.",
        "prev = dummy  # before left",
        "Head-insertion pulls each next node straight after prev inside the span.",
        "Dummy + head-insertion", "Reverse the entire list twice", "Rotate right by left")
    "kgroup" -> choice(id, "Flip every complete block of k nodes while leaving a shorter tail untouched.",
        "kth = advance(group_prev, k)",
        "Verify k nodes remain before rewiring each block.",
        "Probe k ahead, then reverse block", "Reverse whole list then split", "Swap only block endpoints")
    "partition" -> choice(id, "Place values < x before values ≥ x while keeping relative order in both groups.",
        "lo_d = Node(0); hi_d = Node(0)",
        "Build two dummy chains, close hi.next = None and connect lo.next = hi_d.next.",
        "Two dummy chains + close tail", "XOR swap values", "Fast/slow runners")
    "oddeven" -> choice(id, "Group 1st, 3rd, 5th nodes before 2nd, 4th, 6th nodes regardless of node values.",
        "odd, even = head, head.next",
        "Maintain two position-parity chains and attach even_head at the end.",
        "Position-parity runners + even_head", "Partition by val % 2", "Reverse alternate nodes")
    "rotate" -> choice(id, "Shift a chain right by k steps when k may be much larger than length n.",
        "tail.next = head",
        "Measure length, take k %= n, close the ring and break at index n − k − 1.",
        "Close ring + break at n − k − 1", "Pop tail k separate times", "Reverse twice from middle")
    "lru" -> choice(id, "Support O(1) lookup, promotion to most-recent and eviction of least-recent.",
        "self.map = {}  # key -> DNode",
        "Pair a hash map with a sentinel-bounded doubly-linked list.",
        "Hash map + doubly-linked list", "Singly-linked list + linear scan", "Sorted array")
    "middle" -> {
        val n = listOf(4, 5, 6, 7, 8).random(rng)
        number(id, "With slow and fast starting at head, how many hops does fast take on a $n-node list?",
            "# length = $n\nwhile fast and fast.next:",
            "Each loop iteration moves fast 2 hops; there are ${n / 2} iterations, so ${2 * (n / 2)} hops.", 2 * (n / 2))
    }
    "nth" -> {
        val k = rng.nextInt(2, 6)
        number(id, "Starting lead and prev at dummy, how many hops ahead does lead move before both walk together?",
            "# remove node $k from end",
            "Maintain a fixed gap of $k nodes between prev and lead.", k)
    }
    "cycle" -> choice(id, "After slow and fast meet on a self-looping single node, how many equal-speed hops find the entry?",
        "# A.next = A",
        "Resetting slow to head already places slow and fast at A, so 0 hops remain.",
        "0", "1", "2")
    "intersection" -> {
        val lenA = rng.nextInt(2, 5)
        val lenB = rng.nextInt(2, 5)
        number(id, "Lists A (length $lenA) and B (length $lenB) are completely disjoint. How many steps does p take before both hit None together?",
            "p = p.next if p else b\nq = q.next if q else a",
            "Each pointer traverses both lists once: $lenA + $lenB = ${lenA + lenB} node transitions (plus 1 None switch) to meet at None.",
            lenA + lenB + 1)
    }
    "palindrome" -> {
        val n = listOf(4, 5, 6, 7).random(rng)
        number(id, "Stopping slow at the first middle of $n nodes, how many pairs are compared with the reversed second half?",
            "while right:\n    compare(left, right)",
            "The reversed second half has floor($n / 2) = ${n / 2} nodes.", n / 2)
    }
    "reorder" -> choice(id, "After folding 1 → 2 → 3 → 4 → 5, which node follows 5?",
        "# first=1→2→3, reversed=5→4",
        "Interleaving weaves 1, 5, 2, 4, 3 — so 2 follows 5.", "2", "4", "3")
    "add" -> {
        val a = rng.nextInt(6, 10)
        val b = rng.nextInt(6, 10)
        val sum = a + b
        number(id, "Adding single-digit heads $a and $b with carry 0 emits what digit in the ones node?",
            "carry, digit = divmod($a + $b, 10)",
            "$a + $b = $sum; the remainder modulo 10 is ${sum % 10}.", sum % 10)
    }
    "sort" -> {
        val n = listOf(2, 3, 4, 5).random(rng)
        number(id, "Splitting at the first middle of $n nodes leaves how many nodes in the left half?",
            "slow, fast = head, head.next",
            "The left half holds ceil($n / 2) = ${(n + 1) / 2} nodes.", (n + 1) / 2)
    }
    else -> error("Unknown linked pattern decision $id")
}
