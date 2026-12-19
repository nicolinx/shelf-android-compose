package com.nicodemus.shelf.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlin.math.absoluteValue

private val placeholderColors = listOf(
    Color(0xFFC98B3C),
    Color(0xFF2F6F8F),
    Color(0xFFB5483A),
    Color(0xFF4A4E69),
    Color(0xFF4F8070)
)

private fun coverUrl(coverId: Int) = "https://covers.openlibrary.org/b/id/$coverId-M.jpg"

@Composable
fun BookCover(id: String, title: String, coverId: Int?, modifier: Modifier = Modifier) {
    val color = placeholderColors[id.hashCode().absoluteValue % placeholderColors.size]

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(width = 56.dp, height = 84.dp)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 4.dp))
            .background(color)
            .drawWithContent {
                drawContent()
                drawRect(color = Color.Black.copy(alpha = 0.18f), size = Size(5.dp.toPx(), size.height))
            }
    ) {
        Text(
            text = title.take(1).uppercase(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        if (coverId != null) {
            AsyncImage(
                model = coverUrl(coverId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
