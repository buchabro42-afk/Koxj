package com.example.chess.model

class Board {
    private val squares = Array(8) { Array<Piece?>(8) { null } }
    var turn = PieceColor.WHITE
        private set
    var enPassantTarget: Square? = null
        private set

    init {
        setupInitialPosition()
    }

    private fun setupInitialPosition() {
        for (col in 0..7) {
            squares[1][col] = Piece(PieceType.PAWN, PieceColor.BLACK)
            squares[6][col] = Piece(PieceType.PAWN, PieceColor.WHITE)
        }

        squares[0][0] = Piece(PieceType.ROOK, PieceColor.BLACK)
        squares[0][1] = Piece(PieceType.KNIGHT, PieceColor.BLACK)
        squares[0][2] = Piece(PieceType.BISHOP, PieceColor.BLACK)
        squares[0][3] = Piece(PieceType.QUEEN, PieceColor.BLACK)
        squares[0][4] = Piece(PieceType.KING, PieceColor.BLACK)
        squares[0][5] = Piece(PieceType.BISHOP, PieceColor.BLACK)
        squares[0][6] = Piece(PieceType.KNIGHT, PieceColor.BLACK)
        squares[0][7] = Piece(PieceType.ROOK, PieceColor.BLACK)

        squares[7][0] = Piece(PieceType.ROOK, PieceColor.WHITE)
        squares[7][1] = Piece(PieceType.KNIGHT, PieceColor.WHITE)
        squares[7][2] = Piece(PieceType.BISHOP, PieceColor.WHITE)
        squares[7][3] = Piece(PieceType.QUEEN, PieceColor.WHITE)
        squares[7][4] = Piece(PieceType.KING, PieceColor.WHITE)
        squares[7][5] = Piece(PieceType.BISHOP, PieceColor.WHITE)
        squares[7][6] = Piece(PieceType.KNIGHT, PieceColor.WHITE)
        squares[7][7] = Piece(PieceType.ROOK, PieceColor.WHITE)
    }

    fun getPiece(row: Int, col: Int): Piece? {
        return if (row in 0..7 && col in 0..7) squares[row][col] else null
    }

    fun isEmpty(row: Int, col: Int): Boolean = squares[row][col] == null

    fun makeMove(move: Move) {
        val piece = squares[move.from.row][move.from.col] ?: return

        if (move.isEnPassant) {
            val capturedRow = move.from.row
            squares[capturedRow][move.to.col] = null
        }

        squares[move.to.row][move.to.col] = piece.copy(hasMoved = true)
        squares[move.from.row][move.from.col] = null

        move.promotion?.let { promoType ->
            squares[move.to.row][move.to.col] = Piece(promoType, piece.color, hasMoved = true)
        }

        if (move.isCastling) {
            val rookFromCol = move.castlingRookCol!!
            val rookToCol = if (rookFromCol == 7) 5 else 3
            val rook = squares[move.from.row][rookFromCol]
            squares[move.from.row][rookToCol] = rook?.copy(hasMoved = true)
            squares[move.from.row][rookFromCol] = null
        }

        enPassantTarget = if (move.isDoublePawn) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else null

        turn = turn.opposite()
    }

    fun findKing(color: PieceColor): Square? {
        for (row in 0..7) {
            for (col in 0..7) {
                val piece = squares[row][col]
                if (piece?.type == PieceType.KING && piece.color == color) {
                    return Square(row, col)
                }
            }
        }
        return null
    }

    fun isInCheck(color: PieceColor): Boolean {
        val kingSquare = findKing(color) ?: return false
        val engine = com.example.chess.ChessEngine()
        return engine.isSquareAttacked(this, kingSquare, color.opposite())
    }

    fun isCheckmate(color: PieceColor): Boolean {
        if (!isInCheck(color)) return false
        val engine = com.example.chess.ChessEngine()
        return engine.getAllMoves(this, color).isEmpty()
    }

    fun isStalemate(color: PieceColor): Boolean {
        if (isInCheck(color)) return false
        val engine = com.example.chess.ChessEngine()
        return engine.getAllMoves(this, color).isEmpty()
    }

    fun isInsufficientMaterial(): Boolean {
        val pieces = mutableListOf<Piece>()
        for (row in 0..7) {
            for (col in 0..7) {
                squares[row][col]?.let { 
                    if (it.type != PieceType.KING) pieces.add(it)
                }
            }
        }

        if (pieces.isEmpty()) return true
        if (pieces.size == 1 && (pieces[0].type == PieceType.BISHOP || 
            pieces[0].type == PieceType.KNIGHT)) return true

        return false
    }

    fun getValidMoves(square: Square): List<Move> {
        val engine = com.example.chess.ChessEngine()
        return engine.getPieceMoves(this, square)
    }

    fun copy(): Board {
        val newBoard = Board()
        for (row in 0..7) {
            for (col in 0..7) {
                newBoard.squares[row][col] = squares[row][col]
            }
        }
        newBoard.turn = turn
        newBoard.enPassantTarget = enPassantTarget
        return newBoard
    }
}
