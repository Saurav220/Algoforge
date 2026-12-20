package com.algoforge.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

@Composable fun Forge(model:ForgeModel) {
    val p=model.progress
    val lessons=model.lessons
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var page by rememberSaveable { mutableStateOf("") }
    var chapter by rememberSaveable { mutableIntStateOf(0) }
    val chipScroll=rememberScrollState()
    var openLab by rememberSaveable { mutableStateOf(false) }
    val tabs=listOf("Home","Learn","Arena","Library","Profile")
    val icons=listOf(Icons.Default.Home,Icons.AutoMirrored.Filled.List,Icons.Default.PlayArrow,Icons.Default.Star,Icons.Default.Person)
    val theme=when(p?.theme) {
        "Paper"->light
        "OLED"->dark.copy(background=Color.Black)
        "System"->if(isSystemInDarkTheme()) dark else light
        else->dark
    }
    val view=androidx.compose.ui.platform.LocalView.current
    SideEffect {
        val window=(view.context as android.app.Activity).window
        val bars=androidx.core.view.WindowCompat.getInsetsController(window,view)
        bars.isAppearanceLightStatusBars=theme==light
        bars.isAppearanceLightNavigationBars=theme==light
    }
    MaterialTheme(colorScheme=theme) {
        if(model.error.isNotBlank() || p==null) {
            Surface(Modifier.fillMaxSize()) { Box(contentAlignment=Alignment.Center) { Heading(model.error.ifBlank{"AlgoForge"}) } }
            return@MaterialTheme
        }
        val save=model::update
        val opponent=Opponent.entries.find { it.page==page }
        val lesson=lessons.find { it.id==p.current } ?: lessons.first()
        val next=lessons.firstOrNull { (p.positions[it.id]?:0)>0 && it.id==p.current }
            ?: lessons.firstOrNull { (p.positions[it.id]?:0)>0 }
            ?: lessons.firstOrNull { it.id !in p.completed } ?: lesson
        fun start(l:Lesson,lab:Boolean=false) { save(p.copy(current=l.id));openLab=lab;page="lesson" }
        BackHandler(enabled=page!=""||tab!=0) { if(page!="") page="" else tab=0 }
        Scaffold(bottomBar={
            if(p.name.isNotEmpty() && page=="") NavigationBar(containerColor=colors.surface,tonalElevation=0.dp) {
                tabs.forEachIndexed { i,t ->
                    NavigationBarItem(selected=i==tab,onClick={tab=i},icon={Icon(icons[i],null)},
                        label={Text(t,fontSize=11.sp)},colors=NavigationBarItemDefaults.colors(
                            indicatorColor=colors.primary.copy(alpha=.14f),selectedIconColor=colors.primary,selectedTextColor=colors.primary))
                }
            }
        }) { insets ->
            key(tab,page,chapter,opponent?.let{p.encounter(it).stage}?:0,p.name.isBlank(),if(page=="lesson") lesson.id else "",if(page=="lesson")p.step else 0) {
                Column(Modifier.fillMaxSize().padding(insets).imePadding().verticalScroll(rememberScrollState())
                    .padding(horizontal=20.dp,vertical=18.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
                    when {
                        p.name.isBlank()->Welcome(p,save)
                        page=="exam" || page=="delayed"->ExamSession(p,page=="delayed",save){page="";tab=2}
                        opponent!=null->Guardian(p,opponent,save,{page="";tab=2},{id->
                            tab=2
                            start(lessons.first{it.id==id},true)
                        })
                        page=="lesson"->LessonView(lesson,p,save,{page=""},{page="done"},openLab,{openLab=!openLab})
                        page=="done"->{
                            Bot(90)
                            Label("ARRAYS   /   "+lesson.title.uppercase())
                            Heading("Lesson complete")
                            Body("You finished all ${lesson.tasks.size} challenges. Your recall cards are ready in the library.")
                            Panel { Heading("${p.xp} XP",32); Body("45 XP per lesson and 250 XP per boss, awarded once each.") }
                            Action("Back home"){ page="";tab=0 }
                            if(next!=lesson) TextButton(onClick={start(next)}) { Text("Next • ${next.title}") }
                        }
                        tab==0->Home(p,lessons,next,{start(next)},{tab=it})
                        tab==1->{
                            Label("LEARNING PATH   /   PYTHON")
                            Row(Modifier.fillMaxWidth().horizontalScroll(chipScroll),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                listOf("Basics","Traversal","Pointers","Ranges","Maps","Search","Patterns").forEachIndexed { index,title ->
                                    FilterChip(chapter==index,{chapter=index},{Text(title,fontSize=13.sp)})
                                }
                            }
                            if(chapter==6) {
                                Heading("Dutch flag, intervals, diff & matrices",24)
                                Body("Partition in one pass, merge timelines, apply range deltas and walk 2D grids.")
                                Panel {
                                    Label("ADVANCED PATTERN LABS")
                                    val labels=listOf("Dutch flag","Cyclic sort","Missing #","Merge","Greedy end","Diff array","Grid scan","Spiral / 90°","XOR / vote","Pick pattern")
                                    labels.withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==patternModes[n]},true)},
                                                    modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p,Opponent.SOVEREIGN){page="sovereign"}
                            } else if(chapter==5) {
                                Heading("Prefix/suffix, Kadane & binary search",24)
                                Body("Build two-sided passes, track best subarrays and halve monotonic search spaces.")
                                Panel {
                                    Label("SEARCH & ORDER LABS")
                                    val labels=listOf("Left × right","Zeroes","Kadane","All negative","Sort cost","Sort key","Binary search","Bounds","On answer","Pick pass")
                                    labels.withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==searchModes[n]},true)},
                                                    modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p,Opponent.BREAKER){page="breaker"}
                            } else if(chapter==4) {
                                Heading("Hashing, windows & prefix maps",24)
                                Body("Look up complements, expand windows and count subarrays with negative numbers.")
                                Panel {
                                    Label("MAP & WINDOW LABS")
                                    val labels=listOf("Seen set","Frequencies","Two sum","Grouping","Grow window","Distinct","Window trap","Zero seed","Sum = k","Pick tool")
                                    labels.withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==mapModes[n]},true)},
                                                    modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p,Opponent.ARBITER){page="arbiter"}
                            } else if(chapter==3) {
                                Heading("Subarrays, subsequences & subsets",24)
                                Body("Select positions, compare patterns and trace sums across a range.")
                                Panel {
                                    Label("RANGE LABS")
                                    val labels=listOf("Highlight","Enumerate","Fixed width","Running sum","Subsequence","Subsets","Bitmask","Mixed drill","Prefix sums","Growth")
                                    labels.withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==rangeModes[n]},true)},
                                                    modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p,Opponent.WARDEN){page="warden"}
                            } else if(chapter==2) {
                                Heading("In-place & two pointers",24)
                                Body("Watch each swap or write. Compare pair searches on the same sorted input.")
                                Panel {
                                    Label("POINTER LABS")
                                    listOf("Swap","Reversal","Rotate","Brute force","Pair sum","Read / write","Move zeroes","Deduplicate","Remove","Compare").withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==pointerModes[n]},true)},modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p,Opponent.SENTINEL){page="sentinel"}
                            } else if(chapter==1) {
                                Heading("Traversal & aggregation",25)
                                Body("Choose a loop to trace. Edit the values, predict the next state and step through the Python code.")
                                Panel {
                                    Label("LOOP LABS")
                                    listOf("Forward","Reverse","Index","Enumerate","Sum","Min / max","Count","Search","Second","Debug").withIndex().toList().chunked(2).forEach { pair ->
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { (n,text) ->
                                                OutlinedButton(onClick={start(lessons.first{it.id==modes[n]},true)},modifier=Modifier.weight(1f),contentPadding=PaddingValues(6.dp)){Text(text)}
                                            }
                                        }
                                    }
                                }
                                BossEntry(p){page="boss"}
                            } else {
                            Heading("Array Fundamentals")
                            Body("Choose any lesson. Tap Continue to save each step. Open a lab in lessons 6–10 to experiment.")
                            Panel {
                                Label("INTERACTIVE LABS")
                                listOf("insert" to "Insert","delete" to "Delete","slice" to "Slice","copy" to "Copy","cost" to "Cost").chunked(3).forEach { group ->
                                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                        group.forEach { (id,title) ->
                                            OutlinedButton(onClick={start(lessons.first { it.id=="arrays.$id" },true)},
                                                modifier=Modifier.weight(1f),contentPadding=PaddingValues(4.dp)) { Text(title) }
                                        }
                                    }
                                }
                            }
                            }
                            lessons.forEachIndexed { i,l ->
                                val section=when(l.id){in patternModes->6;in searchModes->5;in mapModes->4;in rangeModes->3;in pointerModes->2;in modes->1;else->0}
                                if(section!=chapter) return@forEachIndexed
                                if(i==60) Label("61–70    /    ADVANCED ARRAY PATTERNS")
                                if(i==50) Label("51–60    /    PREFIX/SUFFIX, KADANE & BINARY SEARCH")
                                if(i==40) Label("41–50    /    HASHING, WINDOWS & PREFIX MAPS")
                                if(i==30) Label("31–40    /    RANGES AND SELECTIONS")
                                if(i==20) Label("21–30    /    IN-PLACE & POINTERS")
                                if(i in listOf(0,5)) Label(if(i==0)"01–05    /    INDEXING" else "06–10    /    OPERATIONS")
                                Panel(Modifier.clickable{start(l)}) {
                                    Label("${(i+1).toString().padStart(2,'0')}    "+when {
                                        (p.positions[l.id]?:0)>0 -> "RESUME"
                                        l.id in p.completed -> "COMPLETED  ✓"
                                        else -> "${l.tasks.size} CHALLENGES"
                                    })
                                    Heading(l.title,21);Body(l.intro)
                                }
                            }
                        }
                        tab==2->Arena(p,save,{page=it.page},{page="exam"},{page="delayed"})
                        tab==3->Library(p,lessons,save)
                        else->Profile(p,lessons,save)
                    }
                }
            }
        }
    }
}

