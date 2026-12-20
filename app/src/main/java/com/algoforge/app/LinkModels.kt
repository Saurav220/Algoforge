package com.algoforge.app

import com.algoforge.app.LinkTopic.*

private fun LinkTopic.model(
    title: String, cue: String, assumption: String, trap: String, complexity: String,
    code: String, prompt: String, choices: List<String>, answer: Int, why: String
) = MentalModel("model.$id",title,"Linked Lists",cue,assumption,trap,complexity,
    code.trimIndent(),prompt,choices,choices[answer],why)

internal val linkModels = listOf(
    NODES.model("Node identity and next links",
        "Find the node at index i when the only starting reference is head.",
        "Indices start at zero. Node(val, next) stores data and one reference. The last link is None.",
        "A(7) and B(7) have matching values. Only a second reference to A passes the test p is A.",
        "O(min(i, n) + 1) time, O(1) extra space",
        """
        def at(head, i):
            if i < 0:
                return None
            cur = head
            for _ in range(i):
                if cur is None:
                    return None
                cur = cur.next
            return cur
        ""","p and q both point to A. After p = p.next, where does q point?",
        listOf("A.next","A","None"),1,"Rebinding a local variable leaves both the other reference and A.next intact."),

    SEARCH.model("First match by traversal",
        "Find the first occurrence in an unsorted chain. No index or length is available.",
        "The input ends at None. Maintain a cursor so the original head stays available.",
        "On a cycle with a missing target, a scan until None never terminates.",
        "O(n) time, O(1) extra space",
        """
        def find(head, value):
            cur = head
            while cur and cur.val != value:
                cur = cur.next
            return cur
        ""","On 8 → 2 → 8, how many value checks find the first 8?",
        listOf("3","2","1"),2,"The head already matches. The loop makes no hop."),

    INSERT.model("Splice into a gap",
        "Put a new node at a zero-based position, including the first or last gap.",
        "Use a dummy predecessor. Node(x, successor) saves the old outgoing link when creating a node.",
        "Setting prev.next to new before saving the successor can make new point to itself and lose the suffix.",
        "O(i) to find the gap, O(1) to splice and O(1) extra space",
        """
        def insert(head, i, value):
            if i < 0:
                raise IndexError(i)
            dummy = Node(0, head)
            prev = dummy
            new = Node(value)
            for _ in range(i):
                if prev.next is None:
                    raise IndexError(i)
                prev = prev.next
            new.next = prev.next
            prev.next = new
            return dummy.next
        ""","For a list of length 3, which insertion index appends a node?",
        listOf("3","2","4"),0,"Indices 0 through 3 are the four legal gaps. At gap 3 the old successor is None."),

    DELETE.model("Dummy head and bypass",
        "Delete one matching node, possibly the head, by changing its predecessor’s link.",
        "Check the successor before inspecting its value. A dummy gives the head a predecessor.",
        "Setting cur = cur.next moves a variable. The predecessor still leads to the original node.",
        "O(n) time, O(1) extra space",
        """
        def delete_first(head, value):
            dummy = Node(0, head)
            prev = dummy
            while prev.next and prev.next.val != value:
                prev = prev.next
            if prev.next:
                prev.next = prev.next.next
            return dummy.next
        ""","A single node matches the target. What should the function return?",
        listOf("The dummy","None","The old head"),1,"Bypassing the only node sets dummy.next to None."),

    REVERSE.model("Reverse a list in place",
        "Reverse the direction of every edge while preserving the node objects.",
        "The input is acyclic and can be mutated. prev and cur head disjoint processed and remaining chains.",
        "An array of values in reverse order loses the original identities. A link flip without a saved successor loses the suffix.",
        "O(n) time, O(1) extra space",
        """
        def reverse(head):
            prev, cur = None, head
            while cur:
                nxt = cur.next
                cur.next = prev
                prev, cur = cur, nxt
            return prev
        ""","After reversing A → B → C, what is A.next?",
        listOf("B","C","None"),2,"The original first node becomes the tail. Its first link flip pointed to None."),

    MIDDLE.model("Fast and slow middle",
        "Find the middle without counting the list and walking it twice.",
        "The chain is finite. With both runners at head, slow takes floor(n/2) steps.",
        "For two nodes this returns the second one. Split before the second half by finding the first middle instead.",
        "O(n) time, O(1) extra space",
        """
        def middle(head):
            slow = fast = head
            while fast and fast.next:
                slow = slow.next
                fast = fast.next.next
            return slow
        ""","After three full iterations from head, how many links has fast followed?",
        listOf("6","3","4"),0,"Each full iteration follows two next links with fast and one with slow."),

    NTH.model("Fixed gap from the end",
        "Remove the nth node from the end without a separate pass to measure length.",
        "Use 1 ≤ n ≤ length. Start both at a dummy, advance lead by n, then stop it on the tail.",
        "If you stop at None with the same initial gap, prev lands on the victim instead of its predecessor.",
        "O(length) time, O(1) extra space",
        """
        def remove_nth(head, n):
            if n < 1:
                raise IndexError(n)
            dummy = Node(0, head)
            prev = lead = dummy
            for _ in range(n):
                lead = lead.next
                if lead is None:
                    raise IndexError(n)
            while lead.next:
                lead = lead.next
                prev = prev.next
            prev.next = prev.next.next
            return dummy.next
        ""","With n = 1 and three nodes, where does prev stop?",
        listOf("At the tail","At the dummy","At the second node"),2,"The tail is one hop ahead of its predecessor. Skip that last node."),

    CYCLE.model("Floyd’s cycle entry",
        "Detect a loop and identify its first node without storing a visited set.",
        "Each node has one fixed successor. Test identity after moving. Inside the loop, fast gains one hop per round.",
        "A collision can occur away from the entry. Reset one pointer to head and then advance both at the same speed.",
        "O(n) time, O(1) extra space",
        """
        def cycle_entry(head):
            slow = fast = head
            while fast and fast.next:
                slow = slow.next
                fast = fast.next.next
                if slow is fast:
                    slow = head
                    while slow is not fast:
                        slow = slow.next
                        fast = fast.next
                    return slow
            return None
        ""","A single node points to itself. When is the first valid collision?",
        listOf("Before movement","After one round","Never"),1,"Both runners return to the same object on the first round. That object is also the entry."),

    MERGE.model("Stable merge by relinking",
        "Combine ordered chains into one sorted chain without copying all the data.",
        "Both inputs are sorted, acyclic and share no nodes. Take from the left on ties to make the merge stable.",
        "A shared suffix can be attached twice and create a cycle. Check for shared nodes first if disjointness is uncertain.",
        "O(m + n) time, O(1) extra space",
        """
        def merge(left, right):
            dummy = tail = Node(0)
            while left and right:
                if left.val <= right.val:
                    tail.next = left
                    left = left.next
                else:
                    tail.next = right
                    right = right.next
                tail = tail.next
            tail.next = left or right
            return dummy.next
        ""","Why is it safe to attach an untouched suffix when the other list runs out?",
        listOf("It is already sorted","All values are unique","The dummy sorts it"),0,
        "Its front is at least as large as the last attached value and its remaining nodes are already ordered."),

    INTERSECTION.model("Intersection by switching heads",
        "Find a shared tail without modifying either list or storing visited addresses.",
        "Inputs are acyclic. Switch to the opposite head at None. Both walks then cover equal total distances.",
        "Two lists built separately from [2, 3] have identical values but no shared nodes.",
        "O(m + n) time, O(1) extra space",
        """
        def intersection(a, b):
            p, q = a, b
            while p is not q:
                p = p.next if p else b
                q = q.next if q else a
            return p
        ""","What if both heads already refer to the same nonempty node?",
        listOf("Return None","Skip one hop","Return the shared head"),2,
        "The identity test succeeds before either pointer moves.")
)

