package com.algoforge.app

import com.algoforge.app.AdvancedLinkTopic.*

internal enum class AdvancedLinkTopic(
    override val id: String,
    override val tile: String,
    val sample: LinkInput,
    val trap: LinkInput,
    val edits: Boolean = true
) : PracticeTopic {
    SUBLIST("linked.sublist", "Sublist reverse", LinkInput(listOf(1, 2, 3, 4, 5), k = 2, value = 4),
        LinkInput(listOf(9, 3, 7), k = 1, value = 3)),
    KGROUP("linked.kgroup", "Reverse k-groups", LinkInput(listOf(1, 2, 3, 4, 5), k = 2),
        LinkInput(listOf(1, 2, 3, 4, 5), k = 3)),
    PALINDROME("linked.palindrome", "Palindrome", LinkInput(listOf(1, 2, 2, 1)),
        LinkInput(listOf(1, 2, 3, 1)), false),
    REORDER("linked.reorder", "Reorder list", LinkInput(listOf(1, 2, 3, 4, 5)),
        LinkInput(listOf(1, 2, 3, 4))),
    PARTITION("linked.partition", "Partition", LinkInput(listOf(1, 4, 3, 2, 5, 2), value = 3),
        LinkInput(listOf(5, 4), value = 3)),
    ODDEVEN("linked.oddeven", "Odd-even", LinkInput(listOf(1, 2, 3, 4, 5)),
        LinkInput(listOf(2, 7, 8, 3, 4))),
    ADD("linked.add", "Add digits", LinkInput(listOf(2, 4, 3), listOf(5, 6, 4)),
        LinkInput(listOf(9, 9, 9), listOf(1))),
    ROTATE("linked.rotate", "Rotate right", LinkInput(listOf(1, 2, 3, 4, 5), k = 2),
        LinkInput(listOf(1, 2, 3), k = 5)),
    SORT("linked.sort", "Merge sort", LinkInput(listOf(4, -1, 4, 3, 0)),
        LinkInput(listOf(3, 1, 2))),
    LRU("linked.lru", "LRU cache", LinkInput(listOf(1, 2, 1, 3), k = 2),
        LinkInput(listOf(2, 3, 2, 4, 3, 5), k = 3), false);

    val hasOther get() = this == ADD
    val hasValue get() = this == SUBLIST || this == PARTITION
    val parameter get() = when (this) {
        SUBLIST -> "Left"
        KGROUP -> "k"
        ROTATE -> "Rotate by"
        LRU -> "Capacity"
        else -> null
    }

    fun issue(input: LinkInput): String? {
        val (a, b, k, v) = input
        return when {
            this == ADD && (a.size > 5 || b.size > 5 || (a + b).any { it !in 0..9 }) ->
                "Use up to 5 digits (0–9) per number."
            this == LRU && (a.isEmpty() || a.size > 8 || a.any { it !in 1..99 } || k !in 1..4) ->
                "Use 1 to 8 keys (1–99) and capacity 1 to 4."
            this != ADD && this != LRU && (a.size > 8 || b.isNotEmpty() || a.any { it !in -99..99 }) ->
                "Use a single list of up to 8 values from −99 to 99."
            this == SUBLIST && (a.isEmpty() || k !in 1..a.size || v !in k..a.size) ->
                if (a.isEmpty()) "Add at least one node first." else "Use 1 ≤ left ≤ right ≤ ${a.size}."
            this == KGROUP && k !in 1..8 ->
                "Use k from 1 to 8."
            this == PARTITION && v !in -99..99 ->
                "Use a pivot from −99 to 99."
            this == ROTATE && k !in 0..999 ->
                "Use a rotation count from 0 to 999."
            else -> null
        }
    }

    companion object { val byId = entries.associateBy { it.id } }
}

internal data class AdvancedLinkTrace(
    val values: List<Int>,
    val steps: List<LinkFrame>,
    val resultText: String
)

internal fun advancedLinkTrace(topic: AdvancedLinkTopic, input: LinkInput): AdvancedLinkTrace {
    require(topic.issue(input) == null) { topic.issue(input).orEmpty() }
    return AdvancedLinkWalk(topic, input).run()
}

