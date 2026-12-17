package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomQaRule
import com.example.ui.components.hudGridBackground
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCyan
import com.example.ui.theme.HudCyanSoft
import com.example.ui.theme.HudDeepSpace
import com.example.ui.theme.HudErrorRed
import com.example.ui.theme.HudSurface
import com.example.ui.theme.HudSurfaceElevated
import com.example.ui.theme.HudTextDim
import com.example.ui.theme.HudTextPrimary
import com.example.ui.theme.HudTextSecondary

@Composable
fun AdminCustomQaScreen(
    rules: List<CustomQaRule>,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (CustomQaRule) -> Unit,
    onDeleteClick: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .hudGridBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = HudSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, HudBorder.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.admin_back_cd),
                            tint = HudCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_screen_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = HudCyan
                        )
                        Text(
                            text = stringResource(R.string.admin_screen_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = HudTextSecondary
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                modifier = Modifier.testTag("add_qa_button"),
                containerColor = HudCyan,
                contentColor = HudDeepSpace,
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.admin_add_qa_cd)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.admin_add_qa_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "system_default_admin_rule") {
                    SystemDefaultRuleCard(
                        rule = com.example.data.CustomQaMatcher.SYSTEM_DEFAULT_ADMIN_RULE
                    )
                }

                if (rules.isEmpty()) {
                    item(key = "empty_custom_rules") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QuestionAnswer,
                                contentDescription = null,
                                tint = HudCyan.copy(alpha = 0.65f),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.admin_empty_rules),
                                style = MaterialTheme.typography.bodyLarge,
                                color = HudTextSecondary
                            )
                        }
                    }
                } else {
                    items(rules, key = { it.id }) { rule ->
                        CustomQaRuleCard(
                            rule = rule,
                            onEdit = { onEditClick(rule) },
                            onDelete = { onDeleteClick(rule.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomQaRuleCard(
    rule: CustomQaRule,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qa_rule_card_${rule.id}"),
        shape = MaterialTheme.shapes.medium,
        color = HudSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, HudBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Q: ${rule.question}",
                        style = MaterialTheme.typography.titleMedium,
                        color = HudCyanSoft
                    )
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_qa_${rule.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.qa_edit_cd),
                            tint = HudCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_qa_${rule.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.qa_delete_cd),
                            tint = HudErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            val keywordList = rule.keywords
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (keywordList.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    keywordList.forEach { tag ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = HudSurfaceElevated,
                            border = BorderStroke(1.dp, HudBorder.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = HudTextDim,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = HudBorder.copy(alpha = 0.45f))

            Text(
                text = "A: ${rule.answer}",
                style = MaterialTheme.typography.bodyLarge,
                color = HudTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun SystemDefaultRuleCard(rule: CustomQaRule) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("system_default_qa_card"),
        shape = MaterialTheme.shapes.medium,
        color = HudSurfaceElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, HudCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.qa_badge_system),
                style = MaterialTheme.typography.labelSmall,
                color = HudCyan
            )
            Text(
                text = "Q: ${rule.question}",
                style = MaterialTheme.typography.titleMedium,
                color = HudCyanSoft
            )
            HorizontalDivider(color = HudBorder.copy(alpha = 0.45f))
            Text(
                text = "A: ${rule.answer}",
                style = MaterialTheme.typography.bodyLarge,
                color = HudTextPrimary
            )
        }
    }
}
