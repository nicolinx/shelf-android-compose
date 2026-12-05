package com.nicodemus.shelf.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R
import com.nicodemus.shelf.core.model.ReadingStatus

@StringRes
fun ReadingStatus.labelRes(): Int = when (this) {
    ReadingStatus.WANT_TO_READ -> R.string.status_want_to_read
    ReadingStatus.READING -> R.string.status_reading
    ReadingStatus.DONE -> R.string.status_done
}

@Composable
fun StatusTag(status: ReadingStatus, modifier: Modifier = Modifier) {
    val (container, content) = when (status) {
        ReadingStatus.WANT_TO_READ -> Color(0xFFFCEBC8) to Color(0xFF5C3B00)
        ReadingStatus.READING -> Color(0xFFD6E6FB) to Color(0xFF123A6B)
        ReadingStatus.DONE -> Color(0xFFD3EDD9) to Color(0xFF17512A)
    }

    Text(
        text = stringResource(status.labelRes()),
        style = MaterialTheme.typography.labelMedium,
        color = content,
        modifier = modifier
            .background(color = container, shape = CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.dp)
    )
}
