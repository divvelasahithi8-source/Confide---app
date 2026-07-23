package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val orderId: String,
    val userId: String,
    val amountRupees: Double,
    val status: String, // "created", "paid", "verify_failed"
    val paymentId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long? = null
)
