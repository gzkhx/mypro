package com.gzk.mypro.presentation.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.gzk.mypro.domain.model.MessageModel
import com.gzk.mypro.domain.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MessageScreen(
    navController: NavController,
    messageViewModel: MessageViewModel = hiltViewModel()
) {


    Column (
        modifier = Modifier.fillMaxSize()
            .background(Color(0xffff0000))
    ){
//        RefreshableListExample()
        Refff(messageViewModel)
    }







}

@Composable
fun Refff(messageViewModel: MessageViewModel){

    val loadFlag by messageViewModel.loadFlag.collectAsState()
    var swState = rememberSwipeRefreshState(isRefreshing = loadFlag)
    var isRefreshing by remember { mutableStateOf(true) }
    val messageData by messageViewModel.messageModel.collectAsState()
    val nextpage by messageViewModel.nextPage.collectAsState()
    val lazyListState = rememberLazyListState()

    val endOfListReached by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val totalItemsCount = layoutInfo.totalItemsCount
            val visibleItemsInfo = layoutInfo.visibleItemsInfo

            if (visibleItemsInfo.isEmpty() || totalItemsCount == 0) {
                false
            } else {
                // 检查最后一个可见项是否接近列表末尾
                val lastVisibleItem = visibleItemsInfo.last()
                val lastIndex = lastVisibleItem.index
//                System.out.println(lastIndex.toString() + " totalItemsCount="+totalItemsCount)

                lastIndex >= totalItemsCount - 1 // 当倒数第二个项可见时触发
            }
        }
    }
    // 滚动到底部时加载更多数据
    LaunchedEffect(endOfListReached) {
//        System.out.println(endOfListReached.toString() + " "+nextpage+"  "+loadFlag)
        if (endOfListReached && nextpage == 1 && !loadFlag) {
            messageViewModel.GetMessageData(2)
        }
    }

    LaunchedEffect(Unit) {
//        System.out.println("unit===========")
        if(messageData==null){
            messageViewModel.GetMessageData(1)
        }
    }

    SwipeRefresh(
        state = swState,
        onRefresh = {
            isRefreshing = true
            messageViewModel.GetMessageData(1)
            isRefreshing = false
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState
        ){
//            messageData?.all_cities?.forEach { (letter,citys)->
//                item (letter){
//                    Text("字母"+letter)
//                }
//                items(citys) { city->
//                    Text(text = city.city_name.toString())
//                }
//            }
            messageData?.frequent_cities?.let { citys ->
                items(citys) { city ->
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ){
                        Text( text = city.city_name?:"没有城市")
                    }
                    Spacer(modifier = Modifier.fillMaxWidth()
                        .background(Color.White)
                        .height(10.dp))
                }
            }

            if(nextpage == 1){
                item {
                    Box(modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ){
                        Text(text = "加载中...")
                    }
                }
            }else{
                item {
                    Box(modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ){
                        Text(text = "已完成")
                    }
                }
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefreshableListExample() {
    // 当前是否正在刷新
    var refreshing by remember { mutableStateOf(false) }
    // 是否正在加载更多
    var loadingMore by remember { mutableStateOf(false) }
    // 是否已加载完所有数据
    var allDataLoaded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope() // 正确的CoroutineScope

    // 创建 SwipeRefreshState
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = refreshing)

    // 列表数据（示例）
    val listItems = remember { mutableStateListOf<String>() }

    // 初始化第一页数据
    LaunchedEffect(Unit) {
        loadPageData(1, listItems)
    }

    // 使用 SwipeRefresh 组件
    SwipeRefresh(
        state = swipeRefreshState,
        onRefresh = {
            // 刷新逻辑
            refreshing = true
            // 模拟网络请求
            scope.launch {  // 使用正确的scope
                delay(2000) // 模拟 2 秒加载
                // 清空现有数据并加载第一页
                loadPageData(1, listItems)
                // 重置加载状态
                allDataLoaded = false
                refreshing = false
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(listItems.size) { index ->
                ListItem(
                    headlineContent = { Text(listItems[index]) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }

            // 底部加载更多指示器
            if (!allDataLoaded) {
                item {
                    if (loadingMore) {
                        Text(
                            text = "加载中...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        // 当滑动到底部时触发加载更多
                        LaunchedEffect(Unit) {
                            if (listItems.isNotEmpty()) {
                                loadingMore = true
                                scope.launch {
                                    delay(2000) // 模拟 2 秒加载
                                    // 加载第二页数据
                                    loadPageData(2, listItems)
                                    loadingMore = false
                                    // 标记所有数据已加载完成
                                    allDataLoaded = true
                                }
                            }
                        }
                        // 占位符，确保能触发加载更多
                        Text(
                            text = "",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            } else {
                item {
                    Text(
                        text = "已完成",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
/**
 * 模拟加载分页数据
 * @param page 页码
 * @param listItems 数据列表
 */
suspend fun loadPageData(page: Int, listItems: MutableList<String>) {
    // 模拟网络延迟
    delay(1000)

    // 生成示例数据
    val newData = (1..10).map { "Page $page Item $it" }

    if(page==1){
        listItems.clear()
    }
    listItems.addAll(newData)

}


