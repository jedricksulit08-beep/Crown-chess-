package com.example.data

import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val label: String, val description: String) {
    CLASSIC("Classic Theme", "Royal arena blue & golden crest"),
    DARK("Dark Mode", "Obsidian midnight & brushed gold")
}

enum class BottomNavTab(val label: String) {
    SHOP("Shop"),
    ITEM("Item"),
    PLAY("Play"),
    LEADERBOARD("Leaderboard"),
    SETTINGS("Settings")
}

enum class BoardSkin(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGems: Int,
    val lightSquare: Color,
    val darkSquare: Color,
    val frameOuter: Color,
    val frameInner: Color,
    val accentGold: Color
) {
    ROYAL_STONE(
        id = "board_royal_stone",
        title = "Royal Arena Stone",
        subtitle = "Default carved stone & crown gold",
        priceGems = 0,
        lightSquare = Color(0xFFF3F6FA),
        darkSquare = Color(0xFF323946),
        frameOuter = Color(0xFF9AA3B2),
        frameInner = Color(0xFFE6AC27),
        accentGold = Color(0xFFFFCA28)
    ),
    EMERALD_MARBLE(
        id = "board_emerald",
        title = "Emerald Citadel",
        subtitle = "Jade marble & gilded trim",
        priceGems = 45,
        lightSquare = Color(0xFFEAF7EE),
        darkSquare = Color(0xFF1D6F42),
        frameOuter = Color(0xFF0E4A2C),
        frameInner = Color(0xFFF4C542),
        accentGold = Color(0xFFFFD54F)
    ),
    OBSIDIAN_INFERNO(
        id = "board_inferno",
        title = "Meteor Obsidian",
        subtitle = "Volcanic slate & ember gold",
        priceGems = 75,
        lightSquare = Color(0xFFE2D4CE),
        darkSquare = Color(0xFF3E1F23),
        frameOuter = Color(0xFF231115),
        frameInner = Color(0xFFFF6D00),
        accentGold = Color(0xFFFF9100)
    ),
    FROST_CRYSTAL(
        id = "board_frost",
        title = "Blizzard Crystal",
        subtitle = "Glacier ice & sapphire steel",
        priceGems = 60,
        lightSquare = Color(0xFFEBF6FF),
        darkSquare = Color(0xFF285C8F),
        frameOuter = Color(0xFF133457),
        frameInner = Color(0xFF7DD3FC),
        accentGold = Color(0xFFBAE6FD)
    ),
    CLASSIC_WOOD(
        id = "board_wood",
        title = "Grandmaster Walnut",
        subtitle = "Tournament maple & walnut",
        priceGems = 35,
        lightSquare = Color(0xFFF0D9B5),
        darkSquare = Color(0xFFB58863),
        frameOuter = Color(0xFF5D3A1A),
        frameInner = Color(0xFFD9A441),
        accentGold = Color(0xFFFFC107)
    )
}

enum class PieceSkin(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGems: Int,
    val whiteFill: Color,
    val whiteStroke: Color,
    val blackFill: Color,
    val blackStroke: Color
) {
    ROYAL_IVORY(
        id = "piece_royal_ivory",
        title = "Royal Ivory & Onyx",
        subtitle = "Classic tournament crown pieces",
        priceGems = 0,
        whiteFill = Color(0xFFFDFBF7),
        whiteStroke = Color(0xFFD49B28),
        blackFill = Color(0xFF222733),
        blackStroke = Color(0xFF6B7280)
    ),
    GOLDEN_CROWN(
        id = "piece_golden",
        title = "Imperial Gold & Crimson",
        subtitle = "24K gilded white vs ruby obsidian",
        priceGems = 80,
        whiteFill = Color(0xFFFFE082),
        whiteStroke = Color(0xFFB26A00),
        blackFill = Color(0xFF4A1022),
        blackStroke = Color(0xFFFF5252)
    ),
    FROST_CYBER(
        id = "piece_frost",
        title = "Glacier & Midnight",
        subtitle = "Arctic cyan vs deep storm navy",
        priceGems = 55,
        whiteFill = Color(0xFFE0F7FA),
        whiteStroke = Color(0xFF0284C7),
        blackFill = Color(0xFF0F172A),
        blackStroke = Color(0xFF38BDF8)
    )
}

