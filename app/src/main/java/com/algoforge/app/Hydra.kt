package com.algoforge.app

import com.algoforge.app.LinkTopic.*
import kotlin.random.Random

// Stage and run are persisted. Keep the deck deterministic across restarts.
internal fun hydraBattle(run: Int): List<Challenge> {
    val rng = Random(run)
    fun ask(phase: String, topic: LinkTopic, prompt: String, code: String, why: String,
            answer: String, vararg distractors: String) =
        Challenge(phase,topic.id,prompt,code,answer,(listOf(answer)+distractors).shuffled(rng),why,distractors.isEmpty())

    val x = rng.nextInt(1,10)
    val y = x+2
    val first = if (run%2==0) {
        ask("Identity",NODES,"Two nodes hold the same number. What prints?",
            "a = Node($x)\nb = Node($x)\nprint(a is b)",
            "Each call creates a separate node. Python’s is operator compares references.",
            "False","True","$x")
    } else {
        ask("Find",SEARCH,"Which node does cur reach when the loop stops?",
            "# A($x) → B($y) → C($y)\ncur = A\nwhile cur and cur.val != $y:\n    cur = cur.next",
            "Stop as soon as the first match appears. B already holds $y.","B","C","None")
    }
    val edit = if ((run/2)%2==0) {
        ask("Splice",INSERT,"Which line inserts new after prev without losing the suffix?",
            "# prev($x) → tail($y)\nnew = Node(${x+1})\n___\nprev.next = new",
            "Save prev’s old successor in new.next before redirecting prev.next.",
            "new.next = prev.next","new.next = prev","prev.next = new")
    } else {
        ask("Bypass",DELETE,"How do you remove just the first $y?",
            "# A($x) → B($y) → C($y)\nprev = A",
            "Replace the incoming link to B with the link to C. Rebinding prev cannot do that.",
            "prev.next = prev.next.next","prev = prev.next","prev.next = None")
    }
    val debug = if ((run/4)%2==0) {
        ask("Debug",CYCLE,"Which condition proves a cycle after the two runners move?",
            "while fast and fast.next:\n    slow = slow.next\n    fast = fast.next.next\n    if ___:\n        return True",
            "Two distinct nodes can have equal values. The runners must reach the very same object.",
            "slow is fast","slow.val == fast.val","slow is not None")
    } else {
        ask("Debug",MERGE,"Which update keeps the merge moving without skipping an input node?",
            "# left: $x → $y, right: $x → ${y+1}\nif left.val <= right.val:\n    tail.next = left\n    ___",
            "A tie goes to the left input. Advance the side you attached and leave right available.",
            "left = left.next","right = right.next","left = right")
    }
    val row = if (run==0) listOf(8,4,1,6) else (1..9).shuffled(rng).take(rng.nextInt(3,7))
    val chain = row.joinToString(" → ")
    val code = if (run%3==0) {
        ask("Rebuild",REVERSE,"Type the saved variable name that keeps the reversal moving forward.",
            "nxt = cur.next\ncur.next = prev\nprev = cur\ncur = ___",
            "cur.next now points backwards. The variable nxt saved the original successor.","nxt")
    } else {
        ask("Trace",MIDDLE,"Enter slow’s value when the loop ends.",
            "# $chain\nslow = fast = head\nwhile fast and fast.next:\n    slow = slow.next\n    fast = fast.next.next",
            "There are ${row.size/2} double hops. slow finishes at zero-based index ${row.size/2}.",
            row[row.size/2].toString())
    }
    val final = if (run%2==0) {
        val rank = if (run==0) 3 else rng.nextInt(1,row.size+1)
        ask("Adapt",NTH,"Remove node n from the end, counting the tail as 1. Enter the value removed.",
            "# $chain → None\nn = $rank",
            "The target is at index ${row.size} − $rank = ${row.size-rank} from the front.",
            row[row.size-rank].toString())
    } else {
        val shared = row.first()
        ask("Adapt",INTERSECTION,"Enter the value of the first shared node. Letters identify objects.",
            "# A($x) → B($y) → C($shared) → D(${row.last()})\n# E($y) → C($shared) → D(${row.last()})",
            "B and E have equal data but different identities. The two walks first meet at C.",
            shared.toString())
    }
    return listOf(first,edit,debug,code,final)
}
