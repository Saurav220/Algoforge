package com.algoforge.app

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest

// v0.2 stored ordinal positions. Save the next question's permanent ID as well.
fun Progress.migrate(lessons:List<Lesson>):Progress {
    val catalog=lessons.associateBy { it.id }
    val resolved=positions.mapValues { (id,index) ->
        val tasks=catalog.getValue(id).tasks
        val key=cursors[id] ?: tasks[index].id
        tasks.indexOfFirst { it.id==key }.also { require(it>=0) }
    }
    return copy(positions=resolved,cursors=resolved.mapValues { (id,i)->catalog.getValue(id).tasks[i].id })
}

fun Progress.submit(l:Lesson,correct:Boolean):Progress {
    val q=l.tasks[positions[l.id]?:0]
    if(!correct) return copy(current=l.id,missed=missed+(q.id to (missed.getOrDefault(q.id,0)+1)))
    val next=answer(l.id,true,l.tasks.size)
    return next.copy(cursors=cursors+(l.id to l.tasks[next.step].id))
}

@Serializable private data class Archive(val app:String,val version:Int,val progress:Progress,val checksum:String)
private fun digest(p:Progress)=MessageDigest.getInstance("SHA-256")
    .digest(Json.encodeToString(p).toByteArray()).joinToString("") { "%02x".format(it) }

fun export(p:Progress)=Json.encodeToString(Archive("AlgoForge",1,p,digest(p)))

fun restore(raw:String, lessons:List<Lesson>):Progress {
    val archive=Json.decodeFromString<Archive>(raw)
    val p=archive.progress
    for (opponent in Opponent.entries) {
        val boss = p.encounter(opponent)
        require(boss.run in 0..100000000 && boss.stage in 0..5 && boss.misses in 0..100000000)
    }
    p.strings.validate()
    p.linked.validate()
    require(p.linkedVerified.all { it.startsWith("model.linked.") && it in mentalModelIds })
    // Older profiles can contain Strings checks here, but never Linked Lists.
    require(p.mastery.explained.all { it in mentalModelIds && !it.startsWith("model.linked.") })
    require(p.mastery.simulations in 0..100000000 && p.mastery.examBest in 0..10 && p.mastery.examRuns in 0..100000000)
    require(p.mastery.examTotal in 0..100000000 && p.mastery.examHits in 0..p.mastery.examTotal)
    require(p.mastery.independentSolves in 0..100000000 && p.mastery.firstExamPassedAt>=0L)
    require(!p.mastery.delayedPassed || p.mastery.firstExamPassedAt>0L)
    require(p.mastery.firstExamPassedAt==0L || p.mastery.examBest>=8)
    require(archive.app=="AlgoForge" && archive.version==1 && digest(p)==archive.checksum)
    val catalog=lessons.associateBy { it.id }
    val cards=lessons.flatMap { it.tasks }.map { it.id }.toSet()
    val unlocked=lessons.filter { it.id in p.completed }.flatMap { it.tasks }.map { it.id }.toSet()
    require(p.name.isNotBlank() && p.name.length<=30 && p.theme in setOf("Midnight","OLED","System","Paper"))
    require(p.current.isEmpty() || p.current in catalog)
    require(p.completed.all { it in catalog } && p.best in 0..100000000)
    require(p.positions.all { (id,i)->i in catalog.getValue(id).tasks.indices })
    require(p.cursors.keys.all { it in p.positions })
    require(p.missed.all { (id,n)->id in cards && n in 1..100000000 })
    require(p.help.all { (id,n)->id in cards && n in 1..3 })
    val date=java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).apply {
        isLenient=false
        timeZone=java.util.TimeZone.getTimeZone("UTC")
    }
    require(p.dates.all { it.length==10 && date.format(date.parse(it)!!)==it })
    p.reviews.forEach { (key,r) ->
        require(key in unlocked && key==r.id && r.repetitions>=0 && r.lapses>=0)
        require(r.firstReviewedAt in 0..r.lastReviewedAt && r.dueAt>r.lastReviewedAt)
        require(r.intervalDays>0 && r.intervalDays<=36500 && (r.stability?:1.0)>0 && (r.difficulty?:1.0) in 1.0..10.0)
    }
    return p.migrate(lessons)
}

