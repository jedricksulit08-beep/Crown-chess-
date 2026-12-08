package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: String, val value: Int) {
    PAWN("", 100),
    KNIGHT("N", 320),
    BISHOP("B", 330),
    ROOK("R", 500),
    QUEEN("Q", 900),
    KING("K", 20000)
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
)

data class Square(
    val row: Int,
    val col: Int
) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false
)

enum class GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT_MATERIAL,
    RESIGNED,
    TIMEOUT
}

data class MoveHistoryEntry(
    val moveNumber: Int,
    val color: PieceColor,
    val notation: String,
    val move: ChessMove
)

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
)

data class ChessGameState(
    val board: List<List<ChessPiece?>>,
    val turn: PieceColor = PieceColor.WHITE,
    val castlingRights: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val winner: PieceColor? = null,
    val lastMove: ChessMove? = null,
    val moveHistory: List<MoveHistoryEntry> = emptyList(),
    val capturedByWhite: List<ChessPiece> = emptyList(),
    val capturedByBlack: List<ChessPiece> = emptyList()
)

enum class BotDifficulty(
    val label: String,
    val title: String,
    val elo: Int,
    val searchDepth: Int,
    val mistakeChance: Float,
    val rewardGems: Int,
    val rewardElo: Int,
    val flagEmoji: String
) {
    EASY(
        label = "Easy",
        title = "Squire Bot",
        elo = 450,
        searchDepth = 1,
        mistakeChance = 0.35f,
        rewardGems = 15,
        rewardElo = 18,
        flagEmoji = "🛡️"
    ),
    MEDIUM(
        label = "Medium",
        title = "KnightBot AI",
        elo = 880,
        searchDepth = 2,
        mistakeChance = 0.12f,
        rewardGems = 28,
        rewardElo = 26,
        flagEmoji = "⚔️"
    ),
    HARD(
        label = "Hard",
        title = "RoyalRook AI",
        elo = 1280,
        searchDepth = 3,
        mistakeChance = 0.04f,
        rewardGems = 45,
        rewardElo = 35,
        flagEmoji = "🏰"
    ),
    MASTER(
        label = "Master",
        title = "Crown GM Bot",
        elo = 1650,
        searchDepth = 3,
        mistakeChance = 0f,
        rewardGems = 75,
        rewardElo = 48,
        flagEmoji = "👑"
    )
}

enum class MatchMode(
    val title: String,
    val subtitle: String,
    val initialSeconds: Int
) {
    BOT_RAPID("Bot AI Rapid", "10 min • Ranked Elo", 600),
    BOT_BLITZ("Bot AI Blitz", "3 min • Fast Clash", 180),
    PASS_AND_PLAY("Pass & Play", "2 Players • Local Board", 600),
    DAILY_PUZZLE("Royal Puzzle", "Mate Tactics • Bonus Gems", 300)
}

data class ChessPuzzle(
    val id: String,
    val title: String,
    val description: String,
    val rewardGems: Int,
    val initialState: ChessGameState,
    val expectedFirstMove: ChessMove
)
