package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.CustomQaRule
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCyan
import com.example.ui.theme.HudDeepSpace
import com.example.ui.theme.HudErrorRed
import com.example.ui.theme.HudSurface
import com.example.ui.theme.HudSurfaceElevated
import com.example.ui.theme.HudTextPrimary
import com.example.ui.theme.HudTextSecondary

@Composable
fun AdminPasswordDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onUnlock: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_password_dialog"),
            shape = MaterialTheme.shapes.large,
            color = HudSurface,
            border = BorderStroke(1.dp, HudCyan.copy(alpha = 0.55f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = HudCyan
                    )
                    Text(
                        text = stringResource(R.string.admin_password_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = HudCyan
                    )
                }

                Text(
                    text = stringResource(R.string.admin_password_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HudTextSecondary
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
                    label = { Text(stringResource(R.string.admin_password_label)) },
                    singleLine = true,
                    isError = errorMessage != null,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onUnlock(password) }
                    ),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = stringResource(R.string.toggle_password_cd),
                                tint = HudTextSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HudCyan,
                        unfocusedBorderColor = HudBorder,
                        focusedLabelColor = HudCyan,
                        unfocusedLabelColor = HudTextSecondary,
                        cursorColor = HudCyan,
                        focusedTextColor = HudTextPrimary,
                        unfocusedTextColor = HudTextPrimary,
                        focusedContainerColor = HudSurfaceElevated,
                        unfocusedContainerColor = HudSurfaceElevated
                    )
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HudErrorRed,
                        modifier = Modifier.testTag("admin_password_error")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("admin_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.cancel_button),
                            color = HudTextSecondary
                        )
                    }
                    Button(
                        onClick = { onUnlock(password) },
                        modifier = Modifier.testTag("admin_unlock_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HudCyan,
                            contentColor = HudDeepSpace
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.admin_unlock_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RuleEditorDialog(
    initialRule: CustomQaRule?,
    onDismiss: () -> Unit,
    onSave: (question: String, keywords: String, answer: String) -> Unit
) {
    var question by remember(initialRule) { mutableStateOf(initialRule?.question.orEmpty()) }
    var keywords by remember(initialRule) { mutableStateOf(initialRule?.keywords.orEmpty()) }
    var answer by remember(initialRule) { mutableStateOf(initialRule?.answer.orEmpty()) }
    var showValidationError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HudCyan,
        unfocusedBorderColor = HudBorder,
        focusedLabelColor = HudCyan,
        unfocusedLabelColor = HudTextSecondary,
        cursorColor = HudCyan,
        focusedTextColor = HudTextPrimary,
        unfocusedTextColor = HudTextPrimary,
        focusedContainerColor = HudSurfaceElevated,
        unfocusedContainerColor = HudSurfaceElevated
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qa_editor_dialog"),
            shape = MaterialTheme.shapes.large,
            color = HudSurface,
            border = BorderStroke(1.dp, HudCyan.copy(alpha = 0.55f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(
                        if (initialRule == null) R.string.qa_dialog_add_title
                        else R.string.qa_dialog_edit_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = HudCyan
                )

                OutlinedTextField(
                    value = question,
                    onValueChange = {
                        question = it
                        showValidationError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qa_question_input"),
                    label = { Text(stringResource(R.string.qa_question_label)) },
                    placeholder = { Text(stringResource(R.string.qa_question_hint)) },
                    maxLines = 3,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = keywords,
                    onValueChange = { keywords = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qa_keywords_input"),
                    label = { Text(stringResource(R.string.qa_keywords_label)) },
                    placeholder = { Text(stringResource(R.string.qa_keywords_hint)) },
                    maxLines = 2,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = answer,
                    onValueChange = {
                        answer = it
                        showValidationError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qa_answer_input"),
                    label = { Text(stringResource(R.string.qa_answer_label)) },
                    placeholder = { Text(stringResource(R.string.qa_answer_hint)) },
                    minLines = 2,
                    maxLines = 5,
                    colors = fieldColors
                )

                if (showValidationError) {
                    Text(
                        text = stringResource(R.string.qa_validation_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = HudErrorRed
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.cancel_button),
                            color = HudTextSecondary
                        )
                    }
                    Button(
                        onClick = {
                            if (question.isBlank() || answer.isBlank()) {
                                showValidationError = true
                            } else {
                                onSave(question, keywords, answer)
                            }
                        },
                        modifier = Modifier.testTag("qa_save_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HudCyan,
                            contentColor = HudDeepSpace
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.qa_save_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
