package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotDifficulty
import com.example.chess.ChessEngine
import com.example.chess.MatchMode
import com.example.data.BoardSkin
import com.example.data.PieceSkin
import com.example.data.UserProfile
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.GoldenBevelButton
import com.example.ui.components.TrophyMilestoneBar
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldDark
import com.example.ui.theme.LocalCrownPalette

@Composable
fun PlayLobbyScreen(
    profile: UserProfile,
    selectedMode: MatchMode,
    selectedDifficulty: BotDifficulty,
    onSelectMode: (MatchMode) -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        TrophyMilestoneBar(profile = profile)

        // CENTERPIECE: Set-up Chess Board in the dead center — strictly NON-CLICKABLE!
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            RoyalCenterpieceBoardPreview(
                boardSkin = profile.equippedBoard,
                pieceSkin = profile.equippedPiece
            )
        }

        // Mode & Bot Difficulty Selector + Big Golden Play Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchMode.entries.forEach { mode ->
                    val isSelected = mode == selectedMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) CrownGold else palette.cardBg.copy(alpha = 0.9f)
                            )
                            .border(
                                1.5.dp,
                                if (isSelected) Color.White else palette.cardBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("mode_chip_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = if (isSelected) Color(0xFF1F1500) else Color.White
                        )
                    }
                }
            }

            if (selectedMode == MatchMode.BOT_RAPID || selectedMode == MatchMode.BOT_BLITZ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    BotDifficulty.entries.forEach { diff ->
                        val active = diff == selectedDifficulty
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0xFF0284C7) else Color.Black.copy(alpha = 0.30f)
                                )
                                .border(
                                    1.2.dp,
                                    if (active) CrownGoldBright else palette.cardBorder.copy(alpha = 0.6f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectDifficulty(diff) }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = if (active) CrownGoldBright else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${diff.label} (${diff.elo})",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            GoldenBevelButton(
                text = "Play",
                subtitle = if (selectedMode == MatchMode.BOT_RAPID || selectedMode == MatchMode.BOT_BLITZ) {
                    "${selectedMode.title} • vs ${selectedDifficulty.title}"
                } else {
                    selectedMode.subtitle
                },
                onClick = onPlayClick,
                modifier = Modifier
                    .widthIn(min = 210.dp, max = 280.dp)
                    .fillMaxWidth(0.72f)
                    .testTag("lobby_play_button")
            )
        }
    }
}

/**
 * Decorative non-clickable royal chess board showcase in the center of the Play lobby.
 * Displays all 32 pieces set up in standard starting formation on a carved stone-and-gold pedestal.
 */
@Composable
private fun RoyalCenterpieceBoardPreview(
    boardSkin: BoardSkin,
    pieceSkin: PieceSkin
) {
    val initialState = remember { ChessEngine.createInitialState() }
    val infinite = rememberInfiniteTransition(label = "board_hover")
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "board_float"
    )

    Column(
        modifier = Modifier
            .widthIn(max = 310.dp)
            .fillMaxWidth(0.88f)
            .offset(y = floatY.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Side royal banners header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(Color(0xFF1D4ED8))
                    .border(1.5.dp, CrownGold, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ROYAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White
                )
            }

            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = "Crown Crest",
                tint = CrownGoldBright,
                modifier = Modifier.size(22.dp)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(Color(0xFFB91C1C))
                    .border(1.5.dp, CrownGold, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ARENA",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White
                )
            }
        }

        // 3D Stone & Gold Pedestal Frame (NOT clickable)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(18.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(boardSkin.frameOuter)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(boardSkin.frameInner)
                .padding(5.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0..7) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (col in 0..7) {
                            val isLight = (row + col) % 2 == 0
                            val sqColor = if (isLight) boardSkin.lightSquare else boardSkin.darkSquare
                            val piece = initialState.board[row][col]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(sqColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != null) {
                                    ChessPieceGraphic(
                                        piece = piece,
                                        skin = pieceSkin,
                                        modifier = Modifier.fillMaxSize(0.84f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pedestal Crown Emblem Strip
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(12.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(CrownGoldDark, CrownGoldBright, CrownGoldDark)
                    )
                )
        )
    }
}
