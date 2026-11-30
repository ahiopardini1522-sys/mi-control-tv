package com.ahio.controltcl

import java.text.Normalizer

/** Códigos de tecla de Android que entiende la tele. */
object K {
    const val POWER = 26
    const val HOME = 3
    const val BACK = 4
    const val UP = 19
    const val DOWN = 20
    const val LEFT = 21
    const val RIGHT = 22
    const val OK = 23
    const val VOL_UP = 24
    const val VOL_DOWN = 25
    const val MUTE = 164
    const val CH_UP = 166
    const val CH_DOWN = 167
    const val MENU = 82
    const val SETTINGS = 176
    const val INPUT = 178
    const val PLAY_PAUSE = 85
    const val STOP = 86
    const val NEXT = 87
    const val PREV = 88
    const val REWIND = 89
    const val FFWD = 90
    const val RED = 183
    const val GREEN = 184
    const val YELLOW = 185
    const val BLUE = 186
    const val INFO = 165
    const val GUIDE = 172
    const val CAPTIONS = 175
    const val TV = 170
    const val SEARCH = 84
    const val ASSIST = 219
    const val LAST_CHANNEL = 229
    const val DEL = 67
    const val ENTER = 66
    const val SPACE = 62

    fun digit(n: Int) = 7 + n

    fun forChar(c: Char): Int? = when {
        c in 'a'..'z' -> 29 + (c - 'a')
        c in '0'..'9' -> 7 + (c - '0')
        c == ' ' -> SPACE
        c == '.' -> 56
        c == ',' -> 55
        c == '-' -> 69
        c == '=' -> 70
        c == '/' -> 76
        c == '@' -> 77
        c == ';' -> 74
        c == '\'' -> 75
        c == '+' -> 81
        else -> null
    }

    /** Pasa a minúsculas y saca tildes (la tele recibe teclas, no letras con acento). */
    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}
