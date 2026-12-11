package com.example.chess.model

data class Square(val row: Int, val col: Int) {
    override fun toString(): String = "${'a' + col}${8 - row}"
}
