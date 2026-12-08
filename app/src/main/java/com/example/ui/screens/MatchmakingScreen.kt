package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.MatchmakingUiState
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCrownPalette

@Composable
fun MatchmakingScreen(
    profile: UserProfile,
    matchmaking: MatchmakingUiState,
    onCancel: () -> Unit,
    onEnterNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    val infinite = rememberInfiniteTransition(label = "radar")
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))
            )
    ) {
        DiamondArenaBackground(diamondColor = palette.diamondTint)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = matchmaking.mode.title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.5.sp),
                    color = CrownGoldBright
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = matchmaking.statusText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            // Player Profile VS Opponent Profile Clash
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Your Profile Card
                FighterProfileCard(
                    name = profile.playerName,
                    subtitle = "White • ${profile.wins}W-${profile.losses}L",
                    elo = profile.elo,
                    avatarEmoji = profile.equippedAvatar.emoji,
                    avatarBg = profile.equippedAvatar.bgColor,
                    accentColor = CrownGold,
                    isSearching = false
                )

                // Animated VS Emblem
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .scale(if (matchmaking.isMatched) 1.15f else pulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFDC2626), Color(0xFF7F1D1D))
                            )
                        )
                        .border(3.dp, CrownGoldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                // Opponent Profile Card (animates during search, locks on match)
                val opp = matchmaking.matchedOpponent
                FighterProfileCard(
                    name = opp?.name ?: matchmaking.cyclingCandidateName,
                    subtitle = opp?.let { "${it.title} • ${it.winRateText}" } ?: "Scanning players & bots...",
                    elo = opp?.elo ?: matchmaking.cyclingCandidateElo,
                    avatarEmoji = opp?.avatarEmoji ?: matchmaking.cyclingCandidateEmoji,
                    avatarBg = if (matchmaking.isMatched) Color(0xFF7C2D12) else Color(0xFF1E293B),
                    accentColor = if (matchmaking.isMatched) EmeraldGem else Color(0xFF38BDF8),
                    isSearching = !matchmaking.isMatched
                )

                LinearProgressIndicator(
                    progress = { matchmaking.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (matchmaking.isMatched) EmeraldGem else CrownGold,
                    trackColor = Color.Black.copy(alpha = 0.4f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("cancel_matchmaking_button")
                ) {
                    Text("Cancel", color = Color.White)
                }

                AnimatedVisibility(
                    visible = matchmaking.isMatched,
                    enter = scaleIn()
                ) {
                    Button(
                        onClick = onEnterNow,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGem)
                    ) {
                        Text("Enter Match", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterProfileCard(
    name: String,
    subtitle: String,
    elo: Int,
    avatarEmoji: String,
    avatarBg: Color,
    accentColor: Color,
    isSearching: Boolean
) {
    val palette = LocalCrownPalette.current
    val infinite = rememberInfiniteTransition(label = "card_pulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "search_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.cardBg.copy(alpha = if (isSearching) alpha else 0.96f))
            .border(2.dp, accentColor, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(avatarBg)
                .border(2.dp, CrownGoldBright, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = avatarEmoji, fontSize = 32.sp)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.4f))
                .border(1.dp, CrownGold, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ELO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = CrownGoldBright
                )
                Text(
                    text = "$elo",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}
