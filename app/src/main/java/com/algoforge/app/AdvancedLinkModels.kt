package com.algoforge.app

import com.algoforge.app.AdvancedLinkTopic.*

private fun AdvancedLinkTopic.model(
    title: String, cue: String, assumption: String, trap: String, complexity: String,
    code: String, prompt: String, choices: List<String>, answer: Int, why: String
) = MentalModel("model.$id", title, "Advanced Linked Lists", cue, assumption, trap, complexity,
    code.trimIndent(), prompt, choices, choices[answer], why)

internal val advancedLinkModels = listOf(
    SUBLIST.model("Reverse a sublist by head-insertion",
        "Reverse 1-based positions left..right inside one list in a single pass.",
        "1 ≤ left ≤ right ≤ length. Dummy anchors prev so left = 1 needs no branch.",
        "Overwriting prev.next before setting tmp.next drops the already-flipped prefix.",
        "O(n) time, O(1) extra space",
        """
        def reverse_between(head, left, right):
            dummy = Node(0, head)
            prev = dummy
            for _ in range(left - 1):
                prev = prev.next
            cur = prev.next
            for _ in range(right - left):
                tmp = cur.next
                cur.next = tmp.next
                tmp.next = prev.next
                prev.next = tmp
            return dummy.next
        ""","How many head-insertions reverse positions 3 through 6?",
        listOf("3", "4", "6"), 0, "Position 3 stays anchored as cur; positions 4, 5 and 6 each move after prev."),

    KGROUP.model("Reverse in k-groups",
        "Flip each full block of k nodes and leave a short trailing group unchanged.",
        "Probe k hops ahead before rewiring so partial blocks stay untouched.",
        "Advancing group_prev to kth instead of old_head breaks the link between blocks.",
        "O(n) time, O(1) extra space",
        """
        def reverse_k_group(head, k):
            dummy = group_prev = Node(0, head)
            while True:
                kth = group_prev
                for _ in range(k):
                    kth = kth.next
                    if not kth:
                        return dummy.next
                group_next = kth.next
                prev, cur = group_next, group_prev.next
                while cur is not group_next:
                    nxt = cur.next
                    cur.next = prev
                    prev, cur = cur, nxt
                old_head = group_prev.next
                group_prev.next = kth
                group_prev = old_head
        ""","On 1 → 2 → 3 → 4 with k = 3, what happens to node 4?",
        listOf("It moves to the front", "It stays at the end", "It is deleted"), 1,
        "Fewer than k nodes remain after 3 → 2 → 1, so node 4 is untouched."),

    PALINDROME.model("Palindrome check in O(1) space",
        "Check whether a list reads the same forwards and backwards without copying values.",
        "Stop slow at the first middle; reverse slow.next and compare both halves.",
        "Looping while left instead of while right dereferences None on odd-length lists.",
        "O(n) time, O(1) extra space",
        """
        def is_palindrome(head):
            if not head:
                return True
            slow = fast = head
            while fast.next and fast.next.next:
                slow = slow.next
                fast = fast.next.next
            prev, cur = None, slow.next
            while cur:
                nxt = cur.next
                cur.next = prev
                prev, cur = cur, nxt
            left, right = head, prev
            while right:
                if left.val != right.val:
                    return False
                left, right = left.next, right.next
            return True
        ""","On a 3-node list, how many nodes are in the reversed second half?",
        listOf("1", "2", "3"), 0, "slow stops at index 1, so slow.next holds only the single tail node."),

    REORDER.model("Reorder / fold a list",
        "Weave L0 → Ln → L1 → Ln−1 in place.",
        "Cut at the first middle (slow.next = None), reverse the second half, then stitch.",
        "Forgetting slow.next = None creates a cycle between the two halves.",
        "O(n) time, O(1) extra space",
        """
        def reorder(head):
            if not head or not head.next:
                return head
            slow = fast = head
            while fast.next and fast.next.next:
                slow = slow.next
                fast = fast.next.next
            prev, cur = None, slow.next
            slow.next = None
            while cur:
                nxt = cur.next
                cur.next = prev
                prev, cur = cur, nxt
            a, b = head, prev
            while b:
                t1, t2 = a.next, b.next
                a.next, b.next = b, t1
                a, b = t1, t2
            return head
        ""","Which step stops the folded list from looping forever?",
        listOf("Setting slow.next = None", "Sorting the second half", "Using a second dummy node"), 0,
        "Cutting the link between the two halves keeps both ends terminated cleanly at None."),

    PARTITION.model("Stable partition around a pivot",
        "Move values < x before values ≥ x while keeping relative order in both groups.",
        "Build low and high chains with dummy heads and relink original nodes.",
        "Omitting high.next = None can leave a stale edge pointing back into low, forming a cycle.",
        "O(n) time, O(1) extra space",
        """
        def partition(head, x):
            lo_d = lo = Node(0)
            hi_d = hi = Node(0)
            cur = head
            while cur:
                if cur.val < x:
                    lo.next = cur
                    lo = lo.next
                else:
                    hi.next = cur
                    hi = hi.next
                cur = cur.next
            hi.next = None
            lo.next = hi_d.next
            return lo_d.next
        ""","Which chain receives a node whose value equals the pivot x?",
        listOf("low", "high", "It is dropped"), 1, "Only values strictly less than x go to low."),

    ODDEVEN.model("Odd-even position grouping",
        "Group nodes at positions 1, 3, 5… before positions 2, 4, 6… in place.",
        "Split by position index parity, never by node value parity.",
        "Attaching odd.next = even instead of even_head loses every even node except the tail.",
        "O(n) time, O(1) extra space",
        """
        def odd_even(head):
            if not head or not head.next:
                return head
            odd, even = head, head.next
            even_head = even
            while even and even.next:
                odd.next = even.next
                odd = odd.next
                even.next = odd.next
                even = even.next
            odd.next = even_head
            return head
        ""","On 10 → 20 → 30 → 40, what is the third node after odd-even grouping?",
        listOf("20", "30", "40"), 0, "Odd positions 10 → 30 precede even positions 20 → 40."),

    ADD.model("Add reverse-digit lists",
        "Sum two non-negative numbers stored ones-place-first.",
        "Keep looping while a or b or carry is truthy; treat a missing node as 0.",
        "Dropping carry from the loop guard loses the final 1 in 99 + 1.",
        "O(max(m, n)) time, O(max(m, n)) output space",
        """
        def add_numbers(a, b):
            if not a and not b:
                return Node(0)
            dummy = tail = Node(0)
            carry = 0
            while a or b or carry:
                total = (a.val if a else 0) + (b.val if b else 0) + carry
                carry, digit = divmod(total, 10)
                tail.next = Node(digit)
                tail = tail.next
                a = a.next if a else None
                b = b.next if b else None
            return dummy.next
        ""","When adding 9 → 9 and 1, how many output nodes are created?",
        listOf("2", "3", "4"), 1, "99 + 1 = 100, producing 0 → 0 → 1."),

    ROTATE.model("Rotate list right by k % n",
        "Shift a chain right by k positions in one pass after measuring its length.",
        "Reduce k modulo n; close tail.next = head and break at index n − k − 1.",
        "Skipping k %= n either walks past None or repeats wasted full rotations.",
        "O(n) time, O(1) extra space",
        """
        def rotate_right(head, k):
            if not head or not head.next or k == 0:
                return head
            n, tail = 1, head
            while tail.next:
                tail = tail.next
                n += 1
            k %= n
            if k == 0:
                return head
            tail.next = head
            new_tail = head
            for _ in range(n - k - 1):
                new_tail = new_tail.next
            new_head = new_tail.next
            new_tail.next = None
            return new_head
        ""","For length 4 and k = 8, how many links are rewired?",
        listOf("0", "4", "8"), 0, "8 % 4 == 0, so return head immediately."),

    SORT.model("Top-down merge sort",
        "Sort a linked list in O(n log n) without array indexing.",
        "Start fast at head.next so a 2-node list splits 1/1; merge with <= for stability.",
        "Splitting a 2-node list into 2/0 causes infinite recursion.",
        "O(n log n) time, O(log n) call stack",
        """
        def sort_list(head):
            if not head or not head.next:
                return head
            slow, fast = head, head.next
            while fast and fast.next:
                slow = slow.next
                fast = fast.next.next
            mid = slow.next
            slow.next = None
            left = sort_list(head)
            right = sort_list(mid)
            dummy = tail = Node(0)
            while left and right:
                if left.val <= right.val:
                    tail.next, left = left, left.next
                else:
                    tail.next, right = right, right.next
                tail = tail.next
            tail.next = left or right
            return dummy.next
        ""","Why initialize fast = head.next instead of fast = head?",
        listOf("To split 2 nodes into 1 and 1", "To skip negative numbers", "To run in O(n) time"), 0,
        "Landing slow on the first middle guarantees every recursive subproblem shrinks strictly."),

    LRU.model("Doubly-linked list & LRU cache",
        "Maintain recency order with O(1) lookup, promotion and eviction.",
        "Map keys to doubly-linked nodes bounded by permanent head and tail sentinels.",
        "Evicting on a hit or forgetting to move a hit to MRU evicts the wrong key.",
        "O(1) time per access, O(capacity) space",
        """
        class DNode:
            def __init__(self, key, prev=None, nxt=None):
                self.key, self.prev, self.next = key, prev, nxt

        def run_lru(keys, cap):
            head, tail = DNode(0), DNode(0)
            head.next, tail.prev = tail, head
            nodes, evicted = {}, 0
            def unlink(node):
                node.prev.next = node.next
                node.next.prev = node.prev
            def front(node):
                node.next, node.prev = head.next, head
                head.next.prev = node
                head.next = node
            for k in keys:
                if k in nodes:
                    unlink(nodes[k])
                    front(nodes[k])
                else:
                    if len(nodes) == cap:
                        old = tail.prev
                        unlink(old)
                        del nodes[old.key]
                        evicted += 1
                    n = DNode(k)
                    nodes[k] = n
                    front(n)
            out, cur = [], head.next
            while cur is not tail:
                out.append(cur.key)
                cur = cur.next
            return out, evicted
        ""","Which end holds the entry evicted next when the cache is full?",
        listOf("head.next (MRU)", "tail.prev (LRU)", "The middle node"), 1,
        "New and touched keys move to head.next, leaving the least recent key at tail.prev.")
)

