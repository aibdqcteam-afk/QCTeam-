package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        EmergencyRequest::class,
        ChatMessage::class,
        DonationHistory::class,
        Hospital::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lifedrop_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.appDao())
                }
            }
        }

        suspend fun populateDatabase(dao: AppDao) {
            // 1. Seed default users
            val adminUser = User(
                email = "admin@lifedrop.com",
                passwordHash = "admin123",
                fullName = "Dr. Sarah Mitchell (Admin)",
                bloodGroup = "AB+",
                age = 38,
                gender = "Female",
                locationCity = "Boston",
                phoneNumber = "+1 (555) 019-2834",
                isAvailable = false,
                isVerified = true,
                isAdmin = true
            )
            val demoDonor = User(
                email = "donor@lifedrop.com",
                passwordHash = "donor123",
                fullName = "Alex Rodriguez",
                bloodGroup = "O-", // universal donor!
                age = 27,
                gender = "Male",
                locationCity = "Boston",
                distanceKm = 1.2,
                phoneNumber = "+1 (555) 014-9988",
                lastDonationDate = "2026-02-15",
                isAvailable = true,
                isVerified = true,
                isAdmin = false
            )
            val demoRecipient = User(
                email = "user@lifedrop.com",
                passwordHash = "user123",
                fullName = "Emily Watson",
                bloodGroup = "A+",
                age = 24,
                gender = "Female",
                locationCity = "Quincy",
                distanceKm = 6.5,
                phoneNumber = "+1 (555) 017-3344",
                lastDonationDate = "",
                isAvailable = true,
                isVerified = false,
                isAdmin = false
            )

            dao.insertUser(adminUser)
            val loggedInDonorId = dao.insertUser(demoDonor).toInt()
            val loggedInRecipientId = dao.insertUser(demoRecipient).toInt()

            // Seed additional donors for search/listing
            val extraDonors = listOf(
                User(
                    email = "john.doe@gmail.com",
                    passwordHash = "donor123",
                    fullName = "John Doe",
                    bloodGroup = "A+",
                    age = 31,
                    gender = "Male",
                    locationCity = "Boston",
                    distanceKm = 0.8,
                    phoneNumber = "+1 (555) 021-4321",
                    lastDonationDate = "2026-03-01",
                    isAvailable = true,
                    isVerified = true
                ),
                User(
                    email = "clara.oswald@gmail.com",
                    passwordHash = "donor123",
                    fullName = "Clara Oswald",
                    bloodGroup = "O+",
                    age = 29,
                    gender = "Female",
                    locationCity = "Cambridge",
                    distanceKm = 3.4,
                    phoneNumber = "+1 (555) 024-5678",
                    lastDonationDate = "2026-01-10",
                    isAvailable = true,
                    isVerified = true
                ),
                User(
                    email = "marcus.vance@gmail.com",
                    passwordHash = "donor123",
                    fullName = "Marcus Vance",
                    bloodGroup = "B-",
                    age = 45,
                    gender = "Male",
                    locationCity = "Boston",
                    distanceKm = 2.1,
                    phoneNumber = "+1 (555) 088-1122",
                    lastDonationDate = "",
                    isAvailable = true,
                    isVerified = false
                ),
                User(
                    email = "lisa.ann@gmail.com",
                    passwordHash = "donor123",
                    fullName = "Lisa Chen",
                    bloodGroup = "AB-",
                    age = 23,
                    gender = "Female",
                    locationCity = "Brookline",
                    distanceKm = 4.8,
                    phoneNumber = "+1 (555) 055-6677",
                    lastDonationDate = "2025-11-20",
                    isAvailable = false, // Busy status
                    isVerified = true
                ),
                User(
                    email = "sam.wilson@gmail.com",
                    passwordHash = "donor123",
                    fullName = "Sam Wilson",
                    bloodGroup = "O-",
                    age = 35,
                    gender = "Male",
                    locationCity = "Quincy",
                    distanceKm = 8.1,
                    phoneNumber = "+1 (555) 044-8899",
                    lastDonationDate = "2026-04-12",
                    isAvailable = true,
                    isVerified = true
                )
            )
            for (donor in extraDonors) {
                dao.insertUser(donor)
            }

            // 2. Seed active emergency requests
            dao.insertRequest(
                EmergencyRequest(
                    patientName = "Donald Vance",
                    requiredBloodGroup = "O-",
                    hospitalName = "Boston Medical Center",
                    hospitalLocation = "850 Harrison Ave, Boston",
                    contactNumber = "+1 (555) 019-9922",
                    expiryHours = 12,
                    requesterName = "Marcus Vance",
                    urgencyStatus = "CRITICAL",
                    messageText = "Scheduled for urgent heart surgery. Extremely low stock of O negative."
                )
            )
            dao.insertRequest(
                EmergencyRequest(
                    patientName = "Sienna Miller",
                    requiredBloodGroup = "A+",
                    hospitalName = "Mass General Hospital",
                    hospitalLocation = "55 Fruit St, Boston",
                    contactNumber = "+1 (555) 033-4411",
                    expiryHours = 24,
                    requesterName = "Emily Watson",
                    urgencyStatus = "HIGH",
                    messageText = "Severe anemia post-delivery. Requires 2 pints of A Positive blood safely."
                )
            )
            dao.insertRequest(
                EmergencyRequest(
                    patientName = "Leo Tanaka",
                    requiredBloodGroup = "B+",
                    hospitalName = "Brigham and Women's Hospital",
                    hospitalLocation = "75 Francis St, Boston",
                    contactNumber = "+1 (555) 022-8800",
                    expiryHours = 48,
                    requesterName = "Yuki Tanaka",
                    urgencyStatus = "MEDIUM",
                    messageText = "Chemotherapy support. Platelets or whole-blood required in B positive group."
                )
            )

            // 3. Seed nearby hospitals and blood banks
            val hType = listOf(
                Hospital(
                    name = "Boston Medical Center (BMC)",
                    address = "850 Harrison Ave",
                    city = "Boston",
                    contactNumber = "+1 (617) 638-8000",
                    availableStocks = "O-: Critical, A+: Healthy, B+: Moderate",
                    latitude = 42.3353,
                    longitude = -71.0743,
                    distanceKm = 0.9
                ),
                Hospital(
                    name = "Massachusetts General Hospital (MGH)",
                    address = "55 Fruit St",
                    city = "Boston",
                    contactNumber = "+1 (617) 726-2000",
                    availableStocks = "O-: Low, O+: High, AB+: Healthy, A-: Low",
                    latitude = 42.3625,
                    longitude = -71.0691,
                    distanceKm = 2.4
                ),
                Hospital(
                    name = "Boston Children's Hospital Blood Bank",
                    address = "300 Longwood Ave",
                    city = "Boston",
                    contactNumber = "+1 (617) 355-6000",
                    availableStocks = "O-: Moderate, A+: Healthy, B-: Critical",
                    latitude = 42.3375,
                    longitude = -71.1039,
                    distanceKm = 3.1
                ),
                Hospital(
                    name = "American Red Cross Blood Donation Center",
                    address = "274 Tremont St",
                    city = "Boston",
                    contactNumber = "+1 (800) 733-2767",
                    availableStocks = "All Groups Welcome - Urgent Call for O- and B-",
                    latitude = 42.3503,
                    longitude = -71.0645,
                    distanceKm = 1.5
                )
            )
            dao.insertHospitals(hType)

            // 4. Seed user donation history for the demo donor
            dao.insertHistory(
                DonationHistory(
                    userId = loggedInDonorId,
                    donationDate = "2026-02-15",
                    hospitalName = "Massachusetts General Hospital",
                    pintsDonated = 1.0,
                    remarks = "Regular voluntary plasma donation. Smooth recovery."
                )
            )
            dao.insertHistory(
                DonationHistory(
                    userId = loggedInDonorId,
                    donationDate = "2025-10-10",
                    hospitalName = "American Red Cross Tremont",
                    pintsDonated = 1.5,
                    remarks = "Emergency request drive. Felt proud to save a life."
                )
            )

            // 5. Seed initial chat messages
            dao.insertMessage(
                ChatMessage(
                    chatRoomId = "${loggedInRecipientId}_${loggedInDonorId}",
                    senderId = loggedInRecipientId,
                    senderName = "Emily Watson",
                    receiverId = loggedInDonorId,
                    content = "Hi Alex, I saw you are available and have O- blood. Can you donate for a patient at BMC?",
                    timestamp = System.currentTimeMillis() - 600000
                )
            )
            dao.insertMessage(
                ChatMessage(
                    chatRoomId = "${loggedInRecipientId}_${loggedInDonorId}",
                    senderId = loggedInDonorId,
                    senderName = "Alex Rodriguez",
                    receiverId = loggedInRecipientId,
                    content = "Hello Emily! Yes, absolutely. I am universal O negative and available today. What hospital are they at?",
                    timestamp = System.currentTimeMillis() - 300000
                )
            )
        }
    }
}
