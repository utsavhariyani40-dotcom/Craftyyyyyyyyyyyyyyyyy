package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.JarvisHudHero
import com.example.ui.components.hudGridBackground
import com.example.ui.theme.HudAiBubble
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCyan
import com.example.ui.theme.HudCyanSoft
import com.example.ui.theme.HudDeepSpace
import com.example.ui.theme.HudErrorRed
import com.example.ui.theme.HudSuccessTeal
import com.example.ui.theme.HudSurface
import com.example.ui.theme.HudSurfaceElevated
import com.example.ui.theme.HudTextPrimary
import com.example.ui.theme.HudTextSecondary
import com.example.ui.theme.HudUserBubble
import com.example.ui.theme.IronEyeRed

@Composable
fun JarvisChatScreen(
    uiState: JarvisUiState,
    onInputChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onClearChat: () -> Unit,
    onAdminAccessClick: () -> Unit,
    onDismissError: () -> Unit
) {
    val isProcessing = uiState.aiState is AiResponseState.Loading ||
        uiState.aiState is AiResponseState.Streaming

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .hudGridBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JarvisTopBar(
                isProcessing = isProcessing,
                hasMessages = uiState.messages.isNotEmpty(),
                onClearChat = onClearChat,
                onAdminAccessClick = onAdminAccessClick
            )
        },
        bottomBar = {
            JarvisTypingBar(
                inputText = uiState.inputText,
                isProcessing = isProcessing,
                onInputChanged = onInputChanged,
                onSendClick = onSendClick
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpandedLayout = maxWidth >= 700.dp

            if (isExpandedLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        JarvisHudHero(
                            isProcessing = isProcessing,
                            modifier = Modifier.size(260.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isProcessing) {
                                stringResource(R.string.hud_status_thinking)
                            } else {
                                stringResource(R.string.hud_status_online)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isProcessing) IronEyeRed else HudCyan
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        ChatMessageList(
                            messages = uiState.messages,
                            aiState = uiState.aiState,
                            onDismissError = onDismissError,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize()
                        )
                    }
                }
            } else {
                val hudSize by animateDpAsState(
                    targetValue = if (uiState.messages.isEmpty()) 232.dp else 148.dp,
                    label = "hud_responsive_size"
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    JarvisHudHero(
                        isProcessing = isProcessing,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(hudSize)
                    )

                    ChatMessageList(
                        messages = uiState.messages,
                        aiState = uiState.aiState,
                        onDismissError = onDismissError,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun JarvisTopBar(
    isProcessing: Boolean,
    hasMessages: Boolean,
    onClearChat: () -> Unit,
    onAdminAccessClick: () -> Unit
) {
    Surface(
        color = HudDeepSpace.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, HudBorder.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isProcessing) IronEyeRed else HudSuccessTeal)
                    )
                    Text(
                        text = stringResource(R.string.hud_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = HudCyan
                    )
                }
                Text(
                    text = stringResource(R.string.hud_subtitle_guest),
                    style = MaterialTheme.typography.labelSmall,
                    color = HudTextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnimatedVisibility(
                    visible = hasMessages,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = stringResource(R.string.clear_chat_cd),
                            tint = HudTextSecondary
                        )
                    }
                }

                OutlinedButton(
                    onClick = onAdminAccessClick,
                    modifier = Modifier.testTag("admin_access_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HudCyan.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = HudSurface.copy(alpha = 0.8f),
                        contentColor = HudCyan
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = stringResource(R.string.admin_button_cd),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.admin_button_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageList(
    messages: List<ChatMessage>,
    aiState: AiResponseState,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val streamingText = (aiState as? AiResponseState.Streaming)?.text

    LaunchedEffect(messages.size, streamingText, aiState) {
        val totalItems = messages.size +
            (if (aiState is AiResponseState.Loading || aiState is AiResponseState.Streaming ||
                aiState is AiResponseState.Error
            ) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    if (messages.isEmpty() && aiState is AiResponseState.Idle) {
        Box(
            modifier = modifier.padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = HudSurface.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, HudBorder.copy(alpha = 0.55f))
            ) {
                Text(
                    text = stringResource(R.string.empty_chat_prompt),
                    style = MaterialTheme.typography.bodyLarge,
                    color = HudTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(messages, key = { it.id }) { msg ->
            ChatBubble(message = msg)
        }

        when (aiState) {
            is AiResponseState.Loading -> {
                item(key = "jarvis_loading") {
                    ChatBubble(
                        message = ChatMessage(
                            id = "loading",
                            text = stringResource(R.string.hud_status_thinking),
                            isFromUser = false
                        )
                    )
                }
            }
            is AiResponseState.Streaming -> {
                item(key = "jarvis_streaming") {
                    ChatBubble(
                        message = ChatMessage(
                            id = "streaming",
                            text = aiState.text,
                            isFromUser = false
                        )
                    )
                }
            }
            is AiResponseState.Error -> {
                item(key = "jarvis_error") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = HudErrorRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, HudErrorRed.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = HudErrorRed,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissError) {
                                Text(
                                    text = stringResource(R.string.cancel_button),
                                    color = HudTextPrimary
                                )
                            }
                        }
                    }
                }
            }
            AiResponseState.Idle -> Unit
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val alignment = if (message.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (message.isFromUser) {
        HudUserBubble.copy(alpha = 0.92f)
    } else {
        HudAiBubble.copy(alpha = 0.92f)
    }
    val borderColor = if (message.isFromUser) {
        HudCyan.copy(alpha = 0.55f)
    } else {
        HudBorder
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 16.dp
            ),
            color = bubbleColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!message.isFromUser && message.isSystemDefaultRule) {
                    Text(
                        text = stringResource(R.string.qa_badge_system),
                        style = MaterialTheme.typography.labelSmall,
                        color = HudCyanSoft
                    )
                } else if (!message.isFromUser && message.isCustomRule) {
                    Text(
                        text = stringResource(R.string.qa_badge_custom),
                        style = MaterialTheme.typography.labelSmall,
                        color = HudCyanSoft
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = HudTextPrimary
                )
            }
        }
    }
}

@Composable
private fun JarvisTypingBar(
    inputText: String,
    isProcessing: Boolean,
    onInputChanged: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Surface(
        color = HudDeepSpace.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, HudBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChanged,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input"),
                placeholder = {
                    Text(
                        text = stringResource(R.string.chat_input_placeholder),
                        color = HudTextSecondary
                    )
                },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !isProcessing) {
                            onSendClick()
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HudCyan,
                    unfocusedBorderColor = HudBorder,
                    cursorColor = HudCyan,
                    focusedTextColor = HudTextPrimary,
                    unfocusedTextColor = HudTextPrimary,
                    focusedContainerColor = HudSurfaceElevated.copy(alpha = 0.85f),
                    unfocusedContainerColor = HudSurface.copy(alpha = 0.85f)
                )
            )

            val canSend = inputText.isNotBlank() && !isProcessing
            Surface(
                shape = CircleShape,
                color = if (canSend) HudCyan else HudSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (canSend) HudCyanSoft else HudBorder
                )
            ) {
                IconButton(
                    onClick = onSendClick,
                    enabled = canSend,
                    modifier = Modifier.testTag("send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.send_button_cd),
                        tint = if (canSend) HudDeepSpace else HudTextSecondary
                    )
                }
            }
        }
    }
}
