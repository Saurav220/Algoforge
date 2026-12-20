package com.algoforge.app

import com.algoforge.app.LinkTopic.*

internal data class LinkInput(
    val values: List<Int>,
    val other: List<Int> = emptyList(),
    val k: Int = 0,
    val value: Int = 0
)

internal enum class LinkTopic(
    override val id: String, override val tile: String, val sample: LinkInput, val trap: LinkInput,
    val edits: Boolean = false
) : PracticeTopic {
    NODES("linked.nodes","Node identity", LinkInput(listOf(4,9,4),k=2),LinkInput(listOf(8),k=1)),
    SEARCH("linked.search","First match", LinkInput(listOf(5,8,8,2),value=8),LinkInput(listOf(5,8,8),value=2)),
    INSERT("linked.insert","Insert",LinkInput(listOf(2,6,8),k=1,value=4),LinkInput(emptyList(),value=5),true),
    DELETE("linked.delete","Delete",LinkInput(listOf(6,2,2,7),value=2),LinkInput(listOf(5,2),value=5),true),
    REVERSE("linked.reverse","Reverse",LinkInput(listOf(3,7,1,9)),LinkInput(listOf(4,4,4)),true),
    MIDDLE("linked.middle","Middle",LinkInput(listOf(2,4,6,8)),LinkInput(listOf(2,4,6,8,9))),
    NTH("linked.nth","Nth from end",LinkInput(listOf(3,1,4,5),k=2),LinkInput(listOf(3,1,4),k=3),true),
    CYCLE("linked.cycle","Cycle entry",LinkInput(listOf(2,7,3,5),k=1),LinkInput(listOf(7),k=0)),
    MERGE("linked.merge","Merge sorted",LinkInput(listOf(1,4),listOf(2,4,7)),LinkInput(emptyList(),listOf(-3,1)),true),
    INTERSECTION("linked.intersection","Intersection",LinkInput(listOf(4,6,9),listOf(3,8),k=1),
        LinkInput(listOf(6,9),listOf(6,9),k=-1));

    val hasOther get() = this==MERGE || this==INTERSECTION
    val hasValue get() = this==INSERT || this==SEARCH || this==DELETE
    val parameter get() = when (this) {
        NODES,INSERT -> "Index"
        NTH -> "n"
        CYCLE -> "Tail to"
        INTERSECTION -> "Join at"
        else -> null
    }

    fun issue(input: LinkInput): String? {
        val (a,b,k,v) = input
        fun sorted(row: List<Int>) = row.zipWithNext().all { (x,y) -> x<=y }
        return when {
            a.size>8 || b.size>8 || (a+b+v).any { it !in -99..99 } -> "Use up to 8 nodes per list with values from −99 to 99."
            !hasOther && b.isNotEmpty() -> "Use a single list."
            this==NODES && k !in 0..8 -> "Choose an index from 0 to 8."
            this==INSERT && k !in 0..a.size -> "Choose a gap from 0 to ${a.size}."
            this==NTH && k !in 1..a.size -> if (a.isEmpty()) "Add a node first." else "Choose n from 1 to ${a.size}."
            (this==CYCLE || this==INTERSECTION) && k !in -1 until a.size -> "Select an existing node or None."
            this==MERGE && (!sorted(a) || !sorted(b)) -> "Sort each list from low to high before merging. Ties are fine."
            else -> null
        }
    }

    companion object { val byId = entries.associateBy { it.id } }
}

internal fun parseNodes(raw: String): List<Int>? {
    if (raw.isBlank()) return emptyList()
    val parts = raw.split(',')
    if (parts.size>8) return null
    return parts.map { part -> part.trim().toIntOrNull()?.takeIf { it in -99..99 } ?: return null }
}

internal const val DUMMY = -1
internal fun nodeName(id: Int?): String = when (id) {
    null -> "None"
    DUMMY -> "S"
    else -> ('A'+id).toString()
}

internal data class LinkMove(val name: String, val target: Int?)
internal data class LinkFrame(
    val next: Map<Int,Int?>, val pointers: Map<String,Int?>,
    val code: String, val note: String, val move: LinkMove?
) {
    // Start at roots, then visit any closed loop. A row ends with a destination
    // label when the next node is shared, starts a loop or wraps to another row.
    fun rows(capacity: Int): List<List<Int>> {
        val roots = next.keys.filterNot { it in next.values }.sorted()
        val seen = mutableSetOf<Int>()
        return buildList {
            for (start in roots+next.keys) {
                val path = mutableListOf<Int>()
                var cur: Int? = start
                while (cur!=null && seen.add(cur)) {
                    path += cur
                    cur = next[cur]
                }
                addAll(path.chunked(capacity))
            }
        }
    }
}

