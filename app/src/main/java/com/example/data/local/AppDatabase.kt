package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.PointRule
import com.example.data.model.PointTransaction
import com.example.data.model.RewardItem
import com.example.data.model.RewardRedemption
import com.example.data.model.Student
import com.example.data.model.UserAccount

@Database(
    entities = [
        Student::class,
        PointTransaction::class,
        PointRule::class,
        RewardItem::class,
        RewardRedemption::class,
        UserAccount::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun pointTransactionDao(): PointTransactionDao
    abstract fun pointRuleDao(): PointRuleDao
    abstract fun rewardDao(): RewardDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sikap_character_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
