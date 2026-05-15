package com.ksheerasagara.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCow(cow: CowEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncome(log: IncomeLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(log: ExpenseLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhoto(photo: PhotoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: ReviewEntity)

    @Query("SELECT * FROM cows WHERE userId = :userId ORDER BY cowName")
    fun observeCows(userId: String): Flow<List<CowEntity>>

    @Query("SELECT * FROM income_logs WHERE userId = :userId AND date LIKE :monthPrefix || '%' ORDER BY date DESC")
    fun observeMonthlyIncome(userId: String, monthPrefix: String): Flow<List<IncomeLogEntity>>

    @Query("SELECT * FROM expense_logs WHERE userId = :userId AND date LIKE :monthPrefix || '%' ORDER BY date DESC")
    fun observeMonthlyExpenses(userId: String, monthPrefix: String): Flow<List<ExpenseLogEntity>>

    @Query("SELECT * FROM income_logs WHERE syncStatus = 'pending'")
    suspend fun pendingIncome(): List<IncomeLogEntity>

    @Query("SELECT * FROM expense_logs WHERE syncStatus = 'pending'")
    suspend fun pendingExpenses(): List<ExpenseLogEntity>

    @Query("UPDATE income_logs SET syncStatus = 'synced' WHERE logId = :id")
    suspend fun markIncomeSynced(id: String)

    @Query("UPDATE expense_logs SET syncStatus = 'synced' WHERE expenseId = :id")
    suspend fun markExpenseSynced(id: String)
}
