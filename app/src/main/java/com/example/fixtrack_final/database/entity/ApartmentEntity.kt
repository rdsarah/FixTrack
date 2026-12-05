package com.example.fixtrack_final.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "apartments",
    foreignKeys = [
        ForeignKey(
            entity = FloorEntity::class,
            parentColumns = ["floorId"],
            childColumns = ["floorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["floorId"])]
)
data class ApartmentEntity(
    @field:PrimaryKey
    val apartmentId: String,
    val floorId: String,
    val unitNumber: String
)
