package com.example.data.repository

import com.example.data.database.MessageDao
import com.example.data.model.Message
import kotlinx.coroutines.flow.Flow

class MessageRepository(private val messageDao: MessageDao) {
    val allMessages: Flow<List<Message>> = messageDao.getAllMessages()

    fun getChatHistory(animalId: Int, partnerName: String): Flow<List<Message>> {
        return messageDao.getChatHistory(animalId, partnerName)
    }

    suspend fun insertMessage(message: Message): Long {
        return messageDao.insertMessage(message)
    }

    suspend fun deleteChat(animalId: Int, partnerName: String) {
        messageDao.deleteChat(animalId, partnerName)
    }
}