@Composable fun Welcome(p:Progress,save:(Progress)->Unit) {
    var name by rememberSaveable { mutableStateOf("Saurav") }
    Spacer(Modifier.height(10.dp))
    Bot(86)
    Label("ALGOFORGE   /   PYTHON")
    Heading("Learn to spot\nthe pattern.",36)
    Body("Start with five scores. Tap through an array, trace a loop and solve your first two-pointer challenge.")
    Panel {
        Label("YOUR FIRST ARRAY")
        Cells(listOf(82,95,71,88,90),selected=2)
        Body("The third score lives at index 2.")
    }
    OutlinedTextField(name,{name=it.take(30)},label={Text("Your name")},singleLine=true,modifier=Modifier.fillMaxWidth())
    Action("Start learning"){save(p.copy(name=name.trim().ifEmpty{"Saurav"}))}
}

@Composable fun Home(p:Progress,lessons:List<Lesson>,next:Lesson,start:()->Unit,go:(Int)->Unit) {
    val pos=p.positions[next.id]?:0
    val due=cards(p,lessons).count { (p.reviews[it.first]?.dueAt?:0)<=System.currentTimeMillis() }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Bot(40);Spacer(Modifier.width(10.dp));Heading("AlgoForge",21);Spacer(Modifier.weight(1f))
        Label("${p.xp} XP",colors.primary)
    }
    Heading("Hi, ${p.name}",30)
    Panel {
        Label("ARRAYS    /    LESSON ${(lessons.indexOf(next)+1).toString().padStart(2,'0')}",colors.primary)
        Heading(next.title,25)
        if(next.tasks.first().values.isEmpty()) Code(next.tasks.first().code) else Cells(next.tasks.first().values,selected=when(next.id) {
            "arrays.index" -> 2
            "arrays.reverse" -> next.tasks.first().values.lastIndex
            else -> 0
        })
        Body(if(pos==0) next.intro else "Continue at challenge ${pos+1} of ${next.tasks.size}.")
        Action(when {pos>0->"Resume lesson";next.id in p.completed->"Replay lesson";else->"Start lesson"},start)
    }
    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Panel(Modifier.weight(1f).clickable{go(3)}) { Label("RECALL");Heading("$due due",20) }
        Panel(Modifier.weight(1f).clickable{go(2)}) { Label("ARENA",colors.primary);Heading("Boss battles",18) }
    }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Heading("Arrays",20);Spacer(Modifier.weight(1f))
        TextButton(onClick={go(1)}) { Text("See lessons  →") }
    }
    LinearProgressIndicator(progress={p.completed.size.toFloat()/lessons.size},modifier=Modifier.fillMaxWidth().height(7.dp).clip(rounded),trackColor=colors.surfaceVariant)
    Body("${p.completed.size} of ${lessons.size} lessons complete")
    TextButton(onClick={go(2)}) { Text("Mastery   ${p.mastery.stars} / 5 stars") }
}

