package com.algoforge.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

fun cards(p:Progress,lessons:List<Lesson>)=lessons.filter { it.id in p.completed }
    .flatMap { l -> l.tasks.map { q -> q.id to q } }
    .sortedBy { p.reviews[it.first]?.dueAt?:0 }

@Composable fun Library(p:Progress,lessons:List<Lesson>,save:(Progress)->Unit) {
    var modelsTab by rememberSaveable { mutableStateOf(false) }
    val deck=cards(p,lessons)
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(deck.firstOrNull()?.first) {
        while(true) {now=System.currentTimeMillis();kotlinx.coroutines.delay(15000)}
    }
    val due=deck.filter { (p.reviews[it.first]?.dueAt?:0)<=now }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!modelsTab,{modelsTab=false},{Text("Review")})
        FilterChip(modelsTab,{modelsTab=true},{Text("Mental models")})
    }
    if(modelsTab) {
        Label("REFERENCE   /   14 PATTERNS")
        Heading("Mental models")
        MentalModelsView(p,save)
        return
    }
    Label("SPACED REVIEW   /   FSRS")
    Heading("Library")
    if(due.isEmpty()) {
        Body(if(deck.isEmpty()) "Finish a lesson to unlock its recall cards."
            else "All caught up. Next review on "+java.text.DateFormat.getDateTimeInstance(2,3).format(java.util.Date(p.reviews.getValue(deck.first().first).dueAt)))
    } else {
        val (id,q)=due.first()
        var reveal by rememberSaveable(id) {mutableStateOf(false)}
        Panel {
            Label("DUE NOW   /   ${due.size}")
            Heading(q.prompt.replace("Tap the","Recall the").replace("Select the","Recall the"),20)
            Code(q.code)
            if(q.values.isNotEmpty() && !q.code.contains("[" + q.values.joinToString(", ") + "]")) Code(q.values.toString())
            if(!reveal) Action("Reveal answer"){reveal=true}
            else {
                Heading(q.answer,22)
                Body(q.why)
                Label("HOW WELL DID YOU REMEMBER?")
                Rating.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        pair.forEach { r ->
                            OutlinedButton(onClick={
                                val record=ReviewScheduler().schedule(p.reviews[id],r,System.currentTimeMillis(),id=id)
                                reveal=false
                                save(p.copy(reviews=p.reviews+(id to record)))
                            },modifier=Modifier.weight(1f)) { Text(r.name.lowercase().replaceFirstChar{it.uppercase()}) }
                        }
                    }
                }
            }
        }
    }
    Heading("Field notes",22)
    lessons.forEach { l ->
        var open by rememberSaveable {mutableStateOf(false)}
        Panel(Modifier.clickable{open=!open}) {
            Heading((if(open)"−  " else "+  ")+l.title,18)
            if(open) {
                Body(l.intro)
                l.tasks.forEach { Code(it.code); Body(it.why) }
            }
        }
    }
}

@Composable fun Arena(p:Progress,save:(Progress)->Unit,battle:(Opponent)->Unit,onStartExam:()->Unit={},onStartDelayed:()->Unit={}) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(section==0,{section=0},{Text("Mini-boss")})
        FilterChip(section==1,{section=1},{Text("Mastery Exam")})
        FilterChip(section==2,{section=2},{Text("Pointer Pilot")})
    }
    if(section==1) {
        MasteryHub(p,onStartExam,onStartDelayed)
        return
    }
    if(section==0) {
        Opponent.entries.reversed().forEach { opponent -> BossEntry(p,opponent){battle(opponent)} }
        Heading("Prepare for battle",20)
        Body("Train for the Sovereign in Patterns, the Breaker in Search, the Arbiter in Maps, the Warden in Ranges and the Guardian in Traversal. For the Sentinel, practise pair elimination, rotation and stable filtering in Pointers. Retry any missed stage.")
        return
    }
    var round by remember { mutableStateOf(PairRound.generate()) }
    var message by remember { mutableStateOf("") }
    var won by remember {mutableStateOf(false)}
    var steps by remember {mutableIntStateOf(0)}
    var errors by remember {mutableIntStateOf(0)}
    Label("ARENA   /   TWO POINTERS")
    Heading("Pointer Pilot")
    Body("The array is sorted. Move the pointers inward until their values add up to the target.")
    Panel {
        Label("TARGET   ${round.target}",colors.primary)
        Cells(round.nums,left=round.left,right=round.right)
        Heading("${round.nums[round.left]} + ${round.nums[round.right]} = ${round.total}",24)
        if(message.isNotEmpty()) Body(message,if(won) colors.tertiary else colors.secondary)
        if(!won) listOf("Move L right","Move R left","Found pair").forEach { move ->
            OutlinedButton(onClick={
                if(move!=round.move) {
                    errors++
                    message=when {
                        round.total<round.target -> "Too small. Even the largest partner falls short with L."
                        round.total>round.target -> "Too large. Even the smallest partner overshoots with R."
                        else -> "Check the sum against the target again."
                    }
                } else if(move=="Found pair") {
                    won=true
                    message="Pair found!   Moves: $steps   Mistakes: $errors"
                    save(p.recordSimulation(errors==0))
                } else {
                    message=if(round.total<round.target)"You ruled out the smallest value." else "You ruled out the largest value."
                    round=round.next()
                    steps++
                }
            },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {Text(move)}
        }
    }
    Action("New round"){round=PairRound.generate();won=false;steps=0;errors=0;message=""}
    Body("Rounds solved • ${p.best}")
}

