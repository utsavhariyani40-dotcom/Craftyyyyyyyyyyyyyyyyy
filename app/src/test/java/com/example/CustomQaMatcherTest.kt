package com.example

import com.example.data.CustomQaMatcher
import com.example.data.CustomQaRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CustomQaMatcherTest {

    private val defaultRules = listOf(
        CustomQaRule(
            id = 1L,
            question = "What is your name?",
            keywords = "who are you, your name, tell me your name, tamaru naam, naam shu che",
            answer = "I am Jarvis, your personal AI assistant created by you."
        )
    )

    @Test
    fun matchesExactAndRelatedNameQuestions() {
        val expected = "I am Jarvis, your personal AI assistant created by you."

        assertEquals(expected, CustomQaMatcher.findBestMatch("what is your name", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("What's your name?", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Hey who are you?", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Tell me your name please", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Tamaru naam shu che?", defaultRules)?.answer)
    }

    @Test
    fun matchesSystemDefaultAdminQuestions() {
        val expected = "Utsav Hariyani M."

        assertEquals(expected, CustomQaMatcher.findBestMatch("Who is admin", emptyList())?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Who is the admin?", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Tell me admin name", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Admin kon chhe?", defaultRules)?.answer)
        assertEquals(expected, CustomQaMatcher.findBestMatch("Who owns this app?", defaultRules)?.answer)
    }

    @Test
    fun doesNotMatchUnrelatedQuestions() {
        assertNull(CustomQaMatcher.findBestMatch("What is the weather in Ahmedabad?", defaultRules))
        assertNull(CustomQaMatcher.findBestMatch("Explain quantum computing", defaultRules))
        assertNull(CustomQaMatcher.findBestMatch("How do I open admin panel?", defaultRules))
        assertNotNull(CustomQaMatcher.findBestMatch("who are you", defaultRules))
    }
}
