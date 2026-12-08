package com.example

import com.example.chess.BotDifficulty
import com.example.chess.ChessBotAI
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineUnitTest {

    @Test
    fun `initial board has 20 legal white moves`() {
        val state = ChessEngine.createInitialState()
        val moves = ChessEngine.getLegalMoves(state)
        assertEquals(20, moves.size)
        assertEquals(PieceColor.WHITE, state.turn)
    }

    @Test
    fun `scholars mate results in checkmate for white`() {
        var state = ChessEngine.createInitialState()
        val sequence = listOf(
            ChessMove(Square(6, 4), Square(4, 4)), // e4
            ChessMove(Square(1, 4), Square(3, 4)), // e5
            ChessMove(Square(7, 5), Square(4, 2)), // Bc4
            ChessMove(Square(0, 1), Square(2, 2)), // Nc6
            ChessMove(Square(7, 3), Square(3, 7)), // Qh5
            ChessMove(Square(0, 6), Square(2, 5)), // Nf6
            ChessMove(Square(3, 7), Square(1, 5))  // Qxf7#
        )
        for (move in sequence) {
            state = ChessEngine.applyMove(state, move)
        }
        assertEquals(GameStatus.CHECKMATE, state.status)
        assertEquals(PieceColor.WHITE, state.winner)
    }

    @Test
    fun `daily puzzle expected move yields checkmate`() {
        val puzzles = ChessEngine.getDailyPuzzles()
        assertTrue(puzzles.isNotEmpty())
        for (puzzle in puzzles) {
            val next = ChessEngine.applyMove(puzzle.initialState, puzzle.expectedFirstMove)
            assertEquals(GameStatus.CHECKMATE, next.status)
        }
    }

    @Test
    fun `bot ai returns valid legal move`() {
        val state = ChessEngine.createInitialState()
        val move = ChessBotAI.chooseMove(state, BotDifficulty.MEDIUM)
        assertNotNull(move)
        val legal = ChessEngine.getLegalMoves(state)
        assertTrue(move in legal)
    }
}
