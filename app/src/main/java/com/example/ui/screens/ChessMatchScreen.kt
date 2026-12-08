package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.UserProfile
import com.example.ui.MatchUiState
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.CheckRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.HintCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LastMoveAmber
import com.example.ui.theme.LegalMoveGreen
import com.example.ui.theme.LocalCrownPalette

@Composable
fun ChessMatchScreen(
    profile: UserProfile,
    match: MatchUiState,
    showCoordinates: Boolean,
    showLegalMoveDots: Boolean,
    onSquareTapped: (Square) -> Unit,
    onChoosePromotion: (ChessMove) -> Unit,
    onDismissPromotion: () -> Unit,
    onHintClick: () -> Unit,
    onUndoClick: () -> Unit,
    onResignClick: () -> Unit,
    onRematchClick: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    val game = match.gameState
    val boardSkin = profile.equippedBoard
    val pieceSkin = profile.equippedPiece

    val isGameFinished = game.status != GameStatus.IN_PROGRESS && game.status != GameStatus.CHECK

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
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Match Navigation + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackToLobby,
                    modifier = Modifier.testTag("match_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Lobby",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = match.activePuzzle?.title ?: match.mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrownGoldBright
                    )
                    val turnText = when {
                        game.status == GameStatus.CHECK -> "${game.turn.name} IS IN CHECK!"
                        match.isBotThinking -> "${match.opponent.name} is thinking..."
                        match.puzzleFeedback != null -> match.puzzleFeedback
                        else -> "${game.turn.name} TO MOVE"
                    }
                    Text(
                        text = turnText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (game.status == GameStatus.CHECK) CheckRed else Color.White.copy(alpha = 0.85f)
                    )
                }

                IconButton(onClick = onRematchClick) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart Match",
                        tint = Color.White
                    )
                }
            }

            // Opponent Bar (Black)
            MatchPlayerBanner(
                name = match.opponent.name,
                elo = match.opponent.elo,
                avatarEmoji = match.opponent.avatarEmoji,
                capturedPieces = game.capturedByBlack,
                secondsLeft = match.blackSecondsLeft,
                isTurn = game.turn == PieceColor.BLACK && !isGameFinished,
                pieceSkin = pieceSkin
            )

            // Interactive 8x8 Chess Board
            Box(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(16.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(boardSkin.frameOuter)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(boardSkin.frameInner)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val legalTargets = match.legalMovesForSelected.map { it.to }.toSet()
                val kingInCheckColor = if (game.status == GameStatus.CHECK || game.status == GameStatus.CHECKMATE) {
                    game.turn
                } else null

                Column(modifier = Modifier.fillMaxSize()) {
                    for (r in 0..7) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            for (c in 0..7) {
                                val sq = Square(r, c)
                                val piece = game.board[r][c]
                                val isLight = (r + c) % 2 == 0
                                val isSelected = match.selectedSquare == sq
                                val isLastMove = game.lastMove?.from == sq || game.lastMove?.to == sq
                                val isHint = match.hintMove?.from == sq || match.hintMove?.to == sq
                                val isLegalTarget = sq in legalTargets
                                val isCheckedKing = kingInCheckColor != null &&
                                    piece?.color == kingInCheckColor &&
                                    piece.type == com.example.chess.PieceType.KING

                                val baseBg = if (isLight) boardSkin.lightSquare else boardSkin.darkSquare
                                val overlayColor = when {
                                    isCheckedKing -> CheckRed.copy(alpha = 0.72f)
                                    isSelected -> CrownGold.copy(alpha = 0.65f)
                                    isHint -> HintCyan.copy(alpha = 0.55f)
                                    isLastMove -> LastMoveAmber
                                    else -> Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(baseBg)
                                        .background(overlayColor)
                                        .clickable { onSquareTapped(sq) }
                                        .testTag("square_${sq.toAlgebraic()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (showCoordinates && c == 0) {
                                        Text(
                                            text = "${8 - r}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) boardSkin.darkSquare else boardSkin.lightSquare,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(start = 2.dp, top = 1.dp)
                                        )
                                    }
                                    if (showCoordinates && r == 7) {
                                        Text(
                                            text = "${'a' + c}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) boardSkin.darkSquare else boardSkin.lightSquare,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp, bottom = 1.dp)
                                        )
                                    }

                                    if (piece != null) {
                                        ChessPieceGraphic(
                                            piece = piece,
                                            skin = pieceSkin,
                                            modifier = Modifier.fillMaxSize(0.84f)
                                        )
                                    }

                                    if (showLegalMoveDots && isLegalTarget) {
                                        if (piece != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize(0.92f)
                                                    .border(3.dp, LegalMoveGreen, CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(LegalMoveGreen)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Player Bar (White)
            MatchPlayerBanner(
                name = profile.playerName,
                elo = profile.elo,
                avatarEmoji = profile.equippedAvatar.emoji,
                capturedPieces = game.capturedByWhite,
                secondsLeft = match.whiteSecondsLeft,
                isTurn = game.turn == PieceColor.WHITE && !isGameFinished,
                pieceSkin = pieceSkin
            )

            // Move History Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.30f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (game.moveHistory.isEmpty()) {
                    Text(
                        text = "Tap any White piece to make your opening move.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                } else {
                    game.moveHistory.forEach { entry ->
                        val prefix = if (entry.color == PieceColor.WHITE) "${entry.moveNumber}." else ""
                        Text(
                            text = "$prefix${entry.notation}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = if (entry.color == PieceColor.WHITE) CrownGoldBright else Color.White
                        )
                    }
                }
            }

            // Bottom Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatchActionChip(
                    icon = Icons.Default.Lightbulb,
                    label = "Hint (${profile.hints})",
                    onClick = onHintClick,
                    modifier = Modifier.testTag("match_hint_button")
                )
                MatchActionChip(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    label = "Undo",
                    onClick = onUndoClick,
                    modifier = Modifier.testTag("match_undo_button")
                )
                MatchActionChip(
                    icon = Icons.Default.Flag,
                    label = "Resign",
                    onClick = onResignClick,
                    modifier = Modifier.testTag("match_resign_button")
                )
            }
        }

        // Pawn Promotion Dialog
        if (match.pendingPromotionMoves.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = onDismissPromotion,
                title = { Text("Promote Pawn", style = MaterialTheme.typography.titleLarge) },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        match.pendingPromotionMoves.forEach { promoMove ->
                            val type = promoMove.promotion ?: com.example.chess.PieceType.QUEEN
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardBg)
                                    .border(1.5.dp, CrownGold, RoundedCornerShape(12.dp))
                                    .clickable { onChoosePromotion(promoMove) }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ChessPieceGraphic(
                                    piece = ChessPiece(type, game.turn),
                                    skin = pieceSkin,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = type.name.take(1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        // Match Result Dialog
        if (isGameFinished) {
            val playerWon = game.winner == PieceColor.WHITE
            val isDraw = game.winner == null
            val title = when {
                playerWon -> "VICTORY!"
                isDraw -> "DRAW GAME"
                else -> "DEFEAT"
            }
            val reason = when (game.status) {
                GameStatus.CHECKMATE -> "By Checkmate"
                GameStatus.STALEMATE -> "By Stalemate"
                GameStatus.RESIGNED -> "By Resignation"
                GameStatus.TIMEOUT -> "Time Expired"
                GameStatus.DRAW_FIFTY_MOVE -> "50-Move Rule"
                GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Insufficient Material"
                else -> ""
            }

            AlertDialog(
                onDismissRequest = {},
                icon = {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (playerWon) CrownGoldBright else palette.textSecondary,
                        modifier = Modifier.size(44.dp)
                    )
                },
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (playerWon) CrownGoldBright else Color.White
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = reason, style = MaterialTheme.typography.bodyLarge)
                        match.lastRewardSummary?.let { reward ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldGem.copy(alpha = 0.2f))
                                    .border(1.dp, EmeraldGem, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = reward,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onRematchClick,
                        colors = ButtonDefaults.buttonColors(containerColor = CrownGold)
                    ) {
                        Text("Play Again", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = onBackToLobby) {
                        Text("Lobby", color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
private fun MatchPlayerBanner(
    name: String,
    elo: Int,
    avatarEmoji: String,
    capturedPieces: List<ChessPiece>,
    secondsLeft: Int,
    isTurn: Boolean,
    pieceSkin: com.example.data.PieceSkin
) {
    val palette = LocalCrownPalette.current
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val clockStr = "%02d:%02d".format(mins, secs)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardBg.copy(alpha = 0.92f))
            .border(
                width = if (isTurn) 2.dp else 1.dp,
                color = if (isTurn) CrownGoldBright else palette.cardBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(1.5.dp, CrownGold, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = avatarEmoji, fontSize = 19.sp)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "($elo)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = CrownGoldBright
                )
            }
            if (capturedPieces.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                    capturedPieces.take(10).forEach { cap ->
                        ChessPieceGraphic(
                            piece = cap,
                            skin = pieceSkin,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isTurn) CrownGold else Color.Black.copy(alpha = 0.4f))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = clockStr,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isTurn) Color(0xFF1F1500) else Color.White
            )
        }
    }
}

@Composable
private fun MatchActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = CrownGoldBright,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = Color.White
        )
    }
}
