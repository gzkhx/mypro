//package com.gzk.mypro.ui.components
//
//import androidx.compose.animation.core.animateFloatAsState
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Close
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//import coil.compose.AsyncImage
//import com.google.accompanist.pager.*
//import kotlinx.coroutines.launch
//import me.saket.telephoto.zoomable.coil.ZoomableAsyncImage
//import me.saket.telephoto.zoomable.rememberZoomableImageState
//import androidx.media3.common.MediaItem as ExoPlayerMediaItem
//
///**
// * 媒体内容数据类
// */
//sealed class MediaContent {
//    data class Image(val url: String) : MediaContent()
//    data class Video(val url: String, val thumbnailUrl: String? = null) : MediaContent()
//}
//
///**
// * 媒体查看器 - 类似微信的大图浏览功能
// *
// * @param mediaItems 媒体内容列表（图片和视频）
// * @param initialIndex 初始显示的索引
// * @param onDismiss 关闭回调
// */
//@OptIn(ExperimentalPagerApi::class)
//@Composable
//fun MediaViewer(
//    mediaItems: List<MediaContent>,
//    initialIndex: Int = 0,
//    onDismiss: () -> Unit
//) {
//    val pagerState = rememberPagerState(initialPage = initialIndex)
//    val coroutineScope = rememberCoroutineScope()
//
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(Color.Black)
//    ) {
//        // 主要内容 - HorizontalPager
//        HorizontalPager(
//            count = mediaItems.size,
//            state = pagerState,
//            modifier = Modifier.fillMaxSize()
//        ) { page ->
//            when (val item = mediaItems[page]) {
//                is MediaContent.Image -> {
//                    ImageViewer(
//                        imageUrl = item.url,
//                        isCurrentPage = pagerState.currentPage == page
//                    )
//                }
//                is MediaContent.Video -> {
//                    VideoViewer(
//                        videoUrl = item.url,
//                        thumbnailUrl = item.thumbnailUrl,
//                        isCurrentPage = pagerState.currentPage == page
//                    )
//                }
//            }
//        }
//
//        // 顶部工具栏
//        TopBar(
//            currentIndex = pagerState.currentPage,
//            totalCount = mediaItems.size,
//            onClose = onDismiss,
//            modifier = Modifier.align(Alignment.TopCenter)
//        )
//
//        // 底部指示器
//        if (mediaItems.size > 1) {
//            HorizontalPagerIndicator(
//                pagerState = pagerState,
//                modifier = Modifier
//                    .align(Alignment.BottomCenter)
//                    .padding(bottom = 32.dp),
//                activeColor = Color.White,
//                inactiveColor = Color.White.copy(alpha = 0.5f),
//                indicatorWidth = 6.dp,
//                indicatorHeight = 6.dp,
//                spacing = 4.dp
//            )
//        }
//    }
//}
//
///**
// * 图片查看器组件
// */
//@Composable
//fun ImageViewer(
//    imageUrl: String,
//    isCurrentPage: Boolean
//) {
//    val zoomableState = rememberZoomableImageState()
//
//    // 当切换页面时重置缩放状态
////    LaunchedEffect(isCurrentPage) {
////        if (!isCurrentPage) {
////            zoomableState.resetZoom()
////        }
////    }
//
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        ZoomableAsyncImage(
//            model = imageUrl,
//            contentDescription = null,
//            state = zoomableState,
//            contentScale = ContentScale.Fit,
//            modifier = Modifier.fillMaxSize()
//        )
//    }
//}
//
///**
// * 视频播放器组件
// */
//@Composable
//fun VideoViewer(
//    videoUrl: String,
//    thumbnailUrl: String?,
//    isCurrentPage: Boolean
//) {
//    val context = LocalContext.current
//    var isPlaying by remember { mutableStateOf(false) }
//
//    val exoPlayer = remember {
//        ExoPlayer.Builder(context).build().apply {
//            val mediaItem = ExoPlayerMediaItem.fromUri(videoUrl)
//            setMediaItem(mediaItem)
//            prepare()
//        }
//    }
//
//    // 控制播放状态
//    LaunchedEffect(isCurrentPage) {
//        if (isCurrentPage) {
//            // 当前页面时可以播放
//            exoPlayer.playWhenReady = false // 默认不自动播放
//        } else {
//            // 切换到其他页面时暂停
//            exoPlayer.pause()
//            isPlaying = false
//        }
//    }
//
//    DisposableEffect(Unit) {
//        onDispose {
//            exoPlayer.release()
//        }
//    }
//
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        AndroidView(
//            factory = { ctx ->
//                PlayerView(ctx).apply {
//                    player = exoPlayer
//                    useController = true // 显示播放控制器
//                }
//            },
//            modifier = Modifier.fillMaxSize()
//        )
//
//        // 如果有缩略图且视频未播放，显示缩略图
//        if (thumbnailUrl != null && !isPlaying) {
//            AsyncImage(
//                model = thumbnailUrl,
//                contentDescription = null,
//                contentScale = ContentScale.Fit,
//                modifier = Modifier.fillMaxSize()
//            )
//        }
//    }
//}
//
///**
// * 顶部工具栏
// */
//@Composable
//fun TopBar(
//    currentIndex: Int,
//    totalCount: Int,
//    onClose: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Row(
//        modifier = modifier
//            .fillMaxWidth()
//            .background(Color.Black.copy(alpha = 0.5f))
//            .padding(16.dp),
//        horizontalArrangement = Arrangement.SpaceBetween,
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        // 页码指示
//        Text(
//            text = "${currentIndex + 1} / $totalCount",
//            color = Color.White,
//            style = MaterialTheme.typography.bodyLarge
//        )
//
//        // 关闭按钮
//        IconButton(
//            onClick = onClose,
//            modifier = Modifier
//                .size(32.dp)
//                .clip(CircleShape)
//                .background(Color.Black.copy(alpha = 0.3f))
//        ) {
//            Icon(
//                imageVector = Icons.Default.Close,
//                contentDescription = "关闭",
//                tint = Color.White
//            )
//        }
//    }
//}
//
///**
// * 使用示例
// */
//@Composable
//fun MediaViewerExample() {
//    var showViewer by remember { mutableStateOf(false) }
//
//    // 示例媒体列表
//    val mediaItems = remember {
//        listOf(
//            MediaContent.Image("https://example.com/image1.jpg"),
//            MediaContent.Video(
//                url = "https://vod.pipi.cn/fec9203cvodtransbj1251246104/84ec486e5285890807863862400/v.f42906.mp4",
//                thumbnailUrl = "https://example.com/video1_thumb.jpg"
//            ),
//            MediaContent.Image("https://example.com/image2.jpg"),
//            MediaContent.Video("https://example.com/video2.mp4"),
//            MediaContent.Image("https://example.com/image3.jpg")
//        )
//    }
//
//    Column(
//        modifier = Modifier.fillMaxSize(),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Button(onClick = { showViewer = true }) {
//            Text("打开媒体浏览器")
//        }
//    }
//
//    if (showViewer) {
//        MediaViewer(
//            mediaItems = mediaItems,
//            initialIndex = 0,
//            onDismiss = { showViewer = false }
//        )
//    }
//}
