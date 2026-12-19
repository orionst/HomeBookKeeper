package com.orionst.homebookkeeper.feature.scanner.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.core.uikit.HomeBookKeeperTheme
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.resources.Res
import com.orionst.homebookkeeper.feature.scanner.resources.ai_status_analyzing
import com.orionst.homebookkeeper.feature.scanner.resources.ai_status_error
import com.orionst.homebookkeeper.feature.scanner.resources.ai_status_success
import com.orionst.homebookkeeper.feature.scanner.resources.description_candidate
import com.orionst.homebookkeeper.feature.scanner.resources.error_text_recognition
import com.orionst.homebookkeeper.feature.scanner.resources.recognition_no_text
import com.orionst.homebookkeeper.feature.scanner.resources.recognize_text
import com.orionst.homebookkeeper.feature.scanner.resources.retry
import com.orionst.homebookkeeper.feature.scanner.resources.title_candidate
import com.orionst.homebookkeeper.feature.scanner.resources.use_recognized_desc
import com.orionst.homebookkeeper.feature.scanner.resources.use_recognized_title
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.ai_recognition
import org.jetbrains.compose.resources.stringResource

@Composable
fun BookScannerComponent(
    scannerState: AiScannerState,
    onUseTitle: (String) -> Unit,
    onUseDescription: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(MessagesRes.string.ai_recognition),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (scannerState) {
                is AiScannerState.Idle -> {
                    Text(
                        text = stringResource(Res.string.recognize_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                is AiScannerState.Analyzing -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(Res.string.ai_status_analyzing),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is AiScannerState.Success -> {
                    val result = scannerState.result
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(Res.string.ai_status_success),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        if (result.candidateTitle.isNotBlank()) {
                            RecognitionCandidate(
                                label = stringResource(Res.string.title_candidate),
                                icon = Icons.Rounded.Title,
                                value = result.candidateTitle,
                                isTitle = true,
                                onUse = onUseTitle,
                                enabled = enabled,
                            )
                        }
                        if (result.candidateDescription.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            RecognitionCandidate(
                                label = stringResource(Res.string.description_candidate),
                                icon = Icons.Rounded.Description,
                                value = result.candidateDescription,
                                isTitle = false,
                                onUse = onUseDescription,
                                enabled = enabled,
                            )
                        }

                        if (
                            result.candidateTitle.isBlank() && result.candidateDescription.isBlank()
                        ) {
                            Text(
                                text = stringResource(Res.string.recognition_no_text),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                is AiScannerState.Error -> {
                    val errorMessage = scannerState.message.ifBlank {
                        stringResource(Res.string.error_text_recognition)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.ai_status_error, errorMessage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRetry,
                            enabled = enabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                        ) {
                            Text(text = stringResource(Res.string.retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecognitionCandidate(
    label: String,
    icon: ImageVector,
    value: String,
    isTitle: Boolean,
    onUse: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = if (isTitle) {
                    MaterialTheme.typography.bodyLarge
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                fontWeight = if (isTitle) FontWeight.Medium else null,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            if (isTitle) {
                Button(
                    onClick = {
                        onUse(value)
                    },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.use_recognized_title))
                }
            } else {
                OutlinedButton(
                    onClick = {
                        onUse(value)
                    },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.use_recognized_desc))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun BookScannerComponentSuccessPreview() {
    HomeBookKeeperTheme {
        BookScannerComponent(
            scannerState = AiScannerState.Success(
                RecognizedTextResult(
                    rawText = "The Great Gatsby\nF. Scott Fitzgerald\n" +
                        "A classic novel of the Jazz Age.",
                    candidateTitle = "The Great Gatsby",
                    candidateDescription = "F. Scott Fitzgerald\nA classic novel of the Jazz Age.",
                )
            ),
            onUseTitle = {},
            onUseDescription = {},
            onRetry = {},
        )
    }
}

@PreviewLightDark
@Composable
fun BookScannerComponentAnalyzingPreview() {
    HomeBookKeeperTheme {
        BookScannerComponent(
            scannerState = AiScannerState.Analyzing,
            onUseTitle = {},
            onUseDescription = {},
            onRetry = {},
        )
    }
}
