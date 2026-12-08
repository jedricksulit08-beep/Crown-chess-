package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminState
import com.example.data.AppThemeMode
import com.example.data.LeaderboardEntry
import com.example.data.UserProfile
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCrownPalette

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = CrownGoldBright,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "LEADERBOARD",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrownGoldBright
                    )
                    Text(
                        text = "Top Crown Chess strategists ranked by Elo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
            val rank = index + 1
            val rankColor = when (rank) {
                1 -> CrownGoldBright
                2 -> Color(0xFFE2E8F0)
                3 -> Color(0xFFF59E0B)
                else -> palette.textSecondary
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (entry.isCurrentUser) CrownGold.copy(alpha = 0.22f) else palette.cardBg
                    )
                    .border(
                        width = if (entry.isCurrentUser) 2.dp else 1.dp,
                        color = if (entry.isCurrentUser) CrownGoldBright else palette.cardBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = rankColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, CrownGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = entry.avatarEmoji, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        if (entry.isCurrentUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldGem)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "YOU",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Text(
                        text = "${entry.title} • ${entry.wins} Wins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${entry.elo}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CrownGoldBright
                    )
                    Text(
                        text = "ELO",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    themeMode: AppThemeMode,
    soundEnabled: Boolean,
    showCoordinates: Boolean,
    showLegalMoveDots: Boolean,
    adminState: AdminState,
    onSavePlayerName: (String) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onUpdateGameplayToggles: (Boolean, Boolean, Boolean) -> Unit,
    onToggleOwnerButtonVisible: (Boolean) -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    var nameInput by remember(profile.playerName) { mutableStateOf(profile.playerName) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "SETTINGS",
            style = MaterialTheme.typography.headlineMedium,
            color = CrownGoldBright
        )

        // Change Name Section (ONLY place to change name — free instant account, no sign up)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardBg)
                .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = CrownGoldBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Free Account • Change Name",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "No sign-up needed. Customize your display name here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 18) nameInput = it },
                singleLine = true,
                label = { Text("Player Name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = CrownGold,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedLabelColor = CrownGoldBright,
                    unfocusedLabelColor = palette.textSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_name_input")
            )

            Button(
                onClick = { onSavePlayerName(nameInput) },
                colors = ButtonDefaults.buttonColors(containerColor = CrownGold),
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("settings_save_name_button")
            ) {
                Text("Save Name", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
            }
        }

        // Theme Mode: Classic Theme vs Dark Mode
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardBg)
                .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Appearance Theme",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    val selected = mode == themeMode
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) CrownGold.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.25f)
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) CrownGoldBright else palette.cardBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectThemeMode(mode) }
                            .padding(12.dp)
                            .testTag("theme_option_${mode.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (mode == AppThemeMode.CLASSIC) Icons.Default.WbSunny else Icons.Default.DarkMode,
                            contentDescription = mode.label,
                            tint = if (selected) CrownGoldBright else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = mode.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // Chess Gameplay Preferences
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardBg)
                .border(1.5.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Board & Gameplay",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            SettingSwitchRow(
                title = "Sound Effects",
                subtitle = "Royal move & capture feedback",
                checked = soundEnabled,
                onCheckedChange = { onUpdateGameplayToggles(it, showCoordinates, showLegalMoveDots) }
            )
            SettingSwitchRow(
                title = "Board Coordinates",
                subtitle = "Show files (a-h) and ranks (1-8)",
                checked = showCoordinates,
                onCheckedChange = { onUpdateGameplayToggles(soundEnabled, it, showLegalMoveDots) }
            )
            SettingSwitchRow(
                title = "Legal Move Highlights",
                subtitle = "Show target dots on valid squares",
                checked = showLegalMoveDots,
                onCheckedChange = { onUpdateGameplayToggles(soundEnabled, showCoordinates, it) }
            )
        }

        // Owner Exclusive Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF451A03).copy(alpha = 0.65f))
                .border(1.5.dp, CrownGold, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = CrownGoldBright,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Owner Admin Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrownGoldBright
                )
            }

            SettingSwitchRow(
                title = "Show Movable Owner Button",
                subtitle = "Drag the floating Owner badge anywhere on screen",
                checked = adminState.showOwnerFloatingButton,
                onCheckedChange = onToggleOwnerButtonVisible
            )

            Button(
                onClick = onOpenAdminPanel,
                colors = ButtonDefaults.buttonColors(containerColor = CrownGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_open_admin_panel_button")
            ) {
                Text("Open Owner Admin Panel", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalCrownPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1F1500),
                checkedTrackColor = CrownGold
            )
        )
    }
}
