package com.gzk.mypro.presentation.ui.screen.login

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.presentation.navigation.Screen

@Composable
fun LoginScreen (
    navController: NavController,
    viewModel: LoginViewModel = hiltViewModel()
){
    val context = LocalContext.current
    val loginModel = viewModel.loginModel.collectAsState()
    val doLoginModel = viewModel.doLoginModel.collectAsState()
    val loading = viewModel.loading.collectAsState()
    val error = viewModel.error.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }


    val userinfo = context.getSharedPreferences("userinfo",Context.MODE_PRIVATE)

    LaunchedEffect(doLoginModel.value?.success) {
        if(doLoginModel.value?.success == 1){
            AppConfig.MPTOKEN = doLoginModel.value?.mptoken?:""
            val uid = doLoginModel.value?.uid?:""
            userinfo.edit().putString("mptoken",AppConfig.MPTOKEN).apply()
            navController.navigate(Screen.Index.route)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("用户名") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),

//            keyboardOptions = KeyboardOptions(
//                keyboardType = KeyboardType.Text,
//                imeAction = ImeAction.Done
//            ),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                // 先获取表单信息，再登录
                viewModel.GetFormhash()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading.value
        ) {
            Text("获取表单信息")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                // 必须先拿到表单信息才能登录
                val form = loginModel
                if (form != null) {
                    viewModel.DoSubmit(
                        context = context,
                        formhash = form.value?.formhash ?: "",
                        referer = form.value?.referer ?: "",
                        loginhash = form.value?.loginhash ?: "",
                        username = username,
                        password = password
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading.value && loginModel != null
        ) {
            Text("登录")
        }
        if (loading.value) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error.value ?: "",
                color = Color.Red,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

}