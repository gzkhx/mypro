package com.gzk.mypro.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gzk.mypro.presentation.navigation.Screen
import com.gzk.mypro.presentation.ui.screen.home.HomeScreen
import com.gzk.mypro.presentation.ui.screen.home.IndexScreen
import com.gzk.mypro.presentation.ui.screen.login.LoginScreen
import com.gzk.mypro.presentation.ui.screen.splash.SplashScreen
import com.gzk.mypro.presentation.ui.screen.user.UserScreen
import com.gzk.mypro.presentation.ui.screen.mediaviewer.MediaViewerScreen
import com.gzk.mypro.presentation.ui.screen.mediaviewer.Media
import com.gzk.mypro.presentation.ui.screen.mediaviewer.MediaViewerGPT5Screen
import com.gzk.mypro.presentation.ui.screen.splash.MediaDataHolder
import com.gzk.mypro.presentation.ui.screen.aichat.AiChatScreen

@Composable
fun Navgraph(navHostController: NavHostController) {
    NavHost(
        navController = navHostController,
        startDestination = Screen.Splash.route
    ){
        composable (
            route = Screen.Splash.route,

        ){
            SplashScreen(navHostController)
        }


        composable (
            route = Screen.Login.route,
            ){
            LoginScreen(navHostController)
        }

        composable (
            route = Screen.Index.route,
        ){
            IndexScreen(navHostController)
        }

        composable (
            route = Screen.User.route,
        ){
            UserScreen(navHostController)
        }

        composable (
            route = Screen.MediaViewer.route,
        ){
            // 使用从 SplashScreen 传递的数据，如果没有数据则使用默认数据
            val mediaList = if (MediaDataHolder.mediaList.isNotEmpty()) {
                MediaDataHolder.mediaList
            } else {
                // 默认数据（备用）
                listOf(
                    Media.Image(
                        url = "https://img1.baidu.com/it/u=1835463736,3435683690&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=1250",
                        title = "美丽风景 3"
                    ),
                    Media.Video(
                        url = "https://vod.pipi.cn/43903a81vodtransgzp1251246104/bbd4f07a5285890808066187974/v.f42906.mp4",
                        title = "测试视频",
                        thumbnail = "https://picsum.photos/seed/video/1200/800"
                    ),
                    Media.Image(
                        url = "https://fastly.picsum.photos/id/1022/2000/200.jpg?hmac=wKm_BN99iPDkcXMYJUP7HURyk4Jau20ahU7HsqUrA18",
                        title = "美丽风景 2"
                    )
                )
            }
            
            val startIndex = MediaDataHolder.startIndex
            
            MediaViewerScreen(
                items = mediaList, 
                startIndex = startIndex,
                onBackPressed = { 
                    // 清理数据并返回
                    MediaDataHolder.clearData()
                    navHostController.popBackStack() 
                },
                onShare = { media ->
                    // 实现分享功能
                    when (media) {
                        is Media.Image -> {
                            // 分享图片
                        }
                        is Media.Video -> {
                            // 分享视频
                        }
                    }
                },
                onDownload = { media ->
                    // 实现下载功能
                    when (media) {
                        is Media.Image -> {
                            // 下载图片
                        }
                        is Media.Video -> {
                            // 下载视频
                        }
                    }
                }
            )
        }

        composable(Screen.MediaViewerGPT5.route) {
            val sample = listOf(
                Media.Image(
                    url = "https://pic.rmb.bdstatic.com/bjh/news/7791a3fea744cdf22d011a7f053ee0d6.jpeg",
                    title = "美丽风景 1"
                ),
                Media.Image(
                    url = "https://fastly.picsum.photos/id/1022/2000/200.jpg?hmac=wKm_BN99iPDkcXMYJUP7HURyk4Jau20ahU7HsqUrA18",
                    title = "美丽风景 2"
                ),
                Media.Video(
                    url = "https://vod.pipi.cn/43903a81vodtransgzp1251246104/bbd4f07a5285890808066187974/v.f42906.mp4",
                    title = "测试视频",
                    thumbnail = "https://picsum.photos/seed/video/1200/800"
                ),
                Media.Image(
                    url = "https://picsum.photos/seed/3/1200/800",
                    title = "美丽风景 3"
                )
            )
            MediaViewerGPT5Screen(
                items = sample,
                startIndex = 0
            )
        }

        composable(
            route = Screen.AiChat.route
        ) {
            AiChatScreen()
        }

//        composable (
//            route = Screen.Home.route,
//            arguments = listOf(
//                navArgument ("mptoken"){
//                    type = NavType.StringType
//                },
//                navArgument ("uid"){
//                    type = NavType.StringType
//                }
//            )
//
//            ){
//            val mptoken = it.arguments?.getString("mptoken")?:""
//            val uid = it.arguments?.getString("uid")?:""
//            HomeScreen(navHostController,mptoken,uid)
//        }
    }
}