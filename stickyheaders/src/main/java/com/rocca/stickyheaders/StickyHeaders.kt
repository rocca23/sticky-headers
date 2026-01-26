package com.rocca.stickyheaders

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import kotlin.math.max

private val headerTopPadding = 8.dp
private const val TYPE_HEADER = "header"
private const val TYPE_ITEM = "item"

@Composable
fun LazyColumnWithStickyHeaders(
    items: List<StickyHeadersModel>,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
) {
    SubcomposeLayout(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .clipToBounds()
    ) { constraints ->
        // we need to know the height of the Header composable to calculate the offset
        // of the sticky one during the transitions. We use a subcomposition to get the
        // value beforehand, even before the first header in the list is placed.
        // This assumes that the header has a single line of text.
        val headerHeight= subcompose("headerSample") {
            Header(text = "")
        }.single().measure(constraints).height

        val mainSlot = subcompose("mainSlot") {
            val stickyHeader by remember(lazyListState) {
                // we assume here that findLast runs very quickly since there can be at most one
                // last visible item that's not TYPE_ITEM, so it's always O(1) or O(2).
                derivedStateOf {
                    lazyListState.lastVisibleItem(TYPE_ITEM)?.key?.let { key ->
                        items.findLast {
                            (it as? StickyHeadersModel.Item)?.id == key
                        }?.groupId
                    }
                }
            }
            val lastVisibleHeaderOffset by remember(lazyListState) {
                derivedStateOf {
                    lazyListState.lastVisibleItem(TYPE_HEADER)?.offset ?: 0
                }
            }
            // we need to explicitly add the header padding to its measured height.
            val headerPaddedHeight = headerHeight +
                    with(LocalDensity.current) { headerTopPadding.roundToPx() }
            var listHeight by remember { mutableIntStateOf(0) }
            // this represents the Y translation of the sticky header when it's pushed away
            // by the incoming scrolling header.
            val stickyHeaderOffset by remember(headerPaddedHeight) {
                derivedStateOf {
                    val distanceFromTop = listHeight - (lastVisibleHeaderOffset + headerPaddedHeight)
                    max(0, headerPaddedHeight - distanceFromTop)
                }
            }
            // in order to make the scrolling header "stick" as soon as it reaches
            // the sticky header position, we replace it with a dummy header that stays in place
            // until the real, Y-translated sticky header completes its sliding transition
            // and takes over the dummy header's place seamlessly.
            val needsDummyHeader by remember(headerHeight) {
                derivedStateOf {
                    stickyHeaderOffset != 0 && stickyHeaderOffset >= headerHeight
                }
            }
            LazyColumn(
                state = lazyListState,
                contentPadding = PaddingValues(bottom = 16.dp),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                modifier = Modifier
                    .fillMaxSize()
                    .onPlaced {
                        listHeight = it.size.height
                    }
            ) {
                items(
                    items = items,
                    key = {
                        when (it) {
                            is StickyHeadersModel.Item -> it.id
                            is StickyHeadersModel.Header -> it.groupId
                        }
                    },
                    contentType = {
                        when (it) {
                            is StickyHeadersModel.Item -> TYPE_ITEM
                            is StickyHeadersModel.Header -> TYPE_HEADER
                        }
                    }
                ) { item ->
                    when (item) {
                        is StickyHeadersModel.Header -> {
                            Header(
                                text = item.groupId,
                                modifier = Modifier.graphicsLayer {
                                    alpha = if (needsDummyHeader && item.groupId == stickyHeader) 0f else 1f
                                }
                            )
                        }
                        is StickyHeadersModel.Item -> {
                            Item(item.content)
                        }
                    }
                }
            }
            stickyHeader?.let {
                AnimatedVisibility(
                    visible = lazyListState.isScrollInProgress,
                    enter = fadeIn(tween()),
                    exit = fadeOut(tween(delayMillis = 500))
                ) {
                    Header(
                        text = it,
                        modifier = Modifier.graphicsLayer {
                            translationY = -stickyHeaderOffset.toFloat()
                        }
                    )
                }
                if (needsDummyHeader) {
                    Header(text = it)
                }
            }
//            Column(
//                verticalArrangement = Arrangement.Bottom,
//                modifier = Modifier.fillMaxHeight()
//            ) {
//                Text("stickyHeader: $stickyHeader")
//                Text("headerHeight: $headerHeight")
//                Text("stickyHeaderOffset: $stickyHeaderOffset")
//                Text("maxHeight: $listHeight")
//                Text("headerPaddedHeight: $headerPaddedHeight")
//                Text("needsDummyHeader: $needsDummyHeader")
//                Text("isScrollInProgress: ${lazyListState.isScrollInProgress}")
//            }
        }
        layout(constraints.maxWidth, constraints.maxHeight) {
            mainSlot.forEach { measurable ->
                measurable.measure(constraints).also {
                    it.placeRelative(0, 0)
                }
            }
        }
    }
}

private fun LazyListState.lastVisibleItem(contentType: Any? = null): LazyListItemInfo? {
    return if (contentType != null) {
        layoutInfo.visibleItemsInfo.lastOrNull { it.contentType == contentType }
    } else {
        layoutInfo.visibleItemsInfo.lastOrNull()
    }
}

@Composable
private fun Header(text: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Surface(
            shape = RoundedCornerShape(100),
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 16.dp,
            modifier = Modifier
                .padding(top = headerTopPadding)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun Item(content: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = modifier
                .height(40.dp)
                .padding(start = 16.dp)
                .fillMaxWidth()
        ) {
            Text(content)
        }
    }
}

@Preview
@Composable
private fun LazyColumnWithStickyHeadersPreview(
    @PreviewParameter(PreviewData::class) items: List<StickyHeadersModel>
) {
    Scaffold(
    ) { paddingValues ->
        LazyColumnWithStickyHeaders(
            items = items,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

private class PreviewData : PreviewParameterProvider<List<StickyHeadersModel>> {
    override val values = sequenceOf(
        exampleDataSource.items
    )
}