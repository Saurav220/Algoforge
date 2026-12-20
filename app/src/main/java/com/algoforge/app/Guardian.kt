package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable internal fun GuardianBadge(won: Boolean, opponent: Opponent = Opponent.GUARDIAN, sizeDp: Int = 64) {
    val glow = if (won) colors.tertiary else colors.primary
    val colorsForSentinel = colors.secondary
    Canvas(Modifier.size(sizeDp.dp)) {
        val u = size.width / 100f
        fun plate(color: Color, vararg pts: Int) {
            val p = Path()
            pts.toList().chunked(2).forEachIndexed { i, (x, y) ->
                if (i == 0) p.moveTo(x * u, y * u) else p.lineTo(x * u, y * u)
            }
            p.close()
            drawPath(p, color)
        }
        if (opponent == Opponent.WEAVER) {
            val indigo = if (won) glow else Color(0xff7fa6ff)
            plate(indigo, 50, 4, 92, 26, 92, 74, 50, 96, 8, 74, 8, 26)
            plate(ink, 50, 14, 82, 32, 82, 68, 50, 86, 18, 68, 18, 32)
            // Interwoven diagonal link bars
            plate(indigo, 26, 36, 38, 26, 74, 62, 62, 72)
            plate(indigo, 74, 36, 62, 26, 26, 62, 38, 72)
            plate(glow, 50, 40, 60, 50, 50, 60, 40, 50)
            return@Canvas
        }
        if (opponent == Opponent.HYDRA) {
            val jade = if (won) glow else Color(0xff52d9be)
            // Three angular heads, joined at a single tail.
            plate(jade, 8,54, 24,54, 40,72, 40,36, 60,36, 60,72, 76,54, 92,54, 84,74, 50,98, 16,74)
            plate(ink, 46,40, 54,40, 54,81, 50,87, 46,81)
            for ((x,y) in listOf(19 to 30, 50 to 4, 81 to 30)) {
                plate(jade, x-17,y, x,y+7, x+17,y, x+15,y+22, x,y+36, x-15,y+22)
                plate(ink, x-11,y+10, x,y+15, x+11,y+10, x+9,y+20, x,y+28, x-9,y+20)
                plate(glow, x-8,y+15, x-2,y+18, x-4,y+21, x-8,y+19)
                plate(glow, x+8,y+15, x+2,y+18, x+4,y+21, x+8,y+19)
            }
            return@Canvas
        }
        if (opponent == Opponent.PHANTOM) {
            val violet = if (won) glow else Color(0xffb793ff)
            plate(violet, 5, 44, 21, 16, 50, 4, 79, 16, 95, 44, 85, 90, 66, 78, 50, 97, 34, 78, 15, 90)
            plate(ink, 15, 46, 50, 24, 85, 46, 75, 71, 65, 62, 50, 82, 35, 62, 25, 71)
            plate(violet, 20, 42, 45, 50, 39, 59, 29, 54)
            plate(violet, 80, 42, 55, 50, 61, 59, 71, 54)
            plate(glow, 50, 28, 56, 37, 50, 46, 44, 37)
            return@Canvas
        }
        if (opponent == Opponent.BARD) {
            val coral = if (won) glow else Color(0xffff9670)
            plate(coral, 4, 18, 50, 32, 96, 18, 88, 70, 50, 94, 12, 70)
            plate(ink, 16, 34, 50, 44, 84, 34, 78, 64, 50, 81, 22, 64)
            plate(coral, 24, 46, 43, 52, 40, 60, 27, 56)
            plate(coral, 76, 46, 57, 52, 60, 60, 73, 56)
            plate(glow, 50, 58, 56, 65, 50, 73, 44, 65)
            return@Canvas
        }
        if (opponent == Opponent.SOVEREIGN) {
            val sapphire = if (won) glow else Color(0xff5b9cff)
            plate(sapphire, 10, 24, 30, 36, 50, 10, 70, 36, 90, 24, 84, 82, 50, 96, 16, 82)
            plate(ink, 22, 40, 34, 47, 50, 24, 66, 47, 78, 40, 73, 74, 50, 84, 27, 74)
            plate(sapphire, 31, 46, 42, 46, 42, 57, 31, 57)
            plate(sapphire, 58, 46, 69, 46, 69, 57, 58, 57)
            plate(sapphire, 44, 33, 56, 33, 56, 44, 44, 44)
            plate(sapphire, 44, 60, 56, 60, 56, 71, 44, 71)
            plate(glow, 50, 45, 57, 52, 50, 59, 43, 52)
            return@Canvas
        }
        if (opponent == Opponent.BREAKER) {
            val gold = if (won) glow else Color(0xfff5c542)
            plate(gold, 50, 2, 96, 50, 50, 98, 4, 50)
            plate(ink, 50, 14, 84, 50, 50, 86, 16, 50)
            plate(gold, 46, 20, 54, 20, 54, 80, 46, 80)
            plate(gold, 24, 50, 40, 34, 40, 42, 32, 50, 40, 58, 40, 66)
            plate(gold, 76, 50, 60, 34, 60, 42, 68, 50, 60, 58, 60, 66)
            plate(glow, 50, 41, 59, 50, 50, 59, 41, 50)
            return@Canvas
        }
        if (opponent == Opponent.ARBITER) {
            val rose = if (won) glow else Color(0xffff7597)
            plate(rose, 30, 4, 70, 4, 96, 30, 96, 70, 70, 96, 30, 96, 4, 70, 4, 30)
            plate(ink, 34, 15, 66, 15, 85, 34, 85, 66, 66, 85, 34, 85, 15, 66, 15, 34)
            plate(rose, 36, 24, 43, 24, 43, 76, 36, 76)
            plate(rose, 57, 24, 64, 24, 64, 76, 57, 76)
            plate(rose, 24, 36, 76, 36, 76, 43, 24, 43)
            plate(rose, 24, 57, 76, 57, 76, 64, 24, 64)
            plate(glow, 50, 41, 59, 50, 50, 59, 41, 50)
            return@Canvas
        }
        if (opponent == Opponent.WARDEN) {
            val violet = if (won) glow else Color(0xffb59bff)
            plate(violet, 50, 1, 96, 30, 85, 79, 50, 99, 15, 79, 4, 30)
            plate(ink, 50, 13, 85, 36, 76, 71, 50, 86, 24, 71, 15, 36)
            plate(violet, 23, 32, 39, 32, 39, 39, 31, 39, 31, 61, 39, 61, 39, 68, 23, 68)
            plate(violet, 77, 32, 61, 32, 61, 39, 69, 39, 69, 61, 61, 61, 61, 68, 77, 68)
            plate(glow, 50, 32, 61, 50, 50, 68, 39, 50)
            return@Canvas
        }
        if (opponent == Opponent.SENTINEL) {
            val cyan = if (won) glow else colorsForSentinel
            plate(cyan, 50, 2, 94, 23, 91, 72, 50, 98, 9, 72, 6, 23)
            plate(ink, 50, 12, 85, 29, 81, 66, 50, 86, 19, 66, 15, 29)
            plate(cyan, 20, 29, 44, 49, 20, 71, 20, 56, 29, 49, 20, 43)
            plate(cyan, 80, 29, 56, 49, 80, 71, 80, 56, 71, 49, 80, 43)
            plate(glow, 50, 22, 57, 34, 50, 44, 43, 34)
            plate(glow, 50, 56, 57, 66, 50, 78, 43, 66)
            return@Canvas
        }
        plate(glow, 2, 9, 26, 26, 50, 10, 74, 26, 98, 9, 91, 60, 75, 82, 50, 97, 25, 82, 9, 60)
        plate(Color(0xff29374a), 11, 26, 42, 41, 50, 22, 58, 41, 89, 26, 78, 73, 50, 89, 22, 73)
        plate(ink, 14, 44, 50, 55, 86, 44, 72, 67, 50, 79, 28, 67)
        plate(glow, 24, 52, 44, 58, 44, 66, 30, 62)
        plate(glow, 76, 52, 56, 58, 56, 66, 70, 62)
    }
}

