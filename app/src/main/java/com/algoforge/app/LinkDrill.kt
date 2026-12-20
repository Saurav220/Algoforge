package com.algoforge.app

import com.algoforge.app.LinkTopic.*

private val linkedPrompts = listOf(
    Prompt(NODES,"Two boxes display the same number. Determine whether changing one box would change the other.",
        "Compare references with is. Matching values alone cannot tell you whether you have two names for one object.",
        listOf(NODES,SEARCH,MIDDLE)),
    Prompt(SEARCH,"A playlist contains duplicate titles. Stop at the earliest song named Dawn without rearranging the queue.",
        "Walk from the front, test each title and stop at the first match. The labels need not be unique.",
        listOf(SEARCH,INTERSECTION,NODES)),
    Prompt(INSERT,"You have the current stop. Place a new stop immediately after it without losing the remaining route.",
        "Give the new stop the old successor first. Then update the link from the current stop.",
        listOf(INSERT,MERGE,DELETE)),
    Prompt(DELETE,"Drop the first expired ticket from a queue. The front ticket might be expired.",
        "A dummy predecessor lets you bypass the match in exactly the same way at the head and in the interior.",
        listOf(DELETE,NTH,SEARCH)),
    Prompt(REVERSE,"Return the same train cars in opposite order. You can only change couplings and keep a few references.",
        "Save the next car before flipping its incoming direction. Grow the reversed prefix one car at a time.",
        listOf(REVERSE,MERGE,MIDDLE)),
    Prompt(MIDDLE,"Find the start of the second half of an even chain in a single pass. Its length is unknown.",
        "Start both runners at the head. When the double-speed runner reaches None, the other is on the second middle.",
        listOf(MIDDLE,NTH,CYCLE)),
    Prompt(NTH,"Remove the third most recent event from an oldest-first log. You have no length or backward links.",
        "Keep a three-link gap from a dummy predecessor. Stop the leader at the last event, then bypass the successor.",
        listOf(NTH,MIDDLE,DELETE)),
    Prompt(CYCLE,"Following a single sequence of redirects may repeat forever. Locate the first repeated page in constant space.",
        "Let two speeds meet. Reset one runner to the start and take equal steps until they meet at the loop entry.",
        listOf(CYCLE,INTERSECTION,SEARCH)),
    Prompt(MERGE,"Turn two separate queues, each ordered by time, into one ordered queue using the original entries.",
        "Compare the two fronts. Attach the earlier one and advance that side, then link the remaining suffix.",
        listOf(MERGE,INSERT,INTERSECTION)),
    Prompt(INTERSECTION,"Two finite routes of different lengths share a final section. Locate the first common physical stop without extra storage.",
        "Switch routes at the end to equalize the distances. Compare stop identities because names may repeat.",
        listOf(INTERSECTION,CYCLE,MIDDLE))
)

internal fun linkSprint(round: Int) = practiceDeck(linkedPrompts,round)
