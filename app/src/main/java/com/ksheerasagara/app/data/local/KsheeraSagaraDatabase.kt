package com.ksheerasagara.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CowEntity::class,
        IncomeLogEntity::class,
        ExpenseLogEntity::class,
        PhotoEntity::class,
        ReviewEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class KsheeraSagaraDatabase : RoomDatabase() {
    abstract fun farmDao(): FarmDao

    companion object {
        @Volatile private var instance: KsheeraSagaraDatabase? = null

        fun get(context: Context): KsheeraSagaraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KsheeraSagaraDatabase::class.java,
                    "ksheera_sagara.db",
                ).build().also { instance = it }
            }
    }
}
