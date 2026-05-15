package com.ksheerasagara.app.data

import java.time.LocalDate
import java.util.UUID

data class UserProfile(
    val phoneNumber: String,
    val fullName: String = "",
    val farmName: String = "Ksheera-Sagara Farm",
    val location: String = "",
    val totalCows: Int = 5,
)

data class Cow(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val breed: String,
    val age: Int,
    val status: String = "Active",
    val addedOn: LocalDate = LocalDate.now(),
)

data class IncomeLog(
    val id: String = UUID.randomUUID().toString(),
    val cowId: String,
    val date: LocalDate,
    val litersProduced: Double,
    val fatPercentage: Double,
    val pricePerLiter: Double,
    val syncStatus: String = "pending",
) {
    val totalAmount: Double = litersProduced * pricePerLiter
}

data class ExpenseLog(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val amount: Double,
    val date: LocalDate,
    val notes: String = "",
    val syncStatus: String = "pending",
)

data class PhotoRecord(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val dateUploaded: LocalDate,
    val description: String = "",
)

data class Review(
    val id: String = UUID.randomUUID().toString(),
    val rating: Int,
    val text: String,
    val submittedAt: LocalDate = LocalDate.now(),
    val isVerifiedUser: Boolean = true,
)

data class DashboardSummary(
    val monthlyIncome: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val activeCows: Int,
    val averagePricePerLiter: Double,
)
