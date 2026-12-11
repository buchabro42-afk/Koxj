package com.example.chess.model

data class Move(
    val from: Square,
    val to: Square,
    val piece: Piece,
    val capturedPiece: Piece? = null,
    val promotion: PieceType? = null,
    val isCastling: Boolean = false,
    val isEnPassant: Boolean = false,
    val isDoublePawn: Boolean = false,
    val castlingRookCol: Int? = null
)
