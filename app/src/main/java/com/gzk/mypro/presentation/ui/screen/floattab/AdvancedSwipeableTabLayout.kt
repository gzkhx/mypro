package com.gzk.mypro.presentation.ui.screen.floattab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * 顶部悬停Tab
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSwipeableTabLayout() {
    val tabs = listOf("首页", "消息", "发现", "我的")
    val pagerState = rememberPagerState { tabs.size }
    val coroutineScope = rememberCoroutineScope()

    // 每个页面的分页状态与数据（最多三页）
    class PageState(initialItems: List<String>) {
        var items by mutableStateOf(initialItems)
        var page by mutableStateOf(1)
        var isRefreshing by mutableStateOf(false)
        var isLoadingMore by mutableStateOf(false)
        var hasMore by mutableStateOf(true)
    }

    fun pageLabelFor(index: Int): String = when (index) {
        0 -> "首页内容"
        1 -> "消息内容"
        2 -> "发现内容"
        else -> "个人中心"
    }

    fun generatePageItems(label: String, page: Int, pageSize: Int = 10): List<String> {
        val start = (page - 1) * pageSize + 1
        val end = page * pageSize
        return (start..end).map { "$label 第${page}页 - 项 $it" }
    }

    val pageStates = remember {
        tabs.indices.map { idx ->
            val label = pageLabelFor(idx)
            PageState(initialItems = generatePageItems(label = label, page = 1))
        }
    }

    // 保存每个页面的列表滚动状态，供全局刷新时使用
    val pageListStates = remember { MutableList<LazyListState?>(tabs.size) { null } }

    // 可折叠头部（与列表联动）
    val density = LocalDensity.current
    val headerHeightDp = 200.dp
    val headerHeightPx = with(density) { headerHeightDp.toPx() }
    var headerOffsetPx by remember { mutableStateOf(0f) } // [ -headerHeightPx , 0 ]
    // 记录最近一次用于头部的滚动方向，避免松手时因轻微反向速度导致错误吸附
    var lastHeaderDeltaY by remember { mutableStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // 上滑（向上滚动，available.y < 0）：优先折叠头部
                val deltaY = available.y
                if (deltaY < 0f && headerOffsetPx > -headerHeightPx) {
                    val newOffset = (headerOffsetPx + deltaY).coerceIn(-headerHeightPx, 0f)
                    val consumed = newOffset - headerOffsetPx
                    headerOffsetPx = newOffset
                    lastHeaderDeltaY = deltaY
                    return Offset(x = 0f, y = consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                // 下滑（available.y > 0）且子列表未完全消费（剩余 available）时：展开头部
                val deltaY = available.y
                if (deltaY > 0f && headerOffsetPx < 0f) {
                    val newOffset = (headerOffsetPx + deltaY).coerceIn(-headerHeightPx, 0f)
                    val consumedY = newOffset - headerOffsetPx
                    headerOffsetPx = newOffset
                    lastHeaderDeltaY = deltaY
                    return Offset(x = 0f, y = consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                // 向上 fling：若头部未收尽，消费 fling 折叠到位
                val vy = available.y
                if (vy < 0f && headerOffsetPx > -headerHeightPx) {
                    val start = headerOffsetPx
                    // 根据可见比例与最近滚动方向决定吸附目标，避免“下拉一半松手却自动折叠”
                    val visibleFraction = ((headerHeightPx + headerOffsetPx) / headerHeightPx).coerceIn(0f, 1f)
                    val target = if (visibleFraction >= 0.4f || lastHeaderDeltaY > 0f) 0f else -headerHeightPx
                    val anim = Animatable(start)
                    anim.animateTo(targetValue = target, animationSpec = tween(durationMillis = 220)) {
                        headerOffsetPx = value
                    }
                    return Velocity(0f, vy) // 消费垂直速度，避免子列表继续 fling
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                // 向下 fling：子列表消费后若仍有剩余且头部未展开，则展开到位
                val vy = available.y
                if (vy > 0f && headerOffsetPx < 0f) {
                    // 仅当当前页面列表已在顶端时才允许展开头部，避免“下拉到一半松手导致 Tab 自动回到顶部”
                    val currentList = pageListStates.getOrNull(pagerState.currentPage)
                    val isAtTop = currentList?.let {
                        it.firstVisibleItemIndex == 0 && it.firstVisibleItemScrollOffset == 0
                    } ?: true
                    if (!isAtTop) return Velocity.Zero
                    val start = headerOffsetPx
                    // 向下优先展开；若可见比例极低且最近方向为上，可根据需要折叠，这里统一展开
                    val target = 0f
                    val anim = Animatable(start)
                    anim.animateTo(targetValue = target, animationSpec = tween(durationMillis = 220)) {
                        headerOffsetPx = value
                    }
                    return Velocity(0f, vy)
                }
                return Velocity.Zero
            }
        }
    }

    // 由 offset 计算当前头部的显示高度
    val currentHeaderHeightDp = with(density) {
        (headerHeightPx + headerOffsetPx).coerceIn(0f, headerHeightPx).toDp()
    }

    // 全局下拉刷新：仅刷新当前 Pager 页
    val currentPageState = pageStates[pagerState.currentPage]
    val globalRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = currentPageState.isRefreshing,
        onRefresh = {
            if (!currentPageState.isRefreshing) {
                coroutineScope.launch {
                    currentPageState.isRefreshing = true
                    // 刷新时：展开头部并滚动当前列表到顶部
                    val listState = pageListStates[pagerState.currentPage]
                    // 先展开头部
                    val start = headerOffsetPx
                    val anim = Animatable(start)
                    anim.animateTo(0f, tween(180)) { headerOffsetPx = value }
                    // 再滚到顶部
                    listState?.animateScrollToItem(0)

                    delay(800)
                    currentPageState.page = 1
                    currentPageState.items = generatePageItems(pageLabelFor(pagerState.currentPage), 1)
                    currentPageState.hasMore = true
                    currentPageState.isLoadingMore = false
                    currentPageState.isRefreshing = false
                }
            }
        },
        state = globalRefreshState
    ) {
        Column(modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection)) {
            // 顶部可折叠头部（滚动上推时收起）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentHeaderHeightDp)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                if (currentHeaderHeightDp > 0.dp) {
                    Text(
                        text = pageLabelFor(pagerState.currentPage),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // 悬停的 Tab 栏（始终固定在顶部下方）
            TabBarWithAnimation(
                tabs = tabs,
                selectedTab = pagerState.currentPage,
                onTabSelected = { index ->
                    coroutineScope.launch { pagerState.animateScrollToPage(index) }
                }
            )

            // 下方内容区域（与头部联动的垂直滚动 + 横向分页）
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
            ) { page ->
                val pageState = pageStates[page]
                val listState = rememberSaveable(page, saver = LazyListState.Saver) { LazyListState() }
                LaunchedEffect(listState) { pageListStates[page] = listState }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pageState.items) { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .background(Color.White, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item,
                                fontSize = 16.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }

                    // 底部加载更多提示
                    item(key = "loadMoreFooter") {
                        when {
                            pageState.isLoadingMore -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("加载中…", color = Color.Gray) }
                            }
                            !pageState.hasMore -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("没有更多了", color = Color.Gray) }
                            }
                        }
                    }
                }

                // 触底自动加载更多（最多三页）
                LaunchedEffect(listState, pageState.isLoadingMore, pageState.hasMore, pageState.page) {
                    snapshotFlow {
                        val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                        val totalCount = listState.layoutInfo.totalItemsCount
                        Pair(lastVisibleIndex, totalCount)
                    }
                        .map { (last, total) -> total > 0 && last >= total - 3 }
                        .distinctUntilChanged()
                        .collectLatest { shouldLoad ->
                            if (shouldLoad && !pageState.isLoadingMore && pageState.hasMore) {
                                pageState.isLoadingMore = true
                                coroutineScope.launch {
                                    delay(800)
                                    val nextPage = pageState.page + 1
                                    if (nextPage <= 3) {
                                        val more = generatePageItems(pageLabelFor(page), nextPage)
                                        pageState.items = pageState.items + more
                                        pageState.page = nextPage
                                        if (nextPage == 3) pageState.hasMore = false
                                    } else {
                                        pageState.hasMore = false
                                    }
                                    pageState.isLoadingMore = false
                                }
                            }
                        }
                }
            }
        }
    }
}

@Composable
fun TabBarWithAnimation(
    tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.1f else 1f,
                    label = "scale"
                )

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale
                        )
                        .clickable {
                            onTabSelected(index)
                        },
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 8.dp else 2.dp
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (index) {
                                0 -> Icons.Default.Home
                                1 -> Icons.Default.Email
                                2 -> Icons.Default.Search
                                else -> Icons.Default.Person
                            },
                            contentDescription = null,
                            tint = if (isSelected) Color.White else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = title,
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

// 使用示例
@Composable
fun AdvancedTabScreen() {
    AdvancedSwipeableTabLayout()
}