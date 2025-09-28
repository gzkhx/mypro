// 基于最新 Telephoto 库的改进实现
package com.gzk.mypro.presentation.ui.screen.mediaviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import me.saket.telephoto.zoomable.coil.ZoomableAsyncImage
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.ZoomSpec

/**
 * 改进的图片查看器组件
 * 基于最新 Telephoto 库实现
 */
@Composable
fun ImprovedImageViewer(
    imageUrl: String,
    isCurrentPage: Boolean,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    
    // 使用最新的 Telephoto API
    val zoomableState = rememberZoomableState(
        zoomSpec = ZoomSpec(
            maxScale = 8f,          // 最大缩放8倍
            minScale = 1f,          // 最小缩放1倍  
            doubleTapScale = 3f     // 双击缩放到3倍
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        ZoomableAsyncImage(
            model = imageUrl,
            contentDescription = null,
            state = zoomableState,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            onClick = { onTap() },
            // 新版本支持的功能
            onLongClick = { 
                // 长按重置缩放
                zoomableState.resetZoom()
            }
        )
    }
}

/**
 * 改进的视频查看器
 */
@Composable
fun ImprovedVideoViewer(
    videoUrl: String,
    thumbnailUrl: String?,
    isCurrentPage: Boolean,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var isControlsVisible by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // 缩略图背景
        if (thumbnailUrl != null) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // 播放按钮
        if (!isPlaying && isControlsVisible) {
            IconButton(
                onClick = { isPlaying = true },
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Color.Black.copy(alpha = 0.6f),
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "播放",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

/**
 * 改进的顶部控制栏
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImprovedTopBar(
    modifier: Modifier = Modifier,
    currentIndex: Int,
    totalCount: Int,
    currentItem: Media?,
    onBackPressed: () -> Unit,
    onShare: ((Media) -> Unit)? = null,
    onDownload: ((Media) -> Unit)? = null,
    onFavorite: ((Media) -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(
                    text = when (currentItem) {
                        is Media.Image -> currentItem.title ?: "图片"
                        is Media.Video -> currentItem.title ?: "视频"
                        null -> "媒体"
                    },
                    color = Color.White
                )
                if (totalCount > 1) {
                    Text(
                        text = "${currentIndex + 1}/$totalCount",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall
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
            // 收藏按钮
            if (onFavorite != null && currentItem != null) {
                IconButton(onClick = { onFavorite(currentItem) }) {
                    Icon(
                        Icons.Default.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = Color.White
                    )
                }
            }
            
            // 分享按钮
            if (onShare != null && currentItem != null) {
                IconButton(onClick = { onShare(currentItem) }) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "分享",
                        tint = Color.White
                    )
                }
            }
            
            // 下载按钮
            if (onDownload != null && currentItem != null) {
                IconButton(onClick = { onDownload(currentItem) }) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "下载",
                        tint = Color.White
                    )
                }
            }
            
            // 更多选项
            IconButton(onClick = { /* 更多选项 */ }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "更多",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black.copy(alpha = 0.6f)
        )
    )
}

/**
 * 改进建议总结：
 * 
 * 1. 升级到最新版本的 Telephoto 库 (0.12.0+)
 * 2. 使用 ZoomSpec 来精确控制缩放参数
 * 3. 添加长按重置缩放功能
 * 4. 优化视频播放器的生命周期管理
 * 5. 改进 UI 交互，添加收藏、下载等功能
 * 6. 使用更好的图片加载配置
 * 7. 添加加载状态和错误处理
 * 8. 支持网络状态检测和离线缓存
 * 9. 添加图片信息显示（尺寸、格式等）
 * 10. 支持图片分享到社交平台
 */
