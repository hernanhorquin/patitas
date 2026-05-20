package com.example.data.database

import androidx.room.*
import com.example.data.model.Message
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE animalId = :animalId AND partnerName = :partnerName ORDER BY timestamp ASC")
    fun getChatHistory(animalId: Int, partnerName: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("DELETE FROM messages WHERE animalId = :animalId AND partnerName = :partnerName")
    suspend fun deleteChat(animalId: Int, partnerName: String)
}
