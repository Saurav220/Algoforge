package com.algoforge.app

import kotlinx.serialization.Serializable

@Serializable
data class Progress(
    val name: String = "",
    val theme: String = "Midnight",
    val current: String = "",
    val cursors:Map<String,String> = emptyMap(),
    val help:Map<String,Int> = emptyMap(),
    val positions: Map<String,Int> = emptyMap(),
    val completed: Set<String> = emptySet(),
    val missed: Map<String,Int> = emptyMap(),
    val reviews: Map<String,ReviewRecord> = emptyMap(),
    val best: Int = 0,
    val dates: Set<String> = emptySet(),
    val boss: Boss = Boss(),
    val sentinel: Boss = Boss(),
    val warden: Boss = Boss(),
    val arbiter: Boss = Boss(),
    val breaker: Boss = Boss(),
    val sovereign: Boss = Boss(),
    val mastery: Mastery = Mastery(),
    val bard: Boss = Boss(),
    val phantom: Boss = Boss(),
    val strings: StringsMastery = StringsMastery(),
    val hydra: Boss = Boss(),
    val linkedVerified: Set<String> = emptySet(),
    val weaver: Boss = Boss(),
    val linked: LinkedMastery = LinkedMastery()
) {
    val step get() = positions[current] ?: 0
    val xp get() = completed.size * 45 + 250 * Opponent.entries.count { encounter(it).cleared }

    fun answer(id:String, correct:Boolean, count:Int):Progress {
        val index = positions[id] ?: 0
        val key = "$id:$index"
        if (!correct) return copy(current=id, missed=missed + (key to (missed.getOrDefault(key,0)+1)))
        val done = index+1 == count
        return copy(current=id, positions=positions + (id to if(done) 0 else index+1),
            completed=if(done) completed+id else completed,
            dates=if(done) dates+today() else dates)
    }
}

fun today() = java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).format(java.util.Date())

@Serializable
data class Lesson(val id:String,val title:String,val intro:String,val tasks:List<Question>)

@Serializable
data class Question(val id:String,val guide:String,val prompt:String,val code:String,val values:List<Int>,val choices:List<String>,
    val answer:String,val hint:String,val why:String) {
    val options get() = choices.ifEmpty { values.map(Int::toString) }
}

data class PairRound(val nums:List<Int>,val target:Int,val left:Int=0,val right:Int=nums.lastIndex) {
    val total get() = nums[left]+nums[right]
    val move get() = when {
        total < target -> "Move L right"
        total > target -> "Move R left"
        else -> "Found pair"
    }
    fun next() = when {
        total < target -> copy(left=left+1)
        total > target -> copy(right=right-1)
        else -> this
    }
    companion object {
        fun generate(): PairRound {
            val nums=(1..19).shuffled().take(5).sorted()
            val target=nums.flatMapIndexed { i,v -> nums.drop(i+1).map { it+v } }
                .filter { it!=nums.first()+nums.last() }.random()
            return PairRound(nums,target)
        }
    }
}