internal fun advancedLinkPython(topic: AdvancedLinkTopic, input: LinkInput): String {
    require(topic.issue(input) == null)
    val (a, b, k, v) = input
    val setup = """
        class Node:
            def __init__(self, val, nxt=None):
                self.val = val
                self.next = nxt

        def chain(values):
            tail = None
            for x in reversed(values):
                tail = Node(x, tail)
            return tail

        def show(head):
            out = []
            while head:
                out.append(str(head.val))
                head = head.next
            return " → ".join(out) if out else "Empty list"
    """.trimIndent()
    val template = advancedLinkModels.single { it.id == "model.${topic.id}" }.template
    val call = when (topic) {
        SUBLIST -> "print(show(reverse_between(chain($a), $k, $v)))"
        KGROUP -> "print(show(reverse_k_group(chain($a), $k)))"
        PALINDROME -> "print(is_palindrome(chain($a)))"
        REORDER -> "print(show(reorder(chain($a))))"
        PARTITION -> "print(show(partition(chain($a), $v)))"
        ODDEVEN -> "print(show(odd_even(chain($a))))"
        ADD -> "print(show(add_numbers(chain($a), chain($b))))"
        ROTATE -> "print(show(rotate_right(chain($a), $k)))"
        SORT -> "print(show(sort_list(chain($a))))"
        LRU -> "order, ev = run_lru($a, $k)\nprint((' → '.join(map(str, order)) if order else 'Empty') + f' • evicted {ev}')"
    }
    return if (topic == LRU) "$template\n\n$call" else "$setup\n\n$template\n\n$call"
}
