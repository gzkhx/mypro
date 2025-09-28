package com.gzk.mypro.presentation.ui.screen.mediaviewer

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlin.math.roundToLong
import coil.compose.AsyncImage
import com.google.accompanist.pager.*
import kotlinx.coroutines.delay
import me.saket.telephoto.zoomable.coil.ZoomableAsyncImage
import me.saket.telephoto.zoomable.rememberZoomableImageState
import androidx.media3.common.MediaItem as ExoPlayerMediaItem

sealed interface Media {
    data class Image(val url: String, val title: String? = null): Media
    data class Video(val url: String, val title: String? = null, val thumbnail: String? = null): Media
}

// 全局图片状态管理，保存所有图片的尺寸信息
private val imageStatesCache = mutableMapOf<String, ImageLoadState>()

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPagerApi::class)
@Composable
fun MediaViewerScreen(
    items: List<Media>,
    startIndex: Int = 0,
    onBackPressed: () -> Unit = {},
    onShare: ((Media) -> Unit)? = null,
    onDownload: ((Media) -> Unit)? = null
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = startIndex)

    // 创建本地状态管理
    val imageStates = remember { mutableStateMapOf<String, ImageLoadState>() }

    // 状态管理
    var isControlsVisible by remember { mutableStateOf(true) }
    val controlsAlpha by animateFloatAsState(
        targetValue = if (isControlsVisible) 1f else 0f,
        animationSpec = spring(),
        label = "controlsAlpha"
    )

    // 设置沉浸式状态栏（与SplashScreen配置一致）
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.let {
            val window = it.window
            // 使用与MainActivity相同的配置
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
        onDispose {
            // 可选：退出时恢复
        }
    }

    // 自动隐藏控制栏
    LaunchedEffect(isControlsVisible) {
        if (isControlsVisible) {
            delay(3000) // 3秒后自动隐藏
            isControlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 媒体内容 - 使用 HorizontalPager
        HorizontalPager(
            count = items.size,
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (val item = items[page]) {
                is Media.Image -> {
                    ComposeImageViewer(
                        imageUrl = item.url,
                        isCurrentPage = pagerState.currentPage == page,
                        onTap = { isControlsVisible = !isControlsVisible },
                        imageStates = imageStates
                    )
                }
                is Media.Video -> {
                    ComposeVideoViewer(
                        videoUrl = item.url,
                        thumbnailUrl = item.thumbnail,
                        isCurrentPage = pagerState.currentPage == page,
                        onTap = { isControlsVisible = !isControlsVisible }
                    )
                }
            }
        }

        // 顶部控制栏
        TopBar(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(controlsAlpha),
            currentIndex = pagerState.currentPage,
            totalCount = items.size,
            currentItem = items.getOrNull(pagerState.currentPage),
            onBackPressed = onBackPressed,
            onShare = onShare,
            onDownload = onDownload
        )

        // 底部指示器（如果有多个媒体）
        if (items.size > 1) {
            HorizontalPagerIndicator(
                pagerState = pagerState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .alpha(controlsAlpha),
                activeColor = Color.White,
                inactiveColor = Color.White.copy(alpha = 0.4f),
                indicatorWidth = 8.dp,
                indicatorHeight = 8.dp,
                spacing = 8.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    modifier: Modifier = Modifier,
    currentIndex: Int,
    totalCount: Int,
    currentItem: Media?,
    onBackPressed: () -> Unit,
    onShare: ((Media) -> Unit)?,
    onDownload: ((Media) -> Unit)?
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(
                    text = currentItem?.let {
                        when (it) {
                            is Media.Image -> it.title ?: "图片"
                            is Media.Video -> it.title ?: "视频"
                        }
                    } ?: "媒体",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                if (totalCount > 1) {
                    Text(
                        text = "${currentIndex + 1}/$totalCount",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackPressed) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = Color.White
                )
            }
        },
        actions = {
            if (onShare != null && currentItem != null) {
                IconButton(onClick = { onShare(currentItem) }) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "分享",
                        tint = Color.White
                    )
                }
            }
            if (onDownload != null && currentItem != null) {
                IconButton(onClick = { onDownload(currentItem) }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "下载",
                        tint = Color.White
                    )
                }
            }
            IconButton(onClick = { /* 更多选项 */ }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "更多",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black.copy(alpha = 0.5f)
        )
    )
}

/**
 * Compose 图片查看器组件
 */
