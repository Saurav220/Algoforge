package com.algoforge.app

import com.algoforge.app.AdvancedLinkTopic.*

private val advancedLinkPrompts = listOf(
    Prompt(SUBLIST, "Reverse only pages 3 through 7 of a book chapter without touching the surrounding pages.",
        "Anchor a dummy predecessor before page 3 and pull each following page to the front via head-insertion.",
        listOf(SUBLIST, KGROUP, REORDER)),
    Prompt(KGROUP, "Flip every complete batch of four packets. Leave a final batch of two packets in arrival order.",
        "Probe k steps ahead before reversing each batch so any short remainder stays untouched.",
        listOf(KGROUP, SUBLIST, ROTATE)),
    Prompt(PALINDROME, "Verify that a one-way sequence reads identically forwards and backwards using constant extra memory.",
        "Find the first middle, reverse the second half in place and compare corresponding nodes.",
        listOf(PALINDROME, REORDER, SORT)),
    Prompt(REORDER, "Interleave the first item with the last, the second with the second-last, until the list folds onto itself.",
        "Split at the first middle, cut slow.next = None, reverse the second half and stitch nodes alternately.",
        listOf(REORDER, ODDEVEN, PALINDROME)),
    Prompt(PARTITION, "Move every priority below 5 ahead of priority 5 or higher while preserving each group’s original order.",
        "Append to two dummy chains, close the high tail with None and connect low to high.",
        listOf(PARTITION, SORT, ODDEVEN)),
    Prompt(ODDEVEN, "Place all 1st, 3rd, 5th entries before all 2nd, 4th, 6th entries regardless of their stored numbers.",
        "Split by position parity with odd and even runners, saving even_head to attach at the end.",
        listOf(ODDEVEN, PARTITION, REORDER)),
    Prompt(ADD, "Sum two arbitrary-length integers whose digits sit in reverse order starting with the ones place.",
        "Walk both lists while a or b or carry remains, emitting divmod(total, 10) at each step.",
        listOf(ADD, ROTATE, SUBLIST)),
    Prompt(ROTATE, "Shift every car in a linked train right by 100 steps on a train with only 6 cars.",
        "Reduce k modulo n, close the tail to head and break the ring right after index n − k − 1.",
        listOf(ROTATE, KGROUP, SUBLIST)),
    Prompt(SORT, "Sort a linked list of arbitrary integers in worst-case O(n log n) without copying into an array.",
        "Split at the first middle (fast = head.next), recursively sort both halves and merge stably with <=.",
        listOf(SORT, PARTITION, REORDER)),
    Prompt(LRU, "Evict the least recently accessed item in O(1) whenever a fixed-capacity cache overflows.",
        "Pair a key-to-node hash map with a sentinel-bounded doubly-linked list to promote and evict in O(1).",
        listOf(LRU, ROTATE, ADD))
)

internal fun advancedLinkSprint(round: Int) = practiceDeck(advancedLinkPrompts, round)
