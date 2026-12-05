package com.example.fixtrack_final.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
    @field:PrimaryKey
    val propertyId: String,
    val name: String,
    val address: String
)
