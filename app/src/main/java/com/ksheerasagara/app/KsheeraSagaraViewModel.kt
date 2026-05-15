package com.ksheerasagara.app

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.ksheerasagara.app.data.Cow
import com.ksheerasagara.app.data.ExpenseLog
import com.ksheerasagara.app.data.FarmRepository
import com.ksheerasagara.app.data.IncomeLog
import com.ksheerasagara.app.data.Review
import com.ksheerasagara.app.data.UserProfile
import java.time.LocalDate

class KsheeraSagaraViewModel : ViewModel() {
    private val repository = FarmRepository()
    val version = mutableStateOf(0)

    val profile: UserProfile get() = repository.profile
    val cows: List<Cow> get() = repository.cows
    val incomes: List<IncomeLog> get() = repository.incomes
    val expenses: List<ExpenseLog> get() = repository.expenses
    val photos get() = repository.photos
    val reviews: List<Review> get() = repository.reviews
    val summary get() = repository.summary()

    fun setupProfile(fullName: String, farmName: String, location: String, cows: Int) {
        repository.updateProfile(UserProfile("+91", fullName, farmName, location, cows))
        bump()
    }

    fun addIncome(cowId: String, liters: Double, fat: Double, price: Double, date: LocalDate = LocalDate.now()) {
        repository.addIncome(IncomeLog(cowId = cowId, date = date, litersProduced = liters, fatPercentage = fat, pricePerLiter = price))
        bump()
    }

    fun addExpense(category: String, amount: Double, notes: String, date: LocalDate = LocalDate.now()) {
        repository.addExpense(ExpenseLog(category = category, amount = amount, date = date, notes = notes))
        bump()
    }

    fun addCow(name: String, breed: String, age: Int) {
        repository.addCow(Cow(name = name, breed = breed, age = age))
        bump()
    }

    fun addReview(rating: Int, text: String) {
        repository.addReview(Review(rating = rating, text = text))
        bump()
    }

    private fun bump() {
        version.value += 1
    }
}
