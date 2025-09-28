package com.gzk.mypro.presentation.ui.screen.home

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination

@Composable
fun IndexScreen(
    navController: NavController
) {
    val bottomNavController = rememberNavController()

    Column (
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
    ){
        Box(
            modifier = Modifier.fillMaxSize()
                .weight(1f)
        ){
            NavHost(
                navController = bottomNavController,
                startDestination = BottomBarScreen.Home.route
            ) {
                composable (
                    route = BottomBarScreen.Home.route,
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None }
                ){
                    HomeScreen(navController)
                }
                composable (
                    route = BottomBarScreen.Message.route,
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None }
                ){
                    MessageScreen(navController)
                }
                composable (
                    route = BottomBarScreen.Profile.route,
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None }
                ){
                    ProfileScreen(navController)
                }
            }
        }

        // 底部导航栏
//        BottomNavigationBar(navController = bottomNavController)
        val items = listOf(
            BottomNavItem("首页", Icons.Default.Home, "home"),
            BottomNavItem("消息", Icons.Default.Star, "message"),
            BottomNavItem("我的", Icons.Default.AccountCircle, "profile")
        )

        val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        CustomBottomNavigationBar(
            items = items,
            currentRoute = currentRoute,
            navController = bottomNavController
        )
    }
}


//@Composable
//fun BottomNavigationBar(navController: NavHostController) {
//    val screens = listOf(
//        BottomBarScreen.Home,
//        BottomBarScreen.Message,
//        BottomBarScreen.Profile
//    )
//    val currentRoute = currentRoute(navController)
//    NavigationBar {
//        screens.forEach { screen ->
//            NavigationBarItem(
//                label = { Text(screen.title) },
//                icon = { Icon(imageVector = screen.icon, contentDescription = null) },
//                selected = currentRoute == screen.route,
//                onClick = {
//                    navController.navigate(screen.route) {
//                        popUpTo(navController.graph.startDestinationId)
//                        launchSingleTop = true
//                    }
//                }
//            )
//        }
//    }
//}

//@Composable
//fun RowScope.AddBottomNavigationItem(
//    screen: BottomBarScreen,
//    currentRoute: String?,
//    navController: NavHostController
//) {
//    NavigationBarItem(
//        label = { Text(text = screen.title) },
//        icon = { Icon(imageVector = screen.icon, contentDescription = null) },
//        selected = currentRoute == screen.route,
//        colors = NavigationBarItemDefaults.colors(
//            selectedIconColor = Color.Blue,
//            unselectedIconColor = Color.Gray,
//            selectedTextColor = Color.Blue,
//            unselectedTextColor = Color.Gray
//        ),
//        onClick = {
//            navController.navigate(screen.route) {
//                popUpTo(navController.graph.startDestinationId)
//                launchSingleTop = true
//            }
//        }
//    )
//}

//@Composable
//private fun currentRoute(navController: NavHostController): String? {
//    val navBackStackEntry by navController.currentBackStackEntryAsState()
//    return navBackStackEntry?.destination?.route
//}

@Composable
fun CustomBottomNavigationBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    navController: NavController
) {
    val backgroundColor = Color.White
    val selectedItemColor = Color.Red
    val unselectedItemColor = Color.Gray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route

            Box(
                modifier = Modifier
                    .clickable {
                        navController.navigate(item.route) {
//                            popUpTo(navController.graph.startDestinationId)
//                            launchSingleTop = true
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            // 确保不会创建多个相同页面的实例
                            launchSingleTop = true
                            // 恢复之前保存的状态
                            restoreState = true
                        }

                    }
                    .padding(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (selected) selectedItemColor else unselectedItemColor
                    )
                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        color = if (selected) selectedItemColor else unselectedItemColor
                    )
                }
            }
        }
    }
}

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)