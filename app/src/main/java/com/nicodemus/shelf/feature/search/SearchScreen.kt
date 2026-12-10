package com.nicodemus.shelf.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.designsystem.component.BookCover
import com.nicodemus.shelf.core.designsystem.component.Message
import com.nicodemus.shelf.core.designsystem.component.message
import com.nicodemus.shelf.core.model.BookSummary

@Composable
fun SearchScreen(
    state: SearchUiState,
    onAction: (SearchAction) -> Unit,
    onBookClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 8.dp)
            )
            OutlinedTextField(
                value = state.query,
                onValueChange = { onAction(SearchAction.QueryChanged(it)) },
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )

            when (val content = state.content) {
                SearchContent.Idle -> Message(text = stringResource(R.string.search_idle_message))
                SearchContent.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                SearchContent.Empty -> Message(
                    title = stringResource(R.string.search_empty_title),
                    text = stringResource(R.string.search_empty_message, state.query.trim())
                )

                is SearchContent.Results -> ResultList(books = content.books, onBookClick = onBookClick)
                is SearchContent.Failed -> Message(
                    text = content.error.message(),
                    actionLabel = stringResource(R.string.retry),
                    onAction = { onAction(SearchAction.Retry) }
                )
            }
        }
    }
}

@Composable
private fun ResultList(books: List<BookSummary>, onBookClick: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = books, key = { it.id }) { book ->
            ResultItem(book = book, onClick = { onBookClick(book.id) })
        }
    }
}

@Composable
private fun ResultItem(book: BookSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            BookCover(id = book.id, title = book.title, coverId = book.coverId)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private val previewBooks = listOf(
    BookSummary(id = "OL893414W", title = "Dune", author = "Frank Herbert", coverId = 11481354),
    BookSummary(id = "OL893461W", title = "Dune Messiah", author = "Frank Herbert", coverId = 980253)
)

@Preview(showBackground = true)
@Composable
private fun SearchScreenResultsPreview() {
    ShelfTheme {
        SearchScreen(
            state = SearchUiState(query = "dune", content = SearchContent.Results(previewBooks)),
            onAction = {},
            onBookClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenErrorPreview() {
    ShelfTheme {
        SearchScreen(
            state = SearchUiState(query = "dune", content = SearchContent.Failed(AppError.Network)),
            onAction = {},
            onBookClick = {}
        )
    }
}
