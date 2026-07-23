package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.CallSessionDao
import com.example.data.dao.ChatMessageDao
import com.example.data.dao.CoachDao
import com.example.data.dao.MatchProfileDao
import com.example.data.dao.PaymentDao
import com.example.data.dao.UserDao
import com.example.data.model.CallSessionEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CoachEntity
import com.example.data.model.MatchProfileEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CoachEntity::class,
        CallSessionEntity::class,
        ChatMessageEntity::class,
        PaymentEntity::class,
        MatchProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ConfideDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun coachDao(): CoachDao
    abstract fun callSessionDao(): CallSessionDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun paymentDao(): PaymentDao
    abstract fun matchProfileDao(): MatchProfileDao

    companion object {
        @Volatile
        private var INSTANCE: ConfideDatabase? = null

        fun getDatabase(context: Context): ConfideDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ConfideDatabase::class.java,
                    "confide_database"
                )
                    .addCallback(ConfideDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class ConfideDatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialData(database)
                }
            }
        }

        private suspend fun populateInitialData(db: ConfideDatabase) {
            // Seed default user
            db.userDao().insertUser(
                UserEntity(
                    id = "user_demo",
                    email = "demo@confide.app",
                    name = "Aarav Sharma",
                    walletBalance = 100.0,
                    role = "user",
                    claimedFreeBalance = true
                )
            )

            // Seed coach user for switching roles
            db.userDao().insertUser(
                UserEntity(
                    id = "coach_demo_user",
                    email = "priya@confide.app",
                    name = "Dr. Priya Sharma",
                    walletBalance = 4850.0,
                    role = "coach",
                    coachId = "c1",
                    claimedFreeBalance = true
                )
            )

            // Seed Coaches
            val initialCoaches = listOf(
                CoachEntity(
                    id = "c1",
                    name = "Dr. Priya Sharma",
                    photoUrl = "img_coach_priya_1784795913894",
                    category = "Coach",
                    rating = 4.9,
                    reviewCount = 284,
                    responseTime = "~2 min",
                    quote = "Guiding couples toward deeper alignment, transparent values, and lifelong companionship.",
                    isVerified = true,
                    callStatus = "available",
                    audioRate = 10,
                    videoRate = 18,
                    chatRate = 6
                ),
                CoachEntity(
                    id = "c2",
                    name = "Pandit Arjun Shastri",
                    photoUrl = "img_coach_arjun_1784795928450",
                    category = "Astrologer",
                    rating = 4.8,
                    reviewCount = 512,
                    responseTime = "~1 min",
                    quote = "Vedic Kundali matching, Guna Milan, and planetary guidance for marital harmony.",
                    isVerified = true,
                    callStatus = "available",
                    audioRate = 10,
                    videoRate = 18,
                    chatRate = 6
                ),
                CoachEntity(
                    id = "c3",
                    name = "Ananya Roy",
                    photoUrl = "img_coach_ananya_1784795944270",
                    category = "Listener",
                    rating = 4.95,
                    reviewCount = 189,
                    responseTime = "~3 min",
                    quote = "A safe, empathetic ear to talk about marriage anxiety, family expectations, and relationship worries.",
                    isVerified = true,
                    callStatus = "busy",
                    busySince = System.currentTimeMillis() - 300000,
                    estimatedFreeInMinutes = 12,
                    audioRate = 10,
                    videoRate = 18,
                    chatRate = 6
                ),
                CoachEntity(
                    id = "c4",
                    name = "Vikramaditya Verma",
                    photoUrl = "img_coach_priya_1784795913894",
                    category = "Coach",
                    rating = 4.7,
                    reviewCount = 98,
                    responseTime = "~5 min",
                    quote = "Specialized in pre-marital conflict resolution, family dynamics, and emotional intimacy.",
                    isVerified = true,
                    callStatus = "available",
                    audioRate = 10,
                    videoRate = 18,
                    chatRate = 6
                )
            )
            db.coachDao().insertCoaches(initialCoaches)

            // Seed Matrimonial Profiles
            val profiles = listOf(
                MatchProfileEntity(
                    id = "p1",
                    name = "Sanya Mehta",
                    age = 27,
                    profession = "Software Architect, Tech Co.",
                    location = "Mumbai, Maharashtra",
                    bio = "Passionate about classical music, weekend hikes, and thoughtful conversations about life.",
                    photoUrl = "img_coach_priya_1784795913894",
                    matchPercentage = 94,
                    isLiked = false
                ),
                MatchProfileEntity(
                    id = "p2",
                    name = "Rohan Malhotra",
                    age = 29,
                    profession = "Investment Banker, FinCorp",
                    location = "Bengaluru, Karnataka",
                    bio = "Avid reader, marathon runner, looking for a meaningful soulmate grounded in core values.",
                    photoUrl = "img_coach_arjun_1784795928450",
                    matchPercentage = 89,
                    isLiked = true
                ),
                MatchProfileEntity(
                    id = "p3",
                    name = "Kavya Deshmukh",
                    age = 26,
                    profession = "Product Designer, DesignStudio",
                    location = "Pune, Maharashtra",
                    bio = "Loves pottery, filter coffee, and deep family traditions balanced with modern independence.",
                    photoUrl = "img_coach_ananya_1784795944270",
                    matchPercentage = 91,
                    isLiked = false
                )
            )
            db.matchProfileDao().insertProfiles(profiles)

            // Seed initial chat messages for Priya
            val initialRoom = "room_user_demo_c1"
            val chatMessages = listOf(
                ChatMessageEntity(
                    id = "msg_1",
                    roomId = initialRoom,
                    senderId = "c1",
                    senderName = "Dr. Priya Sharma",
                    content = "Namaste Aarav! Welcome to Confide Café. How can I assist your relationship journey today?",
                    timestamp = System.currentTimeMillis() - 120000
                ),
                ChatMessageEntity(
                    id = "msg_2",
                    roomId = initialRoom,
                    senderId = "user_demo",
                    senderName = "Aarav Sharma",
                    content = "Hi Dr. Priya, I wanted to discuss how to handle family expectations regarding Kundali Gunas.",
                    timestamp = System.currentTimeMillis() - 60000
                )
            )
            db.chatMessageDao().insertMessages(chatMessages)
        }
    }
}
