package com.example.arogyasahaya.receiver

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val application = context.applicationContext as Application
            val viewModel = HealthViewModel(application)
            
            // Re-schedule all alarms
            CoroutineScope(Dispatchers.IO).launch {
                val medicines = viewModel.allMedicines.first()
                medicines.forEach { medicine ->
                    viewModel.addMedicine(
                        medicine.name,
                        medicine.dosage,
                        medicine.morning,
                        medicine.morningTime,
                        medicine.afternoon,
                        medicine.afternoonTime,
                        medicine.night,
                        medicine.nightTime
                    )
                }
            }
        }
    }
}
