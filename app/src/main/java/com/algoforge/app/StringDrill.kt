package com.algoforge.app

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.algoforge.app.AdvancedTopic.*
import kotlin.random.Random

internal interface PracticeTopic {
    val id: String
    val tile: String
}

internal data class Prompt<T : PracticeTopic>(
    val topic: T,
    val prompt: String,
    val reason: String,
    val choices: List<T>
)

private val prompts = listOf(
    Prompt(BORDERS, "For each word ending at position i, find the longest shorter prefix that is also its suffix.",
        "The endpoint is fixed. π[i] stores the border length ending there. Z[i] would describe a match starting there.",
        listOf(BORDERS,Z,PERIOD)),
    Prompt(KMP, "A log arrives one character at a time. Find every exact match, even across chunks, with worst-case linear time and only pattern-sized storage.",
        "Keep a prefix table and one match length between chunks. A mismatch never requires the old text.",
        listOf(KMP,RABIN,Z_MATCH)),
    Prompt(PERIOD, "A signal might be a shorter block sent several times. Find the shortest block with no partial copy left over.",
        "Subtract the final border length from the signal length. A complete tiling needs a shorter width that divides the length.",
        listOf(PERIOD,REPLACE,EXACT)),
    Prompt(Z, "At every starting position, report how many characters agree with the beginning of the same word.",
        "Each answer starts at the queried index. Reuse comparisons inside the rightmost matching box.",
        listOf(Z,BORDERS,ROLL)),
    Prompt(Z_MATCH, "A joined sequence contains a pattern, a separator and the full text. Which search uses prefix lengths starting at each text position?",
        "Look for a full Z value in the text region, then subtract the pattern length and one separator.",
        listOf(Z_MATCH,KMP,RABIN)),
    Prompt(ROLL, "Produce a numeric fingerprint for every six-letter block. The next block drops one character and gains one.",
        "Subtract the outgoing contribution, multiply by the base and add the new letter. No pattern verification is needed just to produce numbers.",
        listOf(ROLL,RABIN,COVER)),
    Prompt(RABIN, "You already have a numeric fingerprint for each block. Report exact matches even if unrelated blocks share a fingerprint.",
        "Filter by fingerprint, then verify letters for every candidate. Equal numbers alone can give false hits.",
        listOf(RABIN,ROLL,EXACT)),
    Prompt(COVER, "A note needs two a characters and one b in any order. Find the shortest continuous section that supplies them.",
        "Track missing copies. As soon as the section is valid, shrink it until one required copy leaves.",
        listOf(COVER,EXACT,REPLACE)),
    Prompt(EXACT, "Count every substring containing precisely three different symbols. Equal text at two positions counts twice.",
        "For each right edge, subtract starts with at most two symbols from starts with at most three.",
        listOf(EXACT,COVER,PERIOD)),
    Prompt(REPLACE, "A row of lamps can be recolored at two positions. Find the longest run that can be made one color.",
        "Keep the most common color. The other positions must fit within the budget of two.",
        listOf(REPLACE,COVER,EXACT))
)

// Each consecutive pair of rounds draws from a single shuffled deck.
internal fun patternSprint(round: Int) = practiceDeck(prompts,round)

internal fun <T : PracticeTopic> practiceDeck(prompts: List<Prompt<T>>, round: Int): List<Prompt<T>> {
    val shuffled = prompts.shuffled(Random(round/2))
    val rng = Random(round)
    return shuffled.drop((round%2)*5).take(5).map { it.copy(choices=it.choices.shuffled(rng)) }
}

@Composable
internal fun <T : PracticeTopic> PatternDrill(
    track: String, backLabel: String, questions: (Int) -> List<Prompt<T>>,
    exit: () -> Unit, practise: (String) -> Unit
) {
    var round by rememberSaveable { mutableIntStateOf(Random.nextInt(500000)*2) }
    val deck = remember(round) { questions(round) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var answers by rememberSaveable { mutableStateOf("") }
    val missed = deck.take(answers.length).filterIndexed { i,q -> q.choices[answers[i].digitToInt()]!=q.topic }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=exit) { Icon(Icons.Default.Close,"Close drill") }
        Label("$track   /   PRACTICE")
    }
    Heading("Spot the pattern",24)
    ForgeProgressBar(answers.length.toFloat()/deck.size,color=colors.secondary)
    if (index==deck.size) {
        Panel(accent=colors.tertiary) {
            Label("ROUND COMPLETE",colors.tertiary)
            Heading("${deck.size-missed.size} of ${deck.size} correct")
            if (missed.isEmpty()) Body("You found all five. Try a fresh mix to test the other patterns.")
            else {
                Body("Revisit these examples to practise the patterns you missed.")
                missed.forEach { q -> SecondaryAction("Open ${q.topic.tile}") { practise(q.topic.id) } }
            }
        }
        Action("Another five") {
            round++
            index=0
            answers=""
        }
        SecondaryAction(backLabel,action=exit)
        return
    }
    val q = deck[index]
    Panel(accent=colors.secondary) {
        Label("QUESTION ${index+1} OF ${deck.size}")
        Heading(q.prompt,19)
        if (answers.length==index) {
            q.choices.forEachIndexed { n,option ->
                ChoiceButton(option.tile,('A'+n).toString()) {
                    if (answers.length==index) answers+=n.toString()
                }
            }
        } else {
            val pick = q.choices[answers[index].digitToInt()]
            if (pick==q.topic) StatusPill("CORRECT   •   ${q.topic.tile}",colors.tertiary)
            else {
                Label("YOU CHOSE   /   ${pick.tile.uppercase()}",colors.onSurfaceVariant)
                Heading(q.topic.tile,19)
            }
            Body(q.reason, colors.onSurface)
            Action(if (index==deck.lastIndex) "See results" else "Next prompt") { index++ }
        }
    }
    Body("Choose the most direct method. These practice rounds do not affect XP or mastery stars.")
}
