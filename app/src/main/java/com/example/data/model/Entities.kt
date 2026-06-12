package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val passwordHash: String, // simple mock auth password storage
    val fullName: String,
    val bloodGroup: String, // e.g. "A+", "O-", etc.
    val age: Int,
    val gender: String,
    val locationCity: String,
    val distanceKm: Double = 0.0, // simulated distance
    val phoneNumber: String,
    val profilePicRes: String = "ic_donor_avatar", // asset avatar standard identifier
    val lastDonationDate: String = "", // formatted string or empty
    val isAvailable: Boolean = true,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "emergency_requests")
data class EmergencyRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val requiredBloodGroup: String,
    val hospitalName: String,
    val hospitalLocation: String, // city or exact full address
    val contactNumber: String,
    val expiryHours: Int = 24,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val requesterName: String, // requester's display name
    val urgencyStatus: String = "CRITICAL", // CRITICAL, HIGH, MEDIUM
    val messageText: String = ""
) : Serializable

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatRoomId: String, // e.g. "user1_user2"
    val senderId: Int,
    val senderName: String,
    val receiverId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "donation_history")
data class DonationHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val donationDate: String,
    val hospitalName: String,
    val pintsDonated: Double = 1.0,
    val remarks: String = ""
) : Serializable

@Entity(tableName = "hospitals")
data class Hospital(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val city: String,
    val contactNumber: String,
    val availableStocks: String, // format, e.g. "A+: 12, O-: 5"
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double = 2.4
) : Serializable
