package com.gzk.mypro.presentation.ui.screen.home

import android.R.attr.onClick
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gzk.mypro.presentation.navigation.Screen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.gzk.mypro.presentation.ui.theme.Surface
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon

@Composable
fun HomeScreen (
    navController: NavController
){

    var isPopopVisibility by remember { mutableStateOf(false) }
    var mLayoutCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    var showDialog by remember { mutableStateOf(false) }

    // 创建一个 CoroutineScope 来管理延迟任务
    val scope = rememberCoroutineScope()
    // 用于存储延迟点击任务的 Job
    var pendingClickJob by remember { mutableStateOf<Job?>(null) }

//    var pressed by remember { mutableStateOf(false) }
//    val myTransition = updateTransition(targetState = pressed, label = "点击效果测试")

//    val scaleAnim by myTransition.animateFloat(
//        myTransition.animateFloat {
//                transitionSpec -> {
//            if(false isTransitioningTo true){
//                tween(durationMillis = 300, easing = LinearEasing)
//            }else{
//                tween(durationMillis = 300, easing = LinearEasing)
//            }
//        },lab
//
//    ) {
//
//    }
    // 使用 transition.animateFloat 来为 scaleX 和 scaleY 创建动画
//    val scale by myTransition.animateFloat(
//        transitionSpec = {
//            if (false isTransitioningTo true) {
//                tween(durationMillis = 300, easing = LinearEasing)
//            } else {
//                tween(durationMillis = 300, easing = FastOutSlowInEasing)
//            }
//        }, label = "ScaleAnimation"
//    ) { pressed ->
//        if (pressed) 1.2f else 1f // 当按钮被按下时放大到1.2倍，松开时恢复原样
//    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "mptoken="
        )
        Text(
            text = "uid="
        )
        Text(
            text = "你好",
            modifier = Modifier
                .size(200.dp, 200.dp)
                .background(Color.Red)
                .clickable(
                    onClick = {
                        navController.navigate(Screen.Login.route)
                    }
                )
        )
        
        // AI聊天入口按钮
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                navController.navigate(Screen.AiChat.route)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.SmartToy,
                    contentDescription = "AI聊天",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI智能聊天")
            }
        }
        
        Spacer(modifier = Modifier.height(50.dp))
