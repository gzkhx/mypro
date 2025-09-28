package com.gzk.mypro.presentation.ui.screen.test2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gzk.mypro.presentation.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.runtime.getValue

@Composable
fun Test2Screen (
    navController: NavController,
    test2ViewModel: Test2ViewModel = hiltViewModel()
){

    val hostapp by test2ViewModel.hostApp.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().background(AppTheme.colors.normolColor),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = hostapp+"....",
            textAlign = TextAlign.Center
        )
    }
}