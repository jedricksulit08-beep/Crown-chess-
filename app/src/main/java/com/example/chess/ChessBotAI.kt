package com.example.chess

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object ChessBotAI {

    private val pawnTable = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(50, 50, 50, 50, 50, 50, 50, 50),
        intArrayOf(10, 10, 20, 30, 30, 20, 10, 10),
        intArrayOf(5, 5, 10, 25, 25, 10, 5, 5),
        intArrayOf(0, 0, 0, 22, 22, 0, 0, 0),
        intArrayOf(5, -5, -10, 0, 0, -10, -5, 5),
        intArrayOf(5, 10, 10, -20, -20, 10, 10, 5),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    private val knightTable = arrayOf(
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50),
        intArrayOf(-40, -20, 0, 0, 0, 0, -20, -40),
        intArrayOf(-30, 0, 10, 15, 15, 10, 0, -30),
        intArrayOf(-30, 5, 15, 20, 20, 15, 5, -30),
        intArrayOf(-30, 0, 15, 20, 20, 15, 0, -30),
        intArrayOf(-30, 5, 10, 15, 15, 10, 5, -30),
        intArrayOf(-40, -20, 0, 5, 5, 0, -20, -40),
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50)
    )

    private val bishopTable = arrayOf(
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-10, 0, 5, 10, 10, 5, 0, -10),
        intArrayOf(-10, 5, 5, 10, 10, 5, 5, -10),
        intArrayOf(-10, 0, 10, 10, 10, 10, 0, -10),
        intArrayOf(-10, 10, 10, 10, 10, 10, 10, -10),
        intArrayOf(-10, 5, 0, 0, 0, 0, 5, -10),
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20)
    )

    private val rookTable = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(5, 10, 10, 10, 10, 10, 10, 5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(0, 0, 0, 5, 5, 0, 0, 0)
    )

    fun chooseMove(
        state: ChessGameState,
        difficulty: BotDifficulty,
        forceBlunder: Boolean = false
    ): ChessMove? {
        val legalMoves = ChessEngine.getLegalMoves(state)
        if (legalMoves.isEmpty()) return null

        if (forceBlunder || Random.nextFloat() < difficulty.mistakeChance) {
            val shuffled = legalMoves.shuffled()
            return shuffled.firstOrNull()
        }

        val ordered = orderMoves(state, legalMoves)
        val maximizing = state.turn == PieceColor.WHITE
        var bestMove = ordered.first()
        var bestScore = if (maximizing) Int.MIN_VALUE else Int.MAX_VALUE
        var alpha = Int.MIN_VALUE / 2
        var beta = Int.MAX_VALUE / 2

        for (move in ordered) {
            val nextState = ChessEngine.applyMove(state, move)
            val score = minimax(
                state = nextState,
                depth = difficulty.searchDepth - 1,
                alpha = alpha,
                beta = beta,
                maximizing = !maximizing
            )
            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
                alpha = max(alpha, bestScore)
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMove = move
                }
                beta = min(beta, bestScore)
            }
        }
        return bestMove
    }

    fun findHintMove(state: ChessGameState): ChessMove? {
        return chooseMove(state, BotDifficulty.HARD, forceBlunder = false)
    }

    private fun minimax(
        state: ChessGameState,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizing: Boolean
    ): Int {
        if (state.status == GameStatus.CHECKMATE) {
            return if (state.winner == PieceColor.WHITE) 100_000 + depth else -100_000 - depth
        }
        if (state.status == GameStatus.STALEMATE ||
            state.status == GameStatus.DRAW_FIFTY_MOVE ||
            state.status == GameStatus.DRAW_INSUFFICIENT_MATERIAL
        ) {
            return 0
        }
        if (depth <= 0) {
            return evaluateBoard(state.board)
        }

        val moves = orderMoves(state, ChessEngine.getLegalMoves(state))
        if (moves.isEmpty()) return evaluateBoard(state.board)

        var a = alpha
        var b = beta
        if (maximizing) {
            var maxEval = Int.MIN_VALUE / 2
            for (move in moves) {
                val next = ChessEngine.applyMove(state, move)
                val eval = minimax(next, depth - 1, a, b, false)
                maxEval = max(maxEval, eval)
                a = max(a, eval)
                if (b <= a) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE / 2
            for (move in moves) {
                val next = ChessEngine.applyMove(state, move)
                val eval = minimax(next, depth - 1, a, b, true)
                minEval = min(minEval, eval)
                b = min(b, eval)
                if (b <= a) break
            }
            return minEval
        }
    }

    private fun orderMoves(state: ChessGameState, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            val captured = state.board[move.to.row][move.to.col]
            val mover = state.board[move.from.row][move.from.col]
            if (captured != null) {
                score += captured.type.value * 10 - (mover?.type?.value ?: 0)
            }
            if (move.promotion != null) {
                score += move.promotion.value
            }
            if (move.isCastleKingSide || move.isCastleQueenSide) {
                score += 60
            }
            score
        }
    }

    private fun evaluateBoard(board: List<List<ChessPiece?>>): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = board[r][c] ?: continue
                val tableRow = if (piece.color == PieceColor.WHITE) r else 7 - r
                val pst = when (piece.type) {
                    PieceType.PAWN -> pawnTable[tableRow][c]
                    PieceType.KNIGHT -> knightTable[tableRow][c]
                    PieceType.BISHOP -> bishopTable[tableRow][c]
                    PieceType.ROOK -> rookTable[tableRow][c]
                    PieceType.QUEEN -> (bishopTable[tableRow][c] + rookTable[tableRow][c]) / 2
                    PieceType.KING -> 0
                }
                val total = piece.type.value + pst
                if (piece.color == PieceColor.WHITE) score += total else score -= total
            }
        }
        return score
    }
}
