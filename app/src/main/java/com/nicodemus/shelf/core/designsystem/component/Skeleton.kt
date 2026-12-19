package com.nicodemus.shelf.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nicodemus.shelf.R


@Composable
fun SkeletonBox(modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.small) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 900), repeatMode = RepeatMode.Reverse),
        label = "skeleton-alpha"
    )

    val color = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                drawRect(color = color, alpha = alpha)
            }
    )
}

@Composable
fun BookListSkeleton(modifier: Modifier = Modifier, count: Int = 6) {
    val loading = stringResource(R.string.loading)

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { contentDescription = loading }
    ) {
        repeat(count) { BookItemSkeleton() }
    }
}

@Composable
private fun BookItemSkeleton() {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            SkeletonBox(modifier = Modifier.size(width = 56.dp, height = 84.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                modifier = Modifier.weight(1f)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(16.dp)
                )
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(14.dp)
                )
                SkeletonBox(
                    modifier = Modifier
                        .width(72.dp)
                        .height(18.dp)
                )
            }
        }
    }
}

@Composable
fun DetailSkeleton(modifier: Modifier = Modifier) {
    val loading = stringResource(R.string.loading)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .semantics { contentDescription = loading }
    ) {
        SkeletonBox(modifier = Modifier.size(width = 140.dp, height = 210.dp))
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(26.dp)
        )
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(18.dp)
        )
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
        )
    }
}