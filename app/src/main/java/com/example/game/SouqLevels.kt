package com.example.game

import com.example.game.SouqItem.DATES as D
import com.example.game.SouqItem.LANTERN as L
import com.example.game.SouqItem.POMEGRANATE as P
import com.example.game.SouqItem.SPICES as S
import com.example.game.SouqItem.TEA as T

/**
 * 20 handcrafted, progressively harder levels across 4 Arabic cities & 4 seasons:
 *  - Levels 1..5:   Baghdad, Iraq      (Summer · Golden Day)
 *  - Levels 6..10:  Marrakesh, Morocco (Autumn · Cozy Dusk/Night)
 *  - Levels 11..15: Cairo, Egypt       (Spring · Breezy Mint)
 *  - Levels 16..20: Damascus, Syria    (Winter · Soft Snow Night)
 *
 * Every single level is mathematically verified solvable by LevelSolvabilityTest.
 */
object SouqLevels {

    val all: List<LevelDefinition> = listOf(
        // ==================== بغداد · الصيف (1–5) ====================
        LevelDefinition(
            number = 1,
            difficulty = Difficulty.EASY,
            targetMoves = 6,
            shelves = listOf(
                listOf(D, D, S, S),
                listOf(S, S, D, D),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 2,
            difficulty = Difficulty.EASY,
            targetMoves = 10,
            shelves = listOf(
                listOf(D, S, D, S),
                listOf(S, D, S, D),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 3,
            difficulty = Difficulty.EASY,
            targetMoves = 14,
            shelves = listOf(
                listOf(D, S, T, D),
                listOf(T, D, S, T),
                listOf(S, T, D, S),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 4,
            difficulty = Difficulty.EASY,
            targetMoves = 16,
            shelves = listOf(
                listOf(D, S, T, S),
                listOf(T, D, S, D),
                listOf(S, T, D, T),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 5,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 16,
            shelves = listOf(
                listOf(D, P, S, T),
                listOf(S, T, P, D),
                listOf(T, D, P, S),
                listOf(P, S, T, D),
                emptyList(),
                emptyList()
            )
        ),

        // ==================== مراكش · الخريف (6–10) ====================
        LevelDefinition(
            number = 6,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 18,
            shelves = listOf(
                listOf(P, D, T, S),
                listOf(T, P, S, D),
                listOf(D, S, P, T),
                listOf(S, T, D, P),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 7,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 18,
            shelves = listOf(
                listOf(D, D, P, T),
                listOf(T, S, D, P),
                listOf(S, P, T, S),
                listOf(P, T, S, D),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 8,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 20,
            shelves = listOf(
                listOf(D, T, P, S),
                listOf(S, P, T, D),
                listOf(T, D, S, P),
                listOf(P, S, D, T),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 9,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 21,
            shelves = listOf(
                listOf(S, P, D, T),
                listOf(T, D, P, S),
                listOf(P, T, S, D),
                listOf(D, S, T, P),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 10,
            difficulty = Difficulty.HARD,
            targetMoves = 22,
            shelves = listOf(
                listOf(L, D, L, S),
                listOf(S, L, T, D),
                listOf(T, P, D, L),
                listOf(P, S, P, T),
                listOf(D, T, S, P),
                emptyList(),
                emptyList()
            )
        ),

        // ==================== القاهرة · الربيع (11–15) ====================
        LevelDefinition(
            number = 11,
            difficulty = Difficulty.MEDIUM,
            targetMoves = 21,
            shelves = listOf(
                listOf(L, L, S, D),
                listOf(S, T, P, L),
                listOf(D, P, T, S),
                listOf(P, D, L, T),
                listOf(T, S, D, P),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 12,
            difficulty = Difficulty.HARD,
            targetMoves = 21,
            shelves = listOf(
                listOf(L, P, S, T),
                listOf(D, L, T, P),
                listOf(S, D, P, L),
                listOf(T, S, L, D),
                listOf(P, T, D, S),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 13,
            difficulty = Difficulty.HARD,
            targetMoves = 22,
            shelves = listOf(
                listOf(L, D, S, P),
                listOf(P, T, L, D),
                listOf(D, L, P, T),
                listOf(S, P, T, L),
                listOf(T, S, D, S),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 14,
            difficulty = Difficulty.HARD,
            targetMoves = 22,
            shelves = listOf(
                listOf(T, D, L, P),
                listOf(S, P, D, L),
                listOf(P, L, T, S),
                listOf(D, S, P, T),
                listOf(L, T, S, D),
                emptyList(),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 15,
            difficulty = Difficulty.HARD,
            targetMoves = 23,
            shelves = listOf(
                listOf(P, S, L, D),
                listOf(T, L, D, S),
                listOf(D, P, S, L),
                listOf(L, D, T, P),
                listOf(S, T, P, T),
                emptyList(),
                emptyList()
            )
        ),

        // ==================== دمشق · الشتاء (16–20) ====================
        LevelDefinition(
            number = 16,
            difficulty = Difficulty.HARD,
            targetMoves = 29,
            shelves = listOf(
                listOf(D, P, T, L),
                listOf(L, T, S, P),
                listOf(S, L, P, D),
                listOf(P, D, L, S),
                listOf(T, S, D, T),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 17,
            difficulty = Difficulty.HARD,
            targetMoves = 25,
            shelves = listOf(
                listOf(S, D, P, L),
                listOf(L, P, T, D),
                listOf(P, T, D, S),
                listOf(D, L, S, T),
                listOf(T, S, L, P),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 18,
            difficulty = Difficulty.MASTER,
            targetMoves = 28,
            shelves = listOf(
                listOf(L, D, T, P),
                listOf(P, S, L, T),
                listOf(T, P, S, D),
                listOf(D, T, P, S),
                listOf(S, L, D, L),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 19,
            difficulty = Difficulty.MASTER,
            targetMoves = 27,
            shelves = listOf(
                listOf(P, L, D, S),
                listOf(S, D, L, T),
                listOf(T, P, S, L),
                listOf(L, T, P, D),
                listOf(D, S, T, P),
                emptyList()
            )
        ),
        LevelDefinition(
            number = 20,
            difficulty = Difficulty.MASTER,
            targetMoves = 28,
            shelves = listOf(
                listOf(D, L, S, P),
                listOf(P, S, T, L),
                listOf(L, T, D, S),
                listOf(S, P, L, T),
                listOf(T, D, P, D),
                emptyList()
            )
        )
    )

    fun byNumber(number: Int): LevelDefinition {
        return all.firstOrNull { it.number == number } ?: all.first()
    }
}
