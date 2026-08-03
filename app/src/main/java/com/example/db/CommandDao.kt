package com.example.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CommandDao {
    @Query("SELECT * FROM local_commands WHERE enabled = 1")
    suspend fun getEnabledCommands(): List<CommandEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommand(command: CommandEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommands(commands: List<CommandEntity>)

    @Query("SELECT COUNT(*) FROM local_commands")
    suspend fun getCommandCount(): Int
}
