package com.example.chess

import com.example.chess.model.*

class ChessEngine {

    fun getAllMoves(board: Board, color: PieceColor): List<Move> {
        val moves = mutableListOf<Move>()

        for (row in 0..7) {
            for (col in 0..7) {
                val piece = board.getPiece(row, col)
                if (piece?.color == color) {
                    moves.addAll(getPieceMoves(board, Square(row, col)))
                }
            }
        }

        return moves
    }

    fun getPieceMoves(board: Board, from: Square): List<Move> {
        val piece = board.getPiece(from.row, from.col) ?: return emptyList()
        val moves = mutableListOf<Move>()

        when (piece.type) {
            PieceType.PAWN -> getPawnMoves(board, from, piece, moves)
            PieceType.KNIGHT -> getKnightMoves(board, from, piece, moves)
            PieceType.BISHOP -> getBishopMoves(board, from, piece, moves)
            PieceType.ROOK -> getRookMoves(board, from, piece, moves)
            PieceType.QUEEN -> {
                getBishopMoves(board, from, piece, moves)
                getRookMoves(board, from, piece, moves)
            }
            PieceType.KING -> getKingMoves(board, from, piece, moves)
        }

        return moves.filter { !leavesKingInCheck(board, it, piece.color) }
    }

    private fun getPawnMoves(board: Board, from: Square, piece: Piece, moves: MutableList<Move>) {
        val direction = if (piece.color == PieceColor.WHITE) -1 else 1
        val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
        val promotionRow = if (piece.color == PieceColor.WHITE) 0 else 7

        val oneStep = Square(from.row + direction, from.col)
        if (board.isEmpty(oneStep.row, oneStep.col)) {
            addPawnMove(board, from, oneStep, piece, moves, promotionRow)

            if (from.row == startRow) {
                val twoStep = Square(from.row + 2 * direction, from.col)
                if (board.isEmpty(twoStep.row, twoStep.col)) {
                    moves.add(Move(from, twoStep, piece, isDoublePawn = true))
                }
            }
        }

        for (dc in listOf(-1, 1)) {
            val to = Square(from.row + direction, from.col + dc)
            if (to.col in 0..7) {
                val target = board.getPiece(to.row, to.col)
                if (target != null && target.color != piece.color) {
                    addPawnMove(board, from, to, piece, moves, promotionRow)
                }
                board.enPassantTarget?.let { ep ->
                    if (to.row == ep.row && to.col == ep.col) {
                        moves.add(Move(from, to, piece, isEnPassant = true))
                    }
                }
            }
        }
    }

    private fun addPawnMove(board: Board, from: Square, to: Square, piece: Piece, 
                           moves: MutableList<Move>, promotionRow: Int) {
        if (to.row == promotionRow) {
            moves.add(Move(from, to, piece, promotion = PieceType.QUEEN))
        } else {
            moves.add(Move(from, to, piece))
        }
    }

    private fun getKnightMoves(board: Board, from: Square, piece: Piece, moves: MutableList<Move>) {
        val offsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )

