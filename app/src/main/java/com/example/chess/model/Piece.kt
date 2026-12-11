package com.example.chess.model

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: Char, val value: Int) {
    KING('\u2654', 0),
    QUEEN('\u2655', 9),
    ROOK('\u2656', 5),
    BISHOP('\u2657', 3),
    KNIGHT('\u2658', 3),
    PAWN('\u2659', 1)
}

data class Piece(
    val type: PieceType,
    val color: PieceColor,
    val hasMoved: Boolean = false
) {
    val symbol: Char
        get() = if (color == PieceColor.WHITE) type.symbol 
                else type.symbol + 6
}
