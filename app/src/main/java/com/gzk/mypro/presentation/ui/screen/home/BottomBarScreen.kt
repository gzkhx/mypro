package com.gzk.mypro.presentation.ui.screen.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomBarScreen (
    val route: String,
    val title: String,
    val icon: ImageVector
){
    object Home: BottomBarScreen("home","首页",Icons.Default.Home)
    object Message: BottomBarScreen("message","消息",Icons.Default.Star)
    object Profile: BottomBarScreen("profile","我的",Icons.Default.AccountCircle)
}