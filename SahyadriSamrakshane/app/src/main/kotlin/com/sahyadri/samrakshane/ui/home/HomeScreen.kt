package com.sahyadri.samrakshane.ui.home

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshane.domain.model.*
import com.sahyadri.samrakshane.ui.components.AlertReportCard
import com.sahyadri.samrakshane.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToReport: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToEducation: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReportDetail: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToReport,
                containerColor = MediumGreen,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.ReportProblem, "Report") },
                text = { Text("Report Incident", fontWeight = FontWeight.SemiBold) }
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ── Header ──
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(ForestGreen, MediumGreen))
                        )
                        .padding(horizontal = 20.dp, vertical = 32.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = getGreeting(),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                )
                                Text(
                                    text = uiState.user?.displayName ?: "Eco Warrior",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = onNavigateToSettings) {
                                    Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .clickable(onClick = onNavigateToProfile),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, "Profile", tint = Color.White)
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // Stats row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatChip(
                                modifier = Modifier.weight(1f),
                                icon = "📊",
                                label = "Total",
                                value = uiState.recentReports.size.toString()
                            )
                            StatChip(
                                modifier = Modifier.weight(1f),
                                icon = "⏳",
                                label = "Pending",
                                value = uiState.pendingCount.toString()
                            )
                            StatChip(
                                modifier = Modifier.weight(1f),
                                icon = "✅",
                                label = "Resolved",
                                value = uiState.recentReports.count { it.status == AlertStatus.RESOLVED }.toString()
                            )
                        }
                    }
                }
            }

            // ── Quick Actions ──
            item {
                Text(
                    "Quick Actions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 12.dp)
                )
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Map,
                        label = "View Map",
                        color = ClearSkyBlue,
                        onClick = onNavigateToMap
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.School,
                        label = "Eco Tips",
                        color = WarmBrown,
                        onClick = onNavigateToEducation
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Person,
                        label = "Profile",
                        color = MediumGreen,
                        onClick = onNavigateToProfile
                    )
                }
            }

            // ── Emergency Tips ──
            item {
                EmergencyTipsCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }

            // ── Recent Reports ──
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Reports",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (uiState.recentReports.isNotEmpty()) {
                        TextButton(onClick = { /* navigate to all reports */ }) {
                            Text("View All", color = MediumGreen, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MediumGreen)
                    }
                }
            } else if (uiState.recentReports.isEmpty()) {
                item { EmptyReportsCard() }
            } else {
                items(uiState.recentReports, key = { it.id }) { report ->
                    AlertReportCard(
                        report = report,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        onClick = { onNavigateToReportDetail(report.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(modifier: Modifier, icon: String, label: String, value: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = color)
        }
    }
}

@Composable
private fun EmergencyTipsCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1)
        ),
        border = BorderStroke(1.dp, WildlifeAmber.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("⚠️", fontSize = 32.sp)
            Column {
                Text(
                    "Emergency Contacts",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037),
                    fontSize = 14.sp
                )
                Text(
                    "Forest Fire: 1926  •  Wildlife: 1800-425-4425\nNDRF: 011-24363260  •  Police: 100",
                    color = Color(0xFF795548),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyReportsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PaleGreen)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🌿", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text("No Reports Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ForestGreen)
            Text(
                "Be the first to report an environmental incident in your area.",
                fontSize = 13.sp, color = MediumGreen,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning,"
        hour < 17 -> "Good Afternoon,"
        else -> "Good Evening,"
    }
}
