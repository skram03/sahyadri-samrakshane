package com.sahyadri.samrakshane.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.AlertStatus
import com.sahyadri.samrakshane.domain.model.SyncStatus
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertReportCard(
    report: AlertReport,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val statusColor = Color(android.graphics.Color.parseColor(report.status.colorHex))
    val typeColor = Color(android.graphics.Color.parseColor(report.alertType.colorHex))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(0.5.dp, typeColor.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Alert Type + Emoji
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(report.alertType.emoji, fontSize = 28.sp)
                    Column {
                        Text(
                            report.alertType.displayName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = typeColor
                        )
                        Text(
                            formatTimestamp(report.timestamp),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Status Badge
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            report.status.displayName,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                    // Sync indicator
                    if (report.syncStatus == SyncStatus.PENDING) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.CloudOff, null, modifier = Modifier.size(10.dp), tint = Color(0xFFE65100))
                                Text("Offline", fontSize = 10.sp, color = Color(0xFFE65100))
                            }
                        }
                    }
                }
            }

            if (report.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    report.description,
                    fontSize = 13.sp,
                    color = Color(0xFF616161),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Text(
                    "%.4f, %.4f".format(report.latitude, report.longitude),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Spacer(Modifier.weight(1f))
                // Severity
                val sevColor = Color(android.graphics.Color.parseColor(report.severity.colorHex))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = sevColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        "⚡ ${report.severity.displayName}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = sevColor
                    )
                }
            }
        }
    }
}

private fun formatTimestamp(ts: Long): String {
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(ts))
}
