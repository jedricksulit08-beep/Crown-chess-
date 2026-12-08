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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.AvatarBadge
import com.example.data.BoardSkin
import com.example.data.PieceSkin
import com.example.data.UserProfile
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.EmeraldGemDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCrownPalette
import com.example.ui.theme.RubyGem

@Composable
fun ShopScreen(
    profile: UserProfile,
    onClaimDailyGems: () -> Unit,
    onBuyHintPack: () -> Unit,
    onBoardAction: (BoardSkin) -> Unit,
    onPieceAction: (PieceSkin) -> Unit,
    onAvatarAction: (AvatarBadge) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "ROYAL SHOP",
                style = MaterialTheme.typography.headlineMedium,
                color = CrownGoldBright
            )
            Text(
                text = "Unlock boards, royal pieces, avatars & tactical hints",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        // Daily Free Gems + Hint Pack
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShopBundleCard(
                    title = "Daily Vault",
                    subtitle = if (profile.claimedDailyGems) "Claimed today" else "+25 Free Gems",
                    buttonLabel = if (profile.claimedDailyGems) "Claimed" else "Claim",
                    enabled = !profile.claimedDailyGems,
                    accent = EmeraldGem,
                    onClick = onClaimDailyGems,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = null,
                            tint = RubyGem,
                            modifier = Modifier.size(30.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                ShopBundleCard(
                    title = "Hint Bulbs x10",
                    subtitle = "AI best-move tips",
                    buttonLabel = "💎 15",
                    enabled = profile.gems >= 15,
                    accent = Color(0xFF0284C7),
                    onClick = onBuyHintPack,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = CrownGoldBright,
                            modifier = Modifier.size(30.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ShopSectionTitle("Board Arenas")
        }

        items(BoardSkin.entries) { board ->
            val owned = board.id in profile.ownedBoardIds
            val equipped = board.id == profile.equippedBoardId
            ShopItemRow(
                title = board.title,
                subtitle = board.subtitle,
                owned = owned,
                equipped = equipped,
                priceGems = board.priceGems,
                canAfford = profile.gems >= board.priceGems,
                onClick = { onBoardAction(board) },
                preview = {
                    MiniBoardSwatch(board = board)
                }
            )
        }

        item {
            ShopSectionTitle("Chess Piece Sets")
        }

        items(PieceSkin.entries) { pieceSkin ->
            val owned = pieceSkin.id in profile.ownedPieceIds
            val equipped = pieceSkin.id == profile.equippedPieceId
            ShopItemRow(
                title = pieceSkin.title,
                subtitle = pieceSkin.subtitle,
                owned = owned,
                equipped = equipped,
                priceGems = pieceSkin.priceGems,
                canAfford = profile.gems >= pieceSkin.priceGems,
                onClick = { onPieceAction(pieceSkin) },
                preview = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ChessPieceGraphic(
                            piece = ChessPiece(PieceType.KING, PieceColor.WHITE),
                            skin = pieceSkin,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            )
        }

        item {
            ShopSectionTitle("Royal Avatars")
        }

        items(AvatarBadge.entries) { avatar ->
            val owned = avatar.id in profile.ownedAvatarIds
            val equipped = avatar.id == profile.equippedAvatarId
            ShopItemRow(
                title = avatar.title,
                subtitle = "Profile emblem",
                owned = owned,
                equipped = equipped,
                priceGems = avatar.priceGems,
                canAfford = profile.gems >= avatar.priceGems,
                onClick = { onAvatarAction(avatar) },
                preview = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(avatar.bgColor)
                            .border(1.5.dp, CrownGold, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = avatar.emoji, fontSize = 26.sp)
                    }
                }
            )
        }
    }
}

@Composable
fun ItemInventoryScreen(
    profile: UserProfile,
    onEquipBoard: (BoardSkin) -> Unit,
    onEquipPiece: (PieceSkin) -> Unit,
    onEquipAvatar: (AvatarBadge) -> Unit,
    onGoToShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    val ownedBoards = BoardSkin.entries.filter { it.id in profile.ownedBoardIds }
    val ownedPieces = PieceSkin.entries.filter { it.id in profile.ownedPieceIds }
    val ownedAvatars = AvatarBadge.entries.filter { it.id in profile.ownedAvatarIds }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MY ITEMS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrownGoldBright
                    )
                    Text(
                        text = "Equip your lobby & match cosmetics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                Button(
                    onClick = onGoToShop,
                    colors = ButtonDefaults.buttonColors(containerColor = CrownGold)
                ) {
                    Text("Get More", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
                }
            }
        }

        item { ShopSectionTitle("Equipped & Owned Boards (${ownedBoards.size}/${BoardSkin.entries.size})") }
        items(ownedBoards) { board ->
            val equipped = board.id == profile.equippedBoardId
            ShopItemRow(
                title = board.title,
                subtitle = if (equipped) "Currently active on your lobby & match board" else board.subtitle,
                owned = true,
                equipped = equipped,
                priceGems = 0,
                canAfford = true,
                onClick = { onEquipBoard(board) },
                preview = { MiniBoardSwatch(board = board) }
            )
        }

        item { ShopSectionTitle("Piece Sets (${ownedPieces.size}/${PieceSkin.entries.size})") }
        items(ownedPieces) { pieceSkin ->
            val equipped = pieceSkin.id == profile.equippedPieceId
            ShopItemRow(
                title = pieceSkin.title,
                subtitle = pieceSkin.subtitle,
                owned = true,
                equipped = equipped,
                priceGems = 0,
                canAfford = true,
                onClick = { onEquipPiece(pieceSkin) },
                preview = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ChessPieceGraphic(
                            piece = ChessPiece(PieceType.QUEEN, PieceColor.WHITE),
                            skin = pieceSkin,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            )
        }

        item { ShopSectionTitle("Avatars (${ownedAvatars.size}/${AvatarBadge.entries.size})") }
        items(ownedAvatars) { avatar ->
            val equipped = avatar.id == profile.equippedAvatarId
            ShopItemRow(
                title = avatar.title,
                subtitle = "Tap to equip on profile",
                owned = true,
                equipped = equipped,
                priceGems = 0,
                canAfford = true,
                onClick = { onEquipAvatar(avatar) },
                preview = {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(avatar.bgColor)
                            .border(1.5.dp, CrownGold, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = avatar.emoji, fontSize = 26.sp)
                    }
                }
            )
        }
    }
}

