package com.example.chess

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.chess.model.*
import kotlin.math.min

class ChessView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var board = Board()
    private var selectedSquare: Square? = null
    private var validMoves = listOf<Move>()
    private var ai = ChessAI()
    private var playerColor = PieceColor.WHITE
    private var gameStatus = GameStatus.PLAYING

    var onMoveMade: ((String) -> Unit)? = null

    private var squareSize = 0f
    private var boardOffsetX = 0f
    private var boardOffsetY = 0f

    private val lightSquareColor = Color.parseColor("#F0D9B5")
    private val darkSquareColor = Color.parseColor("#B58863")
    private val selectedColor = Color.parseColor("#7FFF00").withAlpha(120)
    private val validMoveColor = Color.parseColor("#00FF00").withAlpha(80)
    private val lastMoveColor = Color.parseColor("#FFFF00").withAlpha(100)

    private var lastMove: Move? = null

    private val paint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }

    private val textPaint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.LEFT
        color = Color.BLACK
        textSize = 30f
    }

    fun newGame() {
        board = Board()
        selectedSquare = null
        validMoves = emptyList()
        lastMove = null
        gameStatus = GameStatus.PLAYING
        invalidate()
    }

    fun cycleDifficulty() {
        ai.cycleDifficulty()
        invalidate()
    }

    fun getDifficultyName(): String {
        return ai.getDifficultyName()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = min(MeasureSpec.getSize(widthMeasureSpec), 
                      MeasureSpec.getSize(heightMeasureSpec))
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val boardSize = min(width, height).toFloat()
        squareSize = boardSize / 8f
        boardOffsetX = (width - boardSize) / 2f
        boardOffsetY = (height - boardSize) / 2f

        drawBoard(canvas)
        drawLastMove(canvas)
        drawSelection(canvas)
        drawPieces(canvas)
        drawCoordinates(canvas)
    }

    private fun drawBoard(canvas: Canvas) {
        for (row in 0..7) {
            for (col in 0..7) {
                val left = boardOffsetX + col * squareSize
                val top = boardOffsetY + row * squareSize
                val right = left + squareSize
                val bottom = top + squareSize

                paint.color = if ((row + col) % 2 == 0) lightSquareColor else darkSquareColor
                canvas.drawRect(left, top, right, bottom, paint)
            }
        }
    }

    private fun drawLastMove(canvas: Canvas) {
        lastMove?.let { move ->
            paint.color = lastMoveColor
            listOf(move.from, move.to).forEach { square ->
                val left = boardOffsetX + square.col * squareSize
                val top = boardOffsetY + square.row * squareSize
                canvas.drawRect(left, top, left + squareSize, top + squareSize, paint)
            }
        }
    }

    private fun drawSelection(canvas: Canvas) {
        selectedSquare?.let { square ->
            paint.color = selectedColor
            val left = boardOffsetX + square.col * squareSize
            val top = boardOffsetY + square.row * squareSize
            canvas.drawRect(left, top, left + squareSize, top + squareSize, paint)

            paint.color = validMoveColor
            validMoves.forEach { move ->
                val cx = boardOffsetX + move.to.col * squareSize + squareSize / 2
                val cy = boardOffsetY + move.to.row * squareSize + squareSize / 2
                canvas.drawCircle(cx, cy, squareSize / 6, paint)
            }
        }
    }

    private fun drawPieces(canvas: Canvas) {
        val pieceSize = squareSize * 0.8f
        textPaint.textSize = pieceSize

        for (row in 0..7) {
            for (col in 0..7) {
                board.getPiece(row, col)?.let { piece ->
                    val cx = boardOffsetX + col * squareSize + squareSize / 2
                    val cy = boardOffsetY + row * squareSize + squareSize / 2 + pieceSize * 0.35f

                    textPaint.color = if (piece.color == PieceColor.WHITE) Color.WHITE else Color.BLACK
                    textPaint.setShadowLayer(3f, 2f, 2f, 
                        if (piece.color == PieceColor.WHITE) Color.BLACK else Color.WHITE)

                    canvas.drawText(piece.symbol.toString(), cx, cy, textPaint)
                }
            }
        }
    }

    private fun drawCoordinates(canvas: Canvas) {
        textPaint.textSize = squareSize * 0.25f
        textPaint.color = Color.DKGRAY
        textPaint.clearShadowLayer()

        for (col in 0..7) {
            val x = boardOffsetX + col * squareSize + squareSize * 0.1f
            val y = boardOffsetY + 8 * squareSize - squareSize * 0.1f
            canvas.drawText(('a' + col).toString(), x, y, textPaint)
        }

        for (row in 0..7) {
            val x = boardOffsetX + squareSize * 0.1f
            val y = boardOffsetY + row * squareSize + squareSize * 0.3f
            canvas.drawText((8 - row).toString(), x, y, textPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true
        if (gameStatus != GameStatus.PLAYING) return true
        if (board.turn != playerColor) return true

        val col = ((event.x - boardOffsetX) / squareSize).toInt()
        val row = ((event.y - boardOffsetY) / squareSize).toInt()

        if (row !in 0..7 || col !in 0..7) return true

        val square = Square(row, col)
        val piece = board.getPiece(row, col)

        when {
            piece != null && piece.color == playerColor -> {
                selectedSquare = square
                validMoves = board.getValidMoves(square)
                invalidate()
            }
            selectedSquare != null -> {
                val move = validMoves.find { it.to == square }
                if (move != null) {
                    makeMove(move)
                } else {
                    selectedSquare = null
                    validMoves = emptyList()
                    invalidate()
                }
            }
        }
        return true
    }

    private fun makeMove(move: Move) {
        board.makeMove(move)
        lastMove = move
        selectedSquare = null
        validMoves = emptyList()

        updateGameStatus()

        if (gameStatus == GameStatus.PLAYING && board.turn != playerColor) {
            postDelayed({ makeAIMove() }, 300)
        }

        invalidate()
    }

    private fun makeAIMove() {
        val aiMove = ai.getBestMove(board)
        aiMove?.let {
            board.makeMove(it)
            lastMove = it
            updateGameStatus()
            onMoveMade?.invoke(getStatusText())
        }
        invalidate()
    }

    private fun updateGameStatus() {
        gameStatus = when {
            board.isCheckmate(board.turn) -> GameStatus.CHECKMATE
            board.isStalemate(board.turn) -> GameStatus.STALEMATE
            board.isInsufficientMaterial() -> GameStatus.DRAW
            else -> GameStatus.PLAYING
        }

        onMoveMade?.invoke(getStatusText())
    }

    private fun getStatusText(): String {
        return when (gameStatus) {
            GameStatus.PLAYING -> {
                if (board.isInCheck(board.turn)) {
                    if (board.turn == playerColor) "Вам шах! Ваш ход" else "Шах ИИ!"
                } else {
                    if (board.turn == playerColor) "Ваш ход" else "ИИ думает..."
                }
            }
            GameStatus.CHECKMATE -> {
                if (board.turn == playerColor) "Мат! Вы проиграли" else "Мат! Вы победили!"
            }
            GameStatus.STALEMATE -> "Пат! Ничья"
            GameStatus.DRAW -> "Ничья (недостаточно фигур)"
        }
    }

    private fun Int.withAlpha(alpha: Int): Int {
        return Color.argb(alpha, Color.red(this), Color.green(this), Color.blue(this))
    }
}
