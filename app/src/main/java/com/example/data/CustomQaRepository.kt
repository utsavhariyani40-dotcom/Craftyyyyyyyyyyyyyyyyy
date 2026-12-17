package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class CustomQaRepository(
    private val dao: CustomQaDao,
    context: Context
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    val rules: Flow<List<CustomQaRule>> = dao.observeAllRules()

    suspend fun getAllRulesOnce(): List<CustomQaRule> = dao.getAllRulesOnce()

    suspend fun ensureSeeded() {
        val alreadySeeded = prefs.getBoolean(KEY_DEFAULT_RULE_SEEDED, false)
        if (!alreadySeeded && dao.getCount() == 0) {
            dao.upsertRule(
                CustomQaRule(
                    question = "What is your name?",
                    keywords = "who are you, your name, tell me your name, tamaru naam, naam shu che",
                    answer = "I am Jarvis, your personal AI assistant created by you."
                )
            )
        }
        if (!alreadySeeded) {
            prefs.edit().putBoolean(KEY_DEFAULT_RULE_SEEDED, true).apply()
        }
    }

    suspend fun saveRule(rule: CustomQaRule) {
        dao.upsertRule(rule)
    }

    suspend fun deleteRule(id: Long) {
        dao.deleteRuleById(id)
    }

    fun findBestLocalMatch(userQuery: String, rules: List<CustomQaRule>): CustomQaRule? {
        return CustomQaMatcher.findBestMatch(userQuery, rules)
    }

    companion object {
        private const val PREFS_NAME = "jarvis_qa_prefs"
        private const val KEY_DEFAULT_RULE_SEEDED = "default_rule_seeded_v1"
    }
}
