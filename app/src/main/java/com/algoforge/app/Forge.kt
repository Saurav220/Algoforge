package com.algoforge.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

@Composable fun Forge(model: ForgeModel) {
    val p = model.progress
    val lessons = model.lessons
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var page by rememberSaveable { mutableStateOf("") }
    var stringMode by rememberSaveable { mutableStateOf(StringMode.MIXED) }
    var linkMode by rememberSaveable { mutableStateOf(LinkMode.MIXED) }
    var reviewLab by rememberSaveable { mutableStateOf("") }
    var chapter by rememberSaveable { mutableIntStateOf(0) }
    val chipScroll = rememberScrollState()
    var earnedLessonXp by rememberSaveable { mutableStateOf(false) }
    var openLab by rememberSaveable { mutableStateOf(false) }
    val tabs = listOf("Home", "Learn", "Arena", "Library", "Profile")
    val icons = listOf(Icons.Default.Home, Icons.AutoMirrored.Filled.List, Icons.Default.PlayArrow, Icons.Default.Star, Icons.Default.Person)
    val theme = when (p?.theme) {
        "Paper" -> light
        "OLED" -> oled
        "System" -> if (isSystemInDarkTheme()) dark else light
        else -> dark
    }
    val view = androidx.compose.ui.platform.LocalView.current
    val isLightTheme = theme.background.luminance() >= 0.5f
    SideEffect {
        val window = (view.context as android.app.Activity).window
        val bars = androidx.core.view.WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = isLightTheme
        bars.isAppearanceLightNavigationBars = isLightTheme
    }
    MaterialTheme(colorScheme = theme, typography = forgeTypography) {
        if (model.error.isNotBlank() || p == null) {
            Surface(Modifier.fillMaxSize()) {
                Box(contentAlignment = Alignment.Center) { Heading(model.error.ifBlank { "AlgoForge" }) }
            }
            return@MaterialTheme
        }
        val save = model::update
        val opponent = Opponent.entries.find { it.page == page }
        val lesson = lessons.find { it.id == p.current } ?: lessons.first()
        val next = p.recommend(lessons)
        fun start(l: Lesson, lab: Boolean = false) { save(p.copy(current = l.id)); openLab = lab; page = "lesson" }
        fun closePage() {
            when (page) {
                "stringsTest", "stringsResults", "stringsModels" -> page="stringsHub"
                "reviewLab" -> page="stringsResults"
                "linkedTest", "linkedResults", "linkedModels" -> page="linkedHub"
                "linkedReviewLab" -> page="linkedResults"
                "" -> tab=0
                else -> page=""
            }
        }
        fun openStrings() { page="stringsHub" }
        fun openLinkedMastery() { page="linkedHub" }
        fun openLinks() { chapter=if (p.current in AdvancedLinkTopic.byId) 10 else 9; tab=1; page="" }
        BackHandler(enabled = page != "" || tab != 0) { closePage() }
        Scaffold(
            containerColor = colors.background,
            bottomBar = {
                if (p.name.isNotEmpty() && page == "") {
                    Column(Modifier.fillMaxWidth().background(colors.surfaceContainerLow)) {
                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        NavigationBar(
                            containerColor = colors.surfaceContainerLow,
                            tonalElevation = 0.dp
                        ) {
                            tabs.forEachIndexed { i, t ->
                                val selected = i == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { tab = i },
                                    icon = { Icon(icons[i], null) },
                                    label = {
                                        Text(
                                            t,
                                            fontFamily = display,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = colors.primaryContainer,
                                        selectedIconColor = colors.primary,
                                        selectedTextColor = colors.primary,
                                        unselectedIconColor = colors.onSurfaceVariant,
                                        unselectedTextColor = colors.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { insets ->
            key(tab, page, chapter, if (page=="stringsTest") p.strings[stringMode].pending.size else 0, if (page=="linkedTest") p.linked[linkMode].pending.size else 0, opponent?.let { p.encounter(it).stage } ?: 0, p.name.isBlank(), if (page == "lesson") lesson.id else "", if (page == "lesson") p.step else 0) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(insets)
                        .imePadding()
                        .verticalScroll(key(openLab) { rememberScrollState() })
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        p.name.isBlank() -> Welcome(p, save)
                        page == "arraysHub" -> {
                            StringHeader("Arrays Mastery",::closePage)
                            MasteryHub(p,{ page="exam" },{ page="delayed" })
                        }
                        page == "exam" || page == "delayed" -> ExamSession(p, page == "delayed", save) { page = ""; tab = 2 }
                        opponent != null -> Guardian(p, opponent, save, { page = ""; tab = 2 }, { id ->
                            tab = 2
                            start(lessons.first { it.id == id }, true)
                        })
                        page == "stringsHub" -> StringMasteryHub(p,::closePage,{ page="stringsModels" },
                            { mode -> stringMode=mode; page="stringsTest" },
                            { mode -> stringMode=mode; page="stringsResults" })
                        page == "stringsTest" -> StringSession(p,stringMode,save,::closePage) { page="stringsResults" }
                        page == "stringsResults" -> StringResults(p,stringMode,::closePage) { id ->
                            reviewLab=id
                            page="reviewLab"
                        }
                        page == "reviewLab" -> {
                            val target=lessons.first { it.id==reviewLab }
                            StringHeader("Targeted practice",::closePage)
                            Heading(target.title,19)
                            Body(target.intro)
                            Panel(accent=colors.secondary) {
                                if (target.id in AdvancedTopic.byId) {
                                    val topic=AdvancedTopic.byId.getValue(target.id)
                                    var method by rememberSaveable { mutableStateOf(topic) }
                                    AdvancedPlayer(topic,method) { method=it }
                                } else StringLab(target.id)
                            }
                            SecondaryAction("Return to review",action=::closePage)
                        }
                        page == "stringsModels" -> {
                            StringHeader("Strings models",::closePage)
                            MentalModelsView(p,save,stringsOnly=true)
                        }
                        page == "linkedHub" -> LinkMasteryHub(p,::closePage,{ page="linkedModels" },
                            { mode -> linkMode=mode; page="linkedTest" },
                            { mode -> linkMode=mode; page="linkedResults" })
                        page == "linkedTest" -> LinkSession(p,linkMode,save,::closePage) { page="linkedResults" }
                        page == "linkedResults" -> LinkResults(p,linkMode,::closePage) { id ->
                            reviewLab=id
                            page="linkedReviewLab"
                        }
                        page == "linkedReviewLab" -> {
                            val target=lessons.first { it.id==reviewLab }
                            StringHeader("Targeted practice",::closePage)
                            if (target.id in AdvancedLinkTopic.byId) AdvancedLinkLab(target,::closePage)
                            else LinkLab(target,::closePage)
                            SecondaryAction("Return to review",action=::closePage)
                        }
                        page == "linkedModels" -> {
                            StringHeader("Linked Lists models",::closePage)
                            MentalModelsView(p,save,linkedOnly=true)
                        }
                        page == "advLinkDrill" -> PatternDrill("ADVANCED LINKED LISTS","Back to Advanced",::advancedLinkSprint,{ page = "" }) { id ->
                            start(lessons.first { it.id == id }, true)
                        }
                        page == "linkDrill" -> PatternDrill("LINKED LISTS","Back to Linked Lists",::linkSprint,{ page = "" }) { id ->
                            start(lessons.first { it.id == id }, true)
                        }
                        page == "stringDrill" -> PatternDrill("ADVANCED STRINGS","Back to Advanced",::patternSprint,{ page = "" }) { id ->
                            start(lessons.first { it.id == id }, true)
                        }
                        page == "lesson" -> LessonView(lesson, p, save, { page = "" }, {
                            earnedLessonXp = lesson.id !in p.completed
                            page = "done"
                        }, openLab, { openLab = !openLab })
                        page == "done" -> {
                            Panel(accent = colors.tertiary) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Box(
                                        Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                                            .background(colors.surfaceContainerHigh)
                                            .border(1.dp, colors.tertiary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) { Bot(56) }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Label(topic(lesson) + "   /   " + lesson.title.uppercase(), colors.tertiary)
                                        Heading("Lesson complete", 24)
                                    }
                                }
                                Body("You finished all ${lesson.tasks.size} challenges. Your recall cards are ready in the library.")
                                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Label("TOTAL EXPERIENCE", colors.primary)
                                        Heading("${p.xp} XP", 28)
                                    }
                                    StatusPill(if (earnedLessonXp) "+45 XP" else "REPLAY", colors.tertiary)
                                }
                                Body("45 XP per lesson and 250 XP per boss, awarded once each.")
                            }
                            Action("Back home") { page = ""; tab = 0 }
                            if (next != lesson) SecondaryAction("Next • ${next.title}") { start(next) }
                        }
                        tab == 0 -> Home(p, lessons, next, { start(next) }, { tab = it }, ::openStrings, { page="arraysHub" }, ::openLinkedMastery)
                        tab == 1 -> {
                            Label("LEARNING PATH   /   PYTHON")
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ForgeChip(chapter < 7, { if (chapter >= 7) chapter = 0 }, "Arrays")
                                ForgeChip(chapter in 7..8, {
                                    if (chapter !in 7..8) chapter = if (p.current in AdvancedTopic.byId) 8 else 7
                                }, "Strings")
                                ForgeChip(chapter in 9..10, {
                                    if (chapter !in 9..10) chapter = if (p.current in AdvancedLinkTopic.byId) 10 else 9
                                }, "Linked Lists")
                            }
                            if (chapter in 9..10) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ForgeChip(chapter == 9, { chapter = 9 }, "Foundations")
                                ForgeChip(chapter == 10, { chapter = 10 }, "Advanced")
                                ForgeChip(false, ::openLinkedMastery, "Mastery")
                            } else if (chapter in 7..8) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ForgeChip(chapter == 7, { chapter = 7 }, "Foundations")
                                ForgeChip(chapter == 8, { chapter = 8 }, "Advanced")
                                ForgeChip(false, ::openStrings, "Mastery")
                            } else if (chapter < 7) Row(
                                Modifier.fillMaxWidth().horizontalScroll(chipScroll),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Basics", "Traversal", "Pointers", "Ranges", "Maps", "Search", "Patterns").forEachIndexed { index, title ->
                                    ForgeChip(chapter == index, { chapter = index }, title)
                                }
                            }
                            if (chapter == 10) {
                                val advLinked = lessons.filter { it.id in AdvancedLinkTopic.byId }
                                val completed = advLinked.count { it.id in p.completed }
                                val recommended = p.recommend(advLinked)
                                Heading("Advanced Linked Lists", 24)
                                Body("Reverse sublists and k-groups, fold, partition, add digits, rotate, sort and build an LRU cache.")
                                Label("$completed / ${advLinked.size} LESSONS COMPLETE")
                                ForgeProgressBar(completed.toFloat() / advLinked.size, color = colors.secondary, height = 5.dp)
                                val verb = when {
                                    (p.positions[recommended.id] ?: 0) > 0 -> "Resume"
                                    recommended.id in p.completed -> "Replay"
                                    else -> "Start"
                                }
                                Action("$verb   •   ${recommended.title}") { start(recommended) }
                                LabGridPanel("ADVANCED LABS", AdvancedLinkTopic.entries.map { it.tile }) { n ->
                                    start(advLinked.first { it.id == AdvancedLinkTopic.entries[n].id }, true)
                                }
                                SecondaryAction("Spot the pattern   •   5 questions") { page = "advLinkDrill" }
                                BossEntry(p, Opponent.WEAVER) { page = Opponent.WEAVER.page }
                                Label("11–20   /   ADVANCED LINKED LISTS")
                            } else if (chapter == 9) {
                                val linked = lessons.filter { it.id in LinkTopic.byId }
                                val completed = linked.count { it.id in p.completed }
                                val recommended = p.recommend(linked)
                                Heading("Linked Lists",24)
                                Body("Follow a node, change a link and predict where the next pointer lands.")
                                Label("$completed / ${linked.size} LESSONS COMPLETE")
                                ForgeProgressBar(completed.toFloat()/linked.size,color=colors.secondary,height=5.dp)
                                val verb = when {
                                    (p.positions[recommended.id] ?: 0)>0 -> "Resume"
                                    recommended.id in p.completed -> "Replay"
                                    else -> "Start"
                                }
                                Action("$verb   •   ${recommended.title}") { start(recommended) }
                                LabGridPanel("POINTER LABS",LinkTopic.entries.map { it.tile }) { n ->
                                    start(linked.first { it.id==LinkTopic.entries[n].id },true)
                                }
                                SecondaryAction("Spot the pattern   •   5 questions") { page="linkDrill" }
                                BossEntry(p,Opponent.HYDRA) { page=Opponent.HYDRA.page }
                                Label("01–10   /   LINKED LISTS")
                            } else if (chapter == 8) {
                                val topics = AdvancedTopic.entries
                                val completed = p.completed.count { it in AdvancedTopic.byId }
                                Heading("Advanced Strings", 24)
                                Body("Reuse partial matches, verify hash hits and shrink windows. Predict a result before you step through it.")
                                Label("$completed / ${topics.size} LESSONS COMPLETE")
                                ForgeProgressBar(completed.toFloat() / topics.size, color = colors.secondary, height = 5.dp)
                                LabGridPanel("TRACE LABS", topics.map { it.tile }) { n ->
                                    start(lessons.first { it.id == topics[n].id }, true)
                                }
                                SecondaryAction("Spot the pattern   •   5 questions") { page = "stringDrill" }
                                BossEntry(p, Opponent.PHANTOM) { page = Opponent.PHANTOM.page }
                                Label("11–20   /   ADVANCED STRINGS")
                            } else if (chapter == 7) {
                                Heading("Strings", 24)
                                Body("Read Python slices, compare words and slide a window over text.")
                                Label("${p.completed.count { it in stringModes }} / ${stringModes.size} LESSONS COMPLETE")
                                LabGridPanel("STRING LABS", listOf("Slice", "Build", "Clean", "Counts", "Palindrome",
                                    "Anagram", "Subsequence", "Distinct", "Matches", "Encode")) { n ->
                                    start(lessons.first { it.id == stringModes[n] }, true)
                                }
                                BossEntry(p, Opponent.BARD) { page = "bard" }
                            } else if (chapter == 6) {
                                Heading("Dutch flag, intervals, diff & matrices", 24)
                                Body("Partition in one pass, merge timelines, apply range deltas and walk 2D grids.")
                                LabGridPanel(
                                    "ADVANCED PATTERN LABS",
                                    listOf("Dutch flag", "Cyclic sort", "Missing #", "Merge", "Greedy end", "Diff array", "Grid scan", "Spiral / 90°", "XOR / vote", "Pick pattern")
                                ) { n -> start(lessons.first { it.id == patternModes[n] }, true) }
                                BossEntry(p, Opponent.SOVEREIGN) { page = "sovereign" }
                            } else if (chapter == 5) {
                                Heading("Prefix/suffix, Kadane & binary search", 24)
                                Body("Build two-sided passes, track best subarrays and halve monotonic search spaces.")
                                LabGridPanel(
                                    "SEARCH & ORDER LABS",
                                    listOf("Left × right", "Zeroes", "Kadane", "All negative", "Sort cost", "Sort key", "Binary search", "Bounds", "On answer", "Pick pass")
                                ) { n -> start(lessons.first { it.id == searchModes[n] }, true) }
                                BossEntry(p, Opponent.BREAKER) { page = "breaker" }
                            } else if (chapter == 4) {
                                Heading("Hashing, windows & prefix maps", 24)
                                Body("Look up complements, expand windows and count subarrays with negative numbers.")
                                LabGridPanel(
                                    "MAP & WINDOW LABS",
                                    listOf("Seen set", "Frequencies", "Two sum", "Grouping", "Grow window", "Distinct", "Window trap", "Zero seed", "Sum = k", "Pick tool")
                                ) { n -> start(lessons.first { it.id == mapModes[n] }, true) }
                                BossEntry(p, Opponent.ARBITER) { page = "arbiter" }
                            } else if (chapter == 3) {
                                Heading("Subarrays, subsequences & subsets", 24)
                                Body("Select positions, compare patterns and trace sums across a range.")
                                LabGridPanel(
                                    "RANGE LABS",
                                    listOf("Highlight", "Enumerate", "Fixed width", "Running sum", "Subsequence", "Subsets", "Bitmask", "Mixed drill", "Prefix sums", "Growth")
                                ) { n -> start(lessons.first { it.id == rangeModes[n] }, true) }
                                BossEntry(p, Opponent.WARDEN) { page = "warden" }
                            } else if (chapter == 2) {
                                Heading("In-place & two pointers", 24)
                                Body("Watch each swap or write. Compare pair searches on the same sorted input.")
                                LabGridPanel(
                                    "POINTER LABS",
                                    listOf("Swap", "Reversal", "Rotate", "Brute force", "Pair sum", "Read / write", "Move zeroes", "Deduplicate", "Remove", "Compare")
                                ) { n -> start(lessons.first { it.id == pointerModes[n] }, true) }
                                BossEntry(p, Opponent.SENTINEL) { page = "sentinel" }
                            } else if (chapter == 1) {
                                Heading("Traversal & aggregation", 24)
                                Body("Choose a loop to trace. Edit the values, predict the next state and step through the Python code.")
                                LabGridPanel(
                                    "LOOP LABS",
                                    listOf("Forward", "Reverse", "Index", "Enumerate", "Sum", "Min / max", "Count", "Search", "Second", "Debug")
                                ) { n -> start(lessons.first { it.id == modes[n] }, true) }
                                BossEntry(p) { page = "boss" }
                            } else {
                                Heading("Array Fundamentals", 24)
                                Body("Choose any lesson. Tap Continue to save each step. Open a lab in lessons 6–10 to experiment.")
                                val basicLabs = listOf("insert" to "Insert", "delete" to "Delete", "slice" to "Slice", "copy" to "Copy", "cost" to "Cost")
                                LabGridPanel("INTERACTIVE LABS", basicLabs.map { it.second }, columns = 3) { n ->
                                    start(lessons.first { it.id == "arrays.${basicLabs[n].first}" }, true)
                                }
                            }
                            lessons.forEachIndexed { i, l ->
                                val section = when (l.id) {
                                    in AdvancedLinkTopic.byId -> 10
                                    in LinkTopic.byId -> 9
                                    in AdvancedTopic.byId -> 8; in stringModes -> 7; in patternModes -> 6; in searchModes -> 5; in mapModes -> 4
                                    in rangeModes -> 3; in pointerModes -> 2; in modes -> 1; else -> 0
                                }
                                if (section != chapter) return@forEachIndexed
                                if (i == 60) Label("61–70   /   ADVANCED ARRAY PATTERNS")
                                if (i == 50) Label("51–60   /   PREFIX/SUFFIX, KADANE & BINARY SEARCH")
                                if (i == 40) Label("41–50   /   HASHING, WINDOWS & PREFIX MAPS")
                                if (i == 30) Label("31–40   /   RANGES AND SELECTIONS")
                                if (i == 20) Label("21–30   /   IN-PLACE & POINTERS")
                                if (i in listOf(0, 5)) Label(if (i == 0) "01–05   /   INDEXING" else "06–10   /   OPERATIONS")
                                val resuming = (p.positions[l.id] ?: 0) > 0
                                val done = l.id in p.completed
                                Panel(
                                    mod = Modifier.clickable { start(l) },
                                    accent = when {
                                        resuming -> colors.primary
                                        done -> colors.tertiary
                                        else -> null
                                    }
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = colors.surfaceContainerHigh,
                                            border = BorderStroke(1.dp, colors.outlineVariant)
                                        ) {
                                            Text(
                                                lessonNumber(l, lessons).toString().padStart(2, '0'),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                fontFamily = mono,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        StatusPill(
                                            text = when {
                                                resuming -> "RESUME"
                                                done -> "COMPLETED  ✓"
                                                else -> "${l.tasks.size} CHALLENGES"
                                            },
                                            color = when {
                                                resuming -> colors.primary
                                                done -> colors.tertiary
                                                else -> colors.onSurfaceVariant
                                            }
                                        )
                                    }
                                    Heading(l.title, 19)
                                    Body(l.intro)
                                }
                            }
                        }
                        tab == 2 -> Arena(p, save, { page = it.page }, { page = "exam" }, { page = "delayed" }, ::openStrings, ::openLinkedMastery)
                        tab == 3 -> Library(p, lessons, save)
                        else -> Profile(p, lessons, save, ::openStrings, ::openLinks, ::openLinkedMastery)
                    }
                }
            }
        }
    }
}

