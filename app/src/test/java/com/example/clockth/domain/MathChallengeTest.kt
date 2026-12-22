package com.example.clockth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathChallengeTest {
    @Test
    fun answersMatchPrompt() {
        val challenge = MathChallenge(Random(42))
        MathDifficulty.entries.forEach { difficulty ->
            repeat(40) {
                val question = challenge.next(difficulty)
                val expected = eval(question.prompt)
                assertEquals(question.prompt, expected, question.answer)
                assertTrue(question.answer >= 0)
            }
        }
    }

    @Test
    fun easyStaysSmallAndHardCanGrow() {
        val challenge = MathChallenge(Random(7))
        val easyOperands = MutableList(40) { operands(challenge.next(MathDifficulty.EASY).prompt) }.flatten()
        val hardOperands = MutableList(80) { operands(challenge.next(MathDifficulty.HARD).prompt) }.flatten()
        assertTrue(easyOperands.all { it <= 12 })
        assertTrue(hardOperands.any { it >= 35 })
    }

    private fun operands(prompt: String): List<Int> {
        val parts = prompt.split(" ")
        return listOf(parts[0].toInt(), parts[2].toInt())
    }

    private fun eval(prompt: String): Int {
        val parts = prompt.split(" ")
        val a = parts[0].toInt()
        val b = parts[2].toInt()
        return when (parts[1]) {
            "+" -> a + b
            "−" -> a - b
            "×" -> a * b
            else -> error("unknown op ${parts[1]}")
        }
    }
}
