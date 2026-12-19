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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.common.AppError
import com.nicodemus.shelf.core.common.toAppError
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.designsystem.component.BookCover
import com.nicodemus.shelf.core.designsystem.component.BookListSkeleton
import com.nicodemus.shelf.core.designsystem.component.Message
import com.nicodemus.shelf.core.designsystem.component.message
import com.nicodemus.shelf.core.model.BookSummary
import kotlinx.coroutines.flow.flowOf

@Composable
fun SearchScreen(
    state: SearchUiState,
    books: LazyPagingItems<BookSummary>,
    onAction: (SearchAction) -> Unit,
    onBookClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineMedium,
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

            val refresh = books.loadState.refresh

            when {
                state.activeQuery.isEmpty() -> Message(
                    icon = Icons.Default.Search,
                    text = stringResource(R.string.search_idle_message)
                )
                books.itemCount > 0 -> ResultList(books = books, onBookClick = onBookClick)
                refresh is LoadState.Error -> Message(
                    icon = Icons.Default.Warning,
                    text = refresh.error.toAppError().message(),
                    actionLabel = stringResource(R.string.retry),
                    onAction = books::retry
                )

                refresh is LoadState.NotLoading -> Message(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.search_empty_title),
                    text = stringResource(R.string.search_empty_message, state.activeQuery)
                )

                else -> BookListSkeleton()
            }
        }
    }
}

@Composable
private fun ResultList(books: LazyPagingItems<BookSummary>, onBookClick: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(count = books.itemCount, key = books.itemKey { it.id }) { index ->
            books[index]?.let { book ->
                ResultItem(
                    book = book,
                    onClick = { onBookClick(book.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        when (val append = books.loadState.append) {
            LoadState.Loading -> item(key = "append-loading") { AppendLoading() }
            is LoadState.Error -> item(key = "append-error") {
                AppendError(error = append.error.toAppError(), onRetry = books::retry)
            }

            is LoadState.NotLoading -> Unit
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

@Composable
private fun AppendLoading() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AppendError(error: AppError, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = error.message(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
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
            state = SearchUiState(query = "dune", activeQuery = "dune"),
            books = flowOf(PagingData.from(previewBooks)).collectAsLazyPagingItems(),
            onAction = {},
            onBookClick = {}
        )
    }
}
