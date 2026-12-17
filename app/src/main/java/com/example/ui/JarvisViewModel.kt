package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.JarvisAiService
import com.example.data.CustomQaRepository
import com.example.data.CustomQaRule
import com.example.data.JarvisDatabase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    CHAT,
    ADMIN_QA
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isFromUser: Boolean,
    val isCustomRule: Boolean = false,
    val isSystemDefaultRule: Boolean = false,
    val isError: Boolean = false
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class JarvisUiState(
    val currentScreen: AppScreen = AppScreen.CHAT,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val aiState: AiResponseState = AiResponseState.Idle,
    val customRules: List<CustomQaRule> = emptyList(),
    val showAdminPasswordDialog: Boolean = false,
    val adminPasswordError: String? = null,
    val showRuleEditorDialog: Boolean = false,
    val editingRule: CustomQaRule? = null
)

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = JarvisDatabase.getInstance(application)
    private val qaRepository = CustomQaRepository(database.customQaDao(), application)
    private val aiService = JarvisAiService()

    private val conversationHistory = mutableListOf<Content>()

    private val _uiState = MutableStateFlow(JarvisUiState())
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            qaRepository.ensureSeeded()
            qaRepository.rules.collect { rules ->
                _uiState.update { it.copy(customRules = rules) }
            }
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val rawPrompt = _uiState.value.inputText.trim()
        if (rawPrompt.isEmpty() || _uiState.value.aiState is AiResponseState.Loading ||
            _uiState.value.aiState is AiResponseState.Streaming
        ) {
            return
        }

        val userMessage = ChatMessage(text = rawPrompt, isFromUser = true)
        _uiState.update { state ->
            state.copy(
                inputText = "",
                messages = state.messages + userMessage,
                aiState = AiResponseState.Loading
            )
        }

        viewModelScope.launch {
            val rules = qaRepository.getAllRulesOnce()
            val localMatch = qaRepository.findBestLocalMatch(rawPrompt, rules)
            if (localMatch != null) {
                conversationHistory.add(content("user") { text(rawPrompt) })
                conversationHistory.add(content("model") { text(localMatch.answer) })
                val isSystemDefault = localMatch.id < 0L
                val replyMsg = ChatMessage(
                    text = localMatch.answer,
                    isFromUser = false,
                    isCustomRule = !isSystemDefault,
                    isSystemDefaultRule = isSystemDefault
                )
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + replyMsg,
                        aiState = AiResponseState.Idle
                    )
                }
                return@launch
            }

            try {
                val replyText = aiService.streamChatReply(
                    history = conversationHistory.toList(),
                    userMessage = rawPrompt,
                    customRules = rules,
                    onPartialText = { partial ->
                        _uiState.update { state ->
                            state.copy(aiState = AiResponseState.Streaming(partial))
                        }
                    }
                )

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(rawPrompt) })
                    conversationHistory.add(content("model") { text(replyText.trim()) })
                    val replyMsg = ChatMessage(
                        text = replyText.trim(),
                        isFromUser = false
                    )
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages + replyMsg,
                            aiState = AiResponseState.Idle
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            aiState = AiResponseState.Error("Hariyani Utsav returned an empty response.")
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Hariyani Utsav chat timed out after fallback attempt", e)
                _uiState.update { state ->
                    state.copy(
                        aiState = AiResponseState.Error("Connection timed out. Please try again.")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hariyani Utsav chat generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        aiState = AiResponseState.Error(
                            e.localizedMessage ?: "Unable to reach Hariyani Utsav right now."
                        )
                    )
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(aiState = AiResponseState.Idle) }
    }

    fun clearChat() {
        conversationHistory.clear()
        _uiState.update {
            it.copy(
                messages = emptyList(),
                aiState = AiResponseState.Idle
            )
        }
    }

    fun openAdminPasswordPrompt() {
        _uiState.update {
            it.copy(
                showAdminPasswordDialog = true,
                adminPasswordError = null
            )
        }
    }

    fun dismissAdminPasswordPrompt() {
        _uiState.update {
            it.copy(
                showAdminPasswordDialog = false,
                adminPasswordError = null
            )
        }
    }

    fun verifyAdminPassword(password: String) {
        if (password == ADMIN_PASSWORD) {
            _uiState.update {
                it.copy(
                    showAdminPasswordDialog = false,
                    adminPasswordError = null,
                    currentScreen = AppScreen.ADMIN_QA
                )
            }
        } else {
            _uiState.update {
                it.copy(adminPasswordError = "Incorrect password. Access denied.")
            }
        }
    }

    fun exitAdminPanel() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.CHAT,
                showRuleEditorDialog = false,
                editingRule = null
            )
        }
    }

    fun openAddRuleDialog() {
        _uiState.update {
            it.copy(
                showRuleEditorDialog = true,
                editingRule = null
            )
        }
    }

    fun openEditRuleDialog(rule: CustomQaRule) {
        _uiState.update {
            it.copy(
                showRuleEditorDialog = true,
                editingRule = rule
            )
        }
    }

    fun dismissRuleEditorDialog() {
        _uiState.update {
            it.copy(
                showRuleEditorDialog = false,
                editingRule = null
            )
        }
    }

    fun saveCustomRule(question: String, keywords: String, answer: String) {
        val trimmedQuestion = question.trim()
        val trimmedKeywords = keywords.trim()
        val trimmedAnswer = answer.trim()
        if (trimmedQuestion.isEmpty() || trimmedAnswer.isEmpty()) return

        val existing = _uiState.value.editingRule
        val ruleToSave = existing?.copy(
            question = trimmedQuestion,
            keywords = trimmedKeywords,
            answer = trimmedAnswer
        ) ?: CustomQaRule(
            question = trimmedQuestion,
            keywords = trimmedKeywords,
            answer = trimmedAnswer
        )

        viewModelScope.launch {
            qaRepository.saveRule(ruleToSave)
            _uiState.update {
                it.copy(
                    showRuleEditorDialog = false,
                    editingRule = null
                )
            }
        }
    }

    fun deleteCustomRule(ruleId: Long) {
        viewModelScope.launch {
            qaRepository.deleteRule(ruleId)
        }
    }

    companion object {
        private const val TAG = "JarvisViewModel"
        private const val ADMIN_PASSWORD = "Khyati1"
    }
}
