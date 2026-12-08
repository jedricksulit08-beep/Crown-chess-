package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.PieceSkin
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldDark
import com.example.ui.theme.LocalCrownPalette

@Composable
fun LoadingScreen(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    val infinite = rememberInfiniteTransition(label = "loading_pulse")
    val crownScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crown_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        DiamondArenaBackground(diamondColor = palette.diamondTint)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .scale(crownScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                CrownGold.copy(alpha = 0.38f),
                                palette.surfaceElevated.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .border(3.dp, CrownGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ChessPieceGraphic(
                    piece = ChessPiece(PieceType.KING, PieceColor.WHITE),
                    skin = PieceSkin.GOLDEN_CROWN,
                    modifier = Modifier.size(84.dp)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "CROWN CHESS",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 38.sp,
                    letterSpacing = 2.sp
                ),
                color = CrownGoldBright
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "ROYAL ARENA • STRATEGY & AI",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp
                ),
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .border(2.dp, CrownGoldDark, RoundedCornerShape(12.dp))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(CrownGoldDark, CrownGold, CrownGoldBright)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Preparing Royal Board... ${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun DiamondArenaBackground(
    diamondColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val tile = 68.dp.toPx()
        val cols = (size.width / tile).toInt() + 2
        val rows = (size.height / tile).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                if ((r + c) % 2 == 0) {
                    val cx = c * tile
                    val cy = r * tile
                    val path = Path().apply {
                        moveTo(cx, cy - tile * 0.5f)
                        lineTo(cx + tile * 0.5f, cy)
                        lineTo(cx, cy + tile * 0.5f)
                        lineTo(cx - tile * 0.5f, cy)
                        close()
                    }
                    drawPath(path, color = diamondColor)
                }
            }
        }
        // Subtle ambient corner stars
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = 2.5.dp.toPx(),
            center = Offset(size.width * 0.14f, size.height * 0.88f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = 3.dp.toPx(),
            center = Offset(size.width * 0.86f, size.height * 0.82f)
        )
    }
}
