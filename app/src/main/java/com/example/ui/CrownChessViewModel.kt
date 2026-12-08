package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.BotDifficulty
import com.example.chess.ChessBotAI
import com.example.chess.ChessEngine
import com.example.chess.ChessGameState
import com.example.chess.ChessMove
import com.example.chess.ChessPuzzle
import com.example.chess.GameStatus
import com.example.chess.MatchMode
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.AdminEventEffect
import com.example.data.AdminState
import com.example.data.AppThemeMode
import com.example.data.AvatarBadge
import com.example.data.BoardSkin
import com.example.data.BottomNavTab
import com.example.data.LeaderboardEntry
import com.example.data.PieceSkin
import com.example.data.UserPreferencesRepository
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ActiveScreen {
    data object Loading : ActiveScreen
    data object Lobby : ActiveScreen
    data object Matchmaking : ActiveScreen
    data object Match : ActiveScreen
}

data class OpponentProfile(
    val name: String,
    val title: String,
    val elo: Int,
    val avatarEmoji: String,
    val winRateText: String,
    val isBot: Boolean
)

data class MatchUiState(
    val mode: MatchMode = MatchMode.BOT_RAPID,
    val difficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val gameState: ChessGameState = ChessEngine.createInitialState(),
    val stateSnapshots: List<ChessGameState> = emptyList(),
    val selectedSquare: Square? = null,
    val legalMovesForSelected: List<ChessMove> = emptyList(),
    val pendingPromotionMoves: List<ChessMove> = emptyList(),
    val hintMove: ChessMove? = null,
    val whiteSecondsLeft: Int = 600,
    val blackSecondsLeft: Int = 600,
    val isBotThinking: Boolean = false,
    val opponent: OpponentProfile = OpponentProfile(
        name = "KnightBot AI",
        title = "Royal Bot",
        elo = 880,
        avatarEmoji = "⚔️",
        winRateText = "58% WR",
        isBot = true
    ),
    val activePuzzle: ChessPuzzle? = null,
    val puzzleFeedback: String? = null,
    val rewardsClaimedForGame: Boolean = false,
    val lastRewardSummary: String? = null
)

data class MatchmakingUiState(
    val mode: MatchMode = MatchMode.BOT_RAPID,
    val difficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val statusText: String = "Scanning royal arena...",
    val progress: Float = 0f,
    val isMatched: Boolean = false,
    val cyclingCandidateName: String = "Searching...",
    val cyclingCandidateEmoji: String = "🔍",
    val cyclingCandidateElo: Int = 500,
    val matchedOpponent: OpponentProfile? = null
)

data class CrownChessUiState(
    val activeScreen: ActiveScreen = ActiveScreen.Loading,
    val loadingProgress: Float = 0f,
    val selectedTab: BottomNavTab = BottomNavTab.PLAY,
    val selectedMode: MatchMode = MatchMode.BOT_RAPID,
    val selectedDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val profile: UserProfile = UserProfile(),
    val themeMode: AppThemeMode = AppThemeMode.CLASSIC,
    val soundEnabled: Boolean = true,
    val showCoordinates: Boolean = true,
    val showLegalMoveDots: Boolean = true,
    val adminState: AdminState = AdminState(),
    val matchmaking: MatchmakingUiState = MatchmakingUiState(),
    val match: MatchUiState = MatchUiState(),
    val showProfileDialog: Boolean = false,
    val toastMessage: String? = null
) {
    val leaderboard: List<LeaderboardEntry>
        get() {
            val baseRivals = listOf(
                LeaderboardEntry("bot_gm", "MagnusCrown_GM", 1840, 214, "Grandmaster", "👑"),
                LeaderboardEntry("bot_rook", "ValkyrieRook", 1465, 149, "Royal Champion", "🏰"),
                LeaderboardEntry("bot_queen", "AriaGambit", 1120, 96, "Tactician", "💎"),
                LeaderboardEntry("bot_knight", "KnightBot_AI", 880, 62, "Arena Knight", "⚔️"),
                LeaderboardEntry("bot_squire", "Squire_PH", 450, 24, "Challenger", "🛡️"),
                LeaderboardEntry("bot_rookie", "PawnWalker_99", 180, 5, "Novice", "♟️")
            )
            val userEntry = LeaderboardEntry(
                id = "current_user",
                name = profile.playerName,
                elo = profile.elo,
                wins = profile.wins,
                title = if (adminState.isOwnerModeEnabled) "Crown Owner" else "Free Account",
                avatarEmoji = profile.equippedAvatar.emoji,
                isCurrentUser = true,
                isOwner = adminState.isOwnerModeEnabled
            )
            return (baseRivals + userEntry).sortedByDescending { it.elo }
        }
}

class CrownChessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CrownChessUiState())
    val uiState: StateFlow<CrownChessUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var matchmakingJob: Job? = null
    private var botMoveJob: Job? = null

    init {
        observePreferences()
        runLoadingSequence()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repository.appDataFlow.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        profile = persisted.profile,
                        themeMode = persisted.themeMode,
                        soundEnabled = persisted.soundEnabled,
                        showCoordinates = persisted.showCoordinates,
                        showLegalMoveDots = persisted.showLegalMoveDots,
                        adminState = persisted.adminState.copy(
                            isAdminPanelOpen = state.adminState.isAdminPanelOpen,
                            forceBotMistakeNextTurn = state.adminState.forceBotMistakeNextTurn
                        )
                    )
                }
            }
        }
    }

    private fun runLoadingSequence() {
        viewModelScope.launch {
            val steps = 36
            for (i in 1..steps) {
                delay(42L)
                _uiState.update { it.copy(loadingProgress = i / steps.toFloat()) }
            }
            delay(180L)
            _uiState.update { it.copy(activeScreen = ActiveScreen.Lobby) }
        }
    }

    fun selectTab(tab: BottomNavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectMode(mode: MatchMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun selectDifficulty(difficulty: BotDifficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun setShowProfileDialog(show: Boolean) {
        _uiState.update { it.copy(showProfileDialog = show) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    // --- Settings Actions ---

    fun updatePlayerNameFromSettings(rawName: String) {
        val trimmed = rawName.trim().take(18)
        if (trimmed.isEmpty()) {
            showToast("Please enter a valid player name.")
            return
        }
        val updated = _uiState.value.profile.copy(playerName = trimmed)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("Player name updated to $trimmed")
    }

    fun setThemeMode(mode: AppThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun updateGameplayToggles(sound: Boolean, coords: Boolean, legalDots: Boolean) {
        _uiState.update {
            it.copy(
                soundEnabled = sound,
                showCoordinates = coords,
                showLegalMoveDots = legalDots
            )
        }
        viewModelScope.launch {
            repository.updateGameplayPreferences(sound, coords, legalDots)
        }
    }

    // --- Shop & Items ---

    fun claimFreeDailyGems() {
        val current = _uiState.value.profile
        val updated = current.copy(
            gems = current.gems + 25,
            claimedDailyGems = true
        )
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("+25 Free Gems added to your vault!")
    }

    fun buyOrEquipBoard(skin: BoardSkin) {
        val current = _uiState.value.profile
        if (skin.id in current.ownedBoardIds) {
            val updated = current.copy(equippedBoardId = skin.id)
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Equipped ${skin.title}")
        } else if (current.gems >= skin.priceGems) {
            val updated = current.copy(
                gems = current.gems - skin.priceGems,
                ownedBoardIds = current.ownedBoardIds + skin.id,
                equippedBoardId = skin.id
            )
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Unlocked & equipped ${skin.title}!")
        } else {
            showToast("Need ${skin.priceGems - current.gems} more gems!")
        }
    }

    fun buyOrEquipPiece(skin: PieceSkin) {
        val current = _uiState.value.profile
        if (skin.id in current.ownedPieceIds) {
            val updated = current.copy(equippedPieceId = skin.id)
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Equipped ${skin.title}")
        } else if (current.gems >= skin.priceGems) {
            val updated = current.copy(
                gems = current.gems - skin.priceGems,
                ownedPieceIds = current.ownedPieceIds + skin.id,
                equippedPieceId = skin.id
            )
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Unlocked & equipped ${skin.title}!")
        } else {
            showToast("Need ${skin.priceGems - current.gems} more gems!")
        }
    }

    fun buyOrEquipAvatar(avatar: AvatarBadge) {
        val current = _uiState.value.profile
        if (avatar.id in current.ownedAvatarIds) {
            val updated = current.copy(equippedAvatarId = avatar.id)
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Equipped ${avatar.title}")
        } else if (current.gems >= avatar.priceGems) {
            val updated = current.copy(
                gems = current.gems - avatar.priceGems,
                ownedAvatarIds = current.ownedAvatarIds + avatar.id,
                equippedAvatarId = avatar.id
            )
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("Unlocked & equipped ${avatar.title}!")
        } else {
            showToast("Need ${avatar.priceGems - current.gems} more gems!")
        }
    }

    fun buyHintPack() {
        val current = _uiState.value.profile
        val cost = 15
        if (current.gems >= cost) {
            val updated = current.copy(
                gems = current.gems - cost,
                hints = current.hints + 10
            )
            _uiState.update { it.copy(profile = updated) }
            viewModelScope.launch { repository.updateProfile(updated) }
            showToast("+10 Hint Bulbs added!")
        } else {
            showToast("Need ${cost - current.gems} more gems for Hint Pack!")
        }
    }

    // --- Matchmaking & Match Launch ---

    fun startPlayMatchmaking() {
        val mode = _uiState.value.selectedMode
        val difficulty = _uiState.value.selectedDifficulty
        matchmakingJob?.cancel()

        val targetOpponent = when (mode) {
            MatchMode.PASS_AND_PLAY -> OpponentProfile(
                name = "Player 2 (Local)",
                title = "Challenger",
                elo = _uiState.value.profile.elo,
                avatarEmoji = "🤝",
                winRateText = "Local 2P",
                isBot = false
            )
            MatchMode.DAILY_PUZZLE -> OpponentProfile(
                name = "Puzzle Master",
                title = "Royal Tactician",
                elo = 1200,
                avatarEmoji = "🧩",
                winRateText = "Tactic Mode",
                isBot = true
            )
            else -> OpponentProfile(
                name = difficulty.title,
                title = "${difficulty.label} Bot AI",
                elo = difficulty.elo,
                avatarEmoji = difficulty.flagEmoji,
                winRateText = "${48 + difficulty.ordinal * 9}% WR",
                isBot = true
            )
        }

        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.Matchmaking,
                matchmaking = MatchmakingUiState(
                    mode = mode,
                    difficulty = difficulty,
                    statusText = "Searching Crown Arena...",
                    progress = 0f,
                    isMatched = false,
                    matchedOpponent = null
                )
            )
        }

        val candidates = listOf(
            Triple("KnightBot AI", "⚔️", 880),
            Triple("Squire Bot", "🛡️", 450),
            Triple("RoyalRook AI", "🏰", 1280),
            Triple("Crown GM Bot", "👑", 1650),
            Triple("AriaGambit", "💎", 1120)
        )

        matchmakingJob = viewModelScope.launch {
            val totalSteps = 22
            for (step in 1..totalSteps) {
                delay(95L)
                val cand = candidates[step % candidates.size]
                val statusMsg = when {
                    step < 8 -> "Searching Crown Arena..."
                    step < 15 -> "Matching Elo (${_uiState.value.profile.elo} ± 150)..."
                    else -> "Locking opponent profile..."
                }
                _uiState.update { state ->
                    state.copy(
                        matchmaking = state.matchmaking.copy(
                            statusText = statusMsg,
                            progress = step / totalSteps.toFloat(),
                            cyclingCandidateName = cand.first,
                            cyclingCandidateEmoji = cand.second,
                            cyclingCandidateElo = cand.third
                        )
                    )
                }
            }

            _uiState.update { state ->
                state.copy(
                    matchmaking = state.matchmaking.copy(
                        statusText = "Opponent Found!",
                        progress = 1f,
                        isMatched = true,
                        cyclingCandidateName = targetOpponent.name,
                        cyclingCandidateEmoji = targetOpponent.avatarEmoji,
                        cyclingCandidateElo = targetOpponent.elo,
                        matchedOpponent = targetOpponent
                    )
                )
            }

            delay(1350L)
            launchActualMatch(mode, difficulty, targetOpponent)
        }
    }

    fun cancelMatchmaking() {
        matchmakingJob?.cancel()
        _uiState.update { it.copy(activeScreen = ActiveScreen.Lobby) }
    }

    fun enterMatchedGameImmediately() {
        val mm = _uiState.value.matchmaking
        val opponent = mm.matchedOpponent ?: return
        matchmakingJob?.cancel()
        launchActualMatch(mm.mode, mm.difficulty, opponent)
    }

    private fun launchActualMatch(
        mode: MatchMode,
        difficulty: BotDifficulty,
        opponent: OpponentProfile
    ) {
        timerJob?.cancel()
        botMoveJob?.cancel()

        val puzzles = ChessEngine.getDailyPuzzles()
        val chosenPuzzle = if (mode == MatchMode.DAILY_PUZZLE) {
            puzzles.random()
        } else {
            null
        }

        val initialBoardState = chosenPuzzle?.initialState ?: ChessEngine.createInitialState()
        val initialTime = mode.initialSeconds

        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.Match,
                match = MatchUiState(
                    mode = mode,
                    difficulty = difficulty,
                    gameState = initialBoardState,
                    stateSnapshots = listOf(initialBoardState),
                    whiteSecondsLeft = initialTime,
                    blackSecondsLeft = initialTime,
                    opponent = opponent,
                    activePuzzle = chosenPuzzle,
                    puzzleFeedback = chosenPuzzle?.description
                )
            )
        }

        startMatchClock()
    }

    private fun startMatchClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.activeScreen != ActiveScreen.Match) break
                val game = current.match.gameState
                if (game.status != GameStatus.IN_PROGRESS && game.status != GameStatus.CHECK) {
                    break
                }
                if (game.turn == PieceColor.WHITE) {
                    val nextW = (current.match.whiteSecondsLeft - 1).coerceAtLeast(0)
                    if (nextW == 0) {
                        finishMatchByTimeout(winner = PieceColor.BLACK)
                        break
                    } else {
                        _uiState.update { it.copy(match = it.match.copy(whiteSecondsLeft = nextW)) }
                    }
                } else {
                    val nextB = (current.match.blackSecondsLeft - 1).coerceAtLeast(0)
                    if (nextB == 0) {
                        finishMatchByTimeout(winner = PieceColor.WHITE)
                        break
                    } else {
                        _uiState.update { it.copy(match = it.match.copy(blackSecondsLeft = nextB)) }
                    }
                }
            }
        }
    }

    private fun finishMatchByTimeout(winner: PieceColor) {
        _uiState.update { state ->
            val updatedGame = state.match.gameState.copy(
                status = GameStatus.TIMEOUT,
                winner = winner
            )
            state.copy(match = state.match.copy(gameState = updatedGame))
        }
        awardPostGameRewards()
    }

    // --- Chess Gameplay Interaction ---

    fun onSquareTapped(square: Square) {
        val state = _uiState.value
        val match = state.match
        val game = match.gameState

        if (game.status != GameStatus.IN_PROGRESS && game.status != GameStatus.CHECK) return
        if (match.isBotThinking) return
        if (match.mode != MatchMode.PASS_AND_PLAY && game.turn == PieceColor.BLACK) return

        // If tapping one of the legal destination squares for currently selected piece
        val matchingMoves = match.legalMovesForSelected.filter { it.to == square }
        if (matchingMoves.isNotEmpty()) {
            if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
                _uiState.update {
                    it.copy(match = it.match.copy(pendingPromotionMoves = matchingMoves))
                }
            } else {
                executePlayerMove(matchingMoves.first())
            }
            return
        }

        // Otherwise select own piece on tapped square
        val tappedPiece = game.board[square.row][square.col]
        if (tappedPiece != null && tappedPiece.color == game.turn) {
            val moves = ChessEngine.getLegalMovesForSquare(game, square)
            _uiState.update {
                it.copy(
                    match = it.match.copy(
                        selectedSquare = square,
                        legalMovesForSelected = moves
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    match = it.match.copy(
                        selectedSquare = null,
                        legalMovesForSelected = emptyList()
                    )
                )
            }
        }
    }

    fun choosePromotionMove(move: ChessMove) {
        _uiState.update {
            it.copy(match = it.match.copy(pendingPromotionMoves = emptyList()))
        }
        executePlayerMove(move)
    }

    fun dismissPromotionDialog() {
        _uiState.update {
            it.copy(match = it.match.copy(pendingPromotionMoves = emptyList()))
        }
    }

    private fun executePlayerMove(move: ChessMove) {
        val currentMatch = _uiState.value.match
        val puzzle = currentMatch.activePuzzle

        val nextGame = ChessEngine.applyMove(currentMatch.gameState, move)
        val puzzleFeedback = if (puzzle != null) {
            if (nextGame.status == GameStatus.CHECKMATE) {
                "Brilliant! Puzzle Solved (+${puzzle.rewardGems} Gems)"
            } else if (move.from == puzzle.expectedFirstMove.from && move.to == puzzle.expectedFirstMove.to) {
                "Great move!"
            } else {
                "Not checkmate — try Undo or find the royal strike!"
            }
        } else null

        _uiState.update { state ->
            state.copy(
                match = state.match.copy(
                    gameState = nextGame,
                    stateSnapshots = state.match.stateSnapshots + nextGame,
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    hintMove = null,
                    puzzleFeedback = puzzleFeedback
                )
            )
        }

        if (nextGame.status != GameStatus.IN_PROGRESS && nextGame.status != GameStatus.CHECK) {
            awardPostGameRewards()
            return
        }

        if (currentMatch.mode != MatchMode.PASS_AND_PLAY &&
            currentMatch.mode != MatchMode.DAILY_PUZZLE &&
            nextGame.turn == PieceColor.BLACK
        ) {
            triggerBotMove()
        }
    }

    private fun triggerBotMove() {
        botMoveJob?.cancel()
        _uiState.update { it.copy(match = it.match.copy(isBotThinking = true)) }

        botMoveJob = viewModelScope.launch {
            delay(520L)
            val snapshot = _uiState.value
            val forceBlunder = snapshot.adminState.forceBotMistakeNextTurn
            val botMove = withContext(Dispatchers.Default) {
                ChessBotAI.chooseMove(
                    state = snapshot.match.gameState,
                    difficulty = snapshot.match.difficulty,
                    forceBlunder = forceBlunder
                )
            }

            if (forceBlunder) {
                _uiState.update {
                    it.copy(adminState = it.adminState.copy(forceBotMistakeNextTurn = false))
                }
            }

            if (botMove != null) {
                val nextGame = ChessEngine.applyMove(snapshot.match.gameState, botMove)
                _uiState.update { state ->
                    state.copy(
                        match = state.match.copy(
                            gameState = nextGame,
                            stateSnapshots = state.match.stateSnapshots + nextGame,
                            isBotThinking = false
                        )
                    )
                }
                if (nextGame.status != GameStatus.IN_PROGRESS && nextGame.status != GameStatus.CHECK) {
                    awardPostGameRewards()
                }
            } else {
                _uiState.update { it.copy(match = it.match.copy(isBotThinking = false)) }
            }
        }
    }

    fun useHint() {
        val state = _uiState.value
        if (state.match.isBotThinking) return
        if (state.profile.hints <= 0) {
            showToast("No Hint Bulbs left! Visit Shop or Owner Panel.")
            return
        }

        viewModelScope.launch {
            val best = withContext(Dispatchers.Default) {
                ChessBotAI.findHintMove(state.match.gameState)
            }
            if (best != null) {
                val updatedProfile = state.profile.copy(hints = state.profile.hints - 1)
                _uiState.update { s ->
                    s.copy(
                        profile = updatedProfile,
                        match = s.match.copy(hintMove = best)
                    )
                }
                repository.updateProfile(updatedProfile)
            }
        }
    }

    fun undoLastTurn() {
        val state = _uiState.value
        if (state.match.isBotThinking) return
        val snaps = state.match.stateSnapshots
        if (snaps.size <= 1) return

        val stepsToPop = if (state.match.mode == MatchMode.PASS_AND_PLAY || state.match.mode == MatchMode.DAILY_PUZZLE) 1 else 2
        val targetIndex = (snaps.size - 1 - stepsToPop).coerceAtLeast(0)
        val restored = snaps[targetIndex]
        _uiState.update { s ->
            s.copy(
                match = s.match.copy(
                    gameState = restored,
                    stateSnapshots = snaps.take(targetIndex + 1),
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    hintMove = null
                )
            )
        }
    }

    fun resignMatch() {
        val state = _uiState.value
        if (state.match.gameState.status != GameStatus.IN_PROGRESS &&
            state.match.gameState.status != GameStatus.CHECK
        ) return

        val winner = state.match.gameState.turn.opposite()
        _uiState.update { s ->
            s.copy(
                match = s.match.copy(
                    gameState = s.match.gameState.copy(
                        status = GameStatus.RESIGNED,
                        winner = winner
                    ),
                    isBotThinking = false
                )
            )
        }
        awardPostGameRewards()
    }

    fun rematch() {
        val current = _uiState.value.match
        launchActualMatch(current.mode, current.difficulty, current.opponent)
    }

    fun returnToLobbyFromMatch() {
        timerJob?.cancel()
        botMoveJob?.cancel()
        _uiState.update { it.copy(activeScreen = ActiveScreen.Lobby) }
    }

    private fun awardPostGameRewards() {
        val state = _uiState.value
        val match = state.match
        if (match.rewardsClaimedForGame) return

        val profile = state.profile
        val game = match.gameState

        val playerWon = game.winner == PieceColor.WHITE
        val isDraw = game.winner == null

        val gemsEarned: Int
        val eloDelta: Int
        val trophyGain: Int

        when {
            match.mode == MatchMode.PASS_AND_PLAY -> {
                gemsEarned = 10
                eloDelta = 0
                trophyGain = 2
            }
            match.mode == MatchMode.DAILY_PUZZLE && playerWon -> {
                gemsEarned = match.activePuzzle?.rewardGems ?: 25
                eloDelta = 12
                trophyGain = 5
            }
            playerWon -> {
                gemsEarned = match.difficulty.rewardGems
                eloDelta = match.difficulty.rewardElo
                trophyGain = 8
            }
            isDraw -> {
                gemsEarned = 8
                eloDelta = 4
                trophyGain = 3
            }
            else -> {
                gemsEarned = 4
                eloDelta = -10
                trophyGain = 1
            }
        }

        val rawMilestone = profile.currentMilestoneProgress + trophyGain
        val completedMilestone = rawMilestone >= profile.trophiesMilestoneTarget
        val bonusHints = if (completedMilestone) 5 else 0

        val updatedProfile = profile.copy(
            elo = (profile.elo + eloDelta).coerceAtLeast(100),
            gems = profile.gems + gemsEarned + (if (completedMilestone) 20 else 0),
            hints = profile.hints + bonusHints,
            wins = profile.wins + if (playerWon) 1 else 0,
            losses = profile.losses + if (!playerWon && !isDraw) 1 else 0,
            draws = profile.draws + if (isDraw) 1 else 0,
            winStreak = if (playerWon) profile.winStreak + 1 else 0,
            currentMilestoneProgress = if (completedMilestone) {
                rawMilestone - profile.trophiesMilestoneTarget
            } else {
                rawMilestone
            }
        )

        val eloLabel = if (eloDelta >= 0) "+$eloDelta Elo" else "$eloDelta Elo"
        val bonusText = if (completedMilestone) " • Trophy Milestone +20 Gems & +5 Hints!" else ""
        val summary = "+$gemsEarned Gems • $eloLabel$bonusText"

        _uiState.update { s ->
            s.copy(
                profile = updatedProfile,
                match = s.match.copy(
                    rewardsClaimedForGame = true,
                    lastRewardSummary = summary
                )
            )
        }

        viewModelScope.launch { repository.updateProfile(updatedProfile) }
    }

    // --- Owner-Only Admin Panel & Movable Floating Controls ---

    fun setAdminPanelOpen(open: Boolean) {
        _uiState.update {
            it.copy(adminState = it.adminState.copy(isAdminPanelOpen = open))
        }
    }

    fun updateOwnerButtonPosition(xFraction: Float, yFraction: Float) {
        val clampedX = xFraction.coerceIn(0.03f, 0.86f)
        val clampedY = yFraction.coerceIn(0.06f, 0.84f)
        val updated = _uiState.value.adminState.copy(
            ownerButtonXFraction = clampedX,
            ownerButtonYFraction = clampedY
        )
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
    }

    fun setOwnerButtonVisible(visible: Boolean) {
        val updated = _uiState.value.adminState.copy(showOwnerFloatingButton = visible)
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
    }

    fun toggleAdminEffect(effect: AdminEventEffect) {
        val current = _uiState.value.adminState
        val nextEffects = if (effect in current.activeEffects) {
            current.activeEffects - effect
        } else {
            current.activeEffects + effect
        }
        val updated = current.copy(activeEffects = nextEffects)
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
    }

    fun stopAllAdminEffects() {
        val updated = _uiState.value.adminState.copy(activeEffects = emptySet())
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
        showToast("All Admin Event effects cleared.")
    }

    fun setEventIntensity(intensity: Float) {
        val updated = _uiState.value.adminState.copy(eventIntensity = intensity.coerceIn(0.4f, 1.8f))
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
    }

    fun publishAdminAnnouncement(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) {
            dismissAdminAnnouncement()
            return
        }
        val updated = _uiState.value.adminState.copy(
            announcementText = trimmed,
            isAnnouncementVisible = true
        )
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
        showToast("Admin Announcement broadcasted!")
    }

    fun dismissAdminAnnouncement() {
        val updated = _uiState.value.adminState.copy(isAnnouncementVisible = false)
        _uiState.update { it.copy(adminState = updated) }
        viewModelScope.launch { repository.updateAdminState(updated) }
    }

    fun adminGrantGems(amount: Int) {
        val updated = _uiState.value.profile.copy(gems = _uiState.value.profile.gems + amount)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("Owner Grant: +$amount Gems!")
    }

    fun adminGrantElo(amount: Int) {
        val updated = _uiState.value.profile.copy(elo = _uiState.value.profile.elo + amount)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("Owner Grant: +$amount Elo!")
    }

    fun adminGrantHints(amount: Int) {
        val updated = _uiState.value.profile.copy(hints = _uiState.value.profile.hints + amount)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("Owner Grant: +$amount Hint Bulbs!")
    }

    fun adminUnlockAllSkins() {
        val updated = _uiState.value.profile.copy(
            ownedBoardIds = BoardSkin.entries.map { it.id }.toSet(),
            ownedPieceIds = PieceSkin.entries.map { it.id }.toSet(),
            ownedAvatarIds = AvatarBadge.entries.map { it.id }.toSet()
        )
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch { repository.updateProfile(updated) }
        showToast("Owner Privilege: All Boards, Pieces & Avatars unlocked!")
    }

    fun adminForceBotMistake() {
        _uiState.update {
            it.copy(adminState = it.adminState.copy(forceBotMistakeNextTurn = true))
        }
        showToast("Owner Power: Bot AI will blunder on its next turn!")
    }
}