@Composable fun LessonView(l:Lesson,p:Progress,save:(Progress)->Unit,exit:()->Unit,finish:()->Unit,lab:Boolean,toggleLab:()->Unit) {
    val q=l.tasks[p.step]
    var pick by rememberSaveable { mutableStateOf("") }
    val correct=pick==q.answer
    fun select(value:String) {
        if(pick.isNotEmpty()) return
        pick=value
        if(value!=q.answer) save(p.submit(l,false))
    }
    Row(verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=exit){Icon(Icons.Default.Close,"Close lesson")}
        Label("ARRAYS   /   ${p.step+1} OF ${l.tasks.size}")
        Spacer(Modifier.weight(1f))
        if(l.id in patternModes || l.id in searchModes || l.id in mapModes || l.id in rangeModes || l.id in modes || l.id in pointerModes || l.id in setOf("arrays.insert","arrays.delete","arrays.slice","arrays.copy","arrays.cost"))
            TextButton(onClick=toggleLab){Text(if(lab)"Close lab" else "Open lab")}
    }
    LinearProgressIndicator(progress={(p.step+1f)/l.tasks.size},modifier=Modifier.fillMaxWidth().height(6.dp).clip(rounded),trackColor=colors.surfaceVariant)
    if(p.step==0) { Heading(l.title); Body(l.intro) }
    if(lab) Panel { Lab(l.id) }
    Panel {
        Code(q.code)
        Heading(q.prompt,20)
        if(q.values.isNotEmpty()) Cells(q.values,q.values.indexOfFirst{it.toString()==pick},
            choose=if(q.choices.isEmpty()) {v->select(v.toString())} else null)
        if(pick.isEmpty()) q.choices.chunked(if(q.choices.any{it.length>7}) 1 else 2).forEach { row ->
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                row.forEach { a ->
                    OutlinedButton(onClick={select(a)},modifier=Modifier.weight(1f).heightIn(min=50.dp),shape=RoundedCornerShape(12.dp)) {
                        Text(a,fontFamily=mono,color=colors.onSurface)
                    }
                }
            }
        }
    }
    if(pick.isNotEmpty()) {
        Label(if(correct)"CORRECT   /   $pick" else "CHECK YOUR ANSWER   /   $pick",if(correct) colors.tertiary else colors.error)
        Body(if(correct) q.why else q.hint,colors.onSurface)
        Action(if(correct)"Continue" else "Try again") {
            if(correct) {
                save(p.submit(l,true))
                if(p.step+1==l.tasks.size) finish()
            } else pick=""
        }
    } else Coach(q,p,save)
}
