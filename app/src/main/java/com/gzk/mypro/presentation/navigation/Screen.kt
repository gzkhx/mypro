package com.gzk.mypro.presentation.navigation

sealed class Screen (val route: String){
    object Splash : Screen("splash")

    object Login : Screen("login")

//    object Home : Screen("home/{mptoken}/{uid}")
//
//    fun createHomeRoute(mptoken:String,uid: String): String{
//        return "home/${mptoken}/${uid}"
//    }
    object Index: Screen("index")

    object User: Screen("user")

    object MediaViewer: Screen("mediaViewer")

    object MediaViewerGPT5: Screen("mediaViewergpt5")

    object AiChat: Screen("ai_chat")

}
