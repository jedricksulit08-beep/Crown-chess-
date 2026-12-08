package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminEventEffect
import com.example.data.AdminState
import com.example.ui.theme.CheckRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldDark
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.LocalCrownPalette
import kotlin.math.roundToInt

/**
 * Movable / Draggable Owner Floating Button.
 * The Owner can drag this badge to ANY part of the screen and tap it to open the Admin Panel.
 */
@Composable
fun MovableOwnerButton(
    adminState: AdminState,
    onPositionChanged: (Float, Float) -> Unit,
    onOpenPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!adminState.isOwnerModeEnabled || !adminState.showOwnerFloatingButton) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val btnSizePx = with(density) { 62.dp.toPx() }

        var offsetX by remember(adminState.ownerButtonXFraction, maxW) {
            mutableFloatStateOf((adminState.ownerButtonXFraction * maxW).coerceIn(8f, (maxW - btnSizePx - 8f).coerceAtLeast(8f)))
        }
        var offsetY by remember(adminState.ownerButtonYFraction, maxH) {
            mutableFloatStateOf((adminState.ownerButtonYFraction * maxH).coerceIn(24f, (maxH - btnSizePx - 24f).coerceAtLeast(24f)))
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .pointerInput(maxW, maxH) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(8f, (maxW - btnSizePx - 8f).coerceAtLeast(8f))
                            offsetY = (offsetY + dragAmount.y).coerceIn(24f, (maxH - btnSizePx - 24f).coerceAtLeast(24f))
                        },
                        onDragEnd = {
                            if (maxW > 0f && maxH > 0f) {
                                onPositionChanged(offsetX / maxW, offsetY / maxH)
                            }
                        }
                    )
                }
                .clickable(onClick = onOpenPanel)
                .testTag("movable_owner_admin_button"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFDF5D), CrownGoldDark)
                        )
                    )
                    .border(2.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Owner Admin Panel (Drag to move)",
                    tint = Color(0xFF1F1500),
                    modifier = Modifier.size(30.dp)
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, CrownGold, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "OWNER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CrownGoldBright
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OwnerAdminPanelSheet(
    adminState: AdminState,
    isInMatch: Boolean,
    onDismiss: () -> Unit,
    onToggleEffect: (AdminEventEffect) -> Unit,
    onStopAllEffects: () -> Unit,
    onIntensityChange: (Float) -> Unit,
    onPublishAnnouncement: (String) -> Unit,
    onDismissAnnouncement: () -> Unit,
    onGrantGems: (Int) -> Unit,
    onGrantElo: (Int) -> Unit,
    onGrantHints: (Int) -> Unit,
    onUnlockAllSkins: () -> Unit,
    onForceBotMistake: () -> Unit,
    onResetButtonPosition: () -> Unit
) {
    val palette = LocalCrownPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var announcementDraft by remember(adminState.announcementText) {
        mutableStateOf(adminState.announcementText)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = CrownGoldBright,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "OWNER ADMIN PANEL",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrownGoldBright
                        )
                        Text(
                            text = "Exclusive Owner Controls & Live World Events",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Admin Panel",
                        tint = Color.White
                    )
                }
            }

            // Drag Position Tip & Quick Snap
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .border(1.dp, CrownGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.DragIndicator,
                        contentDescription = null,
                        tint = CrownGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tip: Drag the golden OWNER button anywhere on screen!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                OutlinedButton(onClick = onResetButtonPosition) {
                    Text("Reset Pos", color = CrownGoldBright, fontSize = 11.sp)
                }
            }

            // 1. Admin Announcement Broadcaster
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, CrownGold, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = CrownGoldBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Admin Announcement",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                OutlinedTextField(
                    value = announcementDraft,
                    onValueChange = { announcementDraft = it },
                    placeholder = { Text("Type global owner announcement...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CrownGold,
                        unfocusedBorderColor = palette.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_announcement_input")
                )

                // Quick Announcement Presets
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "☄️ Meteor Event Live Now!",
                        "❄️ Blizzard Storm Incoming!",
                        "👑 Owner Tournament Open!",
                        "💎 Free Gems Claimable in Shop!"
                    ).forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, palette.cardBorder, RoundedCornerShape(8.dp))
                                .clickable { announcementDraft = preset }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(text = preset, fontSize = 11.sp, color = Color.White)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onPublishAnnouncement(announcementDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrownGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_broadcast_button")
                    ) {
                        Text("Broadcast", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
                    }
                    if (adminState.isAnnouncementVisible) {
                        OutlinedButton(
                            onClick = onDismissAnnouncement,
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("Clear", color = Color.White)
                        }
                    }
                }
            }

            // 2. Admin Events & Weather Effects (Meteor, Blizzard, Thunderstorm, Crown Shower, Blood Moon)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Admin Events & Effects",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (adminState.activeEffects.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CheckRed)
                                .clickable(onClick = onStopAllEffects)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.StopCircle,
                                contentDescription = "Stop All",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stop All", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminEventEffect.entries.forEach { effect ->
                        val active = effect in adminState.activeEffects
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) effect.badgeColor else Color.Black.copy(alpha = 0.35f)
                                )
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) Color.White else palette.cardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onToggleEffect(effect) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("admin_effect_${effect.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = effect.emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = effect.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = if (active) "ACTIVE" else "Tap to trigger",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = "Effect Intensity: ${(adminState.eventIntensity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Slider(
                        value = adminState.eventIntensity,
                        onValueChange = onIntensityChange,
                        valueRange = 0.4f..1.8f,
                        colors = SliderDefaults.colors(
                            thumbColor = CrownGoldBright,
                            activeTrackColor = CrownGold
                        )
                    )
                }
            }

            // 3. Owner Power Tools
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Owner Power Tools",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrownGoldBright
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OwnerPowerButton("+100 Gems", EmeraldGem) { onGrantGems(100) }
                    OwnerPowerButton("+500 Gems", EmeraldGem) { onGrantGems(500) }
                    OwnerPowerButton("+50 Elo", CrownGoldDark) { onGrantElo(50) }
                    OwnerPowerButton("+15 Hints", Color(0xFF0284C7)) { onGrantHints(15) }
                    OwnerPowerButton("Unlock All Skins", Color(0xFF7C3AED), onUnlockAllSkins)
                    if (isInMatch) {
                        OwnerPowerButton("Force Bot Blunder", CheckRed, onForceBotMistake)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun OwnerPowerButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color)
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = Color.White
        )
    }
}
