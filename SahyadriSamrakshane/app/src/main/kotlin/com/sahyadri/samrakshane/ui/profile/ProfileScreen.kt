package com.sahyadri.samrakshane.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadri.samrakshane.domain.model.AlertReport
import com.sahyadri.samrakshane.domain.model.AlertStatus
import com.sahyadri.samrakshane.domain.model.User
import com.sahyadri.samrakshane.domain.repository.AuthRepository
import com.sahyadri.samrakshane.domain.usecase.GetReportsStreamUseCase
import com.sahyadri.samrakshane.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val reports: List<AlertReport> = emptyList(),
    val isLoading: Boolean = true,
    val isSigningOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getReportsStream: GetReportsStreamUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        getReportsStream(),
        flowOf(authRepository.currentUser)
    ) { reports, user ->
        ProfileUiState(user = user, reports = reports, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            signOutUseCase()
            onComplete()
        }
    }
}

// ─── Screen ───────────────────────────────────────────────────────────────────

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshane.domain.model.AlertStatus
import com.sahyadri.samrakshane.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Text("👋", fontSize = 28.sp) },
            title = { Text("Sign Out?") },
            text = { Text("You'll need to sign in again to access your reports. Offline data will be preserved.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.signOut(onLogout) },
                    colors = ButtonDefaults.buttonColors(containerColor = FireRed)
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.Default.Logout, "Logout", tint = Color.White)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Profile Header ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(MediumGreen, LightGreen)))
                    .padding(vertical = 32.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            uiState.user?.displayName?.firstOrNull()?.uppercaseChar()?.toString() ?: "E",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        uiState.user?.displayName ?: "Eco Warrior",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    Text(
                        uiState.user?.email ?: "",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(16.dp))

                    // Contribution badge
                    val badge = getBadge(uiState.reports.size)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "${badge.emoji} ${badge.title}",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ── Stats Grid ──
            val resolved = uiState.reports.count { it.status == AlertStatus.RESOLVED }
            val verified = uiState.reports.count { it.status == AlertStatus.VERIFIED || it.status == AlertStatus.TEAM_DISPATCHED || it.status == AlertStatus.RESOLVED }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(modifier = Modifier.weight(1f), value = uiState.reports.size.toString(), label = "Total Reports", emoji = "📊")
                StatCard(modifier = Modifier.weight(1f), value = verified.toString(), label = "Verified", emoji = "✅")
                StatCard(modifier = Modifier.weight(1f), value = resolved.toString(), label = "Resolved", emoji = "🎯")
            }

            // ── Contribution Badges ──
            Text(
                "Contribution Badges",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp)
            )
            BadgesSection(reportCount = uiState.reports.size, modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(Modifier.height(16.dp))

            // ── Menu Items ──
            MenuSection(onLogout = { showLogoutDialog = true })

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String, emoji: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PaleGreen)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = ForestGreen)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

data class Badge(val emoji: String, val title: String, val requiredReports: Int, val unlocked: Boolean)

fun getBadge(reportCount: Int): Badge = when {
    reportCount >= 50 -> Badge("🏆", "Guardian of Ghats", 50, true)
    reportCount >= 20 -> Badge("🌟", "Eco Champion", 20, true)
    reportCount >= 10 -> Badge("🌿", "Forest Guardian", 10, true)
    reportCount >= 5 -> Badge("🐾", "Wildlife Watcher", 5, true)
    reportCount >= 1 -> Badge("🌱", "Eco Warrior", 1, true)
    else -> Badge("🌱", "New Recruit", 0, false)
}

@Composable
private fun BadgesSection(reportCount: Int, modifier: Modifier) {
    val allBadges = listOf(
        Badge("🌱", "Eco Warrior", 1, reportCount >= 1),
        Badge("🐾", "Wildlife Watcher", 5, reportCount >= 5),
        Badge("🌿", "Forest Guardian", 10, reportCount >= 10),
        Badge("🌟", "Eco Champion", 20, reportCount >= 20),
        Badge("🏆", "Guardian of Ghats", 50, reportCount >= 50)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        allBadges.forEach { badge ->
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (badge.unlocked) MediumGreen.copy(alpha = 0.1f)
                    else Color(0xFFEEEEEE)
                ),
                border = if (badge.unlocked) BorderStroke(1.dp, MediumGreen.copy(alpha = 0.4f)) else null
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        badge.emoji,
                        fontSize = 22.sp,
                        color = if (badge.unlocked) Color.Unspecified else Color.Gray
                    )
                    Text(
                        "${badge.requiredReports}+",
                        fontSize = 10.sp,
                        color = if (badge.unlocked) ForestGreen else Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuSection(onLogout: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            MenuItem(icon = Icons.Default.Edit, label = "Edit Profile", color = ClearSkyBlue) { }
            Divider(modifier = Modifier.padding(horizontal = 16.dp))
            MenuItem(icon = Icons.Default.Notifications, label = "Notification Settings", color = WildlifeAmber) { }
            Divider(modifier = Modifier.padding(horizontal = 16.dp))
            MenuItem(icon = Icons.Default.Help, label = "Help & Support", color = MediumGreen) { }
            Divider(modifier = Modifier.padding(horizontal = 16.dp))
            MenuItem(icon = Icons.Default.Info, label = "About Sahyadri Samrakshane", color = Color.Gray) { }
            Divider(modifier = Modifier.padding(horizontal = 16.dp))
            MenuItem(icon = Icons.Default.Logout, label = "Sign Out", color = FireRed, onClick = onLogout)
        }
    }
}

@Composable
private fun MenuItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Text(label, modifier = Modifier.weight(1f), fontSize = 14.sp)
        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
    }
}
