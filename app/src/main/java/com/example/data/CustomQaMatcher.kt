package com.example.data

object CustomQaMatcher {

    val SYSTEM_DEFAULT_ADMIN_RULE = CustomQaRule(
        id = -1L,
        question = "Who is admin?",
        keywords = "who is the admin, who is your admin, admin name, tell me admin name, " +
            "your admin, app admin, who is owner, who owns this, admin kon chhe, " +
            "admin kon che, admin kon hai, admin kaun hai",
        answer = "Utsav Hariyani M."
    )

    private val STOP_WORDS = setOf(
        "a", "an", "the", "please", "hey", "hi", "hello",
        "can", "could", "would", "you", "tell", "me", "say", "do", "does"
    )

    fun findBestMatch(userQuery: String, customRules: List<CustomQaRule>): CustomQaRule? {
        return findBestMatchInList(userQuery, customRules)
            ?: findBestMatchInList(userQuery, listOf(SYSTEM_DEFAULT_ADMIN_RULE))
    }

    private fun findBestMatchInList(userQuery: String, rules: List<CustomQaRule>): CustomQaRule? {
        val normalizedQuery = normalizeText(userQuery)
        if (normalizedQuery.isBlank()) return null

        val queryTokens = meaningfulTokens(normalizedQuery)
        var bestRule: CustomQaRule? = null
        var bestScore = 0.0

        for (rule in rules) {
            val candidates = buildList {
                add(rule.question)
                rule.keywords.split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .forEach { add(it) }
            }

            for (candidate in candidates) {
                val normalizedCandidate = normalizeText(candidate)
                if (normalizedCandidate.isBlank()) continue

                if (normalizedQuery == normalizedCandidate) {
                    return rule
                }

                if (normalizedCandidate.length >= 6 &&
                    Regex("\\b${Regex.escape(normalizedCandidate)}\\b")
                        .containsMatchIn(normalizedQuery)
                ) {
                    return rule
                }

                val candidateTokens = meaningfulTokens(normalizedCandidate)
                if (candidateTokens.isEmpty() || queryTokens.isEmpty()) continue

                val overlapCount = candidateTokens.count { it in queryTokens }
                val coverage = overlapCount.toDouble() / candidateTokens.size.toDouble()
                val queryPrecision = overlapCount.toDouble() / queryTokens.size.toDouble()

                val qualifies = when {
                    candidateTokens.size <= 2 ->
                        overlapCount == candidateTokens.size && queryPrecision >= 0.5
                    else ->
                        coverage >= 0.8 && overlapCount >= 2 && queryPrecision >= 0.45
                }

                if (qualifies) {
                    val combinedScore = coverage * 0.7 + queryPrecision * 0.3
                    if (combinedScore > bestScore) {
                        bestScore = combinedScore
                        bestRule = rule
                    }
                }
            }
        }
        return bestRule
    }

    private fun normalizeText(input: String): String {
        return input.lowercase()
            .replace("what's", "what is")
            .replace("whats", "what is")
            .replace("who's", "who is")
            .replace("whos", "who is")
            .replace("you're", "you are")
            .replace("i'm", "i am")
            .replace("it's", "it is")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun meaningfulTokens(normalized: String): Set<String> {
        return normalized.split(" ")
            .filter { it.isNotBlank() && it !in STOP_WORDS }
            .toSet()
    }
}