private class AdvancedLinkWalk(val topic: AdvancedLinkTopic, val input: LinkInput) {
    val n = input.values.size
    val values = input.values.toMutableList()
    val head = 0.takeIf { n > 0 }
    val k = input.k
    val value = input.value
    val next = input.values.indices.associateWith<Int, Int?> { i -> (i + 1).takeIf { it < n } }.toMutableMap()
    val pointers = linkedMapOf<String, Int?>()
    val steps = mutableListOf<LinkFrame>()

    fun show(code: String, note: String, move: LinkMove? = null) {
        steps += LinkFrame(next.toMap(), pointers.toMap(), code, note, move)
    }

    fun point(name: String, to: Int?, code: String, note: String) {
        pointers[name] = to
        show(code, note, LinkMove(name, to))
    }

    fun wire(from: Int, to: Int?, code: String, note: String) {
        next[from] = to
        show(code, note, LinkMove("${nodeName(from)}.next", to))
    }

    fun chainText(start: Int?): String {
        val out = mutableListOf<Int>()
        var cur = start
        val seen = mutableSetOf<Int>()
        while (cur != null && seen.add(cur) && cur in values.indices) {
            out += values[cur]
            cur = next[cur]
        }
        return if (out.isEmpty()) "Empty list" else out.joinToString(" → ")
    }

    fun run(): AdvancedLinkTrace {
        val text = when (topic) {
            SUBLIST -> sublist()
            KGROUP -> kgroup()
            PALINDROME -> palindrome()
            REORDER -> reorder()
            PARTITION -> partition()
            ODDEVEN -> oddeven()
            ADD -> add()
            ROTATE -> rotate()
            SORT -> mergeSort()
            LRU -> lru()
        }
        return AdvancedLinkTrace(values.toList(), steps, text)
    }

    fun sublist(): String {
        next[DUMMY] = head
        var prev = DUMMY
        pointers["prev"] = prev
        show("dummy = Node(0, head)\nprev = dummy",
            "Reverse 1-based positions $k..$value. S stays anchored before position 1.")
        repeat(k - 1) {
            prev = next.getValue(prev)!!
            point("prev", prev, "prev = prev.next", "Advance prev to the node right before position $k.")
        }
        val cur = next[prev]
        if (cur != null) {
            pointers["cur"] = cur
            show("cur = prev.next", "cur stays at ${nodeName(cur)} and becomes the tail of the reversed span.")
            repeat(value - k) { stepIdx ->
                val tmp = next[cur] ?: return@repeat
                pointers["tmp"] = tmp
                show("tmp = cur.next", "Move ${stepIdx + 1}: pick ${nodeName(tmp)} to pull to the front.")
                wire(cur, next[tmp], "cur.next = tmp.next", "Detach ${nodeName(tmp)} and keep the suffix connected.")
                wire(tmp, next[prev], "tmp.next = prev.next", "Point ${nodeName(tmp)} to the current front of the span.")
                wire(prev, tmp, "prev.next = tmp", "Attach ${nodeName(tmp)} directly after ${nodeName(prev)}.")
            }
        }
        val ans = next[DUMMY]
        pointers.clear()
        pointers["head"] = ans
        show("return dummy.next", "Sublist reversed in one pass.")
        return chainText(ans)
    }

    fun kgroup(): String {
        next[DUMMY] = head
        var groupPrev = DUMMY
        pointers["prev"] = groupPrev
        show("dummy = Node(0, head)\ngroup_prev = dummy",
            "Reverse complete groups of size $k. Any shorter remainder stays unchanged.")
        while (true) {
            var kth: Int? = groupPrev
            repeat(k) {
                kth = kth?.let { next[it] }
            }
            if (kth == null) break
            val groupNext = next[kth]
            val oldHead = next.getValue(groupPrev)!!
            point("kth", kth, "kth = advance(group_prev, $k)",
                "Found a full group ending at ${nodeName(kth)}.")
            var prev: Int? = groupNext
            var cur: Int? = oldHead
            while (cur != groupNext) {
                val nxt = next[cur!!]
                wire(cur, prev, "cur.next = prev", "Flip ${nodeName(cur)} toward ${nodeName(prev)}.")
                prev = cur
                cur = nxt
            }
            wire(groupPrev, kth, "group_prev.next = kth",
                "Connect ${nodeName(groupPrev)} to the new group front ${nodeName(kth)}.")
            groupPrev = oldHead
            point("prev", groupPrev, "group_prev = old_head",
                "Advance group_prev to ${nodeName(oldHead)}, the tail of the reversed group.")
        }
        val ans = next[DUMMY]
        pointers.clear()
        pointers["head"] = ans
        show("return dummy.next", "No full group of size $k remains. Leave the tail untouched.")
        return chainText(ans)
    }

