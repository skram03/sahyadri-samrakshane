package com.sahyadri.samrakshane.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

// ─── DataStore ────────────────────────────────────────────────────────────────

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sahyadri_prefs")

object PreferenceKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val HIGH_ACCURACY_GPS = booleanPreferencesKey("high_accuracy_gps")
    val AUTO_SYNC = booleanPreferencesKey("auto_sync")
}

@Singleton
class AppPreferences @Inject constructor(@ApplicationContext private val context: Context) {

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[PreferenceKeys.DARK_MODE] ?: false }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[PreferenceKeys.NOTIFICATIONS_ENABLED] ?: true }

    val highAccuracyGps: Flow<Boolean> = context.dataStore.data
        .map { it[PreferenceKeys.HIGH_ACCURACY_GPS] ?: true }

    val autoSync: Flow<Boolean> = context.dataStore.data
        .map { it[PreferenceKeys.AUTO_SYNC] ?: true }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[PreferenceKeys.DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferenceKeys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setHighAccuracyGps(enabled: Boolean) {
        context.dataStore.edit { it[PreferenceKeys.HIGH_ACCURACY_GPS] = enabled }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.dataStore.edit { it[PreferenceKeys.AUTO_SYNC] = enabled }
    }

    suspend fun clearCache() {
        context.dataStore.edit { it.clear() }
    }
}

// ─── ViewModel ────────────────────────────────────────────────────────────────

data class SettingsUiState(
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val highAccuracyGps: Boolean = true,
    val autoSync: Boolean = true,
    val cacheCleared: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        appPreferences.darkMode,
        appPreferences.notificationsEnabled,
        appPreferences.highAccuracyGps,
        appPreferences.autoSync
    ) { dark, notif, gps, sync ->
        SettingsUiState(darkMode = dark, notificationsEnabled = notif, highAccuracyGps = gps, autoSync = sync)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setDarkMode(v: Boolean) = viewModelScope.launch { appPreferences.setDarkMode(v) }
    fun setNotifications(v: Boolean) = viewModelScope.launch { appPreferences.setNotificationsEnabled(v) }
    fun setHighAccuracyGps(v: Boolean) = viewModelScope.launch { appPreferences.setHighAccuracyGps(v) }
    fun setAutoSync(v: Boolean) = viewModelScope.launch { appPreferences.setAutoSync(v) }
    fun clearCache() = viewModelScope.launch { appPreferences.clearCache() }
}

// ─── Screen ───────────────────────────────────────────────────────────────────

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahyadri.samrakshane.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearCacheDialog by remember { mutableStateOf(false) }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            icon = { Text("🗑️", fontSize = 28.sp) },
            title = { Text("Clear Cache?") },
            text = { Text("This will clear all local preferences. Your reports will not be deleted.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearCache(); showClearCacheDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FireRed)
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Appearance ──
            SettingsSection(title = "Appearance") {
                SettingsToggle(
                    icon = Icons.Default.DarkMode,
                    iconColor = Color(0xFF5C6BC0),
                    title = "Dark Mode",
                    subtitle = "Switch to dark theme",
                    checked = uiState.darkMode,
                    onCheckedChange = viewModel::setDarkMode
                )
            }

            // ── Notifications ──
            SettingsSection(title = "Notifications") {
                SettingsToggle(
                    icon = Icons.Default.Notifications,
                    iconColor = WildlifeAmber,
                    title = "Push Notifications",
                    subtitle = "Alert status updates & emergency alerts",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = viewModel::setNotifications
                )
            }

            // ── Location ──
            SettingsSection(title = "Location & GPS") {
                SettingsToggle(
                    icon = Icons.Default.GpsFixed,
                    iconColor = MediumGreen,
                    title = "High Accuracy GPS",
                    subtitle = "Uses more battery for precise location",
                    checked = uiState.highAccuracyGps,
                    onCheckedChange = viewModel::setHighAccuracyGps
                )
            }

            // ── Data & Sync ──
            SettingsSection(title = "Data & Sync") {
                SettingsToggle(
                    icon = Icons.Default.Sync,
                    iconColor = ClearSkyBlue,
                    title = "Auto-Sync",
                    subtitle = "Automatically upload pending reports when online",
                    checked = uiState.autoSync,
                    onCheckedChange = viewModel::setAutoSync
                )
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                SettingsAction(
                    icon = Icons.Default.DeleteSweep,
                    iconColor = SunsetOrange,
                    title = "Clear Cache",
                    subtitle = "Free up local storage",
                    onClick = { showClearCacheDialog = true }
                )
            }

            // ── About ──
            SettingsSection(title = "About") {
                SettingsInfo("App Version", "1.0.0")
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                SettingsInfo("Build", "Production Release")
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                SettingsInfo("Region", "Western Ghats, India")
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                SettingsInfo("License", "© 2024 Sahyadri Samrakshane")
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MediumGreen,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Card(
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsToggle(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MediumGreen
            )
        )
    }
}

@Composable
private fun SettingsAction(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsInfo(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp)
        Text(value, fontSize = 14.sp, color = Color.Gray)
    }
}
