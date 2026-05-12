package com.example.arogyasahaya.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.example.arogyasahaya.data.local.Vital
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalsScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val vitalsList by viewModel.latestVitals.collectAsState()
    
    var bp by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Vital Log 💓", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = Color.Black) },
                navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(40.dp), tint = Color.Black)
            }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Enter Daily Vitals", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = bp,
                onValueChange = { bp = it },
                label = { Text("BP (e.g., 120/80)", fontWeight = FontWeight.Bold, color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFF001F3F),
                    unfocusedBorderColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = heartRate,
                onValueChange = { heartRate = it },
                label = { Text("Heart Rate (BPM)", fontWeight = FontWeight.Bold, color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFF001F3F),
                    unfocusedBorderColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (bp.isNotBlank() && heartRate.isNotBlank()) {
                        viewModel.addVital(bp, heartRate)
                        bp = ""
                        heartRate = ""
                        scope.launch {
                            snackbarHostState.showSnackbar("Vitals Saved ✅")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF001F3F),
                    contentColor = Color.White
                )
            ) {
                Text("SAVE VITALS", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("7-Day Trend Graph", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(8.dp))
            
            // Graph View using MPAndroidChart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)
                    .background(Color(0xFFFAFAFA), shape = MaterialTheme.shapes.medium)
                    .padding(8.dp)
            ) {
                if (vitalsList.isEmpty()) {
                    Text("No data to display graph", modifier = Modifier.align(Alignment.Center), color = Color(0xFF444444))
                } else {
                    AndroidView<LineChart>(
                        factory = { context ->
                            LineChart(context).apply {
                                description.isEnabled = false
                                setTouchEnabled(true)
                                setPinchZoom(false)
                                setDrawGridBackground(false)
                                axisRight.isEnabled = false
                                legend.isEnabled = true
                                legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.TOP
                                
                                xAxis.apply {
                                    position = XAxis.XAxisPosition.BOTTOM
                                    setDrawGridLines(false)
                                    granularity = 1f
                                    labelRotationAngle = -30f
                                    textColor = android.graphics.Color.BLACK
                                }
                                axisLeft.textColor = android.graphics.Color.BLACK
                            }
                        },
                        update = { chart ->
                            val sortedVitals = vitalsList.sortedBy { it.timestamp }
                            val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                            
                            chart.xAxis.valueFormatter = object : ValueFormatter() {
                                override fun getFormattedValue(value: Float): String {
                                    val index = value.toInt()
                                    return if (index >= 0 && index < sortedVitals.size) {
                                        sdf.format(Date(sortedVitals[index].timestamp))
                                    } else ""
                                }
                            }

                            // Prepare Datasets
                            val entriesHR = mutableListOf<Entry>()
                            val entriesSys = mutableListOf<Entry>()
                            val entriesDia = mutableListOf<Entry>()

                            sortedVitals.forEachIndexed { index, vital ->
                                val x = index.toFloat()
                                entriesHR.add(Entry(x, vital.heartRate.toFloatOrNull() ?: 0f))
                                
                                val parts = vital.bp.split("/")
                                if (parts.size == 2) {
                                    parts[0].trim().toFloatOrNull()?.let { entriesSys.add(Entry(x, it)) }
                                    parts[1].trim().toFloatOrNull()?.let { entriesDia.add(Entry(x, it)) }
                                }
                            }

                            val dataSetHR = LineDataSet(entriesHR, "HR").apply {
                                color = android.graphics.Color.RED
                                setCircleColor(android.graphics.Color.RED)
                                lineWidth = 2f
                                setDrawValues(false)
                            }
                            
                            val dataSetSys = LineDataSet(entriesSys, "Sys").apply {
                                color = android.graphics.Color.BLUE
                                setCircleColor(android.graphics.Color.BLUE)
                                lineWidth = 2f
                                setDrawValues(false)
                            }
                            
                            val dataSetDia = LineDataSet(entriesDia, "Dia").apply {
                                color = android.graphics.Color.GREEN
                                setCircleColor(android.graphics.Color.GREEN)
                                lineWidth = 2f
                                setDrawValues(false)
                            }

                            chart.data = LineData(dataSetHR, dataSetSys, dataSetDia)
                            chart.invalidate()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Recent Logs:", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))
            
            if (vitalsList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No data yet", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF444444))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vitalsList) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) { },
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black)
                        ) {
                            ListItem(
                                headlineContent = { Text("BP: ${entry.bp}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall, color = Color.Black) },
                                supportingContent = { 
                                    Text(
                                        text = "Heart Rate: ${entry.heartRate} bpm", 
                                        style = MaterialTheme.typography.titleMedium, 
                                        fontWeight = FontWeight.Bold, 
                                        color = Color.Black
                                    ) 
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.White)
                            )
                        }
                    }
                }
            }
        }
    }
}