    fun palindrome(): String {
        if (head == null) {
            pointers["head"] = null
            show("return True", "An empty list reads the same forwards and backwards.")
            return "True"
        }
        var slow = head
        var fast = head
        pointers["slow"] = slow
        pointers["fast"] = fast
        show("slow = fast = head", "Stop slow at the end of the first half.")
        while (next[fast] != null && next[next[fast]!!] != null) {
            slow = next[slow]!!
            fast = next[next[fast]!!]!!
            pointers["fast"] = fast
            point("slow", slow, "slow = slow.next\nfast = fast.next.next",
                "Advance to the first middle node ${nodeName(slow)}.")
        }
        // Reverse second half
        var prev: Int? = null
        var cur = next[slow]
        while (cur != null) {
            val nxt = next[cur]
            wire(cur, prev, "cur.next = prev", "Reverse second-half node ${nodeName(cur)}.")
            prev = cur
            cur = nxt
        }
        var left: Int? = head
        var right = prev
        var ok = true
        pointers.clear()
        pointers["left"] = left
        pointers["right"] = right
        show("left, right = head, second", "Compare values from both ends inward.")
        while (right != null) {
            if (values[left!!] != values[right]) {
                ok = false
                show("return False", "Mismatch: ${values[left]} ≠ ${values[right]}.")
                break
            }
            left = next[left]
            right = next[right]
            pointers["left"] = left
            point("right", right, "left, right = left.next, right.next", "Values matched. Advance both halves.")
        }
        if (ok) show("return True", "All mirrored pairs matched.")
        return if (ok) "True" else "False"
    }

    fun reorder(): String {
        if (head == null || next[head] == null) {
            pointers["head"] = head
            show("return head", "Lists with fewer than two nodes are already folded.")
            return chainText(head)
        }
        var slow = head
        var fast = head
        pointers["slow"] = slow
        pointers["fast"] = fast
        show("slow = fast = head", "Find the first middle before splitting.")
        while (next[fast] != null && next[next[fast]!!] != null) {
            slow = next[slow]!!
            fast = next[next[fast]!!]!!
            pointers["fast"] = fast
            point("slow", slow, "slow = slow.next\nfast = fast.next.next", "Move toward the split point.")
        }
        var cur = next[slow]
        wire(slow, null, "slow.next = None", "Cut the list after ${nodeName(slow)} so weaving cannot loop.")
        var prev: Int? = null
        while (cur != null) {
            val nxt = next[cur]
            wire(cur, prev, "cur.next = prev", "Reverse second half node ${nodeName(cur)}.")
            prev = cur
            cur = nxt
        }
        var a: Int? = head
        var b = prev
        pointers.clear()
        pointers["a"] = a
        pointers["b"] = b
        show("a, b = head, second", "Interleave nodes from a and the reversed half b.")
        while (b != null) {
            val t1 = next[a!!]
            val t2 = next[b]
            wire(a, b, "a.next = b", "Attach ${nodeName(b)} right after ${nodeName(a)}.")
            wire(b, t1, "b.next = t1", "Reconnect ${nodeName(b)} to ${nodeName(t1)}.")
            a = t1
            b = t2
            pointers["a"] = a
            point("b", b, "a, b = t1, t2", "Advance to the next pair.")
        }
        pointers.clear()
        pointers["head"] = head
        show("return head", "List folded in place.")
        return chainText(head)
    }

