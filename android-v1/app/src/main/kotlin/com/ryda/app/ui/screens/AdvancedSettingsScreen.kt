package com.ryda.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryda.app.core.auth.TokenDataStore
import com.ryda.app.core.models.RiderProfile
import com.ryda.app.core.sync.SyncManager
import com.ryda.app.core.utils.DataExporter
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AdvancedSettingsScreen(
    profile: RiderProfile,
    onUpdateProfile: (RiderProfile) -> Unit,
    onDeleteAccount: () -> Unit,
    onOpenHelpCentre: () -> Unit = {},
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val tokenDs = remember { TokenDataStore.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()

    var isPublic by remember { mutableStateOf(profile.isProfilePublic) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf<String?>(null) }
    var isOfflineOnly by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var showBatteryGuidanceDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoggedIn = tokenDs.isLoggedIn()
        username = tokenDs.usernameFlow.first()
        isOfflineOnly = tokenDs.isOfflineOnly()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Main Settings",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "ADVANCED PREFERENCES",
                    color = SafetyAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Advanced Settings",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 1. Offline Mode Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Storage, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("1. Offline Storage & Mode", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "All ride telemetry, GPS coordinates, and outbox queues are stored locally in an encrypted SQLite database on your device.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline-Only Mode", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (isOfflineOnly) "Sync is PAUSED — rides stay local only"
                                   else "Cloud sync enabled — rides upload automatically",
                            color = if (isOfflineOnly) SafetyAmber else TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isOfflineOnly,
                        onCheckedChange = { newValue ->
                            isOfflineOnly = newValue
                            coroutineScope.launch {
                                tokenDs.setOfflineOnly(newValue)
                                syncMessage = if (newValue)
                                    "Offline-only mode ON. Rides will NOT be uploaded until disabled."
                                else
                                    "Cloud sync re-enabled. Tap 'Sync Now' to upload pending rides."
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SafetyAmber,
                            checkedTrackColor = SafetyAmber.copy(alpha = 0.3f),
                            uncheckedThumbColor = ElectricCyan,
                            uncheckedTrackColor = ElectricCyan.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }

        // 2. Cloud Sync Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CloudSync, contentDescription = null, tint = SafetyAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("2. Cloud Synchronization", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = when {
                        isOfflineOnly -> "Offline Only • Rides will NOT sync to cloud"
                        isLoggedIn    -> "Logged in as ${username ?: "Rider"} • Cloud Sync Active"
                        else          -> "Offline Mode (Guest) • Log in to sync"
                    },
                    color = when {
                        isOfflineOnly -> SafetyAmber
                        isLoggedIn    -> HighVisLime
                        else          -> SafetyAmber
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = {
                        isSyncing = true
                        syncMessage = null
                        coroutineScope.launch {
                            SyncManager.triggerImmediateSync(context)
                            isSyncing = false
                            syncMessage = "Immediate synchronization triggered ✓"
                        }
                    },
                    enabled = !isSyncing && !isOfflineOnly,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber, contentColor = AsphaltBlack)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = AsphaltBlack)
                    } else {
                        Text("Trigger Immediate Sync", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                syncMessage?.let {
                    Text(it, color = HighVisLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Data Portability Section (Strictly JSON Export)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("3. Data Portability", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Export a complete JSON telemetry archive of your rider profile, garage, rides, and GPS coordinates per DPDP & GDPR rights.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Button(
                    onClick = { DataExporter.shareDataExport(context) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard, contentColor = ElectricCyan)
                ) {
                    Text("Export All Telemetry & Profile Data (JSON)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 4. OEM Battery Optimization Guide (Standalone Independent Card)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showBatteryGuidanceDialog = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = SafetyAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("OEM Battery Optimization Guide", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Prevent GPS drops on Samsung, Xiaomi & Vivo", color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            }
        }

        // 5. Help Centre & Offline Guides (Standalone Independent Card)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenHelpCentre),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Help Centre & Offline Guides", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("FAQs, battery optimization & troubleshooting", color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            }
        }

        // 6. Privacy & Data Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonDark),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = SafetyAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("5. Privacy & Data Management", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Private Rides by Default", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Rides stay private unless shared", color = TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = !isPublic,
                        onCheckedChange = {
                            isPublic = !it
                            onUpdateProfile(profile.copy(isProfilePublic = isPublic))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SafetyAmber,
                            checkedTrackColor = SafetyAmber.copy(alpha = 0.3f)
                        )
                    )
                }

                HorizontalDivider(color = BorderSubtle)

                Button(
                    onClick = { showDeleteAccountDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed.copy(alpha = 0.15f), contentColor = CrimsonRed),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f))
                ) {
                    Text("Delete Account & Purge All Data", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete Account & Data?", color = CrimsonRed, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "In compliance with privacy policies, this will permanently delete your account, your rider profile, and purge all your recorded GPS tracks and motorcycle data from both this device and the cloud. This action cannot be undone.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = Color.White)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CarbonDark
        )
    }

    if (showBatteryGuidanceDialog) {
        com.ryda.app.ui.components.BatteryGuidanceDialog(
            onDismiss = { showBatteryGuidanceDialog = false }
        )
    }
}
