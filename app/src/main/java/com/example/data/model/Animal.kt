package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "animals")
data class Animal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val breed: String,
    val age: String,
    val location: String, // City name
    val description: String,
    val imageUrlsString: String, // Comma-separated list of image paths/URLs
    val ownerName: String,
    val ownerPhone: String = "",
    val isMine: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    // Helper to get image URL list
    fun getImageList(): List<String> {
        if (imageUrlsString.isBlank()) return emptyList()
        return imageUrlsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
