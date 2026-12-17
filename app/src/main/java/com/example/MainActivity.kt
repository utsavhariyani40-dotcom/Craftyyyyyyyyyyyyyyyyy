package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.AdminCustomQaScreen
import com.example.ui.AppScreen
import com.example.ui.JarvisChatScreen
import com.example.ui.JarvisViewModel
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.RuleEditorDialog
import com.example.ui.theme.JarvisTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch Intent extra before any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            JarvisTheme {
                val viewModel: JarvisViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = uiState.currentScreen,
                    label = "jarvis_screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.CHAT -> {
                            JarvisChatScreen(
                                uiState = uiState,
                                onInputChanged = viewModel::onInputChanged,
                                onSendClick = viewModel::sendMessage,
                                onClearChat = viewModel::clearChat,
                                onAdminAccessClick = viewModel::openAdminPasswordPrompt,
                                onDismissError = viewModel::dismissError
                            )
                        }
                        AppScreen.ADMIN_QA -> {
                            AdminCustomQaScreen(
                                rules = uiState.customRules,
                                onBack = viewModel::exitAdminPanel,
                                onAddClick = viewModel::openAddRuleDialog,
                                onEditClick = viewModel::openEditRuleDialog,
                                onDeleteClick = viewModel::deleteCustomRule
                            )
                        }
                    }
                }

                if (uiState.showAdminPasswordDialog) {
                    AdminPasswordDialog(
                        errorMessage = uiState.adminPasswordError,
                        onDismiss = viewModel::dismissAdminPasswordPrompt,
                        onUnlock = viewModel::verifyAdminPassword
                    )
                }

                if (uiState.showRuleEditorDialog) {
                    RuleEditorDialog(
                        initialRule = uiState.editingRule,
                        onDismiss = viewModel::dismissRuleEditorDialog,
                        onSave = viewModel::saveCustomRule
                    )
                }
            }
        }
    }
}
