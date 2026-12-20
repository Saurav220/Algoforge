package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import android.util.AtomicFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.*

private fun readArchive(stream:InputStream,lessons:List<Lesson>):Progress {
    val bytes=java.io.ByteArrayOutputStream()
    val chunk=ByteArray(8192)
    while(true) {
        val count=stream.read(chunk)
        if(count<0) break
        require(bytes.size()+count<=2_000_000)
        bytes.write(chunk,0,count)
    }
    return restore(bytes.toString("UTF-8"),lessons)
}

private fun checkpoint(file:AtomicFile,p:Progress) {
    val out=file.startWrite()
    try {
        out.write(export(p).toByteArray())
        file.finishWrite(out)
    } catch(e:Exception) {
        file.failWrite(out)
        throw e
    }
}

@Composable fun BackupPanel(p:Progress,lessons:List<Lesson>,save:(Progress)->Unit) {
    val ctx=LocalContext.current
    val rollback=remember { AtomicFile(File(ctx.filesDir,"before-import.json")) }
    val scope=rememberCoroutineScope()
    var message by rememberSaveable {mutableStateOf("")}
    var incoming by remember {mutableStateOf<Progress?>(null)}
    var open by rememberSaveable {mutableStateOf(false)}
    var busy by remember {mutableStateOf(false)}
    fun process(work:()->Progress?,success:String) {
        if(busy) return
        busy=true
        scope.launch {
            try {
                incoming=withContext(Dispatchers.IO){work()}
                message=success
            } catch(e:CancellationException){throw e}
            catch(e:Exception){message="Couldn’t read or write this backup. Check the file and its location. Your progress is unchanged."}
            finally {busy=false}
        }
    }
    val create=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri!=null) process({
            val bytes=export(p).toByteArray()
            checkNotNull(ctx.contentResolver.openOutputStream(uri,"wt")).use { it.write(bytes) }
            null
        },"Backup saved.")
    }
    val pick=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) process({
            checkNotNull(ctx.contentResolver.openInputStream(uri)).use { readArchive(it,lessons) }
        },"")
    }
    OutlinedButton(onClick={open=!open},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,colors.outlineVariant)) {
        Text(if(open)"Close backups" else "Backup and restore",color=colors.onSurface)
    }
    if(open) Panel {
        Label("PORTABLE JSON")
        Body("Includes your name, theme, progress, mistakes and review history. Keep the file private.")
        OutlinedButton(onClick={create.launch("AlgoForge-"+today()+".json")},enabled=!busy,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,colors.outlineVariant)){Text("Export progress",color=colors.onSurface)}
        OutlinedButton(onClick={pick.launch(arrayOf("application/json","text/plain","application/octet-stream"))},enabled=!busy,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,colors.outlineVariant)){Text("Import backup",color=colors.onSurface)}
        if(rollback.baseFile.exists()) {
            TextButton(onClick={process({rollback.openRead().use { readArchive(it,lessons) }},"")},enabled=!busy){Text("Recover previous profile")}
        }
        if(busy) LinearProgressIndicator()
        if(message.isNotBlank()) Body(message)
    }
    incoming?.let { other ->
        fun applyImport(merge:Boolean) {
            val result=if(merge)p.merge(other) else other
            runCatching { checkpoint(rollback,p) }.onSuccess {
                save(result)
                message="Import applied. Your previous profile is available here."
            }.onFailure { message="Recovery copy failed. No changes made." }
            incoming=null
        }
        AlertDialog(onDismissRequest={incoming=null},title={Text("Review backup")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Body("${other.name} • ${other.xp} XP\nLessons completed   ${other.completed.size}\nCards rated   ${other.reviews.size}\nMastery   ${other.mastery.stars}/5 stars • Exam best ${other.mastery.examBest}/10\nBard   ${if(other.bard.cleared)"Defeated" else "${other.bard.stage}/5"}\nSovereign   ${if(other.sovereign.cleared)"Defeated" else "${other.sovereign.stage}/5"}\nBreaker   ${if(other.breaker.cleared)"Defeated" else "${other.breaker.stage}/5"}\nArbiter   ${if(other.arbiter.cleared)"Defeated" else "${other.arbiter.stage}/5"}\nWarden   ${if(other.warden.cleared)"Defeated" else "${other.warden.stage}/5"}\nSentinel   ${if(other.sentinel.cleared)"Defeated" else "${other.sentinel.stage}/5"}\nGuardian   ${if(other.boss.cleared)"Defeated" else "${other.boss.stage}/5"}")
                Body("Current profile • ${p.xp} XP")
                Body("Merge keeps your settings, combines lessons and uses the latest card ratings. Replace loads the selected profile. Both save one recovery copy on this device.")
                Action("Merge • ${p.merge(other).xp} XP"){applyImport(true)}
                OutlinedButton(onClick={applyImport(false)},modifier=Modifier.fillMaxWidth().heightIn(min=46.dp),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,colors.outlineVariant)){Text("Replace profile",color=colors.onSurface)}
            }
        },confirmButton={TextButton(onClick={incoming=null}){Text("Cancel")}})
    }
}
