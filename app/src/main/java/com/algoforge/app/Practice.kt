package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

fun cards(p: Progress, lessons: List<Lesson>) = lessons.filter { it.id in p.completed }
    .flatMap { l -> l.tasks.map { q -> q.id to q } }
    .sortedBy { p.reviews[it.first]?.dueAt ?: 0 }

@Composable fun Library(p: Progress, lessons: List<Lesson>, save: (Progress) -> Unit) {
    var modelsTab by rememberSaveable { mutableStateOf(false) }
    val deck = cards(p, lessons)
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(deck.firstOrNull()?.first) {
        while (true) { now = System.currentTimeMillis(); kotlinx.coroutines.delay(15000) }
    }
    val due = deck.filter { (p.reviews[it.first]?.dueAt ?: 0) <= now }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ForgeChip(!modelsTab, { modelsTab = false }, "Review")
        ForgeChip(modelsTab, { modelsTab = true }, "Mental models")
    }
    if (modelsTab) {
        Label("REFERENCE   /   ${mentalModels.size} PATTERNS")
        Heading("Mental models")
        MentalModelsView(p, save)
        return
    }
    Label("SPACED REVIEW   /   FSRS")
    Heading("Library")
    if (due.isEmpty()) {
        Panel(accent = colors.tertiary) {
            StatusPill(if (deck.isEmpty()) "UNLOCK CARDS" else "ALL CAUGHT UP", if (deck.isEmpty()) colors.secondary else colors.tertiary)
            Body(
                if (deck.isEmpty()) "Finish a lesson to unlock its recall cards."
                else "All caught up. Next review on " + java.text.DateFormat.getDateTimeInstance(2, 3).format(java.util.Date(p.reviews.getValue(deck.first().first).dueAt))
            )
        }
    } else {
        val (id, q) = due.first()
        var reveal by rememberSaveable(id) { mutableStateOf(false) }
        Panel(accent = colors.secondary) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Label("DUE NOW   /   ${due.size}")
                StatusPill("${due.size} LEFT", colors.secondary)
            }
            Heading(q.prompt.replace("Tap the", "Recall the").replace("Select the", "Recall the"), 20)
            Code(q.code, header = "PYTHON")
            if (q.values.isNotEmpty() && !q.code.contains("[" + q.values.joinToString(", ") + "]")) Code(q.values.toString())
            if (!reveal) Action("Reveal answer") { reveal = true }
            else {
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                Heading(q.answer, 22)
                Body(q.why, colors.onSurface)
                Label("HOW WELL DID YOU REMEMBER?")
                Rating.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { r ->
                            val tint = when (r) {
                                Rating.AGAIN -> colors.error
                                Rating.HARD -> colors.primary
                                Rating.GOOD -> colors.secondary
                                Rating.EASY -> colors.tertiary
                            }
                            Surface(
                                onClick = {
                                    val record = ReviewScheduler().schedule(p.reviews[id], r, System.currentTimeMillis(), id = id)
                                    reveal = false
                                    save(p.copy(reviews = p.reviews + (id to record)))
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = tint.copy(alpha = 0.13f),
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        r.name.lowercase().replaceFirstChar { it.uppercase() },
                                        fontFamily = display,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = tint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    Heading("Field notes", 22)
    lessons.forEach { l ->
        var open by rememberSaveable { mutableStateOf(false) }
        Panel(Modifier.clickable { open = !open }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Heading(l.title, 17)
                Text(if (open) "−" else "+", fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.onSurfaceVariant)
            }
            if (open) {
                Body(l.intro)
                l.tasks.forEach { Code(it.code); Body(it.why) }
            }
        }
    }
}

@Composable fun Arena(p: Progress, save: (Progress) -> Unit, battle: (Opponent) -> Unit, onStartExam: () -> Unit = {}, onStartDelayed: () -> Unit = {}, strings: () -> Unit) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ForgeChip(section == 0, { section = 0 }, "Mini-boss", Modifier.weight(1f))
            ForgeChip(section == 2, { section = 2 }, "Pointer Pilot", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ForgeChip(section == 1, { section = 1 }, "Arrays Mastery", Modifier.weight(1f))
            ForgeChip(false, strings, "Strings Mastery", Modifier.weight(1f))
        }
    }
    if (section == 1) {
        MasteryHub(p, onStartExam, onStartDelayed)
        return
    }
    if (section == 0) {
        Opponent.entries.reversed().forEach { opponent -> BossEntry(p, opponent) { battle(opponent) } }
        Panel {
            Label("BATTLE GUIDE")
            Heading("Prepare for battle", 20)
            Body("Train for Chain Hydra in Linked Lists. Try the Reverse and Cycle entry labs, then test yourself with Spot the pattern.")
            Body("For every boss, a miss opens a practice link to the matching skill. You can retry the stage without losing progress.")
        }
        return
    }
    var round by remember { mutableStateOf(PairRound.generate()) }
    var message by remember { mutableStateOf("") }
    var won by remember { mutableStateOf(false) }
    var steps by remember { mutableIntStateOf(0) }
    var errors by remember { mutableIntStateOf(0) }
    Label("ARENA   /   TWO POINTERS")
    Heading("Pointer Pilot")
    Body("The array is sorted. Move the pointers inward until their values add up to the target.")
    Panel(accent = if (won) colors.tertiary else colors.secondary) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            StatusPill("TARGET   ${round.target}", colors.primary)
            Label("MOVES $steps • ERR $errors", colors.onSurfaceVariant)
        }
        Cells(round.nums, left = round.left, right = round.right)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceContainerLowest)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Heading("${round.nums[round.left]} + ${round.nums[round.right]} = ${round.total}", 22)
        }
        if (message.isNotEmpty()) Body(message, if (won) colors.tertiary else colors.secondary)
        if (!won) listOf("Move L right", "Move R left", "Found pair").forEach { move ->
            ChoiceButton(text = move, centered = true) {
                if (move != round.move) {
                    errors++
                    message = when {
                        round.total < round.target -> "Too small. Even the largest partner falls short with L."
                        round.total > round.target -> "Too large. Even the smallest partner overshoots with R."
                        else -> "Check the sum against the target again."
                    }
                } else if (move == "Found pair") {
                    won = true
                    message = "Pair found!   Moves: $steps   Mistakes: $errors"
                    save(p.recordSimulation(errors == 0))
                } else {
                    message = if (round.total < round.target) "You ruled out the smallest value." else "You ruled out the largest value."
                    round = round.next()
                    steps++
                }
            }
        }
    }
    Action("New round") { round = PairRound.generate(); won = false; steps = 0; errors = 0; message = "" }
    Label("Rounds solved • ${p.best}", colors.onSurfaceVariant)
}

