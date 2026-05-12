package com.example.arogyasahaya.data.repository

import com.example.arogyasahaya.data.local.*
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val db: AppDatabase) {

    // Medicine operations
    fun getMedicinesByUser(userName: String): Flow<List<Medicine>> = db.medicineDao().getMedicinesByUser(userName)
    fun getAllMedicines(): Flow<List<Medicine>> = db.medicineDao().getAllMedicines()
    suspend fun insertMedicine(medicine: Medicine) = db.medicineDao().insertMedicine(medicine)
    suspend fun deleteMedicine(medicine: Medicine) = db.medicineDao().deleteMedicine(medicine)

    // Vital operations
    fun getVitalsByUser(userName: String): Flow<List<Vital>> = db.vitalDao().getVitalsByUser(userName)
    fun getLatestVitals(): Flow<List<Vital>> = db.vitalDao().getLatestVitals()
    suspend fun insertVital(vital: Vital) = db.vitalDao().insertVital(vital)

    // Profile operations
    fun getProfile(): Flow<Profile?> = db.profileDao().getProfile()
    suspend fun insertProfile(profile: Profile) = db.profileDao().insertProfile(profile)
    suspend fun deleteProfile() = db.profileDao().deleteProfile()
}