internal data class LinkTrace(val values: List<Int>, val steps: List<LinkFrame>, val answer: Int?) {
    fun result(topic: LinkTopic): String {
        if (!topic.edits) return if (answer==null) "None" else "Node ${nodeName(answer)}   •   value ${values[answer]}"
        val nodes = generateSequence(answer) { steps.last().next[it] }.take(values.size).toList()
        return if (nodes.isEmpty()) "Empty list" else nodes.joinToString(" → ") { values[it].toString() }
    }
}

internal fun linkTrace(topic: LinkTopic, input: LinkInput): LinkTrace {
    require(topic.issue(input)==null) { topic.issue(input).orEmpty() }
    return LinkWalk(topic,input).run()
}

// Labels are permanent object identities. Only edges and local variables change.
// Each snapshot owns its maps so reverse playback never has to undo a write.
private class LinkWalk(val topic: LinkTopic, val input: LinkInput) {
    val n = input.values.size
    val values = input.values + if (topic==INSERT) listOf(input.value) else input.other
    val head = 0.takeIf { n>0 }
    val other = n.takeIf { input.other.isNotEmpty() }
    val k = input.k
    val value = input.value
    val next = values.indices.associateWith<Int,Int?> { i ->
        (i+1).takeIf { it!=n && it<values.size }
    }.toMutableMap()
    val pointers = linkedMapOf<String,Int?>()
    val steps = mutableListOf<LinkFrame>()

    fun show(code: String, note: String, move: LinkMove?=null) {
        steps += LinkFrame(next.toMap(),pointers.toMap(),code,note,move)
    }

    fun point(name: String, to: Int?, code: String, note: String) {
        pointers[name] = to
        show(code,note,LinkMove(name,to))
    }

    fun wire(from: Int, to: Int?, code: String, note: String) {
        next[from] = to
        show(code,note,LinkMove("${nodeName(from)}.next",to))
    }

    fun run(): LinkTrace {
        val answer = when (topic) {
            NODES, SEARCH -> scan()
            INSERT, DELETE, NTH -> splice()
            REVERSE -> reverse()
            MIDDLE, CYCLE -> runners()
            MERGE -> merge()
            INTERSECTION -> intersection()
        }
        return LinkTrace(values,steps,answer)
    }

    fun scan(): Int? {
        var cur = head
        var index = 0
        pointers["head"] = head
        pointers["cur"] = head
        val byIndex = topic==NODES
        show("cur = head", if (byIndex) "Find index $k. Letters are node identities. Numbers are values. Head starts at index 0."
            else "Find the first $value. Walk with cur so head stays in place.")
        while (cur!=null && if (byIndex) index<k else values[cur]!=value) {
            val old = cur
            cur = next[old]
            index++
            point("cur",cur,"cur = cur.next",if (byIndex) "Follow one link. Hops so far: $index."
                else "${nodeName(old)} holds ${values[old]}, so move on.")
        }
        show("return cur",when {
            cur==null -> "The chain ended before a match. Return None."
            byIndex -> "$index hops reached ${nodeName(cur)}. The value alone cannot identify a node."
            else -> "Stop at the first $value, even if the value occurs again."
        })
        return cur
    }

    fun splice(): Int? {
        var prev = DUMMY
        next[DUMMY] = head
        pointers["prev"] = prev
        if (topic==INSERT) pointers["new"] = n
        if (topic==NTH) pointers["lead"] = prev
        val objective = when (topic) {
            INSERT -> "Insert $value at index $k."
            DELETE -> "Remove the first $value."
            else -> "Remove node $k from the end, counting from 1."
        }
        val setup = when (topic) {
            INSERT -> "prev = dummy\nnew = Node($value)"
            NTH -> "prev = lead = dummy"
            else -> "prev = dummy"
        }
        show("dummy = Node(0, head)\n$setup","$objective S is a temporary node before the head.")
        if (topic==NTH) {
            var lead = DUMMY
            repeat(k) { i ->
                lead = next.getValue(lead)!!
                point("lead",lead,"lead = lead.next","Open the gap. ${i+1} of $k hops complete.")
            }
            while (next[lead]!=null) {
                lead = next.getValue(lead)!!
                prev = next.getValue(prev)!!
                pointers["lead"] = lead
                point("prev",prev,"lead = lead.next\nprev = prev.next","Both advance. The gap stays at $k.")
            }
        } else {
            var i = 0
            while (next[prev]!=null && if (topic==INSERT) i<k else values[next.getValue(prev)!!]!=value) {
                prev = next.getValue(prev)!!
                point("prev",prev,"prev = prev.next",if (topic==INSERT) "Move past index $i toward gap $k."
                    else "${values[prev]} differs from $value. Check the next candidate.")
                i++
            }
        }
        val old = next[prev]
        if (topic==INSERT) {
            wire(n,old,"new.next = prev.next","Save the old successor on the new node before changing the incoming link.")
            wire(prev,n,"prev.next = new","Connect ${nodeName(prev)} to ${nodeName(n)}. The rest is still reachable.")
        } else if (old!=null) {
            wire(prev,next[old],"prev.next = prev.next.next",
                "Bypass ${nodeName(old)}. It is no longer reachable from S. Its own next field did not change.")
        } else show("# no match","No $value was found. Leave every link alone.")
        val result = next[DUMMY]
        pointers.clear()
        pointers["head"] = result
        show("return dummy.next","Start after S. The first real node is ${nodeName(result)}.")
        return result
    }