@Composable fun Profile(p:Progress,lessons:List<Lesson>,save:(Progress)->Unit) {
    Label("PROFILE   /   PYTHON")
    Heading(p.name)
    Body("${p.xp} XP   •   Study days: ${p.dates.size}   •   Pairs: ${p.best}")
    val m=p.mastery
    val due=cards(p,lessons).count { (p.reviews[it.first]?.dueAt?:0)<=System.currentTimeMillis() }
    val lapses=p.reviews.values.sumOf { it.lapses }
    val examRate=if(m.examTotal>0) "${m.examHits}/${m.examTotal} (${(m.examHits*100)/m.examTotal}%)" else "Not attempted"
    val delayedText=when {
        m.delayedPassed -> "Cleared ✓"
        m.delayedReady(System.currentTimeMillis()) -> "Ready now"
        m.firstExamPassedAt==0L -> "Locked until 80%+ exam pass"
        else -> "Unlocks in ${formatCountdown(m.delayedRemainingMs(System.currentTimeMillis()))}"
    }
    Panel {
        Label("MASTERY   /   ${m.stars} OF 5 STARS",colors.primary)
        Heading("Independent Evidence",19)
        Body("Independent exam rate   •   $examRate\nDelayed recall (FSRS)   •   ${p.reviews.size} rated, $due due, $lapses lapses\nLesson mistakes   •   ${p.missed.values.sum()} total (${p.missed.size} prompts)\nClean simulations   •   ${m.simulations} / 3\nMental models verified   •   ${m.explained.size} / ${mentalModels.size}\nDelayed transfer   •   $delayedText")
        Body("Stars are tracked separately and never inferred from lesson XP.")
    }
    if(p.boss.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Array Guardian",18) }
        }
    }
    if(p.sentinel.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true,Opponent.SENTINEL)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Shift Sentinel",18) }
        }
    }
    if(p.warden.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true,Opponent.WARDEN)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Range Warden",18) }
        }
    }
    if(p.arbiter.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true,Opponent.ARBITER)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Hash Arbiter",18) }
        }
    }
    if(p.breaker.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true,Opponent.BREAKER)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Bound Breaker",18) }
        }
    }
    if(p.sovereign.cleared) Panel {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(true,Opponent.SOVEREIGN)
            Column { Label("FIRST VICTORY  •  250 XP");Heading("Matrix Sovereign",18) }
        }
    }
    Heading("Theme",20)
    listOf("Midnight","Paper","OLED","System").chunked(2).forEach { pair ->
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            pair.forEach { mode ->
                OutlinedButton(onClick={save(p.copy(theme=mode))},modifier=Modifier.weight(1f)) {
                    Text(if(p.theme==mode)"✓ $mode" else mode)
                }
            }
        }
    }
    BackupPanel(p,lessons,save)
    if(p.help.isNotEmpty()) {
        Heading("Try again without help",18)
        lessons.forEach { l ->
            l.tasks.filter { it.id in p.help }.forEach { q ->
                var reveal by rememberSaveable(q.id) {mutableStateOf(false)}
                Panel {
                    Label(l.title+"   /   "+listOf("","Prompt","Clue","Solution")[p.help.getValue(q.id)])
                    Code(q.code)
                    if(q.values.isNotEmpty()) Code(q.values.toString())
                    Body(q.prompt.replace("Tap the","Recall the"))
                    if(reveal) Body(q.answer+"  •  "+q.why,colors.secondary)
                    TextButton(onClick={reveal=!reveal}){Text(if(reveal)"Hide answer" else "Check recall")}
                }
            }
        }
    }
    Heading("Mistake notebook",20)
    if(p.missed.isEmpty()) Body("Missed questions will appear here for revision.")
    lessons.forEach { l ->
        l.tasks.forEach { q ->
            p.missed[q.id]?.let { count ->
                Panel { Label("${l.title}   /   $count missed"); Heading(q.prompt,18);Code(q.code);Body(q.why) }
            }
        }
    }
}