    fun partition(): String {
        val lowDummy = DUMMY
        next[lowDummy] = null
        var low = lowDummy
        var highHead: Int? = null
        var highTail: Int? = null
        var cur = head
        pointers["low"] = low
        pointers["cur"] = cur
        show("low = low_dummy\nhigh = high_dummy", "Partition around pivot $value, preserving order in each group.")
        val lowNodes = mutableListOf<Int>()
        val highNodes = mutableListOf<Int>()
        while (cur != null) {
            val nxt = next[cur]
            if (values[cur] < value) {
                lowNodes += cur
                wire(low, cur, "low.next = cur", "${values[cur]} < $value, so append ${nodeName(cur)} to low.")
                low = cur
                pointers["low"] = low
            } else {
                highNodes += cur
                if (highHead == null) {
                    highHead = cur
                    highTail = cur
                    pointers["high"] = cur
                    show("high.next = cur", "${values[cur]} ≥ $value, so start the high chain at ${nodeName(cur)}.")
                } else {
                    wire(highTail!!, cur, "high.next = cur", "${values[cur]} ≥ $value, so append ${nodeName(cur)} to high.")
                    highTail = cur
                    pointers["high"] = highTail
                }
            }
            cur = nxt
            point("cur", cur, "cur = nxt", "Move to the next original node.")
        }
        if (highTail != null) {
            wire(highTail, null, "high.next = None", "Terminate the high tail so no stale link creates a cycle.")
        }
        wire(low, highHead, "low.next = high_dummy.next", "Join the low chain to the start of the high chain.")
        val ans = next[lowDummy]
        pointers.clear()
        pointers["head"] = ans
        show("return low_dummy.next", "Stable partition complete.")
        return chainText(ans)
    }

    fun oddeven(): String {
        if (head == null || next[head] == null) {
            pointers["head"] = head
            show("return head", "Fewer than two nodes need no regrouping.")
            return chainText(head)
        }
        var odd: Int = head
        var even = next[head]
        val evenHead = even
        pointers["odd"] = odd
        pointers["even"] = even
        show("odd, even = head, head.next", "Split by 1-based position parity, not value parity.")
        while (even != null && next[even] != null) {
            wire(odd, next[even], "odd.next = even.next", "Link odd position node ${nodeName(odd)} to ${nodeName(next[even])}.")
            odd = next[odd]!!
            pointers["odd"] = odd
            wire(even, next[odd], "even.next = odd.next", "Link even position node ${nodeName(even)} to ${nodeName(next[odd])}.")
            even = next[even]
            point("even", even, "odd = odd.next\neven = even.next", "Advance both position chains.")
        }
        wire(odd, evenHead, "odd.next = even_head", "Attach the saved even-position chain after the odd chain.")
        pointers.clear()
        pointers["head"] = head
        show("return head", "Odd positions now precede even positions.")
        return chainText(head)
    }

    fun add(): String {
        val m = input.other.size
        // Build second list in values/next starting at index n
        val otherStart = m.takeIf { it > 0 }?.let { n }
        if (n > 0) next[n - 1] = null
        input.other.forEachIndexed { i, digit ->
            val id = values.size
            values += digit
            next[id] = if (i < m - 1) id + 1 else null
        }
        var a = head
        var b = otherStart
        var carry = 0
        next[DUMMY] = null
        var tail = DUMMY
        pointers["a"] = a
        pointers["b"] = b
        pointers["tail"] = tail
        show("dummy = tail = Node(0)\ncarry = 0", "Ones digits sit at the heads. Loop while a, b or carry remains.")
        if (a == null && b == null) {
            val id = values.size
            values += 0
            next[id] = null
            wire(tail, id, "tail.next = Node(0)", "Both lists are empty, so represent the sum as 0.")
        } else {
            while (a != null || b != null || carry != 0) {
                val da = a?.let { values[it] } ?: 0
                val db = b?.let { values[it] } ?: 0
                val total = da + db + carry
                val oldCarry = carry
                carry = total / 10
                val digit = total % 10
                val id = values.size
                values += digit
                next[id] = null
                wire(tail, id, "tail.next = Node($digit)", "$da + $db + carry $oldCarry = $total → emit $digit, carry $carry.")
                tail = id
                a = a?.let { next[it] }
                b = b?.let { next[it] }
                pointers["a"] = a
                pointers["b"] = b
                point("tail", tail, "tail = tail.next", "Advance output tail and any remaining input.")
            }
        }
        val ans = next[DUMMY]
        pointers.clear()
        pointers["head"] = ans
        show("return dummy.next", "Addition finished with carry = $carry.")
        return chainText(ans)
    }