@Composable private fun LabGridPanel(
    eyebrow: String,
    labels: List<String>,
    columns: Int = 2,
    onSelect: (Int) -> Unit
) {
    Panel {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Label(eyebrow)
            Label("${labels.size} LABS", colors.onSurfaceVariant)
        }
        labels.withIndex().toList().chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { (n, text) ->
                    Surface(
                        onClick = { onSelect(n) },
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text,
                                fontFamily = display,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (columns == 2) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (n == 0) colors.secondary else colors.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable fun Welcome(p: Progress, save: (Progress) -> Unit) {
    var name by rememberSaveable { mutableStateOf("Saurav") }
    Spacer(Modifier.height(12.dp))
    Box(
        modifier = Modifier
            .size(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) { Bot(74) }
    Label("ALGOFORGE   /   PYTHON")
    Heading("Learn to spot\nthe pattern.", 34)
    Body("Start with five scores. Tap through an array, trace a loop and solve your first two-pointer challenge.")
    Panel(accent = colors.secondary) {
        Label("YOUR FIRST ARRAY")
        Cells(listOf(82, 95, 71, 88, 90), selected = 2)
        Body("The third score lives at index 2.")
    }
    OutlinedTextField(
        name,
        { name = it.take(30) },
        label = { Text("Your name") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Action("Start learning") { save(p.copy(name = name.trim().ifEmpty { "Saurav" })) }
}

@Composable fun Home(p: Progress, lessons: List<Lesson>, next: Lesson, start: () -> Unit, go: (Int) -> Unit, strings: () -> Unit, arrays: () -> Unit, links: () -> Unit) {
    val pos = p.positions[next.id] ?: 0
    val due = cards(p, lessons).count { (p.reviews[it.first]?.dueAt ?: 0) <= System.currentTimeMillis() }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) { Bot(30) }
        Spacer(Modifier.width(10.dp))
        Heading("AlgoForge", 20)
        Spacer(Modifier.weight(1f))
        Surface(
            shape = CircleShape,
            color = colors.primaryContainer,
            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.4f))
        ) {
            Row(
                Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(colors.primary))
                Text("${p.xp} XP", fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.primary)
            }
        }
    }
    Heading("Hi, ${p.name}", 28)
    Panel(accent = colors.primary) {
        Label("${topic(next)}   /   LESSON ${lessonNumber(next, lessons).toString().padStart(2, '0')}", colors.primary)
        Heading(next.title, 22)
        val preview = next.tasks[pos]
        if (preview.values.isEmpty()) Code(preview.code, header = "PYTHON")
        else Cells(
            preview.values,
            selected = when {
                pos > 0 -> -1
                next.id == "arrays.index" -> 2
                next.id == "arrays.reverse" -> preview.values.lastIndex
                else -> 0
            }
        )
        Body(if (pos == 0) next.intro else "Continue at challenge ${pos + 1} of ${next.tasks.size}.")
        Action(when { pos > 0 -> "Resume lesson"; next.id in p.completed -> "Replay lesson"; else -> "Start lesson" }, start)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Panel(Modifier.weight(1f).clickable { go(3) }, accent = colors.secondary) {
            Label("RECALL", colors.secondary)
            Heading("$due due", 19)
        }
        Panel(Modifier.weight(1f).clickable { go(2) }, accent = colors.primary) {
            Label("ARENA", colors.primary)
            Heading("Boss battles", 18)
        }
    }
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Heading("Study progress", 18)
            Spacer(Modifier.weight(1f))
            Text(
                "See lessons  →",
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = colors.primary,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { go(1) }.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        ForgeProgressBar(p.completed.size.toFloat() / lessons.size.coerceAtLeast(1), color = colors.primary, height = 7.dp)
        Label("${p.completed.size} of ${lessons.size} lessons complete", colors.onSurfaceVariant)
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        MasteryLink("Arrays",p.mastery.stars,arrays)
        MasteryLink("Strings",p.stringStars,strings)
        MasteryLink("Linked Lists",p.linkedStars,links)
        val pending=p.strings.mixed.pending.size
        when {
            p.strings.ready(retentionClock(p.strings)) -> SecondaryAction("Take Strings retention check",action=strings)
            pending>0 -> SecondaryAction("Resume Strings exam   •   $pending/10 saved",action=strings)
        }
        val linkPending=p.linked.mixed.pending.size
        when {
            p.linked.ready(linkedRetentionClock(p.linked)) -> SecondaryAction("Take Linked Lists retention check",action=links)
            linkPending>0 -> SecondaryAction("Resume Linked Lists exam   •   $linkPending/10 saved",action=links)
        }
    }
}

@Composable
private fun MasteryLink(track:String,stars:Int,open:()->Unit) {
    Row(
        modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .clickable(onClick=open).heightIn(min=42.dp),
        verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.SpaceBetween
    ) {
        Text("$track Mastery   $stars / 5",fontFamily=display,fontWeight=FontWeight.SemiBold,
            fontSize=14.sp,color=colors.onSurface,modifier=Modifier.weight(1f))
        repeat(5) { idx ->
            val earned=idx<stars
            Text(if(earned) "★" else "☆",fontSize=17.sp,
                color=if(earned) colors.tertiary else colors.outline)
        }
    }
}

@Composable fun LessonView(l: Lesson, p: Progress, save: (Progress) -> Unit, exit: () -> Unit, finish: () -> Unit, lab: Boolean, toggleLab: () -> Unit) {
    val q = l.tasks[p.step]
    var pick by rememberSaveable { mutableStateOf("") }
    val correct = pick == q.answer
    fun select(value: String) {
        if (pick.isNotEmpty()) return
        pick = value
        if (value != q.answer) save(p.submit(l, false))
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = exit) { Icon(Icons.Default.Close, "Close lesson", tint = colors.onSurface) }
        Label("${topic(l)}   /   ${p.step + 1} OF ${l.tasks.size}")
        Spacer(Modifier.weight(1f))
        if (l.id in AdvancedLinkTopic.byId || l.id in LinkTopic.byId || l.id in AdvancedTopic.byId || l.id in stringModes || l.id in patternModes || l.id in searchModes || l.id in mapModes || l.id in rangeModes || l.id in modes || l.id in pointerModes || l.id in setOf("arrays.insert", "arrays.delete", "arrays.slice", "arrays.copy", "arrays.cost")) {
            TextButton(onClick = toggleLab) {
                Text(if (lab) "Close lab" else "Open lab", color = colors.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    ForgeProgressBar((p.step + 1f) / l.tasks.size, color = colors.primary, height = 6.dp)
    if (lab && l.id in AdvancedLinkTopic.byId) {
        AdvancedLinkLab(l, toggleLab)
        return
    }
    if (lab && l.id in LinkTopic.byId) {
        LinkLab(l, toggleLab)
        return
    }
    if (lab && l.id in AdvancedTopic.byId) {
        AdvancedLab(l, toggleLab)
        return
    }
    if (p.step == 0) { Heading(l.title); Body(l.intro) }
    if (lab) Panel(accent = colors.secondary) { Lab(l.id) }
    Panel {
        Code(q.code, header = "PYTHON")
        Heading(q.prompt, 20)
        if (q.values.isNotEmpty()) {
            Cells(
                q.values,
                q.values.indexOfFirst { it.toString() == pick },
                choose = if (q.choices.isEmpty()) { v -> select(v.toString()) } else null
            )
        }
        if (pick.isEmpty()) {
            val useSingle = q.choices.any { it.length > 7 }
            q.choices.chunked(if (useSingle) 1 else 2).forEachIndexed { rIdx, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEachIndexed { cIdx, a ->
                        val letter = ('A' + (if (useSingle) rIdx else rIdx * 2 + cIdx)).toString()
                        ChoiceButton(
                            text = a,
                            badge = if (useSingle) letter else null,
                            mod = Modifier.weight(1f),
                            centered = !useSingle,
                            onClick = { select(a) }
                        )
                    }
                }
            }
        }
    }
    if (pick.isNotEmpty()) {
        Panel(accent = if (correct) colors.tertiary else colors.error) {
            StatusPill(
                if (correct) "CORRECT   /   $pick" else "CHECK YOUR ANSWER   /   $pick",
                if (correct) colors.tertiary else colors.error
            )
            Body(if (correct) q.why else q.hint, colors.onSurface)
            Action(if (correct) "Continue" else "Try again") {
                if (correct) {
                    save(p.submit(l, true))
                    if (p.step + 1 == l.tasks.size) finish()
                } else pick = ""
            }
        }
    } else Coach(q, p, save)
}