@Composable fun BossEntry(p: Progress, opponent: Opponent = Opponent.GUARDIAN, open: () -> Unit) {
    val state = p.encounter(opponent)
    val calmCta = state.cleared && (state.stage == 0 || state.stage == 5)
    val ctaLabel = when (state.stage) {
        0 -> "Challenge ${opponent.nickname}"
        5 -> if (opponent == Opponent.GUARDIAN) "View victory" else "${opponent.nickname} victory"
        else -> if (opponent == Opponent.GUARDIAN) "Resume battle" else "Resume ${opponent.nickname}"
    }
    Panel(
        mod = Modifier.clickable(onClick = open),
        accent = if (state.cleared) colors.tertiary else colors.primary
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GuardianBadge(state.cleared, opponent, sizeDp = 58)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                StatusPill(
                    if (state.cleared) "VICTORY   /   250 XP" else "MINI-BOSS   /   +250 XP",
                    if (state.cleared) colors.tertiary else colors.primary
                )
                Heading(opponent.title, 20)
            }
        }
        Body("Five challenges • No timer • Progress saved")
        if (calmCta) {
            SecondaryAction(ctaLabel, accent = colors.tertiary.copy(alpha = 0.4f), action = open)
        } else {
            Action(ctaLabel, open)
        }
    }
}