@Composable
fun ComposeImageViewer(
    imageUrl: String,
    isCurrentPage: Boolean,
    onTap: () -> Unit,
    imageStates: MutableMap<String, ImageLoadState>
) {
    val context = LocalContext.current

    // 使用稳定的 key 来确保 ZoomableState 不会被意外重置
    // 注意：当前版本的 telephoto 库使用默认缩放配置
    val zoomableState = rememberZoomableImageState()

    // 从全局缓存中获取或创建图片状态
    val imageState = imageStates.getOrPut(imageUrl) {
        imageStatesCache.getOrDefault(imageUrl, ImageLoadState())
    }
    var isLongImage by remember(imageUrl) { mutableStateOf(imageState.isLongImage) }
    var sizeDetected by remember(imageUrl) { mutableStateOf(imageState.sizeDetected) }

    // 只在真正需要时重新检测尺寸
    LaunchedEffect(imageUrl, isCurrentPage) {
        // 如果已经检测过，不重复检测
        if (sizeDetected) {
            android.util.Log.d("MediaViewer", "Already detected: $imageUrl, isLongImage=$isLongImage, currentPage=$isCurrentPage")
            return@LaunchedEffect
        }

        android.util.Log.d("MediaViewer", "Detecting image size for: $imageUrl, currentPage=$isCurrentPage")

        // 在后台检测图片尺寸
        try {
            val imageLoader = coil.ImageLoader(context)
            val request = coil.request.ImageRequest.Builder(context)
                .data(imageUrl)  // 使用原始URL，不做转换
                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                .build()

            val result = imageLoader.execute(request)
            if (result is coil.request.SuccessResult) {
                val drawable = result.drawable
                val imageWidth = drawable.intrinsicWidth
                val imageHeight = drawable.intrinsicHeight

                android.util.Log.d("MediaViewer", "Image dimensions: ${imageWidth}x${imageHeight}")

                if (imageWidth > 0 && imageHeight > 0) {
                    val screenWidth = context.resources.displayMetrics.widthPixels
                    val screenHeight = context.resources.displayMetrics.heightPixels

                    // 计算图片按宽度填满时的高度
                    val scaledHeight = (imageHeight.toFloat() / imageWidth.toFloat()) * screenWidth

                    // 简化的长图判断逻辑：只判断占满宽度时高度是否大于屏幕高度
                    isLongImage = scaledHeight > screenHeight

                    android.util.Log.d("MediaViewer",
                        "Screen: ${screenWidth}x${screenHeight}, " +
                                "Original: ${imageWidth}x${imageHeight}, " +
                                "Scaled height: $scaledHeight, " +
                                "Is long image: $isLongImage")

                    sizeDetected = true

                    // 更新全局缓存和本地状态
                    val newState = ImageLoadState(
                        isLongImage = isLongImage,
                        sizeDetected = true,
                        isLoading = false
                    )
                    imageStates[imageUrl] = newState
                    imageStatesCache[imageUrl] = newState
                } else {
                    android.util.Log.w("MediaViewer", "Invalid image dimensions")
                    sizeDetected = true
                }
            } else {
                android.util.Log.w("MediaViewer", "Failed to load image for size detection")
                sizeDetected = true
            }
        } catch (e: Exception) {
            android.util.Log.e("MediaViewer", "Error detecting image size", e)
            // 检测失败，使用默认值
            sizeDetected = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = if (sizeDetected && isLongImage) {
            Alignment.TopCenter
        } else {
            Alignment.Center
        }
    ) {
        // 只有在尺寸检测完成后才显示图片，避免闪烁
        if (sizeDetected) {
            // 使用原始URL加载图片
            ZoomableAsyncImage(
                model = coil.request.ImageRequest.Builder(context)
                    .data(imageUrl)  // 使用原始URL
                    .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                    .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                    .crossfade(300) // 淡入效果
                    .size(coil.size.Size.ORIGINAL) // 确保加载原始尺寸
                    .build(),
                contentDescription = null,
                state = zoomableState,
                contentScale = if (isLongImage) {
                    ContentScale.FillWidth  // 长图：填满宽度
                } else {
                    ContentScale.Fit  // 普通图：适应屏幕
                },
                alignment = if (isLongImage) {
                    Alignment.TopCenter  // 长图：顶部对齐
                } else {
                    Alignment.Center  // 普通图：居中
                },
                modifier = Modifier.fillMaxSize(),
                onClick = { onTap() }
            )
        } else {
            // 尺寸检测中，显示加载指示器
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

// 数据类来管理图片加载状态
data class ImageLoadState(
    val isLongImage: Boolean = false,
    val sizeDetected: Boolean = false,
    val isLoading: Boolean = true
)

/**
 * Compose 视频查看器组件
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun ComposeVideoViewer(
    videoUrl: String,
    thumbnailUrl: String?,
    isCurrentPage: Boolean,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var isControlsVisible by remember { mutableStateOf(true) }
    var hasStartedPlaying by remember { mutableStateOf(false) }
    var isVideoReady by remember { mutableStateOf(false) }
    
    // 使用稳定的 ExoPlayer 实例，避免页面切换时重新创建
    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = ExoPlayerMediaItem.fromUri(videoUrl)
            setMediaItem(mediaItem)
            // 使用 SCALE_TO_FIT 模式保持视频宽高比，避免变形
            videoScalingMode = androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_READY -> {
                            duration = this@apply.duration
                            isVideoReady = true
                            android.util.Log.d("VideoViewer", "Video ready for: $videoUrl")
                        }
                        Player.STATE_IDLE -> {
                            isVideoReady = false
                        }
                    }
                }

                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                    if (playing) {
                        hasStartedPlaying = true
                    }
                }
                
                override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                    android.util.Log.d("VideoViewer", "Video size changed: ${videoSize.width}x${videoSize.height} for $videoUrl")
                    // 视频尺寸变化时，确保播放器配置正确
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        isVideoReady = true
                    }
                }
            })
            
            prepare()
            playWhenReady = false
        }
    }

    // 更新播放进度
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = exoPlayer.currentPosition
            kotlinx.coroutines.delay(100) // 每100ms更新一次
        }
    }

    // 页面切换时的处理 - 关键：保持播放器状态但暂停播放
    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            // 切换到其他页面时只暂停播放，不释放播放器
            exoPlayer.pause()
            isPlaying = false
            android.util.Log.d("VideoViewer", "Page switched away, pausing: $videoUrl")
        } else {
            // 切换回来时，确保视频状态正确
            android.util.Log.d("VideoViewer", "Page switched back to: $videoUrl, ready: $isVideoReady")
            // 如果视频还没准备好，重新准备
            if (!isVideoReady) {
                exoPlayer.prepare()
            }
        }
    }

    // 自动隐藏控制栏
    LaunchedEffect(isControlsVisible, isPlaying) {
        if (isControlsVisible && isPlaying) {
            kotlinx.coroutines.delay(3000)
            isControlsVisible = false
        }
    }

    // 清理资源
    DisposableEffect(videoUrl) {
        onDispose {
            // 立即停止播放并释放资源
            android.util.Log.d("VideoViewer", "Disposing video player: $videoUrl")
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // 设置黑色背景避免闪烁
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onTap()
                isControlsVisible = !isControlsVisible
            },
        contentAlignment = Alignment.Center
    ) {
        // 视频播放器 - 使用正确的宽高比设置
        AndroidView(
            factory = { ctx ->
                android.util.Log.d("VideoViewer", "Creating PlayerView for: $videoUrl")
                PlayerView(ctx).apply {
                    // 初始化时不设置播放器，避免竞争条件
                    useController = false
                    setBackgroundColor(android.graphics.Color.BLACK)
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    // 设置正确的缩放模式，保持视频原始宽高比
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                    // 确保视频表面视图正确配置
                    setKeepContentOnPlayerReset(true)
                    // 避免视频缩放问题
                    setUseArtwork(false)
                    setDefaultArtwork(null)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { playerView ->
                // 始终重新设置播放器和配置，确保页面切换后配置正确
                android.util.Log.d("VideoViewer", "PlayerView update - setting player and config for: $videoUrl, isCurrentPage: $isCurrentPage")
                
                // 重新绑定播放器
                playerView.player = exoPlayer
                
                // 强制重新设置缩放模式
                playerView.resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                
                // 如果是当前页面且视频已准备好，确保播放器视图正确渲染
                if (isCurrentPage && isVideoReady) {
                    // 强制刷新视频视图
                    playerView.requestLayout()
                    playerView.invalidate()
                    android.util.Log.d("VideoViewer", "Force refresh video view for: $videoUrl")
                }
            }
        )

        // 缩略图显示（只在未开始播放时显示）
        if (!hasStartedPlaying && thumbnailUrl != null) {
            AsyncImage(
                model = coil.request.ImageRequest.Builder(context)
                    .data(thumbnailUrl)
                    .crossfade(300)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 中央播放按钮
        if (!isPlaying && isControlsVisible) {
            IconButton(
                onClick = {
                    exoPlayer.play()
                    hasStartedPlaying = true
                },
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        Color.Black.copy(alpha = 0.5f),
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "播放",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        // 底部控制栏
        if (isControlsVisible) {
            VideoControls(
                modifier = Modifier.align(Alignment.BottomCenter),
                isPlaying = isPlaying,
                currentPosition = currentPosition,
                duration = duration,
                onPlayPauseClick = {
                    if (isPlaying) {
                        exoPlayer.pause()
                    } else {
                        exoPlayer.play()
                        hasStartedPlaying = true
                    }
                },
                onSeek = { position ->
                    exoPlayer.seekTo(position)
                    currentPosition = position
                }
            )
        }
    }
}

/**
 * 视频控制栏组件
 */
@Composable
fun VideoControls(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onSeek: (Long) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.7f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 进度条
        val progress = if (duration > 0) {
            (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        } else 0f

        Slider(
            value = progress,
            onValueChange = { newProgress ->
                val newPosition = (newProgress * duration).roundToLong()
                onSeek(newPosition)
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // 控制按钮和时间显示
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 播放/暂停按钮
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        CircleShape
                    )
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Star else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "暂停" else "播放",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 时间显示
            Text(
                text = "${formatTime(currentPosition)} / ${formatTime(duration)}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * 格式化时间显示
 */
fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
