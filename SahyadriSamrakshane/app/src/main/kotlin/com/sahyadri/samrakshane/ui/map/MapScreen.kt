package com.sahyadri.samrakshane.ui.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.AlertType
import com.sahyadri.samrakshane.domain.repository.AlertRepository
import com.sahyadri.samrakshane.ui.theme.MediumGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val alertRepository: AlertRepository
) : ViewModel() {

    private val _reports = MutableStateFlow<List<AlertReport>>(emptyList())
    val reports: StateFlow<List<AlertReport>> = _reports.asStateFlow()

    init {
        viewModelScope.launch {
            alertRepository.getReportsStream().collect { _reports.value = it }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavigateBack: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()

    // Default camera position over Western Ghats, India
    val westernGhats = LatLng(13.6288, 75.5996)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(westernGhats, 8f)
    }
    var selectedReport by remember { mutableStateOf<AlertReport?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Incident Map") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                actions = {
                    Text(
                        "${reports.size} reports",
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {
                reports.forEach { report ->
                    val color = when (report.alertType) {
                        AlertType.FOREST_FIRE -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                        AlertType.LANDSLIDE -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_ORANGE
                        AlertType.ILLEGAL_TREE_CUTTING -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN
                        AlertType.WILDLIFE_SIGHTING -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW
                    }
                    Marker(
                        state = MarkerState(position = LatLng(report.latitude, report.longitude)),
                        title = "${report.alertType.emoji} ${report.alertType.displayName}",
                        snippet = report.description.take(60),
                        icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(color),
                        onClick = { selectedReport = report; false }
                    )
                }
            }

            // Legend
            Card(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Legend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    AlertType.values().forEach { type ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(type.emoji, fontSize = 14.sp)
                            Text(type.displayName, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Selected Report Bottom Sheet
            selectedReport?.let { report ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 80.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(report.alertType.emoji, fontSize = 28.sp)
                                Text(report.alertType.displayName, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { selectedReport = null }) {
                                Icon(Icons.Default.Close, "Close")
                            }
                        }
                        if (report.description.isNotBlank()) {
                            Text(report.description, fontSize = 13.sp, color = Color.Gray)
                        }
                        Text(
                            "Status: ${report.status.displayName}  •  Severity: ${report.severity.displayName}",
                            fontSize = 12.sp, color = Color(0xFF616161)
                        )
                    }
                }
            }
        }
    }
}