@Composable fun Guardian(p: Progress, opponent: Opponent, save: (Progress) -> Unit, exit: () -> Unit, train: (String) -> Unit) {
    val boss = p.encounter(opponent)
    val done = boss.stage == 5
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = exit) { Icon(Icons.Default.Close, "Leave battle", tint = colors.onSurface) }
        Label("MINI-BOSS   /   RUN ${boss.run + 1}")
    }
    Panel(accent = if (done) colors.tertiary else colors.primary) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GuardianBadge(done, opponent, sizeDp = 62)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Heading(opponent.title, 21)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(5) { i ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (i < 5 - boss.stage) colors.primary else colors.surfaceVariant)
                        )
                    }
                }
                Label("HP ${100 - boss.stage * 20}%   /   ${boss.stage} OF 5 CLEARED", colors.onSurfaceVariant)
            }
        }
    }
    if (done) {
        Panel(accent = colors.tertiary) {
            StatusPill(if (boss.misses == 0) "FLAWLESS VICTORY" else "VICTORY", colors.tertiary)
            Heading("${opponent.nickname} defeated", 25)
            Body(if (boss.run == 0) "First victory earned 250 XP. Your badge is in Profile." else "Rematch cleared. First-victory XP is already yours.")
            MetricRow("Mistakes this run", "${boss.misses}")
            MetricRow("Total XP", "${p.xp}", valueColor = colors.primary)
            Action("Rematch") { save(p.rematch(opponent)) }
            SecondaryAction("Back to Arena", action = exit)
        }
        return
    }
    val q = remember(opponent, boss.run, boss.stage) { challenges(opponent, boss.run)[boss.stage] }
    var response by rememberSaveable(opponent.name, boss.run, boss.stage) { mutableStateOf("") }
    var missed by rememberSaveable(opponent.name, boss.run, boss.stage) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    fun attempt(value: String) {
        if (missed || value.isBlank()) return
        focus.clearFocus()
        val updated = p.strike(value, opponent)
        missed = updated.encounter(opponent).stage == boss.stage
        save(updated)
    }
    Panel {
        Label("PHASE ${boss.stage + 1}   /   ${q.phase.uppercase()}")
        Heading(q.prompt, 19)
        Code(q.code, header = "PYTHON")
        if (missed) {
            StatusPill("TRY AGAIN • NO PROGRESS LOST", colors.primary)
            Body(q.why, colors.onSurface)
            Action("Retry stage") { missed = false; response = "" }
            SecondaryAction("Practise this skill") { train(q.lesson) }
        } else if (q.typed) {
            OutlinedTextField(
                response,
                { response = it.take(24) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your answer") }
            )
            Button(
                onClick = { attempt(response) },
                enabled = response.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.surfaceContainerHighest,
                    disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) { Text("Submit", fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        } else {
            q.options.forEachIndexed { idx, option ->
                ChoiceButton(
                    text = option,
                    badge = ('A' + idx).toString(),
                    onClick = { attempt(option) }
                )
            }
        }
    }
}
