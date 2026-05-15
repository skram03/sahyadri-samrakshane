package com.sahyadri.samrakshane.ui.report

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.AlertStatus
import com.sahyadri.samrakshane.domain.usecase.GetReportByIdUseCase
import com.sahyadri.samrakshane.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    private val getReportById: GetReportByIdUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val reportId: String = checkNotNull(savedStateHandle["reportId"])

    val report = getReportById(reportId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportId: String,
    onNavigateBack: () -> Unit,
    viewModel: ReportDetailViewModel = hiltViewModel()
) {
    val report by viewModel.report.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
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
        if (report == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MediumGreen)
            }
        } else {
            report?.let { r ->
                ReportDetailContent(report = r, modifier = Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun ReportDetailContent(report: AlertReport, modifier: Modifier) {
    val typeColor = Color(android.graphics.Color.parseColor(report.alertType.colorHex))

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Image
        val imageSource = report.imageUrl ?: report.imageLocalPath
        if (imageSource != null) {
            AsyncImage(
                model = imageSource,
                contentDescription = "Evidence photo",
                modifier = Modifier.fillMaxWidth().height(260.dp),
                contentScale = ContentScale.Crop
            )
        }

        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Type + Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(report.alertType.emoji, fontSize = 36.sp)
                    Column {
                        Text(report.alertType.displayName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = typeColor)
                        Text(formatTimestamp(report.timestamp), fontSize = 12.sp, color = Color.Gray)
                    }
                }
                val statusColor = Color(android.graphics.Color.parseColor(report.status.colorHex))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        report.status.displayName,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }

            Divider()

            // Location
            InfoCard(icon = "📍", title = "Location", content = "${"%.6f".format(report.latitude)}, ${"%.6f".format(report.longitude)}\nAccuracy: ${"%.1f".format(report.locationAccuracy)} m")

            // Description
            if (report.description.isNotBlank()) {
                InfoCard(icon = "📝", title = "Description", content = report.description)
            }

            // Severity
            val sevColor = Color(android.graphics.Color.parseColor(report.severity.colorHex))
            InfoCard(icon = "⚡", title = "AI Severity Assessment", content = report.severity.displayName, contentColor = sevColor)

            // AI Summary
            report.aiSummary?.let { summary ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🤖", fontSize = 18.sp)
                            Text("AI Analysis", fontWeight = FontWeight.Bold, color = ForestGreen)
                        }
                        Text(summary, fontSize = 13.sp, color = Color(0xFF2E7D32))
                    }
                }
            }

            // AI Recommendation
            report.aiRecommendation?.let { rec ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("💡", fontSize = 18.sp)
                            Text("Recommendation", fontWeight = FontWeight.Bold, color = WildlifeAmber)
                        }
                        Text(rec, fontSize = 13.sp, color = Color(0xFF5D4037))
                    }
                }
            }

            // Status Timeline
            StatusTimeline(currentStatus = report.status)
        }
    }
}

@Composable
private fun InfoCard(icon: String, title: String, content: String, contentColor: Color = Color(0xFF424242)) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(icon, fontSize = 20.sp)
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
            Text(content, fontSize = 14.sp, color = contentColor)
        }
    }
}

@Composable
private fun StatusTimeline(currentStatus: AlertStatus) {
    val statuses = AlertStatus.values()

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text("Status Timeline", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
        statuses.forEachIndexed { index, status ->
            val isCompleted = status.ordinal <= currentStatus.ordinal
            val isCurrent = status == currentStatus
            val statusColor = Color(android.graphics.Color.parseColor(status.colorHex))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(if (isCompleted) statusColor else Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (index < statuses.size - 1) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(32.dp)
                                .background(if (isCompleted) statusColor.copy(alpha = 0.4f) else Color(0xFFE0E0E0))
                        )
                    }
                }
                Column(modifier = Modifier.padding(bottom = if (index < statuses.size - 1) 0.dp else 0.dp)) {
                    Text(
                        status.displayName,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCompleted) statusColor else Color.Gray,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(if (index < statuses.size - 1) 32.dp else 0.dp))
                }
            }
        }
    }
}

private fun formatTimestamp(ts: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ts))