// Only validated integers enter these examples. No learner-supplied code runs in the app.
internal fun linkPython(topic: LinkTopic, input: LinkInput): String {
    require(topic.issue(input)==null)
    val (a,b,k,v) = input
    val setup = """
        class Node:
            def __init__(self, val, nxt=None):
                self.val = val
                self.next = nxt

        def chain(values, tail=None):
            for x in reversed(values):
                tail = Node(x, tail)
            return tail
    """.trimIndent()
    val template = linkModels.single { it.id=="model.${topic.id}" }.template
    val fixture = buildString {
        appendLine("a = chain($a)")
        if (!topic.edits) {
            appendLine("nodes = []")
            appendLine("cur = a")
            appendLine("while cur:")
            appendLine("    nodes.append(cur)")
            appendLine("    cur = cur.next")
        }
        val join = if (k<0) "None" else "nodes[$k]"
        when (topic) {
            CYCLE -> if (k>=0) appendLine("nodes[-1].next = $join")
            INTERSECTION -> appendLine("b = chain($b, $join)")
            MERGE -> appendLine("b = chain($b)")
            else -> Unit
        }
        val call = when (topic) {
            NODES -> "at(a, $k)"
            SEARCH -> "find(a, $v)"
            INSERT -> "insert(a, $k, $v)"
            DELETE -> "delete_first(a, $v)"
            REVERSE -> "reverse(a)"
            MIDDLE -> "middle(a)"
            NTH -> "remove_nth(a, $k)"
            CYCLE -> "cycle_entry(a)"
            MERGE -> "merge(a, b)"
            INTERSECTION -> "intersection(a, b)"
        }
        appendLine("result = $call")
        if (topic.edits) {
            appendLine("values = []")
            appendLine("while result:")
            appendLine("    values.append(result.val)")
            appendLine("    result = result.next")
            append("print(values)")
        } else {
            append("print(chr(65 + nodes.index(result)) if result else None)")
        }
    }
    return "$setup\n\n$template\n\n$fixture"
}
