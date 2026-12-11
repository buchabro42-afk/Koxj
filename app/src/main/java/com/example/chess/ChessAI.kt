package com.example.chess

import com.example.chess.model.*
import kotlin.random.Random

class ChessAI {

    enum class Difficulty(val depth: Int, val randomness: Double, val displayName: String) {
        EASY(1, 0.4, "Лёгкий"),
        MEDIUM(2, 0.1, "Средний"),
        HARD(3, 0.0, "Сложный")
    }

    private var difficulty = Difficulty.MEDIUM
    private val engine = ChessEngine()
    private val random = Random(System.currentTimeMillis())

    private val pieceValues = mapOf(
        PieceType.PAWN to 100,
        PieceType.KNIGHT to 320,
        PieceType.BISHOP to 330,
        PieceType.ROOK to 500,
        PieceType.QUEEN to 900,
        PieceType.KING to 20000
    )

    private val pawnBonus = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(50, 50, 50, 50, 50, 50, 50, 50),
        intArrayOf(10, 10, 20, 30, 30, 20, 10, 10),
        intArrayOf(5, 5, 10, 25, 25, 10, 5, 5),
        intArrayOf(0, 0, 0, 20, 20, 0, 0, 0),
        intArrayOf(5, -5, -10, 0, 0, -10, -5, 5),
        intArrayOf(5, 10, 10, -20, -20, 10, 10, 5),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    fun cycleDifficulty() {
        difficulty = when (difficulty) {
            Difficulty.EASY -> Difficulty.MEDIUM
            Difficulty.MEDIUM -> Difficulty.HARD
            Difficulty.HARD -> Difficulty.EASY
        }
    }

    fun getDifficultyName(): String = difficulty.displayName

    fun getBestMove(board: Board): Move? {
        val moves = engine.getAllMoves(board, board.turn)
        if (moves.isEmpty()) return null

        if (difficulty.randomness > 0 && random.nextDouble() < difficulty.randomness) {
            return moves[random.nextInt(moves.size)]
        }

        var bestMove = moves[0]
        var bestScore = if (board.turn == PieceColor.WHITE) Int.MIN_VALUE else Int.MAX_VALUE

        for (move in moves) {
            val testBoard = board.copy()
            testBoard.makeMove(move)

            val score = minimax(testBoard, difficulty.depth - 1, Int.MIN_VALUE, Int.MAX_VALUE, 
                              board.turn == PieceColor.BLACK)

            if (board.turn == PieceColor.WHITE) {
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMove = move
                }
            }
        }

        return bestMove
    }

    private fun minimax(board: Board, depth: Int, alpha: Int, beta: Int, isMaximizing: Boolean): Int {
        if (depth == 0) return evaluate(board)

        val moves = engine.getAllMoves(board, board.turn)
        if (moves.isEmpty()) {
            return if (board.isInCheck(board.turn)) {
                if (isMaximizing) Int.MIN_VALUE + (10 - depth) else Int.MAX_VALUE - (10 - depth)
            } else 0
        }

        var alpha = alpha
        var beta = beta

        if (isMaximizing) {
            var maxEval = Int.MIN_VALUE
            for (move in moves) {
                val testBoard = board.copy()
                testBoard.makeMove(move)
                val eval = minimax(testBoard, depth - 1, alpha, beta, false)
                maxEval = maxOf(maxEval, eval)
                alpha = maxOf(alpha, eval)
                if (beta <= alpha) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for (move in moves) {
                val testBoard = board.copy()
                testBoard.makeMove(move)
                val eval = minimax(testBoard, depth - 1, alpha, beta, true)
                minEval = minOf(minEval, eval)
                beta = minOf(beta, eval)
                if (beta <= alpha) break
            }
            return minEval
        }
    }

    private fun evaluate(board: Board): Int {
        var score = 0

        for (row in 0..7) {
            for (col in 0..7) {
                val piece = board.getPiece(row, col) ?: continue

                var value = pieceValues[piece.type] ?: 0

                if (piece.type == PieceType.PAWN) {
                    val bonusRow = if (piece.color == PieceColor.WHITE) row else 7 - row
                    value += pawnBonus[bonusRow][col]
                }

                val centerDistance = kotlin.math.abs(3.5 - row) + kotlin.math.abs(3.5 - col)
                value += (7 - centerDistance).toInt() * 2

                score += if (piece.color == PieceColor.WHITE) value else -value
            }
        }

        return score
    }
}
