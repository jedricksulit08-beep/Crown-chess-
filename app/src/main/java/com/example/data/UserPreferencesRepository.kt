package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "crown_chess_prefs")

data class PersistedAppData(
    val profile: UserProfile,
    val themeMode: AppThemeMode,
    val soundEnabled: Boolean,
    val showCoordinates: Boolean,
    val showLegalMoveDots: Boolean,
    val adminState: AdminState
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val ELO = intPreferencesKey("elo")
        val GEMS = intPreferencesKey("gems")
        val HINTS = intPreferencesKey("hints")
        val WINS = intPreferencesKey("wins")
        val LOSSES = intPreferencesKey("losses")
        val DRAWS = intPreferencesKey("draws")
        val WIN_STREAK = intPreferencesKey("win_streak")
        val MILESTONE_PROGRESS = intPreferencesKey("milestone_progress")
        val OWNED_BOARDS = stringSetPreferencesKey("owned_boards")
        val OWNED_PIECES = stringSetPreferencesKey("owned_pieces")
        val OWNED_AVATARS = stringSetPreferencesKey("owned_avatars")
        val EQUIPPED_BOARD = stringPreferencesKey("equipped_board")
        val EQUIPPED_PIECE = stringPreferencesKey("equipped_piece")
        val EQUIPPED_AVATAR = stringPreferencesKey("equipped_avatar")
        val CLAIMED_DAILY_GEMS = booleanPreferencesKey("claimed_daily_gems")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val SHOW_LEGAL_DOTS = booleanPreferencesKey("show_legal_dots")

        val SHOW_OWNER_BUTTON = booleanPreferencesKey("show_owner_button")
        val OWNER_BTN_X = floatPreferencesKey("owner_btn_x")
        val OWNER_BTN_Y = floatPreferencesKey("owner_btn_y")
        val ANNOUNCEMENT_TEXT = stringPreferencesKey("announcement_text")
        val ANNOUNCEMENT_VISIBLE = booleanPreferencesKey("announcement_visible")
        val ACTIVE_EFFECTS = stringSetPreferencesKey("active_effects")
        val EVENT_INTENSITY = floatPreferencesKey("event_intensity")
    }

    val appDataFlow: Flow<PersistedAppData> = context.dataStore.data.map { prefs ->
        val profile = UserProfile(
            playerName = prefs[Keys.PLAYER_NAME] ?: "Player_18573",
            elo = prefs[Keys.ELO] ?: 223,
            gems = prefs[Keys.GEMS] ?: 67,
            hints = prefs[Keys.HINTS] ?: 30,
            wins = prefs[Keys.WINS] ?: 4,
            losses = prefs[Keys.LOSSES] ?: 2,
            draws = prefs[Keys.DRAWS] ?: 1,
            winStreak = prefs[Keys.WIN_STREAK] ?: 2,
            currentMilestoneProgress = prefs[Keys.MILESTONE_PROGRESS] ?: 12,
            ownedBoardIds = prefs[Keys.OWNED_BOARDS] ?: setOf(BoardSkin.ROYAL_STONE.id),
            ownedPieceIds = prefs[Keys.OWNED_PIECES] ?: setOf(PieceSkin.ROYAL_IVORY.id),
            ownedAvatarIds = prefs[Keys.OWNED_AVATARS] ?: setOf(AvatarBadge.CROWN_NINJA.id),
            equippedBoardId = prefs[Keys.EQUIPPED_BOARD] ?: BoardSkin.ROYAL_STONE.id,
            equippedPieceId = prefs[Keys.EQUIPPED_PIECE] ?: PieceSkin.ROYAL_IVORY.id,
            equippedAvatarId = prefs[Keys.EQUIPPED_AVATAR] ?: AvatarBadge.CROWN_NINJA.id,
            claimedDailyGems = prefs[Keys.CLAIMED_DAILY_GEMS] ?: false
        )

        val themeMode = prefs[Keys.THEME_MODE]?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrNull()
        } ?: AppThemeMode.CLASSIC

        val activeEffects = (prefs[Keys.ACTIVE_EFFECTS] ?: emptySet())
            .mapNotNull { runCatching { AdminEventEffect.valueOf(it) }.getOrNull() }
            .toSet()

        val adminState = AdminState(
            isOwnerModeEnabled = true,
            showOwnerFloatingButton = prefs[Keys.SHOW_OWNER_BUTTON] ?: true,
            ownerButtonXFraction = (prefs[Keys.OWNER_BTN_X] ?: 0.82f).coerceIn(0.05f, 0.88f),
            ownerButtonYFraction = (prefs[Keys.OWNER_BTN_Y] ?: 0.24f).coerceIn(0.08f, 0.84f),
            announcementText = prefs[Keys.ANNOUNCEMENT_TEXT] ?: "",
            isAnnouncementVisible = prefs[Keys.ANNOUNCEMENT_VISIBLE] ?: false,
            activeEffects = activeEffects,
            eventIntensity = prefs[Keys.EVENT_INTENSITY] ?: 1.0f
        )

        PersistedAppData(
            profile = profile,
            themeMode = themeMode,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            showCoordinates = prefs[Keys.SHOW_COORDS] ?: true,
            showLegalMoveDots = prefs[Keys.SHOW_LEGAL_DOTS] ?: true,
            adminState = adminState
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = profile.playerName
            prefs[Keys.ELO] = profile.elo
            prefs[Keys.GEMS] = profile.gems
            prefs[Keys.HINTS] = profile.hints
            prefs[Keys.WINS] = profile.wins
            prefs[Keys.LOSSES] = profile.losses
            prefs[Keys.DRAWS] = profile.draws
            prefs[Keys.WIN_STREAK] = profile.winStreak
            prefs[Keys.MILESTONE_PROGRESS] = profile.currentMilestoneProgress
            prefs[Keys.OWNED_BOARDS] = profile.ownedBoardIds
            prefs[Keys.OWNED_PIECES] = profile.ownedPieceIds
            prefs[Keys.OWNED_AVATARS] = profile.ownedAvatarIds
            prefs[Keys.EQUIPPED_BOARD] = profile.equippedBoardId
            prefs[Keys.EQUIPPED_PIECE] = profile.equippedPieceId
            prefs[Keys.EQUIPPED_AVATAR] = profile.equippedAvatarId
            prefs[Keys.CLAIMED_DAILY_GEMS] = profile.claimedDailyGems
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateGameplayPreferences(
        soundEnabled: Boolean,
        showCoordinates: Boolean,
        showLegalMoveDots: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = soundEnabled
            prefs[Keys.SHOW_COORDS] = showCoordinates
            prefs[Keys.SHOW_LEGAL_DOTS] = showLegalMoveDots
        }
    }

    suspend fun updateAdminState(adminState: AdminState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_OWNER_BUTTON] = adminState.showOwnerFloatingButton
            prefs[Keys.OWNER_BTN_X] = adminState.ownerButtonXFraction
            prefs[Keys.OWNER_BTN_Y] = adminState.ownerButtonYFraction
            prefs[Keys.ANNOUNCEMENT_TEXT] = adminState.announcementText
            prefs[Keys.ANNOUNCEMENT_VISIBLE] = adminState.isAnnouncementVisible
            prefs[Keys.ACTIVE_EFFECTS] = adminState.activeEffects.map { it.name }.toSet()
            prefs[Keys.EVENT_INTENSITY] = adminState.eventIntensity
        }
    }
}