//        SubcomposeAsyncImage(
//            model = ImageRequest.Builder(LocalContext.current)
//                .data(avatarUrl)
//                .crossfade(true)
//                .memoryCachePolicy(CachePolicy.ENABLED)
//                .diskCachePolicy(CachePolicy.ENABLED)
//                .build(),
//            contentDescription = "用户头像",
//            contentScale = ContentScale.Crop,
//            modifier = Modifier.fillMaxSize(),
//            loading = {
//                // 加载中显示默认头像
//                defaultAvatar()
//            },
//            error = {
//                // 加载失败时显示相同的默认头像
//                defaultAvatar()
//            }
//        )
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("https://i-blog.csdnimg.cn/direct/e9d1f55929574cdb920cda6d6feed5dc.png#pic_center")
                .crossfade(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),
            contentDescription = "头像",
            modifier = Modifier.clickable(
                onClick = {
                    // 跳转演示：进入媒体查看页
                    navController.navigate(Screen.MediaViewer.route)
                }
            )
        )

        if(showDialog){
//            ImmersiveDialog(onDismiss = {showDialog = !showDialog})
//            AlertDialog(
//                onDismissRequest = {
//
//                }, confirmButton = {
//
//                }
//            )
            Dialog(
                onDismissRequest = {}
            ){
                Column (
                    modifier = Modifier.fillMaxWidth(0.5f)
                ){
                    Text("你好")
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Show Popup",
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color.LightGray)
                    .clickable(
                        onClick = {
                            System.out.println("onClick")
                            isPopopVisibility = !isPopopVisibility
                            // 取消任何已有的延迟点击任务
//                            pendingClickJob?.cancel()
//                            if (!isPopopVisibility) {
//                                pendingClickJob = scope.launch {
//                                    // 延迟一个很短的时间（例如 100ms）
//                                    // 这个时间窗口足够让外部点击关闭 Popup 的 onDismissRequest 完成
//                                    delay(100)
//                                    // 只有当任务没有被取消（即没有发生外部点击关闭）且 Popup 仍然隐藏时，才显示
//                                    if (!isPopopVisibility) {
//                                        System.out.println("111  isPopopVisibility=$isPopopVisibility")
//                                        isPopopVisibility = true
//                                        System.out.println("222  isPopopVisibility=$isPopopVisibility")
//                                    }
//                                    // 无论成功与否，清理 Job
//                                    pendingClickJob = null
//                                }
//                            } else {
//                                // 如果 Popup 已经显示，直接关闭（或者也可以选择不处理）
//                                // isPopopVisibility = false
//                                // pendingClickJob = null
//                            }
                        }
                    )
                    .onGloballyPositioned { coordinates ->
                        mLayoutCoordinates = coordinates
                    }
            )

            if (mLayoutCoordinates != null && isPopopVisibility) {
                val coordinates = mLayoutCoordinates!!

                Popup(
                    onDismissRequest = {
                        System.out.println("onDismissRequest")
                        isPopopVisibility = false
                        // 当 Popup 因外部点击关闭时，取消任何待处理的“显示”任务
//                        pendingClickJob?.cancel()
//                        pendingClickJob = null
                                       },
                    properties = PopupProperties(
//                        dismissOnClickOutside = false
                        focusable = true
                    ),
                    popupPositionProvider = object:PopupPositionProvider{
                        override fun calculatePosition(
                            anchorBounds: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize
                        ): IntOffset {
                            return if (coordinates.isAttached) {
                                val rect = coordinates.boundsInWindow()
                                IntOffset(rect.left.toInt(), rect.bottom.toInt())
                            } else {
                                // 如果元素不在界面上，返回一个默认位置，比如屏幕左上角
                                IntOffset(0, 0)
                            }
//                            val rect = coordinates.boundsInWindow()
//                            return IntOffset(rect.left.toInt(),rect.bottom.toInt())
                        }
                    },
//                    popupPositionProvider = object : PopupPositionProvider {
//                        override fun calculatePosition(
//                            anchorBounds: IntRect,
//                            windowSize: IntSize,
//                            layoutDirection: LayoutDirection,
//                            popupContentSize: IntSize
//                        ): IntOffset {
//                            // 获取锚点的边界
//                            val rect = coordinates.boundsInWindow()
//                            // 计算 Popup 应该出现的位置：在锚点下面并稍微向左偏移
//                            return IntOffset(rect.left.toInt() - 50, rect.bottom.toInt())
//                        }
//                    }
                ) {
                    Column(
                        modifier = Modifier
                            .width(200.dp)
                            .fillMaxHeight()
                            .background(Color.Green)
                            .padding(8.dp)
//                            .shadow(
//                                elevation = 10.dp,
//                                shape = RoundedCornerShape(20.dp),
//                                spotColor = Color.Red
//                            )
                    ) {
                        Text(
                            text = "1",
                            modifier = Modifier
                                .clickable(
                                    onClick = {
                                        isPopopVisibility = false
                                        navController.navigate(Screen.Login.route)
                                    }
                                )
                        )
                        Text("Option 2")
                        Text("Option 3")
                    }
                }
            }
        }


    }



}

@Composable
fun ImmersiveDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .imePadding() // 避免软键盘遮挡
                .statusBarsPadding() // 状态栏内边距
                .navigationBarsPadding(), // 导航栏内边距
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)), // 半透明背景
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(300.dp)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("沉浸式对话框", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("这个对话框延伸到了状态栏和导航栏。", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onDismiss) {
                            Text("关闭")
                        }
                    }
                }
            }
        }
    }
}