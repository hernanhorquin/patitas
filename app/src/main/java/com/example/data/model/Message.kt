package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val animalId: Int,
    val animalName: String,
    val animalImageUrl: String,
    val partnerName: String, // Chat partner (e.g. pet's owner or prospective adopter)
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isMine: Boolean // True if sent by current user, false if simulated partner reply
)