@Composable fun Profile(p: Progress, lessons: List<Lesson>, save: (Progress) -> Unit, strings:()->Unit, links:()->Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surface)
                .border(1.dp, colors.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) { Bot(42) }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label("PROFILE   /   PYTHON")
            Heading(p.name, 26)
        }
    }
    Body("${p.xp} XP   •   Study days: ${p.dates.size}   •   Pairs: ${p.best}")
    val m = p.mastery
    val due = cards(p, lessons).count { (p.reviews[it.first]?.dueAt ?: 0) <= System.currentTimeMillis() }
    val lapses = p.reviews.values.sumOf { it.lapses }
    val examRate = if (m.examTotal > 0) "${m.examHits}/${m.examTotal} (${(m.examHits * 100) / m.examTotal}%)" else "Not attempted"
    val delayedText = when {
        m.delayedPassed -> "Cleared ✓"
        m.delayedReady(System.currentTimeMillis()) -> "Ready now"
        m.firstExamPassedAt == 0L -> "Locked"
        else -> "Unlocks in ${formatCountdown(m.delayedRemainingMs(System.currentTimeMillis()))}"
    }
    Panel(accent = colors.primary) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Label("ARRAYS   /   ${m.stars} OF 5 STARS", colors.primary)
            StatusPill("${m.stars}/5", if (m.stars == 5) colors.tertiary else colors.primary)
        }
        Heading("Independent Evidence", 19)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricRow("Independent exam rate", examRate, valueColor = if (m.starExam) colors.tertiary else colors.onSurface)
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MetricRow("Delayed recall (FSRS)", "${p.reviews.size} rated • $due due • $lapses lapses")
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MetricRow("Lesson mistakes", "${p.missed.values.sum()} (${p.missed.size} prompts)")
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MetricRow("Clean simulations", "${m.simulations} / 3", valueColor = if (m.starSimulate) colors.tertiary else colors.onSurface)
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MetricRow("All verified models", "${p.verifiedModels.size} / ${mentalModels.size}", valueColor = if (m.starExplain) colors.tertiary else colors.onSurface)
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MetricRow("Delayed transfer", delayedText, valueColor = if (m.starDelayed) colors.tertiary else colors.secondary)
        }
        Body("Stars are tracked separately and never inferred from lesson XP.")
    }
    StringsSummary(p,strings)
    Panel(accent = colors.secondary) {
        Label("LINKED LISTS")
        MetricRow("Lessons complete","${p.completed.count { it in LinkTopic.byId }} / ${LinkTopic.entries.size}")
        MetricRow("Verified models","${p.linkedVerified.size} / ${linkModels.size}")
        MetricRow("Chain Hydra",if (p.hydra.cleared) "Defeated" else "${p.hydra.stage} / 5 stages")
        SecondaryAction("Practise Linked Lists",action=links)
    }
    val clearedBosses = Opponent.entries.filter { p.encounter(it).cleared }
    if (clearedBosses.isNotEmpty()) {
        Label("TROPHIES   /   ${clearedBosses.size} OF ${Opponent.entries.size}", colors.tertiary)
        clearedBosses.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { opp ->
                    Panel(Modifier.weight(1f), accent = colors.tertiary) {
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GuardianBadge(true, opp, sizeDp = 52)
                            StatusPill("250 XP", colors.tertiary)
                            Text(
                                opp.title,
                                fontFamily = display,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.onSurface,
                                maxLines = 2
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    Heading("Theme", 20)
    val swatches = mapOf(
        "Midnight" to Color(0xFF0B0F17),
        "Paper" to Color(0xFFF5F4EF),
        "OLED" to Color.Black,
        "System" to Color(0xFF263448)
    )
    listOf("Midnight", "Paper", "OLED", "System").chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            pair.forEach { mode ->
                val active = p.theme == mode
                Surface(
                    onClick = { save(p.copy(theme = mode)) },
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) colors.primaryContainer else colors.surface,
                    border = BorderStroke(1.dp, if (active) colors.primary else colors.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(swatches.getValue(mode))
                                .border(1.dp, colors.outline, CircleShape)
                        )
                        Text(
                            mode,
                            fontFamily = display,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (active) colors.primary else colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (active) Text("✓", fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.primary)
                    }
                }
            }
        }
    }
    BackupPanel(p, lessons, save)
    if (p.help.isNotEmpty()) {
        Heading("Try again without help", 18)
        lessons.forEach { l ->
            l.tasks.filter { it.id in p.help }.forEach { q ->
                var reveal by rememberSaveable(q.id) { mutableStateOf(false) }
                Panel {
                    Label(l.title + "   /   " + listOf("", "Prompt", "Clue", "Solution")[p.help.getValue(q.id)])
                    Code(q.code, header = "PYTHON")
                    if (q.values.isNotEmpty()) Code(q.values.toString())
                    Body(q.prompt.replace("Tap the", "Recall the"))
                    if (reveal) Body(q.answer + "  •  " + q.why, colors.secondary)
                    TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) "Hide answer" else "Check recall", color = colors.primary) }
                }
            }
        }
    }
    Heading("Mistake notebook", 20)
    if (p.missed.isEmpty()) Body("Missed questions will appear here for revision.")
    lessons.forEach { l ->
        l.tasks.forEach { q ->
            p.missed[q.id]?.let { count ->
                Panel(accent = colors.error) {
                    StatusPill("${l.title}   /   $count missed", colors.error)
                    Heading(q.prompt, 18)
                    Code(q.code, header = "PYTHON")
                    Body(q.why)
                }
            }
        }
    }
}
