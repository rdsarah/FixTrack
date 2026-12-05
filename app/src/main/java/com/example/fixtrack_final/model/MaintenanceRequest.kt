package com.example.fixtrack_final.model

import java.util.Date

data class MaintenanceRequest(
    val id: String,
    val title: String,
    val description: String,
    val propertyAddress: String,
    val priority: Priority = Priority.MEDIUM,
    val status: Status = Status.PENDING,
    val createdAt: Date = Date()
) {
    enum class Priority { LOW, MEDIUM, HIGH, URGENT }
    enum class Status { PENDING, IN_PROGRESS, COMPLETED, CANCELLED }
}