    fun reverse(): Int? {
        var prev: Int? = null
        var cur = head
        pointers["prev"] = prev
        pointers["cur"] = cur
        show("prev, cur = None, head","The reversed prefix starts empty. Keep the rest reachable before flipping a link.")
        while (cur!=null) {
            val nxt = next[cur]
            point("nxt",nxt,"nxt = cur.next","Save ${nodeName(nxt)} so the unprocessed suffix stays within reach.")
            wire(cur,prev,"cur.next = prev","Point ${nodeName(cur)} back to ${nodeName(prev)}. The saved nxt still holds the way forward.")
            prev = cur
            cur = nxt
            pointers["prev"] = prev
            point("cur",cur,"prev, cur = cur, nxt","The reversed prefix begins at ${nodeName(prev)}. Resume from nxt.")
        }
        show("return prev","The suffix is empty. prev is the new head.")
        return prev
    }

    fun runners(): Int? {
        val cycle = topic==CYCLE
        if (cycle && n>0) next[n-1] = k.takeIf { it>=0 }
        var slow = head
        var fast = head
        pointers["slow"] = slow
        pointers["fast"] = fast
        show("slow = fast = head",if (cycle) "Compare identities only after moving. A repeated value alone proves nothing."
            else "Find the second middle on ties. slow takes one hop for every two by fast.")
        while (fast!=null && next[fast]!=null) {
            slow = next[slow]
            fast = next[next[fast]]
            pointers["fast"] = fast
            point("slow",slow,"slow = slow.next\nfast = fast.next.next",
                if (cycle && slow==fast) "They meet at ${nodeName(slow)}. This proves a loop. The entry may be elsewhere."
                else "One hop for slow, two for fast. Check the next pair of links before continuing.")
            if (cycle && slow==fast) {
                slow = head
                point("slow",slow,"slow = head","Reset slow to the head. Leave fast at the meeting point.")
                while (slow!=fast) {
                    slow = next[slow]
                    fast = next[fast]
                    pointers["fast"] = fast
                    point("slow",slow,"slow = slow.next\nfast = fast.next","Now take one hop each. The next meeting marks the entry.")
                }
                show("return slow","Both point to ${nodeName(slow)}, the first node in the cycle.")
                return slow
            }
        }
        if (cycle) {
            show("return None","fast reached an end. No cycle is reachable.")
            return null
        }
        show("return slow",if (n==0) "An empty list has no middle." else "fast cannot take two more hops. slow is at index ${n/2}.")
        return slow
    }

    fun merge(): Int? {
        next[DUMMY] = null
        var left = head
        var right = other
        var tail = DUMMY
        pointers["left"] = left
        pointers["right"] = right
        pointers["tail"] = tail
        show("dummy = tail = Node(0)","Build after S. The sorted prefix ends at tail. Prefer left on ties.")
        while (left!=null && right!=null) {
            val a = values[left]
            val b = values[right]
            val takeLeft = a<=b
            val pick = if (takeLeft) left else right
            val side = if (takeLeft) "left" else "right"
            wire(tail,pick,"tail.next = $side",if (a==b) "Tie at $a. Attach the left node first."
                else "Compare $a and $b. Attach the smaller front node.")
            if (takeLeft) left = next[pick] else right = next[pick]
            tail = pick
            pointers[side] = next[pick]
            point("tail",tail,"$side = $side.next\ntail = tail.next","Advance only $side and the output tail. Links beyond tail are still unprocessed.")
        }
        wire(tail,left ?: right,"tail.next = left or right","One input is empty. Attach the entire remaining chain in one write.")
        pointers.clear()
        pointers["head"] = next[DUMMY]
        show("return dummy.next","Skip the dummy. Every original node appears once.")
        return next[DUMMY]
    }

    fun intersection(): Int? {
        val join = k.takeIf { it>=0 }
        if (other!=null) next[values.lastIndex] = join
        val b = other ?: join
        var p = head
        var q = b
        pointers["a"] = head
        pointers["b"] = b
        pointers["p"] = p
        pointers["q"] = q
        show("p, q = a, b","Look for the first shared object. Each pointer switches to the other head after reaching None.")
        while (p!=q) {
            val switch = p==null || q==null
            p = if (p==null) b else next[p]
            q = if (q==null) head else next[q]
            pointers["q"] = q
            point("p",p,"p = p.next if p else b\nq = q.next if q else a",
                if (switch) "Switch at None. Walking both paths cancels the difference in prefix lengths."
                else "Follow one link each. Compare the letters, even when the values match.")
        }
        show("return p",if (p==null) "Both walks ended together without sharing a node."
            else "Both pointers name ${nodeName(p)}. From here the tail is shared.")
        return p
    }
}
