package com.sahyadri.samrakshane.ui.report

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.google.accompanist.permissions.*
import com.sahyadri.samrakshane.domain.model.AlertType
import com.sahyadri.samrakshane.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ReportScreen(
    onNavigateBack: () -> Unit,
    onReportSubmitted: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val locationPermissionState = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) cameraPermissionState.launchPermissionRequest()
        if (!locationPermissionState.allPermissionsGranted) locationPermissionState.launchMultiplePermissionRequest()
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onReportSubmitted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Incident") },
                navigationIcon = {
                    IconButton(onClick = { if (uiState.step == ReportStep.SELECT_TYPE) onNavigateBack() else viewModel.goBack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Step indicator
            StepIndicator(currentStep = uiState.step)

            AnimatedContent(
                targetState = uiState.step,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                },
                label = "step_anim"
            ) { step ->
                when (step) {
                    ReportStep.SELECT_TYPE -> SelectAlertTypeStep(onTypeSelected = viewModel::selectAlertType)
                    ReportStep.CAPTURE_PHOTO -> {
                        if (cameraPermissionState.status.isGranted) {
                            CameraStep(onImageCaptured = viewModel::onImageCaptured)
                        } else {
                            PermissionDeniedPlaceholder(
                                message = "Camera permission is required to capture evidence photos.",
                                onRequest = { cameraPermissionState.launchPermissionRequest() }
                            )
                        }
                    }
                    ReportStep.REVIEW_SUBMIT -> ReviewSubmitStep(
                        uiState = uiState,
                        onDescriptionChanged = viewModel::onDescriptionChanged,
                        onSubmit = viewModel::submitReport,
                        onRetryLocation = viewModel::retryLocation
                    )
                }
            }
        }
    }
}

// ─── Step 1: Select Alert Type ────────────────────────────────────────────────

@Composable
private fun SelectAlertTypeStep(onTypeSelected: (AlertType) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("What are you reporting?", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
        Text("Select the type of environmental incident you've witnessed.", color = Color.Gray, fontSize = 14.sp)

        AlertType.values().forEach { type ->
            val typeColor = Color(android.graphics.Color.parseColor(type.colorHex))
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onTypeSelected(type) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = typeColor.copy(alpha = 0.08f)),
                border = BorderStroke(1.5.dp, typeColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(type.emoji, fontSize = 40.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(type.displayName, fontWeight = FontWeight.Bold, color = typeColor, fontSize = 16.sp)
                        Text(getAlertDescription(type), fontSize = 12.sp, color = Color.Gray)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = typeColor)
                }
            }
        }
    }
}

// ─── Step 2: Camera ───────────────────────────────────────────────────────────

