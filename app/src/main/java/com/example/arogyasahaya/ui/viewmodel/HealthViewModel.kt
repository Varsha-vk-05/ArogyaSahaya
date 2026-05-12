package com.example.arogyasahaya.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyasahaya.data.local.AppDatabase
import com.example.arogyasahaya.data.local.Medicine
import com.example.arogyasahaya.data.local.Profile
import com.example.arogyasahaya.data.local.Vital
import com.example.arogyasahaya.data.repository.HealthRepository
import androidx.work.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.arogyasahaya.receiver.MedicineAlarmReceiver
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*
import java.util.concurrent.TimeUnit

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HealthRepository
    private val workManager = WorkManager.getInstance(application)
    private val alarmManager = application.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getUserId(): String {
        return Settings.Secure.getString(
            getApplication<Application>().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "user_default"
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allMedicines: StateFlow<List<Medicine>>
    @OptIn(ExperimentalCoroutinesApi::class)
    val latestVitals: StateFlow<List<Vital>>
    val profile: StateFlow<Profile?>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HealthRepository(database)
        
        profile = repository.getProfile()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        @OptIn(ExperimentalCoroutinesApi::class)
        allMedicines = profile.flatMapLatest { p ->
            if (p != null) repository.getMedicinesByUser(p.name)
            else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
            
        @OptIn(ExperimentalCoroutinesApi::class)
        latestVitals = profile.flatMapLatest { p ->
            if (p != null) repository.getVitalsByUser(p.name)
            else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Automatic Cloud Sync for Profile
        viewModelScope.launch {
            profile.collect { currentProfile ->
                if (currentProfile != null && currentProfile.name.isNotBlank()) {
                    firestore.collection("users").document(getUserId())
                        .collection(currentProfile.name).document("profile")
                        .set(currentProfile, com.google.firebase.firestore.SetOptions.merge())
                }
            }
        }

        // Automatic Cloud Sync for Medicines
        viewModelScope.launch {
            combine(allMedicines, profile) { medicines, prof ->
                Pair(medicines, prof)
            }.collect { (medicines, prof) ->
                val userName = prof?.name
                if (!userName.isNullOrBlank() && medicines.isNotEmpty()) {
                    val batch = firestore.batch()
                    val medsRef = firestore.collection("users").document(getUserId())
                        .collection(userName).document("data").collection("medicines")
                    
                    medicines.forEach { med ->
                        batch.set(medsRef.document(med.uuid), med)
                    }
                    batch.commit()
                }
            }
        }

        // Automatic Cloud Sync for Vitals
        viewModelScope.launch {
            combine(latestVitals, profile) { vitals, prof ->
                Pair(vitals, prof)
            }.collect { (vitals, prof) ->
                val userName = prof?.name
                if (!userName.isNullOrBlank() && vitals.isNotEmpty()) {
                    val batch = firestore.batch()
                    val vitalsRef = firestore.collection("users").document(getUserId())
                        .collection(userName).document("data").collection("vitals")
                    
                    vitals.forEach { vital ->
                        batch.set(vitalsRef.document(vital.uuid), vital)
                    }
                    batch.commit()
                }
            }
        }
    }

    fun addMedicine(
        name: String,
        dosage: String,
        morning: Boolean,
        morningTime: String? = null,
        afternoon: Boolean,
        afternoonTime: String? = null,
        night: Boolean,
        nightTime: String? = null
    ) {
        viewModelScope.launch {
            val currentOwner = profile.value?.name ?: "Unknown"
            repository.insertMedicine(
                Medicine(
                    ownerName = currentOwner,
                    name = name,
                    dosage = dosage,
                    morning = morning,
                    morningTime = morningTime,
                    afternoon = afternoon,
                    afternoonTime = afternoonTime,
                    night = night,
                    nightTime = nightTime
                )
            )
            scheduleReminders(name, dosage, morning, morningTime, afternoon, afternoonTime, night, nightTime)
        }
    }

    private fun scheduleReminders(
        name: String,
        dosage: String,
        morning: Boolean,
        morningTime: String?,
        afternoon: Boolean,
        afternoonTime: String?,
        night: Boolean,
        nightTime: String?
    ) {
        if (morning && morningTime != null) {
            val parts = morningTime.split(":")
            scheduleWork(name, dosage, parts[0].toInt(), parts[1].toInt(), "MORNING")
        }
        if (afternoon && afternoonTime != null) {
            val parts = afternoonTime.split(":")
            scheduleWork(name, dosage, parts[0].toInt(), parts[1].toInt(), "AFTERNOON")
        }
        if (night && nightTime != null) {
            val parts = nightTime.split(":")
            scheduleWork(name, dosage, parts[0].toInt(), parts[1].toInt(), "NIGHT")
        }
    }

    private fun scheduleWork(name: String, dosage: String, hour: Int, minute: Int, tag: String) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(getApplication(), MedicineAlarmReceiver::class.java).apply {
            putExtra("medicine_name", name)
            putExtra("dosage", dosage)
            putExtra("slot", tag)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            "${name}_$tag".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val userName = profile.value?.name
            repository.deleteMedicine(medicine)
            cancelReminders(medicine.name)
            
            // Also delete from Firestore if name is known
            if (!userName.isNullOrBlank()) {
                firestore.collection("users").document(getUserId())
                    .collection(userName).document("data")
                    .collection("medicines").document(medicine.uuid)
                    .delete()
            }
        }
    }

    fun restoreDataFromCloud(userName: String, onComplete: (Boolean) -> Unit) {
        val userId = getUserId()
        if (userName.isBlank()) {
            onComplete(false)
            return
        }

        var completedCount = 0
        val totalTasks = 3
        var overallSuccess = true

        fun checkCompletion() {
            completedCount++
            if (completedCount == totalTasks) {
                onComplete(overallSuccess)
            }
        }

        val userDir = firestore.collection("users").document(userId).collection(userName)

        // Restore Profile
        userDir.document("profile")
            .get()
            .addOnSuccessListener { document ->
                val restoredProfile = document.toObject(Profile::class.java)
                if (restoredProfile != null) {
                    viewModelScope.launch {
                        repository.insertProfile(restoredProfile)
                        checkCompletion()
                    }
                } else {
                    checkCompletion()
                }
            }
            .addOnFailureListener { 
                overallSuccess = false
                checkCompletion() 
            }

        // Restore Medicines
        userDir.document("data").collection("medicines")
            .get()
            .addOnSuccessListener { documents ->
                viewModelScope.launch {
                    documents.forEach { doc ->
                        val med = doc.toObject(Medicine::class.java)
                        if (med != null) {
                            repository.insertMedicine(med)
                        }
                    }
                    checkCompletion()
                }
            }
            .addOnFailureListener { 
                overallSuccess = false
                checkCompletion() 
            }

        // Restore Vitals
        userDir.document("data").collection("vitals")
            .get()
            .addOnSuccessListener { documents ->
                viewModelScope.launch {
                    documents.forEach { doc ->
                        val vital = doc.toObject(Vital::class.java)
                        if (vital != null) {
                            repository.insertVital(vital)
                        }
                    }
                    checkCompletion()
                }
            }
            .addOnFailureListener { 
                overallSuccess = false
                checkCompletion() 
            }
    }

    private fun cancelReminders(name: String) {
        listOf("MORNING", "AFTERNOON", "NIGHT").forEach { tag ->
            val intent = Intent(getApplication(), MedicineAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                getApplication(),
                "${name}_$tag".hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }

    fun addVital(bp: String, heartRate: String) {
        viewModelScope.launch {
            val currentOwner = profile.value?.name ?: "Unknown"
            repository.insertVital(Vital(ownerName = currentOwner, bp = bp, heartRate = heartRate))
        }
    }

    fun saveProfile(name: String, age: String, gender: String, bloodGroup: String, healthProblems: String, emergencyContact: String) {
        viewModelScope.launch {
            repository.insertProfile(
                Profile(
                    name = name,
                    age = age,
                    gender = gender,
                    bloodGroup = bloodGroup,
                    healthProblems = healthProblems,
                    emergencyContact = emergencyContact
                )
            )
        }
    }

    fun deleteProfile() {
        viewModelScope.launch {
            repository.deleteProfile()
        }
    }

    fun syncProfileToCloud(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val currentProfile = profile.value
        if (currentProfile == null) {
            onError("No profile data to sync")
            return
        }

        firestore.collection("users").document(getUserId())
            .collection(currentProfile.name).document("profile")
            .set(currentProfile, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Unknown error") }
    }
}
