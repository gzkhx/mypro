# 如何从上一页传入图片 URL 列表到 MediaViewerScreen

## 方法1：通过 ViewModel 或状态管理

最推荐的方式是使用 ViewModel 或全局状态管理：

### 1. 创建一个 ViewModel 来管理媒体列表

```kotlin
// MediaViewerViewModel.kt
@HiltViewModel
class MediaViewerViewModel @Inject constructor() : ViewModel() {
    private val _mediaList = mutableStateOf<List<Media>>(emptyList())
    val mediaList: State<List<Media>> = _mediaList
    
    private val _startIndex = mutableStateOf(0)
    val startIndex: State<Int> = _startIndex
    
    fun setMediaList(items: List<Media>, startIndex: Int = 0) {
        _mediaList.value = items
        _startIndex.value = startIndex
    }
}
```

### 2. 在上一页设置数据

```kotlin
// 在列表页面
@Composable
fun GalleryScreen(
    navController: NavHostController,
    viewModel: MediaViewerViewModel = hiltViewModel()
) {
    // 你的图片列表
    val imageUrls = listOf(
        "https://example.com/image1.jpg",
        "https://example.com/image2.jpg",
        "https://example.com/image3.jpg"
    )
    
    LazyColumn {
        itemsIndexed(imageUrls) { index, url ->
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable {
                        // 点击图片时设置数据并导航
                        val mediaList = imageUrls.map { 
                            Media.Image(url = it, title = "图片")
                        }
                        viewModel.setMediaList(mediaList, startIndex = index)
                        navController.navigate(Screen.MediaViewer.route)
                    }
            )
        }
    }
}
```

### 3. 在 NavGraph 中使用 ViewModel 数据

```kotlin
// 修改 Navgraph.kt
composable(route = Screen.MediaViewer.route) {
    val mediaViewerViewModel: MediaViewerViewModel = hiltViewModel()
    val mediaList by mediaViewerViewModel.mediaList
    val startIndex by mediaViewerViewModel.startIndex
    
    if (mediaList.isNotEmpty()) {
        MediaViewerScreen(
            items = mediaList,
            startIndex = startIndex,
            onBackPressed = { 
                navController.popBackStack() 
            }
        )
    }
}
```

## 方法2：通过 Navigation Arguments 传递 JSON

```kotlin
// 1. 修改 Screen.kt
object MediaViewer: Screen("mediaViewer/{mediaListJson}/{startIndex}") {
    fun createRoute(mediaList: List<Media>, startIndex: Int = 0): String {
        val json = Gson().toJson(mediaList)
        val encodedJson = URLEncoder.encode(json, "UTF-8")
        return "mediaViewer/$encodedJson/$startIndex"
    }
}

// 2. 修改 Navgraph.kt
composable(
    route = Screen.MediaViewer.route,
    arguments = listOf(
        navArgument("mediaListJson") { type = NavType.StringType },
        navArgument("startIndex") { type = NavType.IntType }
    )
) { backStackEntry ->
    val mediaListJson = backStackEntry.arguments?.getString("mediaListJson") ?: ""
    val startIndex = backStackEntry.arguments?.getInt("startIndex") ?: 0
    
    val mediaList = try {
        Gson().fromJson(mediaListJson, Array<Media>::class.java).toList()
    } catch (e: Exception) {
        emptyList<Media>()
    }
    
    MediaViewerScreen(
        items = mediaList,
        startIndex = startIndex,
        onBackPressed = { navController.popBackStack() }
    )
}

// 3. 从其他页面导航
navController.navigate(
    Screen.MediaViewer.createRoute(
        mediaList = listOf(
            Media.Image("https://example.com/image1.jpg", "图片1"),
            Media.Image("https://example.com/image2.jpg", "图片2")
        ),
        startIndex = 0
    )
)
```

## 方法3：使用简单的对象传递

```kotlin
// 创建一个单例来临时存储数据
object MediaDataHolder {
    var mediaList: List<Media> = emptyList()
    var startIndex: Int = 0
    
    fun setData(items: List<Media>, index: Int = 0) {
        mediaList = items
        startIndex = index
    }
    
    fun clearData() {
        mediaList = emptyList()
        startIndex = 0
    }
}

// 在上一页设置数据
MediaDataHolder.setData(
    items = listOf(
        Media.Image("url1", "title1"),
        Media.Image("url2", "title2")
    ),
    index = selectedIndex
)
navController.navigate(Screen.MediaViewer.route)

// 在 Navgraph 中使用
MediaViewerScreen(
    items = MediaDataHolder.mediaList,
    startIndex = MediaDataHolder.startIndex,
    onBackPressed = { 
        MediaDataHolder.clearData()
        navController.popBackStack() 
    }
)
```

## 实际使用示例

```kotlin
// 在任何页面中调用 MediaViewerScreen
@Composable
fun MyGalleryPage(navController: NavHostController) {
    val imageUrls = remember {
        listOf(
            "https://picsum.photos/800/600?random=1",
            "https://picsum.photos/800/600?random=2", 
            "https://picsum.photos/800/600?random=3"
        )
    }
    
    Button(
        onClick = {
            // 创建 Media 列表
            val mediaList = imageUrls.mapIndexed { index, url ->
                Media.Image(
                    url = url,
                    title = "图片 ${index + 1}"
                )
            }
            
            // 使用 ViewModel 方式（推荐）
            viewModel.setMediaList(mediaList, startIndex = 1) // 从第2张开始
            navController.navigate(Screen.MediaViewer.route)
        }
    ) {
        Text("查看图片库")
    }
}
```

## 推荐方案

我推荐使用 **方法1（ViewModel）**，因为：
- ✅ 不受 URL 长度限制
- ✅ 类型安全
- ✅ 支持复杂数据结构
- ✅ 符合 MVVM 架构
- ✅ 生命周期管理更好