    fun rotate(): String {
        if (head == null || next[head] == null || k == 0) {
            pointers["head"] = head
            show("return head", if (head == null) "Empty list." else "No rotation needed.")
            return chainText(head)
        }
        var len = 1
        var tail = head
        while (next[tail] != null) {
            tail = next[tail]!!
            len++
        }
        val shift = k % len
        pointers["tail"] = tail
        show("k = $k % $len  # = $shift", "Measured length $len. Effective right shift is $shift.")
        if (shift == 0) {
            show("return head", "A full multiple of $len leaves the list unchanged.")
            return chainText(head)
        }
        wire(tail, head, "tail.next = head", "Close the list into a temporary ring.")
        var newTail: Int = head
        repeat(len - shift - 1) {
            newTail = next[newTail]!!
            point("tail", newTail, "new_tail = new_tail.next", "Walk toward index ${len - shift - 1}.")
        }
        val newHead = next[newTail]
        wire(newTail, null, "new_tail.next = None", "Break the ring after ${nodeName(newTail)} to set new head ${nodeName(newHead)}.")
        pointers.clear()
        pointers["head"] = newHead
        show("return new_head", "Rotated right by $shift.")
        return chainText(newHead)
    }

    fun mergeSort(): String {
        if (head == null || next[head] == null) {
            pointers["head"] = head
            show("return head", "Lists of size 0 or 1 are already sorted.")
            return chainText(head)
        }
        pointers["head"] = head
        show("sort(head)", "Recursively split at the first middle and merge sorted halves stably.")
        fun splitAndSort(node: Int?): Int? {
            if (node == null || next[node] == null) return node
            var slow = node
            var fast = next[node]
            while (fast != null && next[fast] != null) {
                slow = next[slow]!!
                fast = next[next[fast]!!]
            }
            val mid = next[slow]
            wire(slow, null, "slow.next = None", "Split after ${nodeName(slow)} into two smaller chains.")
            val left = splitAndSort(node)
            val right = splitAndSort(mid)
            next[DUMMY] = null
            var tail = DUMMY
            var l = left
            var r = right
            while (l != null && r != null) {
                val pick = if (values[l] <= values[r]) l else r
                val side = if (pick == l) "left" else "right"
                wire(tail, pick, "tail.next = $side", "Merge ${values[pick]} from $side (left wins ties).")
                tail = pick
                if (pick == l) l = next[l] else r = next[r]
            }
            val rest = l ?: r
            wire(tail, rest, "tail.next = left or right", "Attach the remaining sorted suffix.")
            return next[DUMMY]
        }
        val ans = splitAndSort(head)
        pointers.clear()
        pointers["head"] = ans
        show("return head", "Sorted stably in O(n log n) time.")
        return chainText(ans)
    }

    fun lru(): String {
        // Track doubly-linked MRU..LRU using the existing next map for display.
        // We reuse each unique key's first node ID (or keep one node per key).
        values.clear()
        next.clear()
        val cache = linkedMapOf<Int, Int>() // insertion order = LRU -> MRU
        var evicted = 0
        var nextId = 0
        val keyToId = mutableMapOf<Int, Int>()
        pointers["MRU"] = null
        show("cache = OrderedDLL(cap=$k)", "Access keys ${input.values}. Most-recent sits at the left; evict from the right.")
        fun rebuildLinks(move: LinkMove?) {
            val mruOrder = cache.values.toList().asReversed()
            next.clear()
            mruOrder.forEachIndexed { idx, id ->
                next[id] = mruOrder.getOrNull(idx + 1)
            }
            pointers["MRU"] = mruOrder.firstOrNull()
            pointers["LRU"] = mruOrder.lastOrNull()
        }
        for (key in input.values) {
            val hit = key in cache
            if (hit) {
                val id = cache.remove(key)!!
                cache[key] = id
                rebuildLinks(null)
                show("touch($key)  # hit", "Hit key $key. Unlink and promote ${nodeName(id)} to MRU.",
                    LinkMove("MRU", id))
            } else {
                var note = "Miss key $key. Insert at MRU."
                if (cache.size == k) {
                    val oldestKey = cache.keys.first()
                    val oldestId = cache.remove(oldestKey)!!
                    evicted++
                    note = "Full (cap $k). Evict LRU key $oldestKey (${nodeName(oldestId)}), insert $key at MRU."
                }
                val id = keyToId[key] ?: nextId++.also {
                    values += key
                    keyToId[key] = it
                }
                cache[key] = id
                rebuildLinks(null)
                show("put($key)  # miss", note, LinkMove("MRU", id))
            }
        }
        val mruOrder = cache.values.toList().asReversed()
        val orderText = if (mruOrder.isEmpty()) "Empty" else mruOrder.joinToString(" → ") { values[it].toString() }
        return "$orderText • evicted $evicted"
    }
}
