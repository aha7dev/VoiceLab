package com.aha7dev.a7voice.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aha7dev.a7voice.overlay.FloatingOverlayService
import com.aha7dev.a7voice.root.RootChecker
import com.aha7dev.a7voice.state.VoiceItem
import com.aha7dev.a7voice.state.VoiceLabState

@Composable
fun MainAppScaffold(
    onLaunchOverlay: () -> Unit,
    onStopAndKill: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Color(0xFF05080D),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B111A)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.GraphicEq, contentDescription = null) },
                    label = { Text("Voice Studio") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            when (selectedTab) {
                0 -> HomeTab(onLaunchOverlay = onLaunchOverlay, onStopAndKill = onStopAndKill)
                1 -> VoiceStudioTab()
                2 -> SettingsTab()
            }
        }
    }
}

@Composable
private fun HomeTab(
    onLaunchOverlay: () -> Unit,
    onStopAndKill: () -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Voice Lab", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Surface(
                color = Color(0xFF0F291E),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF22C55E))
            ) {
                Text(
                    "ROOT GRANTED",
                    color = Color(0xFF4ADE80),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ToggleCard(
                title = "INJECTED",
                subtitle = if (VoiceLabState.injected) "Active" else "Idle",
                checked = VoiceLabState.injected,
                onCheckedChange = { VoiceLabState.injected = it },
                modifier = Modifier.weight(1f)
            )
            ToggleCard(
                title = "ENABLE MIC",
                subtitle = if (VoiceLabState.micEnabled) "Routing On" else "Off",
                checked = VoiceLabState.micEnabled,
                onCheckedChange = { VoiceLabState.micEnabled = it },
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ActionBox(
                label = "AUTO ENABLE GAMES",
                borderColor = if (VoiceLabState.autoEnableGames) Color(0xFF00E5FF) else Color(0xFF1F2A3A),
                textColor = Color.White,
                modifier = Modifier.weight(1f),
                onClick = { VoiceLabState.autoEnableGames = !VoiceLabState.autoEnableGames }
            )
            ActionBox(
                label = "ENABLE FLOATING",
                borderColor = Color(0xFF3B82F6),
                textColor = Color.White,
                modifier = Modifier.weight(1f),
                onClick = onLaunchOverlay
            )
            ActionBox(
                label = "STOP",
                borderColor = Color(0xFFEF4444),
                textColor = Color(0xFFF87171),
                modifier = Modifier.weight(1f),
                onClick = {
                    VoiceLabState.stopAll(context)
                    onStopAndKill()
                }
            )
        }

        SliderCard(
            title = "VOICE SOUND",
            value = VoiceLabState.voiceSound,
            onValueChange = { VoiceLabState.voiceSound = it }
        )
        SliderCard(
            title = "MIC SOUND",
            value = VoiceLabState.micSound,
            onValueChange = { VoiceLabState.micSound = it }
        )
    }
}

@Composable
private fun ToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF0D141F),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (checked) Color(0xFF00E5FF) else Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Text(subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun ActionBox(
    label: String,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clickable(onClick = onClick),
        color = Color(0xFF0D141F),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
            Text(label, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SliderCard(title: String, value: Float, onValueChange: (Float) -> Unit) {
    Surface(
        color = Color(0xFF0D141F),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${value.toInt()}%", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
            }
            Slider(value = value, onValueChange = onValueChange, valueRange = 0f..100f)
        }
    }
}

@Composable
private fun VoiceStudioTab() {
    var query by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("ALL") }
    var showAddMenu by remember { mutableStateOf(false) }
    var showAddFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    val filtered = VoiceLabState.voices.filter { item ->
        val matchesFolder = when (selectedFolder) {
            "ALL" -> true
            "PIN" -> item.pinned
            else -> item.folder == selectedFolder
        }
        val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true)
        matchesFolder && matchesQuery
    }

    val rows = filtered.chunked(6)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search voices...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Box {
                Button(onClick = { showAddMenu = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
                DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("1. Input Voice") },
                        onClick = {
                            showAddMenu = false
                            val nextId = (VoiceLabState.voices.maxOfOrNull { it.id } ?: 0) + 1
                            VoiceLabState.voices.add(VoiceItem(nextId, "Voice #$nextId", "GAMING", false, 10))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("2. Input ZIP File") },
                        onClick = {
                            showAddMenu = false
                            val nextId = (VoiceLabState.voices.maxOfOrNull { it.id } ?: 0) + 1
                            VoiceLabState.voices.add(VoiceItem(nextId, "Pack_$nextId", "MEMES", false, 12))
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceLabState.folders.forEach { folder ->
                FilterChip(
                    selected = selectedFolder == folder,
                    onClick = { selectedFolder = folder },
                    label = { Text(folder) }
                )
            }
            AssistChip(
                onClick = { showAddFolderDialog = true },
                label = { Text("+ Add Folder") }
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
            items(rows) { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { voice ->
                        VoiceCard16x9(
                            voice = voice,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                VoiceLabState.activeVoiceName = voice.name
                                VoiceLabState.remainingSec = voice.durationSec
                                VoiceLabState.injected = true
                            }
                        )
                    }
                    repeat(6 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showAddFolderDialog) {
        AlertDialog(
            onDismissRequest = { showAddFolderDialog = false },
            title = { Text("Add Folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = newFolderName.trim().uppercase()
                    if (clean.isNotEmpty() && clean !in VoiceLabState.folders) {
                        VoiceLabState.folders.add(clean)
                    }
                    newFolderName = ""
                    showAddFolderDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFolderDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun VoiceCard16x9(voice: VoiceItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF111B2B))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = voice.name,
            fontSize = 8.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsTab() {
    val context = LocalContext.current
    var rootStatus by remember { mutableStateOf("ROOT GRANTED") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

        SliderCard(
            title = "OVERLAY OPACITY",
            value = VoiceLabState.overlayOpacity * 100f,
            onValueChange = { VoiceLabState.overlayOpacity = (it / 100f).coerceIn(0.35f, 1f) }
        )
        SliderCard(
            title = "OVERLAY SCALE",
            value = VoiceLabState.overlayScale * 100f,
            onValueChange = { VoiceLabState.overlayScale = (it / 100f).coerceIn(0.75f, 1.25f) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Auto-Start on Boot", color = Color.White)
            Switch(checked = VoiceLabState.autoStartBoot, onCheckedChange = { VoiceLabState.autoStartBoot = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                rootStatus = if (RootChecker.hasRootAccess()) "ROOT GRANTED" else "NO ROOT"
            }) { Text("Re-check Root") }
            OutlinedButton(onClick = {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }) { Text("Overlay Perm") }
        }

        Text("Status: $rootStatus • Package: com.aha7dev.a7voice", color = Color(0xFF94A3B8), fontSize = 12.sp)
    }
}
