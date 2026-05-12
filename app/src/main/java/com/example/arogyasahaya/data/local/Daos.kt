package com.example.arogyasahaya.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines WHERE ownerName = :userName")
    fun getMedicinesByUser(userName: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)
}

@Dao
interface VitalDao {
    @Query("SELECT * FROM vitals WHERE ownerName = :userName ORDER BY timestamp DESC LIMIT 7")
    fun getVitalsByUser(userName: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals ORDER BY timestamp DESC LIMIT 7")
    fun getLatestVitals(): Flow<List<Vital>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(vital: Vital)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile LIMIT 1")
    fun getProfile(): Flow<Profile?>

    @Query("SELECT * FROM profile WHERE name = :name")
    suspend fun getProfileByName(name: String): Profile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)

    @Query("DELETE FROM profile")
    suspend fun deleteProfile()
}
