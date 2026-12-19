package com.nicodemus.shelf.feature.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.designsystem.component.BookCover
import com.nicodemus.shelf.core.designsystem.component.DetailSkeleton
import com.nicodemus.shelf.core.designsystem.component.Message
import com.nicodemus.shelf.core.designsystem.component.labelRes
import com.nicodemus.shelf.core.designsystem.component.message
import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.ReadingStatus

@Composable
fun DetailScreen(
    state: DetailUiState,
    onAction: (DetailAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            IconButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.detail_back)
                )
            }

            if (state.isRefreshing && state.content is DetailContent.Loaded) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            AnimatedContent(
                targetState = state.content,
                contentKey = { it::class },
                label = "detail-content"
            ) { content ->
                when (content) {
                    DetailContent.Loading -> DetailSkeleton()

                    is DetailContent.Loaded -> DetailBody(
                        detail = content.detail,
                        status = state.status,
                        isSaved = state.isSaved,
                        onAction = onAction
                    )

                    is DetailContent.Failed -> Message(
                        icon = Icons.Default.Warning,
                        text = content.error.message(),
                        actionLabel = stringResource(R.string.retry),
                        onAction = { onAction(DetailAction.Retry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailBody(detail: BookDetail, status: ReadingStatus, isSaved: Boolean, onAction: (DetailAction) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        BookCover(
            id = detail.id,
            title = detail.title,
            coverId = detail.coverId,
            modifier = Modifier.size(width = 140.dp, height = 210.dp)
        )
        Text(
            text = detail.title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = detail.author,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = detail.description ?: stringResource(R.string.detail_no_description),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        StatusPicker(selected = status, onSelect = { onAction(DetailAction.SelectStatus(it)) })
        ShelfButton(status = status, isSaved = isSaved, onAction = onAction)
    }
}

@Composable
private fun StatusPicker(selected: ReadingStatus, onSelect: (ReadingStatus) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.detail_status_label),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReadingStatus.entries.forEach { status ->
                FilterChip(
                    selected = selected == status,
                    onClick = { onSelect(status) },
                    label = { Text(stringResource(status.labelRes())) }
                )
            }
        }
    }
}

@Composable
private fun ShelfButton(status: ReadingStatus, isSaved: Boolean, onAction: (DetailAction) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 24.dp)
    ) {
        if (isSaved) {
            OutlinedButton(
                onClick = { onAction(DetailAction.RemoveFromShelf) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.detail_remove))
            }
            Text(
                text = stringResource(R.string.detail_saved_as, stringResource(status.labelRes())),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Button(
                onClick = { onAction(DetailAction.AddToShelf) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.detail_add))
            }
        }
    }
}

private val previewDetail = BookDetail(
    id = "OL893414W",
    title = "Dune",
    author = "Frank Herbert",
    description = "Set on the desert planet Arrakis, Dune follows Paul Atreides, whose noble family takes charge " +
        "of the only world that produces the spice melange.",
    coverId = null
)

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    ShelfTheme(dynamicColor = false) {
        DetailScreen(
            state = DetailUiState(content = DetailContent.Loaded(previewDetail)),
            onAction = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenSavedPreview() {
    ShelfTheme(dynamicColor = false) {
        DetailScreen(
            state = DetailUiState(
                content = DetailContent.Loaded(previewDetail),
                status = ReadingStatus.READING,
                isSaved = true
            ),
            onAction = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenErrorPreview() {
    ShelfTheme(dynamicColor = false) {
        DetailScreen(
            state = DetailUiState(content = DetailContent.Failed(AppError.Network)),
            onAction = {},
            onBack = {}
        )
    }
}