enum class AvatarBadge(
    val id: String,
    val title: String,
    val emoji: String,
    val priceGems: Int,
    val bgColor: Color
) {
    CROWN_NINJA("avatar_ninja", "Crown Ninja", "🥷", 0, Color(0xFF1E3A8A)),
    ROYAL_KING("avatar_king", "Golden King", "👑", 40, Color(0xFFB45309)),
    CYBER_KNIGHT("avatar_knight", "Steel Knight", "🐴", 30, Color(0xFF0F766E)),
    FLAME_MAGE("avatar_mage", "Meteor Mage", "🔥", 50, Color(0xFF991B1B)),
    FROST_WARDEN("avatar_frost", "Blizzard Warden", "❄️", 50, Color(0xFF1D4ED8))
}

enum class AdminEventEffect(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val badgeColor: Color
) {
    METEOR("Meteor Effect", "Blazing meteors & fire trails", "☄️", Color(0xFFEA580C)),
    BLIZZARD("Blizzard", "Swirling icy snowstorm winds", "❄️", Color(0xFF0284C7)),
    THUNDERSTORM("Thunderstorm", "Lightning strikes & storm rain", "⚡", Color(0xFF7C3AED)),
    CROWN_SHOWER("Crown Shower", "Falling royal gold & gems", "👑", Color(0xFFD97706)),
    BLOOD_MOON("Blood Moon", "Crimson eclipse & rising embers", "🌑", Color(0xFFDC2626))
}

data class UserProfile(
    val playerName: String = "Player_18573",
    val elo: Int = 223,
    val gems: Int = 67,
    val hints: Int = 30,
    val wins: Int = 4,
    val losses: Int = 2,
    val draws: Int = 1,
    val winStreak: Int = 2,
    val trophiesMilestoneTarget: Int = 30,
    val currentMilestoneProgress: Int = 12,
    val ownedBoardIds: Set<String> = setOf(BoardSkin.ROYAL_STONE.id),
    val ownedPieceIds: Set<String> = setOf(PieceSkin.ROYAL_IVORY.id),
    val ownedAvatarIds: Set<String> = setOf(AvatarBadge.CROWN_NINJA.id),
    val equippedBoardId: String = BoardSkin.ROYAL_STONE.id,
    val equippedPieceId: String = PieceSkin.ROYAL_IVORY.id,
    val equippedAvatarId: String = AvatarBadge.CROWN_NINJA.id,
    val claimedDailyGems: Boolean = false
) {
    val equippedBoard: BoardSkin
        get() = BoardSkin.entries.firstOrNull { it.id == equippedBoardId } ?: BoardSkin.ROYAL_STONE

    val equippedPiece: PieceSkin
        get() = PieceSkin.entries.firstOrNull { it.id == equippedPieceId } ?: PieceSkin.ROYAL_IVORY

    val equippedAvatar: AvatarBadge
        get() = AvatarBadge.entries.firstOrNull { it.id == equippedAvatarId } ?: AvatarBadge.CROWN_NINJA

    val totalGames: Int get() = wins + losses + draws
}

data class AdminState(
    val isOwnerModeEnabled: Boolean = true,
    val showOwnerFloatingButton: Boolean = true,
    val ownerButtonXFraction: Float = 0.82f,
    val ownerButtonYFraction: Float = 0.24f,
    val announcementText: String = "",
    val isAnnouncementVisible: Boolean = false,
    val activeEffects: Set<AdminEventEffect> = emptySet(),
    val eventIntensity: Float = 1.0f,
    val isAdminPanelOpen: Boolean = false,
    val forceBotMistakeNextTurn: Boolean = false
)

data class LeaderboardEntry(
    val id: String,
    val name: String,
    val elo: Int,
    val wins: Int,
    val title: String,
    val avatarEmoji: String,
    val isCurrentUser: Boolean = false,
    val isOwner: Boolean = false
)
