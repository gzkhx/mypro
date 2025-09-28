package com.gzk.mypro.presentation.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefreshIndicatorTransform
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.pullToRefreshIndicator
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xff00ff00))
    ) {
        // 使用下拉刷新列表
        ProfileRefreshList()
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun ProfileRefreshList() {
    // 当前是否正在刷新
    var refreshing by remember { mutableStateOf(false) }
    // 是否正在加载更多
    var loadingMore by remember { mutableStateOf(false) }
    // 是否已加载完所有数据
    var allDataLoaded by remember { mutableStateOf(false) }
    // 当前页码
    var currentPage by remember { mutableStateOf(1) }

    val scope = rememberCoroutineScope()
    val listItems = remember { mutableStateListOf<String>() }
    val lazyListState = rememberLazyListState()

    // 下拉刷新状态
    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = {
            refreshing = true
            scope.launch {
                delay(2000) // 模拟网络请求
                listItems.clear()
                loadProfileData(1, listItems)
                currentPage = 1
                allDataLoaded = false
                refreshing = false
            }
        }
    )

    // 检测是否滚动到底部
    val endOfListReached by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val totalItemsCount = layoutInfo.totalItemsCount
            val visibleItemsInfo = layoutInfo.visibleItemsInfo

            if (visibleItemsInfo.isEmpty() || totalItemsCount == 0) {
                false
            } else {
                val lastVisibleItem = visibleItemsInfo.last()
                val lastIndex = lastVisibleItem.index
                lastIndex >= totalItemsCount - 1
            }
        }
    }

    // 首次加载数据
    LaunchedEffect(Unit) {
        loadProfileData(1, listItems)
        currentPage = 1
    }

    // 滚动到底部时加载更多
    LaunchedEffect(endOfListReached) {
        if (endOfListReached && !loadingMore && !allDataLoaded) {
            loadingMore = true
            currentPage += 1
            loadProfileData(currentPage, listItems)
            loadingMore = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState
        ) {
            items(listItems) { item ->
                ListItem(
                    headlineContent = { Text(item) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.White)
                )
            }

            // 底部加载指示器
            if (loadingMore) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("加载中...")
                    }
                }
            } else if (allDataLoaded && listItems.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("已加载全部数据")
                    }
                }
            }
        }

        // 下拉刷新指示器
        PullRefreshIndicator(
            refreshing = refreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopStart)
        )
    }
}

/**
 * 模拟加载分页数据
 */
suspend fun loadProfileData(page: Int, listItems: MutableList<String>) {
    delay(1000) // 模拟网络延迟

    // 生成示例数据
    val newData = (1..10).map { "Profile Page $page Item $it" }

    // 如果是第一页，先清空数据
    if (page == 1) {
        listItems.clear()
    }

    listItems.addAll(newData)

    // 模拟只有5页数据
    if (page >= 5) {
        // 在实际应用中，这里应该根据API返回判断是否还有更多数据
    }
}