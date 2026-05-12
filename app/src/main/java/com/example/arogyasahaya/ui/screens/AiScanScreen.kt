package com.example.arogyasahaya.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Phone
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

data class MedicineDetail(
    val name: String,
    val dosage: String,
    val frequency: String,
    val duration: String,
    val instructions: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScanScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val context = LocalContext.current
    var detectedMedicines by remember { mutableStateOf<List<MedicineDetail>>(emptyList()) }
    var showCamera by remember { mutableStateOf(false) }
    var isUnclear by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // Extraction logic for prescription details
    fun extractPrescriptionDetails(text: String): MedicineDetail? {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return null

        // Improved name extraction: avoid common headers and look for Rx or prominent names
        val commonHeaders = listOf("Rx", "Patient", "Date", "Dr", "Doctor", "Hospital", "Clinic", "Age", "Sex", "Name", "Address", "Ref", "Date", "Diagnosis", "Symptoms")
        val prefixes = listOf("Tab", "Cap", "Syp", "Inj", "Oint", "Cream", "Drops", "Tablet", "Capsule", "Syrup", "Suspension", "Powder")
        
        val potentialNames = lines.filter { line ->
            val hasHeader = commonHeaders.any { header -> line.startsWith(header, ignoreCase = true) || line.contains("$header:", ignoreCase = true) }
            val hasDigit = line.contains(Regex("\\d"))
            val isShort = line.length < 3
            val isCommonMedWord = prefixes.any { line.equals(it, ignoreCase = true) }
            !hasDigit && !hasHeader && !isShort && !isCommonMedWord
        }
        
        var name = potentialNames.firstOrNull() 
            ?: lines.find { it.contains("Rx", ignoreCase = true) }?.replace(Regex("(?i)Rx"), "")?.trim()
            ?: lines.find { line -> prefixes.any { line.contains(it, ignoreCase = true) } }
            ?: lines.first()

        // Clean up name if it contains prefixes or extra symbols
        prefixes.forEach { prefix ->
            if (name.contains(prefix, ignoreCase = true)) {
                name = name.replace(Regex("(?i)$prefix\\.?"), "").trim()
            }
        }
        name = name.replace(Regex("[^a-zA-Z\\s]"), "").trim()
        
        val dosageRegex = Regex("""\b\d+\s*(mg|g|ml|mcg|tablet|cap|tab|IU|unit|percentage|%|mcgm)s?\b""", RegexOption.IGNORE_CASE)
        val dosage = dosageRegex.find(text)?.value ?: "As directed"

        val frequencyRegex = Regex("""(\d-\d-\d-\d|\d-\d-\d|\d\s?-\s?\d\s?-\s?\d)|(\b(once|twice|thrice|four times|daily|morning|afternoon|evening|night|OD|BID|TID|QID|HS|QHS|PRN|SOS|AC|PC)\b)""", RegexOption.IGNORE_CASE)
        val frequencies = frequencyRegex.findAll(text).map { it.value }.toList()
        val frequency = frequencies.joinToString(", ").ifBlank { "Once daily" }

        val durationRegex = Regex("""\d+\s*(day|week|month|year)s?""", RegexOption.IGNORE_CASE)
        val duration = durationRegex.find(text)?.value ?: "Finish course"

        val instructionsRegex = Regex("""(before|after|with)\s*(food|meal)s?|(empty\s*stomach)|(\b(AC|PC|HS)\b)""", RegexOption.IGNORE_CASE)
        val instructions = instructionsRegex.find(text)?.value ?: "None"

        return MedicineDetail(name, dosage, frequency, duration, instructions)
    }

    fun parseFrequency(freqText: String): Triple<Boolean, Boolean, Boolean> {
        val f = freqText.lowercase()
        var morning = f.contains("morning") || f.contains("od") || f.contains("daily") || f.contains("once")
        var afternoon = f.contains("afternoon")
        var night = f.contains("night") || f.contains("hs")

        if (f.contains("bid") || f.contains("twice")) {
            morning = true
            night = true
        }
        if (f.contains("tid") || f.contains("thrice") || f.contains("qid")) {
            morning = true
            afternoon = true
            night = true
        }
        
        // Handle 1-0-1, 1-1-1 etc
        val dashPattern = Regex("""(\d)-(\d)-(\d)""")
        dashPattern.findAll(f).forEach { match ->
            val (m, a, n) = match.destructured
            if (m == "1") morning = true
            if (a == "1") afternoon = true
            if (n == "1") night = true
        }
        
        return Triple(morning, afternoon, night)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isUnclear = false
            showCamera = true
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                val image = InputImage.fromFilePath(context, it)
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        if (visionText.text.isNotBlank()) {
                            val extracted = extractPrescriptionDetails(visionText.text)
                            if (extracted != null) {
                                val currentList = detectedMedicines
                                if (currentList.none { it.name.equals(extracted.name, ignoreCase = true) }) {
                                    detectedMedicines = currentList + extracted
                                }
                                isUnclear = false
                            } else {
                                isUnclear = true
                            }
                        } else {
                            isUnclear = true
                        }
                    }
                    .addOnFailureListener {
                        isUnclear = true
                    }
            } catch (e: Exception) {
                isUnclear = true
            }
        }
    }

    fun startScan() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            isUnclear = false
            showCamera = true
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            if (!showCamera) {
                TopAppBar(
                    title = { 
                        Text(
                            "AI Prescription Scanner", 
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false
                                )
                            ),
                            color = Color(0xFF1B5E20)
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B5E20))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFF1F8E9)
                    )
                )
            }
        },
        containerColor = Color(0xFFF1F8E9)
    ) { innerPadding ->
        Box(modifier = Modifier
            .padding(if (showCamera) PaddingValues(0.dp) else innerPadding)
            .fillMaxSize()) {
            if (showCamera) {
                CameraView(
                    onBack = { showCamera = false },
                    onScanClick = { text ->
                        if (text.isNotBlank()) {
                            val extracted = extractPrescriptionDetails(text)
                            if (extracted != null) {
                                val currentList = detectedMedicines
                                if (currentList.none { it.name.equals(extracted.name, ignoreCase = true) }) {
                                    detectedMedicines = currentList + extracted
                                }
                                showCamera = false
                                isUnclear = false
                            } else {
                                isUnclear = true
                                showCamera = false
                            }
                        } else {
                            isUnclear = true
                            showCamera = false
                        }
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(140.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                modifier = Modifier.size(70.dp),
                                tint = Color(0xFF43A047)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    Text(
                        "AI Prescription Scanner",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1B5E20),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Text(
                        "Scan your paper prescription to automatically set pill reminders and stay healthy.",
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp, fontSize = 20.sp),
                        textAlign = TextAlign.Center,
                        color = Color(0xFF455A64)
                    )

                    Spacer(modifier = Modifier.height(60.dp))

                    Button(
                        onClick = { startScan() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("OPEN SCANNER", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF2E7D32))
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("UPLOAD PRESCRIPTION", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    AnimatedVisibility(visible = isUnclear) {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFC62828))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "We couldn't read the prescription. Please try again in a well-lit area.",
                                    color = Color(0xFFC62828),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = detectedMedicines.isNotEmpty(),
                        enter = fadeIn() + expandVertically()
                    ) {
                        Column {
                            Text(
                                "Extracted Medications",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            
                            detectedMedicines.forEach { medicine ->
                                MedicineDetailCard(
                                    medicine = medicine,
                                    onConfirm = { updatedMed ->
                                        val (m, a, n) = parseFrequency(updatedMed.frequency)
                                        viewModel.addMedicine(
                                            name = updatedMed.name,
                                            dosage = updatedMed.dosage,
                                            morning = m,
                                            afternoon = a,
                                            night = n,
                                            morningTime = "08:00",
                                            afternoonTime = "14:00",
                                            nightTime = "20:00"
                                        )
                                        detectedMedicines = detectedMedicines.filter { it != medicine }
                                    },
                                    onDelete = {
                                        detectedMedicines = detectedMedicines.filter { it != medicine }
                                    }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                            
                            Surface(
                                color = Color(0xFFE3F2FD),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF1976D2))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        "These have been added to your reminders. Please check the dosage details.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF1976D2)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CameraView(onBack: () -> Unit, onScanClick: (String) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    var liveDetectedText by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val imageAnalyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setTargetRotation(previewView.display.rotation)
                        .build()
                        .also {
                            it.setAnalyzer(cameraExecutor) { imageProxy ->
                                processImageProxy(recognizer, imageProxy) { visionText ->
                                    liveDetectedText = visionText.text
                                }
                            }
                        }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalyzer
                        )
                    } catch (exc: Exception) {
                        Log.e("CameraView", "Use case binding failed", exc)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Elderly-friendly Medical Overlay
        Canvas(modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            // Soft light medical overlay background
            drawRect(color = Color(0xFFF1F8E9).copy(alpha = 0.7f))
            
            // Frame cutout for prescription
            val frameWidth = size.width * 0.85f
            val frameHeight = size.height * 0.45f
            val left = (size.width - frameWidth) / 2
            val top = (size.height - frameHeight) / 2.5f
            
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(frameWidth, frameHeight),
                cornerRadius = CornerRadius(32.dp.toPx()),
                blendMode = BlendMode.Clear
            )
            
            // Solid professional frame border
            drawRoundRect(
                color = Color(0xFF2E7D32),
                topLeft = Offset(left, top),
                size = Size(frameWidth, frameHeight),
                cornerRadius = CornerRadius(32.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
            )
        }

        // UI Components
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(52.dp),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1B5E20),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "AI Prescription Scanner",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                            includeFontPadding = false
                        )
                    ),
                    color = Color(0xFF1B5E20),
                    modifier = Modifier.padding(bottom = 2.dp) // Fine-tune vertical alignment
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Improved Instruction Text Alignment
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = "Align the prescription clearly\ninside the frame.",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                includeFontPadding = false
                            )
                        ),
                        color = Color(0xFF1B5E20),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 20.dp, horizontal = 32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Large Scan Button at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(color = Color(0xFF2E7D32), modifier = Modifier.size(64.dp))
                } else {
                    Button(
                        onClick = { 
                            isProcessing = true
                            onScanClick(liveDetectedText) 
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        Text(
                            text = "Scan Prescription",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }
}

@SuppressLint("UnsafeOptInUsageError")
private fun processImageProxy(
    recognizer: com.google.mlkit.vision.text.TextRecognizer,
    imageProxy: ImageProxy,
    onResult: (Text) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                onResult(visionText)
            }
            .addOnFailureListener { e ->
                Log.e("CameraView", "Text recognition failed", e)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}

@Composable
fun MedicineDetailCard(
    medicine: MedicineDetail,
    onConfirm: (MedicineDetail) -> Unit,
    onDelete: () -> Unit
) {
    var editableName by remember { mutableStateOf(medicine.name) }
    var editableDosage by remember { mutableStateOf(medicine.dosage) }
    var editableFrequency by remember { mutableStateOf(medicine.frequency) }
    var editableDuration by remember { mutableStateOf(medicine.duration) }
    var editableInstructions by remember { mutableStateOf(medicine.instructions) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFC8E6C9))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    BasicTextField(
                        value = editableName,
                        onValueChange = { editableName = it },
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1B5E20)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F8E9), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Red)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFE8F5E9), thickness = 2.dp)
            
            EditableDetailRow("Dosage", editableDosage) { editableDosage = it }
            EditableDetailRow("When to take", editableFrequency) { editableFrequency = it }
            EditableDetailRow("How long to take", editableDuration) { editableDuration = it }
            EditableDetailRow("Special Notes", editableInstructions) { editableInstructions = it }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onConfirm(
                        MedicineDetail(
                            name = editableName,
                            dosage = editableDosage,
                            frequency = editableFrequency,
                            duration = editableDuration,
                            instructions = editableInstructions
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CONFIRM & ADD REMINDER", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EditableDetailRow(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp), 
            color = Color(0xFF43A047), 
            fontWeight = FontWeight.ExtraBold
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .background(Color(0xFFF1F8E9), RoundedCornerShape(4.dp))
                .padding(8.dp)
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            label.uppercase(), 
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp), 
            color = Color(0xFF43A047), 
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            value, 
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
    }
}
