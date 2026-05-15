package com.ksheerasagara.app.data

import java.time.LocalDate
import java.time.YearMonth

class FarmRepository {
    var profile = UserProfile(
        phoneNumber = "+919876543210",
        fullName = "Demo Farmer",
        farmName = "Ksheera-Sagara Farm",
        location = "Mandya",
        totalCows = 5,
    )
        private set

    val cows = mutableListOf(
        Cow(name = "Ganga", breed = "Jersey", age = 5),
        Cow(name = "Kamadhenu", breed = "HF", age = 4),
        Cow(name = "Nandini", breed = "Gir", age = 6),
        Cow(name = "Kaveri", breed = "Sahiwal", age = 3),
        Cow(name = "Lakshmi", breed = "Jersey", age = 5),
    )

    val incomes = mutableListOf<IncomeLog>()
    val expenses = mutableListOf<ExpenseLog>()
    val photos = mutableListOf(
        PhotoRecord(category = "Milk Slip", dateUploaded = LocalDate.now().minusDays(2), description = "Morning collection slip"),
        PhotoRecord(category = "Medicine Bill", dateUploaded = LocalDate.now().minusDays(6), description = "Veterinary visit"),
    )
    val reviews = mutableListOf(
        Review(rating = 5, text = "Very useful for daily milk account tracking."),
        Review(rating = 4, text = "Expense category view helps me plan fodder purchases."),
    )

    init {
        val today = LocalDate.now()
        cows.forEachIndexed { index, cow ->
            incomes += IncomeLog(cowId = cow.id, date = today.minusDays(index.toLong()), litersProduced = 9.5 + index, fatPercentage = 4.0 + (index * 0.1), pricePerLiter = 36.0)
            incomes += IncomeLog(cowId = cow.id, date = today.minusDays((index + 8).toLong()), litersProduced = 8.0 + index, fatPercentage = 3.8 + (index * 0.1), pricePerLiter = 35.0)
        }
        expenses += ExpenseLog(category = "Fodder", amount = 12600.0, date = today.minusDays(4), notes = "Monthly feed stock")
        expenses += ExpenseLog(category = "Medicine & Veterinary", amount = 2800.0, date = today.minusDays(6), notes = "Checkup")
        expenses += ExpenseLog(category = "Labor & Wages", amount = 5600.0, date = today.minusDays(10), notes = "Helper wages")
        expenses += ExpenseLog(category = "Electricity", amount = 1200.0, date = today.minusDays(12), notes = "Pump usage")
    }

    fun updateProfile(newProfile: UserProfile) {
        profile = newProfile
    }

    fun summary(month: YearMonth = YearMonth.now()): DashboardSummary {
        val monthlyIncomes = incomes.filter { YearMonth.from(it.date) == month }
        val monthlyExpenses = expenses.filter { YearMonth.from(it.date) == month }
        val income = monthlyIncomes.sumOf { it.totalAmount }
        val expense = monthlyExpenses.sumOf { it.amount }
        val activeCows = cows.count { it.status == "Active" }
        val avgPrice = monthlyIncomes.map { it.pricePerLiter }.average().takeUnless { it.isNaN() } ?: 0.0
        return DashboardSummary(income, expense, income - expense, activeCows, avgPrice)
    }

    fun addIncome(log: IncomeLog) {
        incomes += log
    }

    fun addExpense(log: ExpenseLog) {
        expenses += log
    }

    fun addCow(cow: Cow) {
        cows += cow
    }

    fun addReview(review: Review) {
        reviews += review
    }
}
