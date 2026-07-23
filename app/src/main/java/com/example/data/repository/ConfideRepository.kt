package com.example.data.repository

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
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ConfideRepository(
    private val userDao: UserDao,
    private val coachDao: CoachDao,
    private val callSessionDao: CallSessionDao,
    private val chatMessageDao: ChatMessageDao,
    private val paymentDao: PaymentDao,
    private val matchProfileDao: MatchProfileDao
) {
    // User & Auth
    fun getUserFlow(userId: String): Flow<UserEntity?> = userDao.getUserByIdFlow(userId)
    suspend fun getUser(userId: String): UserEntity? = userDao.getUserById(userId)
    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email)
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun addWalletBalance(userId: String, amount: Double) = userDao.addWalletBalance(userId, amount)

    // Coaches
    fun getAllCoachesFlow(): Flow<List<CoachEntity>> = coachDao.getAllCoachesFlow()
    fun getCoachesByCategoryFlow(category: String): Flow<List<CoachEntity>> {
        return if (category == "All") coachDao.getAllCoachesFlow()
        else coachDao.getCoachesByCategoryFlow(category)
    }
    fun getCoachByIdFlow(coachId: String): Flow<CoachEntity?> = coachDao.getCoachByIdFlow(coachId)
    suspend fun getCoachById(coachId: String): CoachEntity? = coachDao.getCoachById(coachId)
    suspend fun updateCoachStatus(coachId: String, status: String, busySince: Long?) {
        coachDao.updateCoachStatus(coachId, status, busySince)
    }
    suspend fun updateCoachAvailability(coachId: String, status: String) {
        coachDao.updateCoachStatus(coachId, status, if (status == "busy") System.currentTimeMillis() else null)
    }

    // Call Sessions
    fun getUserCallSessionsFlow(userId: String): Flow<List<CallSessionEntity>> = callSessionDao.getUserCallSessionsFlow(userId)
    fun getCoachCallSessionsFlow(coachId: String): Flow<List<CallSessionEntity>> = callSessionDao.getCoachCallSessionsFlow(coachId)
    fun getActiveCoachSessionFlow(coachId: String): Flow<CallSessionEntity?> = callSessionDao.getActiveCoachSessionFlow(coachId)

    suspend fun startCallSession(
        userId: String,
        coach: CoachEntity,
        mode: String // "audio", "video", "chat"
    ): CallSessionEntity {
        val rate = when (mode) {
            "audio" -> coach.audioRate
            "video" -> coach.videoRate
            "chat" -> coach.chatRate
            else -> coach.audioRate
        }
        val user = userDao.getUserById(userId) ?: throw IllegalStateException("User not found")
        val userPhoto = "img_coach_priya_1784795913894" // Placeholder avatar
        
        val sessionId = "session_${UUID.randomUUID().toString().take(8)}"
        val roomId = "room_${userId}_${coach.id}"
        
        val newSession = CallSessionEntity(
            id = sessionId,
            userId = userId,
            coachId = coach.id,
            coachName = coach.name,
            coachPhoto = coach.photoUrl,
            mode = mode,
            roomId = roomId,
            ratePerMinute = rate,
            startedAt = System.currentTimeMillis(),
            endedAt = null,
            minutesBilled = 0,
            amountCharged = 0.0,
            isEnded = false
        )
        
        callSessionDao.insertCallSession(newSession)
        // Mark coach as busy if audio or video
        if (mode == "audio" || mode == "video") {
            coachDao.updateCoachStatus(coach.id, "busy", System.currentTimeMillis())
        }
        return newSession
    }

    suspend fun processCallTick(sessionId: String): Pair<CallSessionEntity, Double> {
        val session = callSessionDao.getCallSessionById(sessionId)
            ?: throw IllegalStateException("Session not found")
        if (session.isEnded) return Pair(session, 0.0)

        val updatedMinutes = session.minutesBilled + 1
        val deduction = session.ratePerMinute.toDouble()
        val totalCharged = session.amountCharged + deduction

        val updatedSession = session.copy(
            minutesBilled = updatedMinutes,
            amountCharged = totalCharged
        )
        callSessionDao.updateCallSession(updatedSession)
        
        // Deduct from user's wallet balance
        userDao.addWalletBalance(session.userId, -deduction)
        val user = userDao.getUserById(session.userId)
        val remainingBalance = user?.walletBalance ?: 0.0

        return Pair(updatedSession, remainingBalance)
    }

    suspend fun endCallSession(sessionId: String) {
        val session = callSessionDao.getCallSessionById(sessionId) ?: return
        if (session.isEnded) return

        val endedSession = session.copy(
            endedAt = System.currentTimeMillis(),
            isEnded = true
        )
        callSessionDao.updateCallSession(endedSession)
        // Mark coach as available again
        coachDao.updateCoachStatus(session.coachId, "available", null)
    }

    // Chat Messages
    fun getChatMessagesFlow(roomId: String): Flow<List<ChatMessageEntity>> =
        chatMessageDao.getMessagesForRoomFlow(roomId)

    suspend fun sendMessage(roomId: String, senderId: String, senderName: String, content: String) {
        val message = ChatMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            roomId = roomId,
            senderId = senderId,
            senderName = senderName,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        chatMessageDao.insertMessage(message)
    }

    // Payments & Wallet Recharge
    fun getUserPaymentsFlow(userId: String): Flow<List<PaymentEntity>> =
        paymentDao.getUserPaymentsFlow(userId)

    suspend fun createRazorpayOrder(userId: String, amountRupees: Double): PaymentEntity {
        val orderId = "order_rzp_${UUID.randomUUID().toString().take(8)}"
        val payment = PaymentEntity(
            orderId = orderId,
            userId = userId,
            amountRupees = amountRupees,
            status = "created",
            createdAt = System.currentTimeMillis()
        )
        paymentDao.insertPayment(payment)
        return payment
    }

    suspend fun verifyAndCreditPayment(orderId: String, paymentId: String): Boolean {
        val payment = paymentDao.getPaymentByOrderId(orderId) ?: return false
        val updatedPayment = payment.copy(
            status = "paid",
            paymentId = paymentId,
            verifiedAt = System.currentTimeMillis()
        )
        paymentDao.updatePayment(updatedPayment)
        userDao.addWalletBalance(payment.userId, payment.amountRupees)
        return true
    }

    // Matrimonial Match Profiles
    fun getAllMatchProfilesFlow(): Flow<List<MatchProfileEntity>> = matchProfileDao.getAllMatchProfilesFlow()
    suspend fun toggleLikeMatchProfile(profileId: String, isLiked: Boolean) {
        matchProfileDao.updateLikedStatus(profileId, isLiked)
    }
}