@Composable
private fun ShopSectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp),
        color = CrownGoldBright,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun ShopBundleCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    enabled: Boolean,
    accent: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBg)
            .border(1.5.dp, accent, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        icon()
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        Button(
            onClick = onClick,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = buttonLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ShopItemRow(
    title: String,
    subtitle: String,
    owned: Boolean,
    equipped: Boolean,
    priceGems: Int,
    canAfford: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    val palette = LocalCrownPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBg)
            .border(
                width = if (equipped) 2.dp else 1.dp,
                color = if (equipped) EmeraldGem else palette.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("item_row_${title.lowercase().replace(' ', '_')}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        preview()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        when {
            equipped -> {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldGemDark)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Equipped",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Equipped", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
            owned -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrownGold)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Equip",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color(0xFF1F1500)
                    )
                }
            }
            else -> {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (canAfford) {
                                Brush.verticalGradient(listOf(EmeraldGem, EmeraldGemDark))
                            } else {
                                Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (canAfford) Icons.Default.Diamond else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (canAfford) RubyGem else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$priceGems",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniBoardSwatch(board: BoardSkin) {
    Column(
        modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(board.frameOuter)
            .border(1.5.dp, board.frameInner, RoundedCornerShape(10.dp))
            .padding(3.dp)
    ) {
        for (r in 0..3) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                for (c in 0..3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(if ((r + c) % 2 == 0) board.lightSquare else board.darkSquare)
                    )
                }
            }
        }
    }
}
