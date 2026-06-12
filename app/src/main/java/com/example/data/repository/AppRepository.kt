package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    val allUsers: Flow<List<User>> = appDao.getAllUsers()
    val allDonors: Flow<List<User>> = appDao.getAllDonors()
    val allActiveRequests: Flow<List<EmergencyRequest>> = appDao.getAllActiveRequests()
    val allHospitals: Flow<List<Hospital>> = appDao.getAllHospitals()

    fun getUserByIdFlow(id: Int): Flow<User?> = appDao.getUserByIdFlow(id)

    suspend fun getUserById(id: Int): User? = appDao.getUserById(id)

    suspend fun getUserByEmail(email: String): User? = appDao.getUserByEmail(email)

    suspend fun insertUser(user: User): Long = appDao.insertUser(user)

    suspend fun updateUser(user: User) = appDao.updateUser(user)

    suspend fun deleteUser(user: User) = appDao.deleteUser(user)

    suspend fun deleteUserById(id: Int) = appDao.deleteUserById(id)

    suspend fun insertRequest(request: EmergencyRequest): Long = appDao.insertRequest(request)

    suspend fun deleteRequest(request: EmergencyRequest) = appDao.deleteRequest(request)

    suspend fun deleteRequestById(id: Int) = appDao.deleteRequestById(id)

    fun getMessagesForRoom(chatRoomId: String): Flow<List<ChatMessage>> = appDao.getMessagesForRoom(chatRoomId)

    suspend fun insertMessage(message: ChatMessage): Long = appDao.insertMessage(message)

    fun getHistoryForUser(userId: Int): Flow<List<DonationHistory>> = appDao.getHistoryForUser(userId)

    suspend fun insertHistory(history: DonationHistory): Long = appDao.insertHistory(history)

    suspend fun insertHospital(hospital: Hospital): Long = appDao.insertHospital(hospital)
}
