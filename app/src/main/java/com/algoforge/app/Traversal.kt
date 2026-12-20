package com.algoforge.app

import kotlinx.serialization.Serializable
import kotlin.random.Random

val modes=listOf("forward","backward","indices","enumerate","traversal","extrema","count","search","second","debug").map{"arrays.$it"}

data class Visit(val index:Int,val sum:Int,val low:Int,val high:Int,val second:Int?,val count:Int,val found:Int)

fun trace(mode:String,values:List<Int>,target:Int=3):List<Visit> = buildList {
    val order=if(mode=="arrays.backward") values.indices.reversed() else values.indices
    var total=0
    var count=0
    var high:Int?=null
    var low:Int?=null
    var second:Int?=null
    var found=-1
    for(i in order) {
        val x=values[i]
        total+=x
        if(low==null || x<low) low=x
        if(high==null || x>high) {
            second=high
            high=x
        } else if(x<high && (second==null || x>second)) second=x
        if(x==target) {
            count++
            if(found<0) found=i
        }
        add(Visit(i,total,low,high,second,count,found))
        if(mode=="arrays.search" && found>=0) break
    }
}

@Serializable
data class Boss(val run:Int=0,val stage:Int=0,val misses:Int=0) {
    val cleared get() = run>0 || stage==5
}
data class Challenge(val phase:String,val lesson:String,val prompt:String,val code:String,
    val answer:String,val options:List<String>,val why:String,val typed:Boolean=false)

fun battle(run:Int):List<Challenge> {
    val rng=Random(run)
    val a=if(run==0) listOf(4,7,2,7,5) else {
        val v=(1..9).shuffled(rng).take(4)
        (v+v.max()).shuffled(rng)
    }
    val peak=a.max()
    val first=a.indexOf(peak)
    val rank=a.distinct().sortedDescending()[1]
    val partial=a.take(3).sum()
    fun phase(title:String,topic:String,prompt:String,code:String,options:List<String>,why:String,typed:Boolean=false) =
        Challenge(title,"arrays.$topic",prompt,code,options.first(),options.shuffled(rng),why,typed)
    return listOf(
        phase("Recognise","search","Find the first position of $peak in this unsorted list. Which scan can stop as soon as it finds the answer?",
            "a = $a",listOf("Forward linear search","Count every match","Sort and use the new index"),
            "Search from index 0. The earliest match is the first one you visit."),
        phase("Trace","traversal","What is total immediately after the third visit?",
            "a = $a\ntotal = 0\nfor x in a:\n    total += x",
            listOf("$partial","${partial-a[2]}","${a.sum()}"),"The first three values are ${a.take(3).joinToString(" + ")}. Stop before index 3."),
        phase("Debug","extrema","All readings may be negative. Choose a correct replacement for the initial value.",
            "a = [-$peak, -$rank, -9]\nhigh = 0\nfor x in a:\n    high = max(high, x)",
            listOf("high = a[0]","high = len(a)","high = -1"),
            "Use a real reading as the initial maximum for a non-empty list. A guessed starting value can beat every reading."),
        phase("Complete","enumerate","Fill the gap with one Python keyword to keep the first match and end the loop.",
            "a = $a\nfound = -1\nfor i, x in enumerate(a):\n    if x == $peak:\n        found = i\n        ___",
            listOf("break"),"The first match is at index $first. Leave the loop immediately to protect it from later matches.",true),
        phase("Adapt","second","The highest score can repeat. Enter the second largest distinct value.",
            "scores = $a",listOf("$rank"),"Keep two different records. A repeat of the maximum $peak cannot fill the second slot.",true)
    )
}

enum class Opponent(val title:String,val nickname:String,val page:String) {
    GUARDIAN("Array Guardian","Guardian","boss"),
    SENTINEL("Shift Sentinel","Sentinel","sentinel"),
    WARDEN("Range Warden","Warden","warden"),
    ARBITER("Hash Arbiter","Arbiter","arbiter"),
    BREAKER("Bound Breaker","Breaker","breaker"),
    SOVEREIGN("Matrix Sovereign","Sovereign","sovereign"),
    BARD("Echo Bard","Bard","bard"),
    PHANTOM("Pattern Phantom","Phantom","phantom"),
    HYDRA("Chain Hydra","Hydra","hydra"),
    WEAVER("Link Weaver","Weaver","weaver")
}

fun Progress.encounter(opponent:Opponent)=when(opponent) {
    Opponent.GUARDIAN->boss
    Opponent.SENTINEL->sentinel
    Opponent.WARDEN->warden
    Opponent.ARBITER->arbiter
    Opponent.BREAKER->breaker
    Opponent.SOVEREIGN->sovereign
    Opponent.BARD->bard
    Opponent.PHANTOM->phantom
    Opponent.HYDRA->hydra
    Opponent.WEAVER->weaver
}
fun challenges(opponent:Opponent,run:Int)=when(opponent) {
    Opponent.GUARDIAN->battle(run)
    Opponent.SENTINEL->sentinelBattle(run)
    Opponent.WARDEN->wardenBattle(run)
    Opponent.ARBITER->arbiterBattle(run)
    Opponent.BREAKER->breakerBattle(run)
    Opponent.SOVEREIGN->sovereignBattle(run)
    Opponent.BARD->bardBattle(run)
    Opponent.PHANTOM->phantomBattle(run)
    Opponent.HYDRA->hydraBattle(run)
    Opponent.WEAVER->weaverBattle(run)
}
private fun Progress.recordEncounter(opponent:Opponent,value:Boss)=when(opponent) {
    Opponent.GUARDIAN->copy(boss=value)
    Opponent.SENTINEL->copy(sentinel=value)
    Opponent.WARDEN->copy(warden=value)
    Opponent.ARBITER->copy(arbiter=value)
    Opponent.BREAKER->copy(breaker=value)
    Opponent.SOVEREIGN->copy(sovereign=value)
    Opponent.BARD->copy(bard=value)
    Opponent.PHANTOM->copy(phantom=value)
    Opponent.HYDRA->copy(hydra=value)
    Opponent.WEAVER->copy(weaver=value)
}

fun Progress.strike(response:String,opponent:Opponent=Opponent.GUARDIAN):Progress {
    val state=encounter(opponent)
    if(state.stage==5) return this
    val q=challenges(opponent,state.run)[state.stage]
    if(response.trim()!=q.answer) return recordEncounter(opponent,state.copy(misses=state.misses+1))
    val next=state.copy(stage=state.stage+1)
    return recordEncounter(opponent,next).copy(dates=if(next.stage==5) dates+today() else dates)
}

fun Progress.rematch(opponent:Opponent=Opponent.GUARDIAN):Progress {
    val state=encounter(opponent)
    return if(state.stage==5) recordEncounter(opponent,Boss(run=state.run+1)) else this
}
