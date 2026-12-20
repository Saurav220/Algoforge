package com.algoforge.app

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class LinkedTrackTest {
    @Test fun restoreRejectsUnrecognizedModelIdsAndOutOfRangeHydraState() {
        val p = Progress(name="Byte")
        for (bad in listOf(p.copy(linkedVerified=setOf("model.strings.unique")),
            p.copy(linkedVerified=setOf("model.linked.unknown")),
            p.copy(hydra=Boss(misses=-1)),p.copy(hydra=Boss(stage=6)),p.copy(hydra=Boss(run=-1)))) {
            assertThrows(IllegalArgumentException::class.java) { restore(export(bad),lessons) }
        }
    }

    @Test fun firstHydraRunCanBeSolvedFromThePrompts() {
        var p = Progress(name="Byte")
        for (input in listOf("False","new.next = prev.next","slow is fast","nxt","4")) {
            p=p.strike(input,Opponent.HYDRA)
        }
        assertEquals(Boss(stage=5),p.hydra)
        assertEquals(250,p.xp)
    }

    private val lessons by lazy {
        listOf("arrays","strings","advanced_strings","linked_lists").flatMap {
            Json.decodeFromString<List<Lesson>>(File("src/main/assets/$it.json").readText())
        }
    }

    @Test fun v13BackupStillResumesStringsAndDoesNotGrantNewTrophy() {
        val raw = checkNotNull(javaClass.getResource("/progress-v13.json")).readText()
        val p = restore(raw,lessons)
        assertEquals(raw,export(p))
        assertEquals(295,p.xp)
        assertEquals(1,p.mastery.stars)
        assertEquals(listOf("3","2","0"),p.strings.mixed.pending)
        assertEquals(1,p.stringExplained.size)
        assertEquals(1,Opponent.entries.count { p.encounter(it).cleared })
    }

    @Test fun completingAndReplayingUnlocksFourRealReviewsOnlyOnce() {
        val lesson = lessons[90]
        var p = Progress(name="Byte").submit(lessons[70],true)
        p = p.submit(lesson,false).submit(lesson,true)
        assertEquals(1,p.missed[lesson.tasks.first().id])
        assertTrue(cards(p,lessons).isEmpty())
        p = restore(export(p),lessons)
        assertEquals(lesson,p.recommend(lessons))
        assertEquals(lesson.tasks[1].id,p.cursors[p.current])
        repeat(7) { p=p.submit(lesson,true) }
        assertEquals(45,p.xp)
        assertEquals(lessons[91],p.recommend(lessons))
        assertEquals(lesson.tasks.map { it.id },cards(p,lessons).map { it.first })
        val key = lesson.tasks.first().id
        p = p.copy(reviews=mapOf(key to ReviewScheduler().schedule(null,Rating.GOOD,1800000000000L,id=key)))
        assertEquals(p,restore(export(p),lessons))
    }

    @Test fun linkedModelChecksMergeWithoutGrantingArrayOrStringStars() {
        val ids = (90..99).map { "model."+lessons[it].id }
        fun learn(keys: List<String>) = keys.fold(Progress(name="Byte")) { p,id -> p.explainModel(id) }
        val a = learn(ids.take(6))
        val b = learn(ids.drop(4))
        for (p in listOf(a.merge(b),b.merge(a))) {
            assertEquals(ids.toSet(),p.verifiedModels)
            assertEquals(0,p.mastery.stars)
            assertEquals(0,p.stringStars)
            assertEquals(p,p.explainModel(ids.first()))
            assertEquals(p,restore(export(p),lessons))
        }
        val invalid = a.copy(mastery=Mastery(explained=ids.toSet()))
        assertThrows(IllegalArgumentException::class.java) { restore(export(invalid),lessons) }
    }

    @Test fun hydraQuestionsAreReproducibleAndRematchesNeverFarmXp() {
        val foe = Opponent.entries.single { it.title=="Chain Hydra" }
        val base = Progress(name="Byte",bard=Boss(stage=5))
        var p = base
        val decks = mutableSetOf<List<String>>()
        val topics = mutableSetOf<String>()
        repeat(64) { run ->
            val qs = challenges(foe,run)
            assertEquals(qs,challenges(foe,run))
            assertEquals(5,qs.size)
            assertEquals(2,qs.count { it.typed })
            decks += qs.map { it.code }
            p = p.strike("?",foe)
            assertEquals(Boss(run,0,1),p.encounter(foe))
            assertEquals(p,p.rematch(foe))
            qs.forEachIndexed { i,q ->
                topics += q.lesson
                assertTrue(q.why.isNotBlank() && q.code.isNotBlank())
                assertEquals(if (q.typed) 1 else 3,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                p = p.strike(" "+q.answer+" ",foe)
                if (run<2) p = restore(export(p),lessons)
                assertEquals(i+1,p.encounter(foe).stage)
                if (i<4 && run==0) assertEquals(250,p.xp)
            }
            assertEquals(500,p.xp)
            assertEquals(p,p.strike("extra",foe))
            p = p.rematch(foe)
            assertEquals(500,p.xp)
        }
        assertEquals(lessons.drop(90).map { it.id }.toSet(),topics)
        assertTrue(decks.size>20)
        val older = base.copy(phantom=Boss(stage=5))
        for (merged in listOf(older.merge(p),p.merge(older))) {
            assertEquals(750,merged.xp)
            assertEquals(p.encounter(foe),merged.encounter(foe))
            assertEquals(merged,restore(export(merged),lessons))
        }
    }

    @Test fun linkedTrackKeepsItsOwnNumberingAndRecommendations() {
        val array = Lesson("arrays.index","Array","",emptyList())
        val a = Lesson("linked.nodes","Nodes","",emptyList())
        val b = Lesson("linked.search","Search","",emptyList())
        val catalog = listOf(array,a,b)
        assertEquals("LINKED LISTS",topic(a))
        assertEquals(1,lessonNumber(a,catalog))
        assertEquals(2,lessonNumber(b,catalog))
        val p = Progress(current=a.id, completed=setOf(a.id), positions=mapOf(array.id to 1))
        assertEquals(b,p.recommend(catalog))
    }

    @Test fun everyLinkedLessonHasSeparateCardsAndSearchableModels() {
        val catalog = listOf("arrays","strings","advanced_strings","linked_lists").flatMap {
            val asset = File("src/main/assets/$it.json")
            assertTrue("Missing lesson file $asset",asset.isFile)
            Json.decodeFromString<List<Lesson>>(asset.readText())
        }
        assertEquals(100,catalog.distinctBy { it.id }.size)
        assertEquals(403,catalog.flatMap { it.tasks }.distinctBy { it.id }.size)
        val linked = catalog.drop(90)
        assertEquals(10,linked.size)
        assertEquals(10,mentalModels.count { it.chapter=="Linked Lists" })
        linked.forEachIndexed { i,lesson ->
            assertEquals("LINKED LISTS",topic(lesson))
            assertEquals(i+1,lessonNumber(lesson,catalog))
            val model = mentalModels.single { it.id=="model.${lesson.id}" }
            assertEquals("Linked Lists",model.chapter)
            assertTrue(lesson.title.isNotBlank() && lesson.intro.isNotBlank())
            assertEquals(4,lesson.tasks.size)
            for (q in lesson.tasks) {
                assertTrue(q.id.startsWith(lesson.id+"."))
                assertTrue(listOf(q.code,q.prompt,q.guide,q.hint,q.why).all { it.isNotBlank() })
                assertNotEquals(q.hint,q.guide)
                assertNotEquals(q.prompt,model.checkPrompt)
                assertEquals(3,q.options.size)
                assertEquals(3,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
            }
        }
    }

    @Test fun linkedBossStaysSeparateFromPriorTrophies() {
        val foe = Opponent.entries.singleOrNull { it.title=="Chain Hydra" }
        assertNotNull("Missing Linked Lists encounter",foe)
        val before = Progress(name="Byte",phantom=Boss(stage=5))
        val after = before.strike("?",foe!!)
        assertEquals(1,after.encounter(foe).misses)
        assertEquals(250,after.xp)
        assertEquals(before.phantom,after.phantom)
    }
}
