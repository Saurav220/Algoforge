package com.algoforge.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalFocusManager

@Composable internal fun GuardianBadge(won:Boolean) {
    val glow=if(won) colors.tertiary else colors.primary
    Canvas(Modifier.size(68.dp)) {
        val u=size.width/100f
        fun plate(color:Color,vararg pts:Int) {
            val p=Path()
            pts.toList().chunked(2).forEachIndexed { i,(x,y) ->
                if(i==0) p.moveTo(x*u,y*u) else p.lineTo(x*u,y*u)
            }
            p.close()
            drawPath(p,color)
        }
        plate(glow,2,9,26,26,50,10,74,26,98,9,91,60,75,82,50,97,25,82,9,60)
        plate(Color(0xff29374a),11,26,42,41,50,22,58,41,89,26,78,73,50,89,22,73)
        plate(ink,14,44,50,55,86,44,72,67,50,79,28,67)
        plate(glow,24,52,44,58,44,66,30,62)
        plate(glow,76,52,56,58,56,66,70,62)
    }
}

@Composable fun BossEntry(p:Progress,open:()->Unit) {
    Panel(Modifier.clickable(onClick=open)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            GuardianBadge(p.boss.cleared)
            Column {
                Label(if(p.boss.cleared)"VICTORY   /   250 XP" else "MINI-BOSS   /   +250 XP",colors.primary)
                Heading("Array Guardian",20)
            }
        }
        Body("Five challenges • No timer • Progress saved")
        Action(when(p.boss.stage) { 0->"Challenge Guardian";5->"View victory";else->"Resume battle" },open)
    }
}

@Composable fun Guardian(p:Progress,save:(Progress)->Unit,exit:()->Unit,train:(String)->Unit) {
    val boss=p.boss
    val done=boss.stage==5
    Row(verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=exit){ Icon(androidx.compose.material.icons.Icons.Default.Close,"Leave battle") }
        Label("MINI-BOSS   /   RUN ${boss.run+1}")
    }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
        GuardianBadge(done)
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Heading("Array Guardian",22)
            Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                repeat(5) { i ->
                    Box(Modifier.weight(1f).height(9.dp).background(if(i<5-boss.stage)colors.primary else colors.surfaceVariant,rounded))
                }
            }
            Label("HP ${100-boss.stage*20}%   /   ${boss.stage} OF 5 CLEARED")
        }
    }
    if(done) {
        Panel {
            Label(if(boss.misses==0)"FLAWLESS VICTORY" else "VICTORY",colors.tertiary)
            Heading("Guardian defeated",25)
            Body(if(boss.run==0)"First victory earned 250 XP. Your badge is in Profile." else "Rematch cleared. First-victory XP is already yours.")
            Body("Mistakes this run   ${boss.misses}   •   Total XP   ${p.xp}")
            Action("Rematch"){save(p.rematch())}
            TextButton(onClick=exit){Text("Back to Arena")}
        }
        return
    }
    val q=remember(boss.run,boss.stage){battle(boss.run)[boss.stage]}
    var response by rememberSaveable(boss.stage){mutableStateOf("")}
    var missed by rememberSaveable(boss.stage){mutableStateOf(false)}
    val focus=LocalFocusManager.current
    fun attempt(value:String) {
        if(missed || value.isBlank()) return
        focus.clearFocus()
        val updated=p.strike(value)
        missed=updated.boss.stage==boss.stage
        save(updated)
    }
    Panel {
        Label("PHASE ${boss.stage+1}   /   ${q.phase.uppercase()}")
        Heading(q.prompt,19)
        Code(q.code)
        if(missed) {
            Body("Try again • No progress lost",colors.primary)
            Body(q.why,colors.onSurface)
            Action("Retry stage"){missed=false;response=""}
            TextButton(onClick={train(q.lesson)}){Text("Practise this skill")}
        } else if(q.typed) {
            OutlinedTextField(response,{response=it.take(24)},singleLine=true,modifier=Modifier.fillMaxWidth(),label={Text("Your answer")})
            Button(onClick={attempt(response)},enabled=response.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Submit")}
        } else q.options.forEach { option ->
            OutlinedButton(onClick={attempt(option)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(14.dp)){
                Text(option,color=colors.onSurface)
            }
        }
    }
}
