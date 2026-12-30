package com.example.game

object SouqGameLogic {

    /**
     * Returns true when a shelf is full (4 items) and every item is the same type.
     */
    fun isShelfComplete(shelf: List<SouqItem>): Boolean {
        if (shelf.size != SHELF_CAPACITY) return false
        val first = shelf[0]
        for (i in 1 until shelf.size) {
            if (shelf[i] != first) return false
        }
        return true
    }

    /**
     * Checks if the top item can legally move from [fromIndex] to [toIndex].
     */
    fun canMove(
        shelves: List<List<SouqItem>>,
        fromIndex: Int,
        toIndex: Int
    ): Boolean {
        if (fromIndex == toIndex) return false
        if (fromIndex !in shelves.indices || toIndex !in shelves.indices) return false
        val source = shelves[fromIndex]
        val target = shelves[toIndex]
        if (source.isEmpty() || isShelfComplete(source)) return false
        if (target.size >= SHELF_CAPACITY) return false
        return target.isEmpty() || target.last() == source.last()
    }

    /**
     * Applies a single top-item move from [fromIndex] to [toIndex] and returns the updated shelves.
     */
    fun applyMove(
        shelves: List<List<SouqItem>>,
        fromIndex: Int,
        toIndex: Int
    ): List<List<SouqItem>> {
        if (!canMove(shelves, fromIndex, toIndex)) return shelves
        val movedItem = shelves[fromIndex].last()
        return shelves.mapIndexed { idx, shelf ->
            when (idx) {
                fromIndex -> shelf.dropLast(1)
                toIndex -> shelf + movedItem
                else -> shelf
            }
        }
    }

    /**
     * Player wins when every non-empty shelf is full (4 items) and uniform in type.
     */
    fun isWon(shelves: List<List<SouqItem>>): Boolean {
        var hasNonEmpty = false
        for (shelf in shelves) {
            if (shelf.isEmpty()) continue
            hasNonEmpty = true
            if (!isShelfComplete(shelf)) return false
        }
        return hasNonEmpty
    }

    /**
     * Awards 1..3 calm stars based on how close the player's move count is to targetMoves.
     */
    fun calculateStars(moves: Int, targetMoves: Int): Int {
        return when {
            moves <= targetMoves -> 3
            moves <= (targetMoves * 1.45f).toInt() + 2 -> 2
            else -> 1
        }
    }

    /**
     * Returns coins earned for finishing a level (first-time clear gives a generous bonus!).
     */
    fun calculateCoins(earnedStars: Int, isFirstClear: Boolean): Int {
        val base = when (earnedStars) {
            3 -> 20
            2 -> 14
            else -> 10
        }
        return if (isFirstClear) base + 10 else base / 2
    }

    /**
     * Returns whether any legal move remains on the board.
     */
    fun hasAnyValidMove(shelves: List<List<SouqItem>>): Boolean {
        return findBestHintMove(shelves) != null
    }

    /**
     * Suggests a smart, helpful legal move (prefers completing a shelf, then grouping matching items,
     * then opening a mixed shelf into an empty shelf).
     */
    fun findBestHintMove(shelves: List<List<SouqItem>>): Pair<Int, Int>? {
        var bestMove: Pair<Int, Int>? = null
        var bestScore = Int.MIN_VALUE

        for (from in shelves.indices) {
            val src = shelves[from]
            if (src.isEmpty() || isShelfComplete(src)) continue
            val srcUniform = src.all { it == src[0] }
            val top = src.last()

            for (to in shelves.indices) {
                if (!canMove(shelves, from, to)) continue
                val dst = shelves[to]
                // Skip pointless move of a uniform shelf to an empty shelf
                if (srcUniform && dst.isEmpty()) continue

                val next = applyMove(shelves, from, to)
                val completesDst = isShelfComplete(next[to])
                val matchesNonEmpty = dst.isNotEmpty() && dst.last() == top
                val dstUniform = dst.all { it == top }

                val score = when {
                    completesDst -> 100
                    matchesNonEmpty && dstUniform -> 60 + dst.size * 8 + (if (!srcUniform) 10 else 0)
                    matchesNonEmpty -> 40 + dst.size * 5
                    !srcUniform && dst.isEmpty() -> 20 + src.size * 3
                    else -> 5
                }

                if (score > bestScore) {
                    bestScore = score
                    bestMove = from to to
                }
            }
        }
        return bestMove
    }
}
