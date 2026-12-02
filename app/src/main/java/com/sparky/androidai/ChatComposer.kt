package com.sparky.androidai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit

@Composable
fun ChatComposer(
    isSending: Boolean,
    onSend: (prompt: String, comparisonLanguage: String?) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var prompt by rememberSaveable { mutableStateOf("") }
    val comparisonOptions =
        listOf(stringResource(R.string.compare_none)) + stringArrayResource(R.array.comparison_languages)
    val settings = rememberChatSettings()
    var selectedComparisonIndex by rememberSaveable {
        mutableIntStateOf(
            comparisonOptions.indexOf(settings.getString(LAST_COMPARISON_LANGUAGE_KEY, null)).coerceAtLeast(0)
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
            TextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text(stringResource(R.string.composer_placeholder)) },
                maxLines = 6,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OptionChip(
                    text = stringResource(R.string.compare_chip, comparisonOptions[selectedComparisonIndex]),
                    options = comparisonOptions,
                    onSelected = { index ->
                        selectedComparisonIndex = index
                        settings.edit {
                            if (index > 0) putString(LAST_COMPARISON_LANGUAGE_KEY, comparisonOptions[index])
                            else remove(LAST_COMPARISON_LANGUAGE_KEY)
                        }
                    },
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                FilledIconButton(
                    onClick = {
                        if (isSending) {
                            onStop()
                        } else {
                            onSend(prompt, comparisonOptions[selectedComparisonIndex].takeIf { selectedComparisonIndex > 0 })
                            prompt = ""
                        }
                    },
                    enabled = isSending || prompt.isNotBlank(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(
                        painter = painterResource(if (isSending) R.drawable.ic_stop else R.drawable.ic_arrow_upward),
                        contentDescription = stringResource(if (isSending) R.string.stop else R.string.send)
                    )
                }
            }
        }
    }
}
