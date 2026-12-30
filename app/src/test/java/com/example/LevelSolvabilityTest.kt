package com.example

import com.example.game.SHELF_CAPACITY
import com.example.game.SouqGameLogic
import com.example.game.SouqItem
import com.example.game.SouqLevels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.PriorityQueue

/**
 * Mathematically verifies that EVERY SINGLE level in سوق الترتيب is valid and solvable
 * using the exact same rules and locked completed shelves enforced in gameplay.
 */
class LevelSolvabilityTest {

    private data class SearchNode(
        val shelves: List<List<SouqItem>>,
        val g: Int,
        val f: Int
    ) : Comparable<SearchNode> {
        override fun compareTo(other: SearchNode): Int = f.compareTo(other.f)
    }

    private fun canonicalKey(shelves: List<List<SouqItem>>): String {
        return shelves
            .map { shelf -> shelf.joinToString("") { it.code.toString() } }
            .sorted()
            .joinToString("|")
    }

    /**
     * Admissible heuristic: count items not matching the bottom item of their shelf,
     * plus 1 per split color occupying multiple shelves (never overestimates too badly;
     * weighted A* guarantees finding a valid solution fast).
     */
    private fun heuristic(shelves: List<List<SouqItem>>): Int {
        var misplaced = 0
        for (shelf in shelves) {
            if (shelf.isEmpty()) continue
            val base = shelf[0]
            for (i in 1 until shelf.size) {
                if (shelf[i] != base) misplaced++
            }
        }
        return misplaced
    }

    /**
     * Returns shortest/valid move count to solve [initial], or -1 if unsolvable.
     */
    private fun solveAStar(initial: List<List<SouqItem>>, maxNodes: Int = 250_000): Int {
        if (SouqGameLogic.isWon(initial)) return 0
        val visited = HashMap<String, Int>()
        val queue = PriorityQueue<SearchNode>()
        val startKey = canonicalKey(initial)
        visited[startKey] = 0
        queue.add(SearchNode(initial, 0, heuristic(initial) * 2))

        var explored = 0
        while (queue.isNotEmpty() && explored < maxNodes) {
            val node = queue.poll() ?: break
            explored++

            val state = node.shelves
            val bestG = visited[canonicalKey(state)] ?: Int.MAX_VALUE
            if (node.g > bestG) continue

            for (from in state.indices) {
                val src = state[from]
                if (src.isEmpty() || SouqGameLogic.isShelfComplete(src)) continue
                val srcUniform = src.all { it == src[0] }

                for (to in state.indices) {
                    if (!SouqGameLogic.canMove(state, from, to)) continue
                    val dst = state[to]
                    // Prune pointless move of an entire uniform shelf into an empty shelf
                    if (srcUniform && dst.isEmpty()) continue

                    val next = SouqGameLogic.applyMove(state, from, to)
                    if (SouqGameLogic.isWon(next)) {
                        return node.g + 1
                    }

                    val nextG = node.g + 1
                    val key = canonicalKey(next)
                    val prevBest = visited[key]
                    if (prevBest == null || nextG < prevBest) {
                        visited[key] = nextG
                        queue.add(SearchNode(next, nextG, nextG + heuristic(next) * 2))
                    }
                }
            }
        }
        return -1
    }

    @Test
    fun allTwentyLevelsHaveValidCountsAndAreSolvable() {
        assertEquals("Must have exactly 20 levels", 20, SouqLevels.all.size)

        for (level in SouqLevels.all) {
            // Check shelf capacities and item counts
            val counts = mutableMapOf<SouqItem, Int>()
            for (shelf in level.shelves) {
                assertTrue(
                    "Level ${level.number} shelf exceeds capacity $SHELF_CAPACITY",
                    shelf.size <= SHELF_CAPACITY
                )
                for (item in shelf) {
                    counts[item] = (counts[item] ?: 0) + 1
                }
            }
            for ((item, count) in counts) {
                assertEquals(
                    "Level ${level.number} item $item must appear exactly $SHELF_CAPACITY times",
                    SHELF_CAPACITY,
                    count
                )
            }
            assertTrue(
                "Level ${level.number} must not start already won",
                !SouqGameLogic.isWon(level.shelves)
            )
            val solutionMoves = solveAStar(level.shelves)
            println("Level ${level.number} solved in $solutionMoves moves (targetMoves=${level.targetMoves})")
            assertTrue(
                "Level ${level.number} MUST be solvable!",
                solutionMoves > 0
            )
        }
    }
}
