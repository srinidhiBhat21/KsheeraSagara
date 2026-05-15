package com.ksheerasagara.app.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ksheerasagara.app.data.local.KsheeraSagaraDatabase
import com.ksheerasagara.app.data.remote.FirebaseSyncService
import kotlinx.coroutines.tasks.await

class PendingSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val dao = KsheeraSagaraDatabase.get(applicationContext).farmDao()
        val firebase = FirebaseSyncService()

        return try {
            dao.pendingIncome().forEach { log ->
                firebase.incomeLogs.document(log.logId).set(log).await()
                dao.markIncomeSynced(log.logId)
            }
            dao.pendingExpenses().forEach { expense ->
                firebase.expenseLogs.document(expense.expenseId).set(expense).await()
                dao.markExpenseSynced(expense.expenseId)
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