        for ((dr, dc) in offsets) {
            val to = Square(from.row + dr, from.col + dc)
            if (to.row in 0..7 && to.col in 0..7) {
                val target = board.getPiece(to.row, to.col)
                if (target == null || target.color != piece.color) {
                    moves.add(Move(from, to, piece))
                }
            }
        }
    }

    private fun getBishopMoves(board: Board, from: Square, piece: Piece, moves: MutableList<Move>) {
        val directions = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        getSlidingMoves(board, from, piece, directions, moves)
    }

    private fun getRookMoves(board: Board, from: Square, piece: Piece, moves: MutableList<Move>) {
        val directions = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        getSlidingMoves(board, from, piece, directions, moves)
    }

    private fun getSlidingMoves(board: Board, from: Square, piece: Piece, 
                               directions: List<Pair<Int, Int>>, moves: MutableList<Move>) {
        for ((dr, dc) in directions) {
            var row = from.row + dr
            var col = from.col + dc

            while (row in 0..7 && col in 0..7) {
                val target = board.getPiece(row, col)
                if (target == null) {
                    moves.add(Move(from, Square(row, col), piece))
                } else {
                    if (target.color != piece.color) {
                        moves.add(Move(from, Square(row, col), piece))
                    }
                    break
                }
                row += dr
                col += dc
            }
        }
    }

    private fun getKingMoves(board: Board, from: Square, piece: Piece, moves: MutableList<Move>) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val to = Square(from.row + dr, from.col + dc)
                if (to.row in 0..7 && to.col in 0..7) {
                    val target = board.getPiece(to.row, to.col)
                    if (target == null || target.color != piece.color) {
                        if (!isSquareAttacked(board, to, piece.color.opposite())) {
                            moves.add(Move(from, to, piece))
                        }
                    }
                }
            }
        }

        if (!piece.hasMoved && !board.isInCheck(piece.color)) {
            checkCastling(board, from, piece, 7, 5, 6, moves)
            checkCastling(board, from, piece, 0, 3, 2, moves)
        }
    }

    private fun checkCastling(board: Board, from: Square, king: Piece, rookCol: Int,
                             emptyCol1: Int, emptyCol2: Int, moves: MutableList<Move>) {
        val rook = board.getPiece(from.row, rookCol)
        if (rook?.type == PieceType.ROOK && rook.color == king.color && !rook.hasMoved) {
            if (board.isEmpty(from.row, emptyCol1) && board.isEmpty(from.row, emptyCol2)) {
                if (!isSquareAttacked(board, Square(from.row, emptyCol1), king.color.opposite()) &&
                    !isSquareAttacked(board, Square(from.row, emptyCol2), king.color.opposite())) {
                    moves.add(Move(from, Square(from.row, emptyCol2), king, 
                                 isCastling = true, castlingRookCol = rookCol))
                }
            }
        }
    }

    fun isSquareAttacked(board: Board, square: Square, byColor: PieceColor): Boolean {
        val pawnDirection = if (byColor == PieceColor.WHITE) 1 else -1
        for (dc in listOf(-1, 1)) {
            val row = square.row + pawnDirection
            val col = square.col + dc
            if (row in 0..7 && col in 0..7) {
                val p = board.getPiece(row, col)
                if (p?.type == PieceType.PAWN && p.color == byColor) return true
            }
        }

        val knightOffsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2,
                                   1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in knightOffsets) {
            val row = square.row + dr
            val col = square.col + dc
            if (row in 0..7 && col in 0..7) {
                val p = board.getPiece(row, col)
                if (p?.type == PieceType.KNIGHT && p.color == byColor) return true
            }
        }

        if (isAttackedBySlider(board, square, byColor, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1),
                setOf(PieceType.BISHOP, PieceType.QUEEN))) return true

        if (isAttackedBySlider(board, square, byColor, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1),
                setOf(PieceType.ROOK, PieceType.QUEEN))) return true

        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val row = square.row + dr
                val col = square.col + dc
                if (row in 0..7 && col in 0..7) {
                    val p = board.getPiece(row, col)
                    if (p?.type == PieceType.KING && p.color == byColor) return true
                }
            }
        }

        return false
    }

    private fun isAttackedBySlider(board: Board, square: Square, byColor: PieceColor,
                                   directions: List<Pair<Int, Int>>, attackers: Set<PieceType>): Boolean {
        for ((dr, dc) in directions) {
            var row = square.row + dr
            var col = square.col + dc
            while (row in 0..7 && col in 0..7) {
                val p = board.getPiece(row, col)
                if (p != null) {
                    if (p.color == byColor && p.type in attackers) return true
                    break
                }
                row += dr
                col += dc
            }
        }
        return false
    }

    private fun leavesKingInCheck(board: Board, move: Move, color: PieceColor): Boolean {
        val testBoard = board.copy()
        testBoard.makeMove(move)
        val kingSquare = testBoard.findKing(color) ?: return true
        return isSquareAttacked(testBoard, kingSquare, color.opposite())
    }
}
