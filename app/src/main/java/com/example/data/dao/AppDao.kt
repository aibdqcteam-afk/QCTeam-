package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- USER / DONOR OPERATIONS ---
    @Query("SELECT * FROM users ORDER BY isAvailable DESC, fullName ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE isAdmin = 0 ORDER BY fullName ASC")
    fun getAllDonors(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserByIdFlow(id: Int): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Int)


    // --- EMERGENCY REQUESTS ---
    @Query("SELECT * FROM emergency_requests ORDER BY createdTimestamp DESC")
    fun getAllActiveRequests(): Flow<List<EmergencyRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: EmergencyRequest): Long

    @Delete
    suspend fun deleteRequest(request: EmergencyRequest)

    @Query("DELETE FROM emergency_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Int)


    // --- REAL-TIME CHAT MESSAGES ---
    @Query("SELECT * FROM chat_messages WHERE chatRoomId = :chatRoomId ORDER BY timestamp ASC")
    fun getMessagesForRoom(chatRoomId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long


    // --- DONATION HISTORIES ---
    @Query("SELECT * FROM donation_history WHERE userId = :userId ORDER BY donationDate DESC")
    fun getHistoryForUser(userId: Int): Flow<List<DonationHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: DonationHistory): Long


    // --- HOSPITALS & BLOOD BANKS ---
    @Query("SELECT * FROM hospitals ORDER BY distanceKm ASC")
    fun getAllHospitals(): Flow<List<Hospital>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospital(hospital: Hospital): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospitals(hospitals: List<Hospital>)
}
