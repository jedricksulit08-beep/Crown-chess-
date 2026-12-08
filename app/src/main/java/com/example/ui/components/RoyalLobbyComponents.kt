package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BottomNavTab
import com.example.data.UserProfile
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldDark
import com.example.ui.theme.EmeraldGem
import com.example.ui.theme.EmeraldGemDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCrownPalette
import com.example.ui.theme.RubyGem
import com.example.ui.theme.TrophyPurple
import com.example.ui.theme.TrophyPurpleDark

@Composable
fun TopAccountHeader(
    profile: UserProfile,
    onAccountClick: () -> Unit,
    onGemsClick: () -> Unit,
    onClaimDailyGems: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Top-left Free Account Card (no sign up / create account required)
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .border(1.5.dp, palette.cardBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onAccountClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("top_account_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(profile.equippedAvatar.bgColor)
                        .border(2.dp, CrownGold, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.equippedAvatar.emoji,
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = profile.playerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CrownGold.copy(alpha = 0.22f))
                                .border(1.dp, CrownGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "Elo",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CrownGoldBright
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${profile.elo}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Top-right Gems & Quick Free Gems pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!profile.claimedDailyGems) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(listOf(EmeraldGem, EmeraldGemDark))
                            )
                            .border(1.5.dp, Color(0xFF86EFAC), RoundedCornerShape(12.dp))
                            .clickable(onClick = onClaimDailyGems)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("free_gems_button")
                    ) {
                        Text(
                            text = "+25 Free",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color.White
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .border(1.5.dp, CrownGoldDark, RoundedCornerShape(12.dp))
                        .clickable(onClick = onGemsClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("gems_counter_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = "Gems",
                        tint = RubyGem,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${profile.gems}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun TrophyMilestoneBar(
    profile: UserProfile,
    modifier: Modifier = Modifier
) {
    val progress = (profile.currentMilestoneProgress.toFloat() / profile.trophiesMilestoneTarget)
        .coerceIn(0.06f, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(listOf(TrophyPurpleDark, TrophyPurple))
                )
                .border(1.5.dp, Color(0xFFA78BFA), RoundedCornerShape(12.dp))
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.horizontalGradient(listOf(CrownGoldDark, CrownGoldBright))
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Collect ${profile.trophiesMilestoneTarget} trophies",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color.White
                    )
                }
                Text(
                    text = "${profile.currentMilestoneProgress}/${profile.trophiesMilestoneTarget}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Hint Bulbs Reward / Stock Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0284C7))
                .border(2.dp, CrownGold, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Hints",
                    tint = CrownGoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "x${profile.hints}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AdminAnnouncementBanner(
    text: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && text.isNotBlank(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF92400E), Color(0xFFD97706), Color(0xFF92400E))
                    )
                )
                .border(2.dp, CrownGoldBright, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = "Admin Announcement",
                tint = CrownGoldBright,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "OWNER ANNOUNCEMENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    ),
                    color = CrownGoldBright
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss announcement",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CrownBottomNavBar(
    selectedTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCrownPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.navBg)
            .border(1.dp, Color.White.copy(alpha = 0.14f))
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val isCenterPlay = tab == BottomNavTab.PLAY

            val scale by animateFloatAsState(
                targetValue = if (selected) 1.08f else 0.96f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "tab_scale_${tab.name}"
            )

            val bgColor by animateColorAsState(
                targetValue = when {
                    selected && isCenterPlay -> CrownGoldDark.copy(alpha = 0.85f)
                    selected -> palette.navSelectedBg
                    else -> Color.Transparent
                },
                label = "tab_bg_${tab.name}"
            )

            val iconVector: ImageVector = when (tab) {
                BottomNavTab.SHOP -> Icons.Default.ShoppingCart
                BottomNavTab.ITEM -> Icons.Default.Backpack
                BottomNavTab.PLAY -> Icons.Default.PlayArrow
                BottomNavTab.LEADERBOARD -> Icons.Default.EmojiEvents
                BottomNavTab.SETTINGS -> Icons.Default.Settings
            }

            Column(
                modifier = Modifier
                    .weight(if (isCenterPlay) 1.25f else 1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor)
                    .then(
                        if (selected) {
                            Modifier.border(
                                1.5.dp,
                                if (isCenterPlay) CrownGoldBright else Color.White.copy(alpha = 0.35f),
                                RoundedCornerShape(14.dp)
                            )
                        } else Modifier
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("nav_tab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isCenterPlay) 34.dp else 28.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCenterPlay) {
                                Brush.verticalGradient(listOf(CrownGoldBright, CrownGoldDark))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = tab.label,
                        tint = when {
                            isCenterPlay -> Color(0xFF1F1500)
                            selected -> CrownGoldBright
                            else -> Color.White.copy(alpha = 0.8f)
                        },
                        modifier = Modifier.size(if (isCenterPlay) 24.dp else 22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isCenterPlay) 12.sp else 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun GoldenBevelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_press"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(10.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFB45309))
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFDF5D), Color(0xFFFFB300), Color(0xFFF59E0B))
                )
            )
            .border(2.dp, Color(0xFFFFF3C4), RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 32.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF451A03)
                )
            }
        }
    }
}