@Composable
private fun CameraStep(onImageCaptured: (Uri, String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) { onDispose { cameraExecutor.shutdown() } }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val capture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                            .build()
                        imageCapture = capture
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture
                            )
                        } catch (e: Exception) { /* handle */ }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Capture button
        Box(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = {
                    capturePhoto(context, imageCapture, cameraExecutor, onImageCaptured)
                },
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.Default.Camera, "Capture", tint = MediumGreen, modifier = Modifier.size(36.dp))
            }
        }

        // Tip overlay
        Card(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp, start = 16.dp, end = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "📸 Capture clear evidence. Ensure good lighting and include the affected area in frame.",
                modifier = Modifier.padding(12.dp),
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

// ─── Step 3: Review & Submit ──────────────────────────────────────────────────

@Composable
private fun ReviewSubmitStep(
    uiState: ReportUiState,
    onDescriptionChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetryLocation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Captured image
        uiState.capturedImageUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Captured evidence",
                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // AI Analysis Card
        uiState.aiResult?.let { ai ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🤖", fontSize = 20.sp)
                        Text("AI Analysis", fontWeight = FontWeight.Bold, color = ForestGreen)
                        if (uiState.isAnalyzingImage) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    }
                    Text(ai.summary, fontSize = 13.sp, color = Color(0xFF2E7D32))
                    Text("💡 ${ai.recommendation}", fontSize = 12.sp, color = Color(0xFF388E3C))
                    Text("Confidence: ${"%.0f".format(ai.confidence * 100)}%  |  Severity: ${ai.severity.displayName}", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
        if (uiState.isAnalyzingImage) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MediumGreen, strokeWidth = 2.dp)
                Text("Analyzing image with AI...", fontSize = 13.sp, color = MediumGreen)
            }
        }

        // Alert type
        uiState.selectedAlertType?.let { type ->
            val typeColor = Color(android.graphics.Color.parseColor(type.colorHex))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(type.emoji, fontSize = 24.sp)
                Text(type.displayName, fontWeight = FontWeight.SemiBold, color = typeColor)
            }
        }

        // GPS location
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (uiState.location != null) Color(0xFFE3F2FD) else Color(0xFFFFF3E0)
            )
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.isFetchingLocation) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Fetching GPS coordinates...", fontSize = 13.sp)
                } else if (uiState.location != null) {
                    Icon(Icons.Default.LocationOn, null, tint = ClearSkyBlue)
                    Column {
                        Text("GPS Captured", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ClearSkyBlue)
                        Text("${"%.6f".format(uiState.location.latitude)}, ${"%.6f".format(uiState.location.longitude)}", fontSize = 12.sp, color = Color.Gray)
                        Text("Accuracy: ${"%.1f".format(uiState.location.accuracy)} m", fontSize = 11.sp, color = Color.Gray)
                    }
                } else {
                    Icon(Icons.Default.LocationOff, null, tint = SunsetOrange)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Location unavailable", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SunsetOrange)
                        Text("Enable GPS and try again", fontSize = 12.sp, color = Color.Gray)
                    }
                    TextButton(onClick = onRetryLocation) { Text("Retry", color = MediumGreen) }
                }
            }
        }

        // Description
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChanged,
            label = { Text("Additional Description (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MediumGreen)
        )

        // Error
        uiState.errorMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = FireRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(msg, color = FireRed, fontSize = 13.sp)
                }
            }
        }

        // Submit Button
        Button(
            onClick = onSubmit,
            enabled = !uiState.isSubmitting && uiState.location != null,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MediumGreen)
        ) {
            if (uiState.isSubmitting) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Submitting...")
            } else {
                Icon(Icons.Default.Send, null)
                Spacer(Modifier.width(8.dp))
                Text("Submit Report", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun StepIndicator(currentStep: ReportStep) {
    val steps = ReportStep.values()
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, step ->
            val isCompleted = step.ordinal < currentStep.ordinal
            val isCurrent = step == currentStep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            isCompleted -> MediumGreen
                            isCurrent -> LightGreen
                            else -> Color(0xFFE0E0E0)
                        }
                    )
            )
        }
    }
}

@Composable
private fun PermissionDeniedPlaceholder(message: String, onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.NoPhotography, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
        Spacer(Modifier.height(16.dp))
        Text("Permission Required", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text(message, color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequest) { Text("Grant Permission") }
    }
}

private fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture?,
    executor: ExecutorService,
    onCaptured: (Uri, String) -> Unit
) {
    val photoFile = File(
        context.cacheDir,
        "sahyadri_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
    )
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
    imageCapture?.takePicture(outputOptions, executor, object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
            val uri = Uri.fromFile(photoFile)
            onCaptured(uri, photoFile.absolutePath)
        }
        override fun onError(exception: ImageCaptureException) {
            /* Log error */
        }
    })
}

private fun getAlertDescription(type: AlertType): String = when (type) {
    AlertType.FOREST_FIRE -> "Smoke, flames or signs of burning vegetation"
    AlertType.LANDSLIDE -> "Ground collapse, mud flow or debris movement"
    AlertType.ILLEGAL_TREE_CUTTING -> "Unauthorized logging or tree felling activity"
    AlertType.WILDLIFE_SIGHTING -> "Unusual or distressed wildlife in the area"
}
