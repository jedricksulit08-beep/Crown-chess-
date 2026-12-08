package com.example.chess

import kotlin.math.abs

object ChessEngine {

    fun createInitialState(): ChessGameState {
        val board = MutableList(8) { MutableList<ChessPiece?>(8) { null } }
        val backRank = listOf(
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK
        )
        for (col in 0..7) {
            board[0][col] = ChessPiece(backRank[col], PieceColor.BLACK)
            board[1][col] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
            board[6][col] = ChessPiece(PieceType.PAWN, PieceColor.WHITE)
            board[7][col] = ChessPiece(backRank[col], PieceColor.WHITE)
        }
        return ChessGameState(board = board.map { it.toList() })
    }

    fun getLegalMoves(state: ChessGameState): List<ChessMove> {
        if (state.status != GameStatus.IN_PROGRESS && state.status != GameStatus.CHECK) {
            return emptyList()
        }
        val pseudoMoves = mutableListOf<ChessMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = state.board[r][c]
                if (piece != null && piece.color == state.turn) {
                    generatePseudoMovesForPiece(state, Square(r, c), piece, pseudoMoves)
                }
            }
        }
        return pseudoMoves.filter { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            !isKingInCheck(nextBoard, state.turn)
        }
    }

    fun getLegalMovesForSquare(state: ChessGameState, square: Square): List<ChessMove> {
        val piece = state.board.getOrNull(square.row)?.getOrNull(square.col) ?: return emptyList()
        if (piece.color != state.turn) return emptyList()
        return getLegalMoves(state).filter { it.from == square }
    }

    fun applyMove(state: ChessGameState, move: ChessMove): ChessGameState {
        val movingPiece = state.board[move.from.row][move.from.col] ?: return state
        val targetPiece = state.board[move.to.row][move.to.col]

        val capturedPiece: ChessPiece? = when {
            move.isEnPassant -> state.board[move.from.row][move.to.col]
            else -> targetPiece
        }

        val nextBoard = applyMoveToBoard(state.board, move)
        val nextCastlingRights = updateCastlingRights(state.castlingRights, movingPiece, move, targetPiece)

        val nextEnPassantTarget = if (
            movingPiece.type == PieceType.PAWN &&
            abs(move.to.row - move.from.row) == 2
        ) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val nextTurn = state.turn.opposite()
        val nextHalfMoveClock = if (movingPiece.type == PieceType.PAWN || capturedPiece != null) {
            0
        } else {
            state.halfMoveClock + 1
        }
        val nextFullMoveNumber = if (state.turn == PieceColor.BLACK) {
            state.fullMoveNumber + 1
        } else {
            state.fullMoveNumber
        }

        val nextCapturedByWhite = if (capturedPiece != null && state.turn == PieceColor.WHITE) {
            state.capturedByWhite + capturedPiece
        } else {
            state.capturedByWhite
        }
        val nextCapturedByBlack = if (capturedPiece != null && state.turn == PieceColor.BLACK) {
            state.capturedByBlack + capturedPiece
        } else {
            state.capturedByBlack
        }

        val preliminaryState = ChessGameState(
            board = nextBoard,
            turn = nextTurn,
            castlingRights = nextCastlingRights,
            enPassantTarget = nextEnPassantTarget,
            halfMoveClock = nextHalfMoveClock,
            fullMoveNumber = nextFullMoveNumber,
            status = GameStatus.IN_PROGRESS,
            winner = null,
            lastMove = move,
            moveHistory = state.moveHistory,
            capturedByWhite = nextCapturedByWhite,
            capturedByBlack = nextCapturedByBlack
        )

        val opponentMoves = getLegalMoves(preliminaryState)
        val inCheck = isKingInCheck(nextBoard, nextTurn)

        val (finalStatus, winner) = when {
            opponentMoves.isEmpty() && inCheck -> GameStatus.CHECKMATE to state.turn
            opponentMoves.isEmpty() && !inCheck -> GameStatus.STALEMATE to null
            nextHalfMoveClock >= 100 -> GameStatus.DRAW_FIFTY_MOVE to null
            hasInsufficientMaterial(nextBoard) -> GameStatus.DRAW_INSUFFICIENT_MATERIAL to null
            inCheck -> GameStatus.CHECK to null
            else -> GameStatus.IN_PROGRESS to null
        }

        val notation = buildNotation(
            movingPiece = movingPiece,
            move = move,
            isCapture = capturedPiece != null,
            isCheck = inCheck,
            isCheckmate = finalStatus == GameStatus.CHECKMATE
        )

        val entry = MoveHistoryEntry(
            moveNumber = state.fullMoveNumber,
            color = state.turn,
            notation = notation,
            move = move
        )

        return preliminaryState.copy(
            status = finalStatus,
            winner = winner,
            moveHistory = state.moveHistory + entry
        )
    }

    fun isKingInCheck(board: List<List<ChessPiece?>>, kingColor: PieceColor): Boolean {
        val kingSquare = findKing(board, kingColor) ?: return false
        return isSquareAttacked(board, kingSquare, kingColor.opposite())
    }

    private fun findKing(board: List<List<ChessPiece?>>, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(
        board: List<List<ChessPiece?>>,
        target: Square,
        attackerColor: PieceColor
    ): Boolean {
        // Pawn attacks
        val pawnDir = if (attackerColor == PieceColor.WHITE) 1 else -1
        val pawnRow = target.row + pawnDir
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val pc = target.col + dc
                if (pc in 0..7) {
                    val p = board[pawnRow][pc]
                    if (p != null && p.color == attackerColor && p.type == PieceType.PAWN) {
                        return true
                    }
                }
            }
        }

        // Knight attacks
        val knightOffsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((dr, dc) in knightOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == attackerColor && p.type == PieceType.KNIGHT) {
                    return true
                }
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = target.row + dr
                val c = target.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = board[r][c]
                    if (p != null && p.color == attackerColor && p.type == PieceType.KING) {
                        return true
                    }
                }
            }
        }

        // Rook / Queen straight lines
        val straightDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in straightDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == attackerColor &&
                        (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)
                    ) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // Bishop / Queen diagonal lines
        val diagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == attackerColor &&
                        (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)
                    ) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    private fun generatePseudoMovesForPiece(
        state: ChessGameState,
        from: Square,
        piece: ChessPiece,
        out: MutableList<ChessMove>
    ) {
        val board = state.board
        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (piece.color == PieceColor.WHITE) -1 else 1
                val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
                val promoRow = if (piece.color == PieceColor.WHITE) 0 else 7

                val oneStep = Square(from.row + dir, from.col)
                if (oneStep.isValid() && board[oneStep.row][oneStep.col] == null) {
                    if (oneStep.row == promoRow) {
                        for (promo in listOf(
                            PieceType.QUEEN,
                            PieceType.ROOK,
                            PieceType.BISHOP,
                            PieceType.KNIGHT
                        )) {
                            out.add(ChessMove(from, oneStep, promotion = promo))
                        }
                    } else {
                        out.add(ChessMove(from, oneStep))
                        if (from.row == startRow) {
                            val twoStep = Square(from.row + 2 * dir, from.col)
                            if (twoStep.isValid() && board[twoStep.row][twoStep.col] == null) {
                                out.add(ChessMove(from, twoStep))
                            }
                        }
                    }
                }

                for (dc in listOf(-1, 1)) {
                    val cap = Square(from.row + dir, from.col + dc)
                    if (!cap.isValid()) continue
                    val target = board[cap.row][cap.col]
                    if (target != null && target.color != piece.color) {
                        if (cap.row == promoRow) {
                            for (promo in listOf(
                                PieceType.QUEEN,
                                PieceType.ROOK,
                                PieceType.BISHOP,
                                PieceType.KNIGHT
                            )) {
                                out.add(ChessMove(from, cap, promotion = promo))
                            }
                        } else {
                            out.add(ChessMove(from, cap))
                        }
                    } else if (state.enPassantTarget == cap) {
                        out.add(ChessMove(from, cap, isEnPassant = true))
                    }
                }
            }

            PieceType.KNIGHT -> {
                val offsets = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((dr, dc) in offsets) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid()) continue
                    val target = board[to.row][to.col]
                    if (target == null || target.color != piece.color) {
                        out.add(ChessMove(from, to))
                    }
                }
            }

            PieceType.BISHOP -> addSlidingMoves(
                board, from, piece.color,
                listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1), out
            )

            PieceType.ROOK -> addSlidingMoves(
                board, from, piece.color,
                listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1), out
            )

            PieceType.QUEEN -> addSlidingMoves(
                board, from, piece.color,
                listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1), out
            )

            PieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val to = Square(from.row + dr, from.col + dc)
                        if (!to.isValid()) continue
                        val target = board[to.row][to.col]
                        if (target == null || target.color != piece.color) {
                            out.add(ChessMove(from, to))
                        }
                    }
                }
                // Castling
                if (!isKingInCheck(board, piece.color)) {
                    val homeRow = if (piece.color == PieceColor.WHITE) 7 else 0
                    val canKingSide = if (piece.color == PieceColor.WHITE) {
                        state.castlingRights.whiteKingSide
                    } else {
                        state.castlingRights.blackKingSide
                    }
                    val canQueenSide = if (piece.color == PieceColor.WHITE) {
                        state.castlingRights.whiteQueenSide
                    } else {
                        state.castlingRights.blackQueenSide
                    }
                    if (from.row == homeRow && from.col == 4) {
                        if (canKingSide &&
                            board[homeRow][5] == null &&
                            board[homeRow][6] == null &&
                            board[homeRow][7]?.type == PieceType.ROOK &&
                            board[homeRow][7]?.color == piece.color &&
                            !isSquareAttacked(board, Square(homeRow, 5), piece.color.opposite()) &&
                            !isSquareAttacked(board, Square(homeRow, 6), piece.color.opposite())
                        ) {
                            out.add(
                                ChessMove(
                                    from = from,
                                    to = Square(homeRow, 6),
                                    isCastleKingSide = true
                                )
                            )
                        }
                        if (canQueenSide &&
                            board[homeRow][3] == null &&
                            board[homeRow][2] == null &&
                            board[homeRow][1] == null &&
                            board[homeRow][0]?.type == PieceType.ROOK &&
                            board[homeRow][0]?.color == piece.color &&
                            !isSquareAttacked(board, Square(homeRow, 3), piece.color.opposite()) &&
                            !isSquareAttacked(board, Square(homeRow, 2), piece.color.opposite())
                        ) {
                            out.add(
                                ChessMove(
                                    from = from,
                                    to = Square(homeRow, 2),
                                    isCastleQueenSide = true
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun addSlidingMoves(
        board: List<List<ChessPiece?>>,
        from: Square,
        color: PieceColor,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val target = board[r][c]
                if (target == null) {
                    out.add(ChessMove(from, Square(r, c)))
                } else {
                    if (target.color != color) {
                        out.add(ChessMove(from, Square(r, c)))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    fun applyMoveToBoard(
        board: List<List<ChessPiece?>>,
        move: ChessMove
    ): List<List<ChessPiece?>> {
        val next = board.map { it.toMutableList() }.toMutableList()
        val moving = next[move.from.row][move.from.col] ?: return board
        next[move.from.row][move.from.col] = null

        if (move.isEnPassant) {
            next[move.from.row][move.to.col] = null
        }

        if (move.isCastleKingSide) {
            val row = move.from.row
            val rook = next[row][7]
            next[row][7] = null
            next[row][5] = rook
        } else if (move.isCastleQueenSide) {
            val row = move.from.row
            val rook = next[row][0]
            next[row][0] = null
            next[row][3] = rook
        }

        val placed = if (move.promotion != null) {
            ChessPiece(move.promotion, moving.color)
        } else {
            moving
        }
        next[move.to.row][move.to.col] = placed
        return next.map { it.toList() }
    }

    private fun updateCastlingRights(
        rights: CastlingRights,
        movingPiece: ChessPiece,
        move: ChessMove,
        capturedPiece: ChessPiece?
    ): CastlingRights {
        var wks = rights.whiteKingSide
        var wqs = rights.whiteQueenSide
        var bks = rights.blackKingSide
        var bqs = rights.blackQueenSide

        if (movingPiece.type == PieceType.KING) {
            if (movingPiece.color == PieceColor.WHITE) {
                wks = false; wqs = false
            } else {
                bks = false; bqs = false
            }
        }
        if (movingPiece.type == PieceType.ROOK) {
            if (move.from == Square(7, 7)) wks = false
            if (move.from == Square(7, 0)) wqs = false
            if (move.from == Square(0, 7)) bks = false
            if (move.from == Square(0, 0)) bqs = false
        }
        if (capturedPiece?.type == PieceType.ROOK) {
            if (move.to == Square(7, 7)) wks = false
            if (move.to == Square(7, 0)) wqs = false
            if (move.to == Square(0, 7)) bks = false
            if (move.to == Square(0, 0)) bqs = false
        }

        return CastlingRights(wks, wqs, bks, bqs)
    }

    private fun hasInsufficientMaterial(board: List<List<ChessPiece?>>): Boolean {
        val whitePieces = mutableListOf<Pair<PieceType, Square>>()
        val blackPieces = mutableListOf<Pair<PieceType, Square>>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                if (p.type != PieceType.KING) {
                    if (p.color == PieceColor.WHITE) whitePieces.add(p.type to Square(r, c))
                    else blackPieces.add(p.type to Square(r, c))
                }
            }
        }
        if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
        if (whitePieces.size == 1 && blackPieces.isEmpty() &&
            (whitePieces[0].first == PieceType.KNIGHT || whitePieces[0].first == PieceType.BISHOP)
        ) return true
        if (blackPieces.size == 1 && whitePieces.isEmpty() &&
            (blackPieces[0].first == PieceType.KNIGHT || blackPieces[0].first == PieceType.BISHOP)
        ) return true
        if (whitePieces.size == 1 && blackPieces.size == 1 &&
            whitePieces[0].first == PieceType.BISHOP && blackPieces[0].first == PieceType.BISHOP
        ) {
            val wSqColor = (whitePieces[0].second.row + whitePieces[0].second.col) % 2
            val bSqColor = (blackPieces[0].second.row + blackPieces[0].second.col) % 2
            if (wSqColor == bSqColor) return true
        }
        return false
    }

    private fun buildNotation(
        movingPiece: ChessPiece,
        move: ChessMove,
        isCapture: Boolean,
        isCheck: Boolean,
        isCheckmate: Boolean
    ): String {
        val suffix = when {
            isCheckmate -> "#"
            isCheck -> "+"
            else -> ""
        }
        if (move.isCastleKingSide) return "O-O$suffix"
        if (move.isCastleQueenSide) return "O-O-O$suffix"

        val base = if (movingPiece.type == PieceType.PAWN) {
            if (isCapture) {
                "${'a' + move.from.col}x${move.to.toAlgebraic()}"
            } else {
                move.to.toAlgebraic()
            }
        } else {
            val cap = if (isCapture) "x" else ""
            "${movingPiece.type.symbol}$cap${move.to.toAlgebraic()}"
        }
        val promo = if (move.promotion != null) "=${move.promotion.symbol}" else ""
        return "$base$promo$suffix"
    }

    fun getDailyPuzzles(): List<ChessPuzzle> {
        // Puzzle 1: Back-rank Mate in 1 (White Queen delivers checkmate on c8)
        val b1 = MutableList(8) { MutableList<ChessPiece?>(8) { null } }
        b1[0][6] = ChessPiece(PieceType.KING, PieceColor.BLACK)
        b1[1][5] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b1[1][6] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b1[1][7] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b1[4][2] = ChessPiece(PieceType.QUEEN, PieceColor.WHITE)
        b1[7][6] = ChessPiece(PieceType.KING, PieceColor.WHITE)
        b1[6][6] = ChessPiece(PieceType.PAWN, PieceColor.WHITE)

        // Puzzle 2: Scholar-style Queen & Bishop Checkmate on f7
        val b2 = MutableList(8) { MutableList<ChessPiece?>(8) { null } }
        b2[0][4] = ChessPiece(PieceType.KING, PieceColor.BLACK)
        b2[0][3] = ChessPiece(PieceType.QUEEN, PieceColor.BLACK)
        b2[0][5] = ChessPiece(PieceType.BISHOP, PieceColor.BLACK)
        b2[1][3] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b2[1][4] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b2[1][6] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
        b2[4][2] = ChessPiece(PieceType.BISHOP, PieceColor.WHITE)
        b2[3][7] = ChessPiece(PieceType.QUEEN, PieceColor.WHITE)
        b2[7][4] = ChessPiece(PieceType.KING, PieceColor.WHITE)

        return listOf(
            ChessPuzzle(
                id = "puzzle_backrank",
                title = "Royal Back-Rank Strike",
                description = "Find the instant Checkmate in 1 move!",
                rewardGems = 25,
                initialState = ChessGameState(
                    board = b1.map { it.toList() },
                    turn = PieceColor.WHITE,
                    castlingRights = CastlingRights(false, false, false, false)
                ),
                expectedFirstMove = ChessMove(Square(4, 2), Square(0, 2))
            ),
            ChessPuzzle(
                id = "puzzle_f7_mate",
                title = "Crown Battery Checkmate",
                description = "Use your Queen & Bishop to checkmate the Black King!",
                rewardGems = 30,
                initialState = ChessGameState(
                    board = b2.map { it.toList() },
                    turn = PieceColor.WHITE,
                    castlingRights = CastlingRights(false, false, false, false)
                ),
                expectedFirstMove = ChessMove(Square(3, 7), Square(1, 5))
            )
        )
    }
}
