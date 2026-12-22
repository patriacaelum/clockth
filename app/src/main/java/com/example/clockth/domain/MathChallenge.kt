package com.example.clockth.domain

import kotlin.random.Random

data class MathQuestion(
    val prompt: String,
    val answer: Int,
)

enum class MathDifficulty {
    EASY,
    MEDIUM,
    HARD,
}

class MathChallenge(
    private val random: Random = Random.Default,
) {
    fun next(difficulty: MathDifficulty = MathDifficulty.MEDIUM): MathQuestion {
        return when (random.nextInt(3)) {
            0 -> addition(difficulty)
            1 -> subtraction(difficulty)
            else -> multiplication(difficulty)
        }
    }

    private fun addition(difficulty: MathDifficulty): MathQuestion {
        val (a, b) = when (difficulty) {
            MathDifficulty.EASY -> random.nextInt(1, 11) to random.nextInt(1, 11)
            MathDifficulty.MEDIUM -> random.nextInt(11, 41) to random.nextInt(11, 41)
            MathDifficulty.HARD -> random.nextInt(35, 100) to random.nextInt(35, 100)
        }
        return MathQuestion("$a + $b", a + b)
    }

    private fun subtraction(difficulty: MathDifficulty): MathQuestion {
        val (a, b) = when (difficulty) {
            MathDifficulty.EASY -> {
                val left = random.nextInt(5, 13)
                left to random.nextInt(1, left + 1)
            }

            MathDifficulty.MEDIUM -> {
                val left = random.nextInt(20, 81)
                left to random.nextInt(10, left.coerceAtMost(40) + 1)
            }

            MathDifficulty.HARD -> {
                val left = random.nextInt(40, 121)
                left to random.nextInt(15, left + 1)
            }
        }
        return MathQuestion("$a − $b", a - b)
    }

    private fun multiplication(difficulty: MathDifficulty): MathQuestion {
        val (a, b) = when (difficulty) {
            MathDifficulty.EASY -> random.nextInt(2, 6) to random.nextInt(2, 6)
            MathDifficulty.MEDIUM -> random.nextInt(3, 13) to random.nextInt(3, 13)
            MathDifficulty.HARD -> random.nextInt(6, 16) to random.nextInt(6, 16)
        }
        return MathQuestion("$a × $b", a * b)
    }
}
