package com.nicodemus.shelf.feature.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.designsystem.component.BookCover
import com.nicodemus.shelf.core.designsystem.component.StatusTag
import com.nicodemus.shelf.core.designsystem.component.labelRes
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus

@Composable
fun ShelfScreen(
    state: ShelfUiState,
    onAction: (ShelfAction) -> Unit,
    onBookClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            ShelfHeader(count = state.books.size)
            FilterRow(selected = state.filter, onSelect = { onAction(ShelfAction.SelectFilter(it)) })
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.books.isEmpty() -> EmptyShelf()
                else -> BookList(
                    books = state.books,
                    onBookClick = onBookClick,
                    onRemove = { onAction(ShelfAction.RemoveBook(it)) }
                )
            }
        }
    }
}

@Composable
private fun ShelfHeader(count: Int) {
    Column(modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 8.dp)) {
        Text(
            text = stringResource(R.string.shelf_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = pluralStringResource(R.plurals.shelf_book_count, count, count),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FilterRow(selected: ReadingStatus?, onSelect: (ReadingStatus?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.shelf_filter_all)) }
            )
        }
        items(ReadingStatus.entries) { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(status) },
                label = { Text(stringResource(status.labelRes())) }
            )
        }
    }
}

@Composable
private fun BookList(books: List<Book>, onBookClick: (String) -> Unit, onRemove: (Book) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = books, key = { it.id }) { book ->
            SwipeToRemove(onRemove = { onRemove(book) }, modifier = Modifier.animateItem()) {
                BookItem(book, onClick = { onBookClick(book.id) })
            }
        }
    }
}

@Composable
private fun SwipeToRemove(onRemove: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    SwipeToDismissBox(
        state = rememberSwipeToDismissBoxState(),
        enableDismissFromStartToEnd = false,
        onDismiss = { onRemove() },
        modifier = modifier,
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
                    .padding(horizontal = 20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.shelf_remove),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    ) {
        content()
    }
}

@Composable
private fun BookItem(book: Book, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = modifier.padding(10.dp)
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusTag(status = book.status)
            }
        }
    }
}

@Composable
private fun EmptyShelf() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp, start = 32.dp, end = 32.dp)
    ) {
        Text(
            text = stringResource(R.string.shelf_empty_title),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.shelf_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private val previewBooks = listOf(
    Book("1", "Dune", "Frank Herbert", null, ReadingStatus.READING, 0L),
    Book("2", "Project Hail Mary", "Andy Weir", null, ReadingStatus.WANT_TO_READ, 0L),
    Book("3", "The Pragmatic Programmer", "Andrew Hunt, David Thomas", null, ReadingStatus.DONE, 0L)
)

@Preview(showBackground = true)
@Composable
private fun ShelfScreenPreview() {
    ShelfTheme(dynamicColor = false) {
        ShelfScreen(state = ShelfUiState(books = previewBooks, isLoading = false), onAction = {}, onBookClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ShelfScreenEmptyPreview() {
    ShelfTheme(dynamicColor = false) {
        ShelfScreen(state = ShelfUiState(isLoading = false), onAction = {}, onBookClick = {})
    }
}
