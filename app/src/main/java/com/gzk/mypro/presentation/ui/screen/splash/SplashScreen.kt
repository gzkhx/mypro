package com.gzk.mypro.presentation.ui.screen.splash

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.presentation.navigation.Screen
import com.gzk.mypro.presentation.ui.theme.AppTheme
import com.gzk.mypro.presentation.ui.screen.mediaviewer.Media


@Composable
fun SplashScreen (
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel()
){
    val splashModel by viewModel.splashModel.collectAsState()
    val userinfo = LocalContext.current.getSharedPreferences("userinfo", Context.MODE_PRIVATE)
    
    // 示例媒体列表数据
    val mediaList = remember {
        listOf(
            Media.Image(
                url = "https://img1.baidu.com/it/u=1835463736,3435683690&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=1250",
                title = "美丽风景图片"
            ),
            Media.Video(
                url = "https://vod.pipi.cn/43903a81vodtransgzp1251246104/bbd4f07a5285890808066187974/v.f42906.mp4",
                title = "测试视频",
//                thumbnail = "https://picsum.photos/seed/video/400/300"
            ),
            Media.Image(
                url = "https://fastly.picsum.photos/id/1022/2000/200.jpg?hmac=wKm_BN99iPDkcXMYJUP7HURyk4Jau20ahU7HsqUrA18",
                title = "随机图片 1"
            ),
            Media.Image(
                url = "https://pic.rmb.bdstatic.com/bjh/news/7791a3fea744cdf22d011a7f053ee0d6.jpeg",
                title = "风景图片"
            ),
            Media.Video(
                url = "https://vod.pipi.cn/43903a81vodtransgzp1251246104/bbd4f07a5285890808066187974/v.f42906.mp4",
                title = "另一个测试视频",
//                thumbnail = "https://picsum.photos/seed/video2/400/300"
            ),
            Media.Image(
                url = "https://picsum.photos/seed/nature/800/600",
                title = "自然风景"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // 标题
        Text(
            text = "媒体库展示",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )
        
        // 媒体列表
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(mediaList) { index, media ->
                MediaItemCard(
                    media = media,
                    onClick = {
                        // 使用简单的数据传递方式
                        MediaDataHolder.setData(mediaList, index)
                        navController.navigate(Screen.MediaViewer.route)
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // AI智能聊天入口按钮
        OutlinedButton(
            onClick = { navController.navigate(Screen.AiChat.route) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                Icons.Default.SmartToy,
                contentDescription = "AI聊天",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "AI智能聊天",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 原有的跳转按钮（保留作为备选）
        Button(
            onClick = { navController.navigate(Screen.User.route) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("跳转到用户页面")
        }
    }
}

@Composable
fun MediaItemCard(
    media: Media,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 缩略图
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                AsyncImage(
                    model = when (media) {
                        is Media.Image -> media.url
                        is Media.Video -> media.thumbnail ?: "https://picsum.photos/80/80"
                    },
                    contentDescription = when (media) {
                        is Media.Image -> media.title
                        is Media.Video -> media.title
                    },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // 如果是视频，显示播放图标
                if (media is Media.Video) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Color.Black.copy(alpha = 0.3f),
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "视频",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // 文本信息
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = when (media) {
                        is Media.Image -> media.title ?: "无标题"
                        is Media.Video -> media.title ?: "无标题"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = when (media) {
                        is Media.Image -> "图片"
                        is Media.Video -> "视频"
                    },
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            // 箭头图标
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "查看",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// 简单的数据传递对象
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
