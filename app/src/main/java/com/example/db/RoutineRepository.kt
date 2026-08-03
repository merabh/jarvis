package com.example.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject

data class ActionItem(val action: String, val parameter: String)

class RoutineRepository(private val routineDao: RoutineDao) {
    val allRoutines: Flow<List<RoutineEntity>> = routineDao.getAllRoutines()

    suspend fun saveRoutine(name: String, triggerPhrase: String, actions: List<ActionItem>) {
        val jsonArray = JSONArray()
        actions.forEach {
            val obj = JSONObject()
            obj.put("action", it.action)
            obj.put("parameter", it.parameter)
            jsonArray.put(obj)
        }
        val entity = RoutineEntity(
            routineName = name,
            triggerPhrase = triggerPhrase,
            actionsJson = jsonArray.toString()
        )
        routineDao.insertRoutine(entity)
    }

    suspend fun deleteRoutine(id: Int) {
        routineDao.deleteRoutineById(id)
    }

    suspend fun toggleRoutine(id: Int, enabled: Boolean) {
        routineDao.updateRoutineStatus(id, enabled)
    }
    
    suspend fun seedDefaultRoutines() {
        val routines = allRoutines.firstOrNull()
        if (routines == null || routines.isEmpty()) {
            saveRoutine(
                "Study Mode", 
                "study mode on", 
                listOf(
                    ActionItem("SET_DND", "true"),
                    ActionItem("SET_TIMER", "30")
                )
            )
            saveRoutine(
                "Sleep Mode", 
                "good night", 
                listOf(
                    ActionItem("SET_DND", "true"),
                    ActionItem("SET_ALARM", "07:00")
                )
            )
            saveRoutine(
                "Morning Mode", 
                "good morning", 
                listOf(
                    ActionItem("SET_DND", "false"),
                    ActionItem("SET_VOLUME", "50")
                )
            )
        }
    }
}
