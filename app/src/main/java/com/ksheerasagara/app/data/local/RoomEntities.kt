package com.ksheerasagara.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phoneNumber: String,
    val fullName: String,
    val farmName: String,
    val location: String,
    val createdAt: Long,
    val lastLogin: Long,
    val totalCows: Int,
)

@Entity(tableName = "cows")
data class CowEntity(
    @PrimaryKey val cowId: String,
    val userId: String,
    val cowName: String,
    val breed: String,
    val age: Int,
    val status: String,
    val addedOn: String,
)

@Entity(tableName = "income_logs")
data class IncomeLogEntity(
    @PrimaryKey val logId: String,
    val userId: String,
    val cowId: String,
    val date: String,
    val litersProduced: Double,
    val fatPercentage: Double,
    val pricePerLiter: Double,
    val totalAmount: Double,
    val timestamp: Long,
    val syncStatus: String,
)

@Entity(tableName = "expense_logs")
data class ExpenseLogEntity(
    @PrimaryKey val expenseId: String,
    val userId: String,
    val category: String,
    val amount: Double,
    val date: String,
    val notes: String,
    val timestamp: Long,
    val syncStatus: String,
)

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey val photoId: String,
    val userId: String,
    val photoUrl: String,
    val category: String,
    val dateUploaded: Long,
    val description: String,
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val reviewId: String,
    val userId: String,
    val starRating: Int,
    val reviewText: String,
    val submittedAt: Long,
    val isVerifiedUser: Boolean,
)
