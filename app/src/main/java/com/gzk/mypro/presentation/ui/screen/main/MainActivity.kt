package com.gzk.mypro.presentation.ui.screen.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.gzk.mypro.presentation.navigation.Navgraph
import com.gzk.mypro.presentation.ui.theme.MyProTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
//        WindowCompat.setDecorFitsSystemWindows(window,false)
        setContent {
            MyProTheme {
                val navController = rememberNavController()
                Navgraph(navHostController = navController)
//                Greeting(
//                    name = "Android"
//                )
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
//    val viewModelff: MainViewModel = hiltViewModel()


    Column (
        modifier = Modifier.fillMaxSize()
            .background(Color(0xffff0000))
    ){
        Text(
            text = "Hello $name!",
            modifier = modifier.background(MaterialTheme.colorScheme.primary)
                .fillMaxWidth()
        )
    }


//    LaunchedEffect(Unit) {
//        viewModelff.retryLoading()
//    }

//    fun ad(){
//    }



}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyProTheme {
        Greeting("Android")
    }
}