private fun maxima(a:Map<String,Int>,b:Map<String,Int>)=(a.keys+b.keys).associateWith {
    maxOf(a[it]?:0,b[it]?:0)
}

fun Progress.merge(other:Progress):Progress {
    val furthest=maxima(positions,other.positions)
    val keys=furthest.mapNotNull { (id,n) ->
        val source=if(positions[id]==n) this else other
        source.cursors[id]?.let { id to it }
    }.toMap()
    val mergedExam=maxOf(mastery,other.mastery,compareBy(Mastery::examTotal,Mastery::examHits))
    val firstPassed=listOf(mastery.firstExamPassedAt,other.mastery.firstExamPassedAt).filter { it>0L }.minOrNull() ?: 0L
    val mergedMastery=Mastery(
        explained=mastery.explained+other.mastery.explained,
        simulations=maxOf(mastery.simulations,other.mastery.simulations),
        examBest=maxOf(mastery.examBest,other.mastery.examBest),
        examRuns=maxOf(mastery.examRuns,other.mastery.examRuns),
        examHits=mergedExam.examHits,
        examTotal=mergedExam.examTotal,
        independentSolves=maxOf(mastery.independentSolves,other.mastery.independentSolves),
        firstExamPassedAt=firstPassed,
        delayedPassed=mastery.delayedPassed || other.mastery.delayedPassed
    )
    return copy(mastery=mergedMastery,strings=strings.merge(other.strings),
        linked=linked.merge(other.linked),
        linkedVerified=linkedVerified+other.linkedVerified,
        weaver=maxOf(weaver,other.weaver,compareBy(Boss::run,Boss::stage,Boss::misses)),
        hydra=maxOf(hydra,other.hydra,compareBy(Boss::run,Boss::stage,Boss::misses)),
        sovereign=maxOf(sovereign,other.sovereign,compareBy(Boss::run,Boss::stage,Boss::misses)),
        bard=maxOf(bard,other.bard,compareBy(Boss::run,Boss::stage,Boss::misses)),
        phantom=maxOf(phantom,other.phantom,compareBy(Boss::run,Boss::stage,Boss::misses)),
        breaker=maxOf(breaker,other.breaker,compareBy(Boss::run,Boss::stage,Boss::misses)),
        arbiter=maxOf(arbiter,other.arbiter,compareBy(Boss::run,Boss::stage,Boss::misses)),
        warden=maxOf(warden,other.warden,compareBy(Boss::run,Boss::stage,Boss::misses)),
        sentinel=maxOf(sentinel,other.sentinel,compareBy(Boss::run,Boss::stage,Boss::misses)),
        boss=maxOf(boss,other.boss,compareBy(Boss::run,Boss::stage,Boss::misses)),
        completed=completed+other.completed,dates=dates+other.dates,best=maxOf(best,other.best),
        positions=furthest,cursors=keys,missed=maxima(missed,other.missed),help=maxima(help,other.help),
        reviews=(reviews.keys+other.reviews.keys).associateWith { key ->
            listOfNotNull(reviews[key],other.reviews[key]).maxBy { it.lastReviewedAt }
        })
}

fun frames(insert:Boolean,index:Int):List<List<Int?>> {
    val row=mutableListOf<Int?>(2,5,8)
    val trace=mutableListOf<List<Int?>>()
    if(insert) row.add(null)
    trace.add(row.toList())
    if(insert) {
        for(i in 2 downTo index) {
            row[i+1]=row[i];row[i]=null
            trace.add(row.toList())
        }
        row[index]=7
    } else {
        row[index]=null
        trace.add(row.toList())
        for(i in index+1..2) {
            row[i-1]=row[i];row[i]=null
            trace.add(row.toList())
        }
        row.removeAt(2)
    }
    trace.add(row.toList())
    return trace
}
