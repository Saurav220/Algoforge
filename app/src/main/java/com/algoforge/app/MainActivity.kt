package com.algoforge.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@Entity
data class Snapshot(@PrimaryKey val id:Int=1,val payload:String)

@Dao interface History {
    @Query("SELECT payload FROM Snapshot WHERE id=1")
    suspend fun load():String?
    @Upsert suspend fun save(value:Snapshot)
}

@Database(entities=[Snapshot::class],version=1,exportSchema=false)
abstract class ForgeDb:RoomDatabase() {
    abstract fun history():History
}

class ForgeModel(app:Application):AndroidViewModel(app) {
    private val db=Room.databaseBuilder(app,ForgeDb::class.java,"forge.db").build()
    private val writes=Channel<Progress>(Channel.UNLIMITED)
    var progress by mutableStateOf<Progress?>(null)
        private set
    var lessons by mutableStateOf<List<Lesson>>(emptyList())
        private set
    var error by mutableStateOf("")
    init {
        viewModelScope.launch {
            try {
                lessons=withContext(Dispatchers.IO) {
                    listOf("arrays.json", "strings.json", "advanced_strings.json", "linked_lists.json", "advanced_linked_lists.json").flatMap { file ->
                        app.assets.open(file).bufferedReader().use { Json.decodeFromString<List<Lesson>>(it.readText()) }
                    }
                }
                progress=db.history().load()?.let { Json.decodeFromString<Progress>(it).migrate(lessons) } ?: Progress()
                for(state in writes) {
                    db.history().save(Snapshot(payload=Json.encodeToString(state)))
                }
            } catch(e:Exception) {
                if(e is CancellationException) throw e
                error="Study data unavailable. Reopen AlgoForge to retry."
            }
        }
    }
    fun update(p:Progress) {
        progress=p
        writes.trySend(p)
    }
    override fun onCleared() { writes.close(); db.close() }
}

class MainActivity:ComponentActivity() {
    private val model by viewModels<ForgeModel>()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Forge(model) }
    }
}
