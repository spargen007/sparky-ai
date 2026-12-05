package com.sparky.androidai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

private const val SAMPLE_CODE =
    "fun loadUsers() {\n    Thread.sleep(5000) // wait for the API\n    textView.text = users!!.toString()\n}" //No I18N

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoastScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoastViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val cardLayer = rememberGraphicsLayer()
    val shareTitle = stringResource(R.string.share_roast_card)
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = { Text(stringResource(R.string.roast_my_code)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.code,
                onValueChange = viewModel::setCode,
                placeholder = { Text(stringResource(R.string.roast_code_placeholder)) },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                minLines = 6,
                maxLines = 12,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Style.entries.forEach { style ->
                    FilterChip(
                        selected = style == uiState.style,
                        onClick = { viewModel.setStyle(style) },
                        label = { Text(stringResource(style.labelRes())) }
                    )
                }
            }
            Button(
                onClick = viewModel::roast,
                enabled = uiState.code.isNotBlank() && !uiState.isRoasting,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                if (uiState.isRoasting) {
                    CircularProgressIndicator(
                        color = LocalContentColor.current,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(painter = painterResource(R.drawable.ic_spark), contentDescription = null)
                }
                Text(
                    text = stringResource(R.string.roast_me),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
            if (uiState.code.isBlank()) {
                TextButton(onClick = { viewModel.setCode(SAMPLE_CODE) }) {
                    Text(stringResource(R.string.use_sample_code))
                }
            }
            uiState.error?.let { error ->
                Text(
                    text = stringResource(R.string.error_message, error),
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (uiState.reply.isNotEmpty()) {
                RoastCard(
                    code = uiState.roastedCode,
                    reply = uiState.reply,
                    isRoasting = uiState.isRoasting,
                    modifier = Modifier.drawWithContent {
                        cardLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(cardLayer)
                    }
                )
                FilledTonalButton(
                    onClick = {
                        coroutineScope.launch {
                            shareCardImage(context, cardLayer.toImageBitmap().asAndroidBitmap(), shareTitle)
                        }
                    },
                    enabled = !uiState.isRoasting,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(painter = painterResource(R.drawable.ic_share), contentDescription = null)
                    Text(
                        text = stringResource(R.string.share_roast_card),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

private fun Style.labelRes(): Int = when (this) {
    Style.PLAIN -> R.string.style_plain
    Style.PERSONA -> R.string.style_persona
    Style.EXAMPLES -> R.string.style_examples
}
