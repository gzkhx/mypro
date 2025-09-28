package com.gzk.mypro.presentation.ui.screen.mediaviewer

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import coil.ImageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.accompanist.pager.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.saket.telephoto.zoomable.coil.ZoomableAsyncImage
import me.saket.telephoto.zoomable.rememberZoomableImageState
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.media3.common.MediaItem as ExoPlayerMediaItem

// 一个简化的数据结构，你也可以直接传 List<String>
data class GPT5ImageItem(
    val url: String,
    val title: String? = null
)

@OptIn(ExperimentalPagerApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MediaViewerGPT5Screen(
    items: List<Media>,
    startIndex: Int = 0
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = startIndex)

    // UI 控制可见性
    var controlsVisible by remember { mutableStateOf(true) }
    val controlsAlpha by animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = spring(),
        label = "controlsAlpha"
    )

    // 全屏沉浸
    LaunchedEffect(Unit) {
        (context as? Activity)?.let { act ->
            val window = act.window
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
        }
    }

    // 预加载相邻页，减少黑屏
    LaunchedEffect(pagerState.currentPage) {
        val loader = ImageLoader(context)
        val current = pagerState.currentPage
        val prefetchIndices = listOf(current - 1, current + 1).filter { it in items.indices }
        prefetchIndices.forEach { index ->
            when (val item = items[index]) {
                is Media.Image -> {
                    val request = ImageRequest.Builder(context)
                        .data(item.url)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                    loader.enqueue(request)
                }
                is Media.Video -> {
                    item.thumbnail?.let { thumb ->
                        val request = ImageRequest.Builder(context)
                            .data(thumb)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                        loader.enqueue(request)
                    }
                }
            }
        }
    }

    // 自动隐藏顶部栏
    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            kotlinx.coroutines.delay(3000)
            controlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            count = items.size,
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (val item = items[page]) {
                is Media.Image -> {
                    GPT5ImagePage(
                        imageUrl = item.url,
                        onTap = { controlsVisible = !controlsVisible }
                    )
                }
                is Media.Video -> {
                    GPT5VideoPage(
                        videoUrl = item.url,
                        thumbnailUrl = item.thumbnail,
                        isCurrentPage = pagerState.currentPage == page,
                        onTap = { controlsVisible = !controlsVisible }
                    )
                }
            }
        }

        // 顶部返回与索引
        TopAppBar(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(controlsAlpha),
            navigationIcon = {
//                IconButton(onClick = {}) }) {
//                    Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = Color.White)
//                }
            },
            title = {
                Text(
                    text = if (items.isNotEmpty()) "${pagerState.currentPage + 1}/${items.size}" else "",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun GPT5VideoPage(
    videoUrl: String,
    thumbnailUrl: String?,
    isCurrentPage: Boolean,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var controlsVisible by remember { mutableStateOf(true) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = ExoPlayerMediaItem.fromUri(videoUrl)
            setMediaItem(mediaItem)
            prepare()
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        duration = this@apply.duration
                    }
                }
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
            })
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = exoPlayer.currentPosition
            kotlinx.coroutines.delay(100)
        }
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            exoPlayer.pause()
            isPlaying = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onTap()
                controlsVisible = !controlsVisible
            },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (thumbnailUrl != null && (!isPlaying || currentPosition == 0L)) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (controlsVisible) {
            GPT5VideoControls(
                isPlaying = isPlaying,
                currentPosition = currentPosition,
                duration = duration,
                onPlayPause = {
                    if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                },
                onSeek = { pos ->
                    exoPlayer.seekTo(pos)
                    currentPosition = pos
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun GPT5VideoControls(
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val progress = if (duration > 0) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
        Slider(
            value = progress,
            onValueChange = { p -> onSeek((p * duration).toLong()) },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%02d:%02d / %02d:%02d",
                    (currentPosition/1000)/60, (currentPosition/1000)%60,
                    (duration/1000)/60, (duration/1000)%60
                ),
                color = Color.White,
                fontSize = 14.sp
            )
            Button(onClick = onPlayPause, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f))) {
                Text(if (isPlaying) "暂停" else "播放", color = Color.White)
            }
        }
    }
}

private data class ImageDetectState(
    val isLongImage: Boolean = false,
    val sizeDetected: Boolean = false,
    val isLoading: Boolean = true
)

@Composable
private fun GPT5ImagePage(
    imageUrl: String,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    val zoomableState = rememberZoomableImageState()

    // 稳定的 key 和状态，避免返回第一页时重复黑屏
    val imageKey = remember(imageUrl) { imageUrl }
    val stateHolder = remember(imageKey) { mutableStateOf(ImageDetectState()) }
    val state = stateHolder.value

    // 检测图片尺寸（仅首次）
    LaunchedEffect(imageKey) {
        if (stateHolder.value.sizeDetected) return@LaunchedEffect
        stateHolder.value = stateHolder.value.copy(isLoading = true, sizeDetected = false)

        try {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()

            val result = withContext(Dispatchers.IO) { loader.execute(request) }
            if (result is SuccessResult) {
                val dw = result.drawable.intrinsicWidth
                val dh = result.drawable.intrinsicHeight
                if (dw > 0 && dh > 0) {
                    val screenW = context.resources.displayMetrics.widthPixels
                    val screenH = context.resources.displayMetrics.heightPixels
                    val scaledH = (dh.toFloat() / dw.toFloat()) * screenW
                    val longImg = scaledH > screenH * 0.9f
                    stateHolder.value = stateHolder.value.copy(
                        isLongImage = longImg,
                        sizeDetected = true,
                        isLoading = false
                    )
                } else {
                    stateHolder.value = stateHolder.value.copy(sizeDetected = true, isLoading = false)
                }
            } else {
                stateHolder.value = stateHolder.value.copy(sizeDetected = true, isLoading = false)
            }
        } catch (_: Exception) {
            stateHolder.value = stateHolder.value.copy(sizeDetected = true, isLoading = false)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onTap() },
        contentAlignment = if (state.sizeDetected && state.isLongImage) Alignment.TopCenter else Alignment.Center
    ) {
        ZoomableAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(200)
                .build(),
            contentDescription = null,
            state = zoomableState,
            contentScale = if (state.sizeDetected && state.isLongImage) ContentScale.FillWidth else ContentScale.Fit,
            alignment = if (state.sizeDetected && state.isLongImage) Alignment.TopCenter else Alignment.Center,
            modifier = Modifier.fillMaxSize(),
            onClick = { onTap() }
        )

        if (state.isLoading && !state.sizeDetected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
            }
        }
    }
}

