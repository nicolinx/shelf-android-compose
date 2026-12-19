package com.nicodemus.shelf.feature.shelf

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.google.common.truth.Truth.assertThat
import com.nicodemus.shelf.core.designsystem.ShelfTheme
import com.nicodemus.shelf.core.model.Book
import com.nicodemus.shelf.core.model.ReadingStatus
import org.junit.Rule
import org.junit.Test

class ShelfScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val dune = Book("1", "Dune", "Frank Herbert", null, ReadingStatus.READING, 0L)
    private val hailMary = Book("2", "Project Hail Mary", "Andy Weir", null, ReadingStatus.WANT_TO_READ, 0L)

    @Test
    fun showsBooksAndCount() {
        setScreen(ShelfUiState(books = listOf(dune, hailMary), isLoading = false))

        composeRule.onNodeWithText("Dune").assertIsDisplayed()
        composeRule.onNodeWithText("Project Hail Mary").assertIsDisplayed()
        composeRule.onNodeWithText("2 books").assertIsDisplayed()
    }

    @Test
    fun showsEmptyStateWhenShelfIsEmpty() {
        setScreen(ShelfUiState(isLoading = false))

        composeRule.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test
    fun showsSkeletonWhileLoading() {
        setScreen(ShelfUiState())

        composeRule.onNodeWithContentDescription("Loading").assertIsDisplayed()
        composeRule.onNodeWithText("Nothing here yet").assertDoesNotExist()
    }

    @Test
    fun tappingABookReportsItsId() {
        var clickedId: String? = null
        setScreen(
            state = ShelfUiState(books = listOf(dune), isLoading = false),
            onBookClick = { clickedId = it }
        )

        composeRule.onNodeWithText("Dune").performClick()

        assertThat(clickedId).isEqualTo("1")
    }

    @Test
    fun swipingABookAwayReportsRemoveAction() {
        val actions = mutableListOf<ShelfAction>()
        setScreen(
            state = ShelfUiState(books = listOf(dune), isLoading = false),
            onAction = { actions += it }
        )

        composeRule.onNodeWithText("Dune").performTouchInput { swipeLeft() }

        composeRule.waitForIdle()
        assertThat(actions).containsExactly(ShelfAction.RemoveBook(dune))
    }

    @Test
    fun selectingAFilterNarrowsTheList() {
        val all = listOf(dune, hailMary)
        composeRule.setContent {
            ShelfTheme(dynamicColor = false) {
                var state by remember { mutableStateOf(ShelfUiState(books = all, isLoading = false)) }
                ShelfScreen(
                    state = state,
                    onAction = { action ->
                        if (action is ShelfAction.SelectFilter) {
                            state = state.copy(
                                filter = action.status,
                                books = all.filter { action.status == null || it.status == action.status }
                            )
                        }
                    },
                    onBookClick = {}
                )
            }
        }

        val readingChip = composeRule.onNode(hasText("Reading") and isSelectable())
        readingChip.performClick()

        readingChip.assertIsSelected()
        composeRule.onNodeWithText("Dune").assertIsDisplayed()
        composeRule.onNodeWithText("Project Hail Mary").assertDoesNotExist()
    }

    private fun setScreen(
        state: ShelfUiState,
        onAction: (ShelfAction) -> Unit = {},
        onBookClick: (String) -> Unit = {}
    ) {
        composeRule.setContent {
            ShelfTheme(dynamicColor = false) {
                ShelfScreen(state = state, onAction = onAction, onBookClick = onBookClick)
            }
        }
    }
}
