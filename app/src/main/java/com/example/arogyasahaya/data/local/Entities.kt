package com.example.arogyasahaya.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uuid: String = java.util.UUID.randomUUID().toString(),
    val ownerName: String = "", // Links to the user's name
    val name: String = "",
    val dosage: String = "",
    val morning: Boolean = false,
    val morningTime: String? = null,
    val afternoon: Boolean = false,
    val afternoonTime: String? = null,
    val night: Boolean = false,
    val nightTime: String? = null
)

@Entity(tableName = "vitals")
data class Vital(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uuid: String = java.util.UUID.randomUUID().toString(),
    val ownerName: String = "", // Links to the user's name
    val bp: String = "",
    val heartRate: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "profile")
data class Profile(
    @PrimaryKey val name: String = "", // Name is now the unique key
    val age: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val healthProblems: String = "",
    val emergencyContact: String = ""
)
