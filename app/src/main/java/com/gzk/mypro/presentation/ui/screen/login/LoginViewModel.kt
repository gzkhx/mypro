package com.gzk.mypro.presentation.ui.screen.login

import android.content.Context
import android.util.Base64
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.domain.model.DoLoginModel
import com.gzk.mypro.domain.model.LoginModel
import com.gzk.mypro.domain.repository.LoginRepository
import com.gzk.mypro.network.NetworkResult
import com.gzk.mypro.utils.AESCBCUtil
import com.gzk.mypro.utils.DeviceIdUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository
): ViewModel() {

    private val _loginModel = MutableStateFlow<LoginModel?>(null)
    val loginModel = _loginModel.asStateFlow()

    private val _doLoginModel = MutableStateFlow<DoLoginModel?>(null)
    val doLoginModel = _doLoginModel.asStateFlow()

    private val _loading = MutableStateFlow<Boolean>(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()



    fun GetFormhash(){
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val result = loginRepository.GetLoginHidden()
                if(result is NetworkResult.Success){
                    _loginModel.value = result.data  // 这里赋值
                }else if(result is NetworkResult.Loading){

                }else{
                    _error.value = "错误"
                }
                _loading.value = false

            }catch (e: Exception){

            }


        }
    }

    fun DoSubmit(
        context: Context,
        formhash:String,
                 referer:String,
                 loginhash:String,
                 username:String,
                 password:String,
                 v:Int = 1
    ){
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            // 加密密码
            val random = StringBuilder()
            for (i in 0 until 16) {
                random.append(('a'..'z').random())
            }
            val randomStr = random.toString()

            val commonCodePd = AppConfig.APPCODE_PD
            val encryptedPass = AESCBCUtil.encrypt(password, commonCodePd, randomStr)
            val finalPassword = randomStr + encryptedPass
            val base64Password = Base64.encodeToString(finalPassword.toByteArray(), Base64.NO_WRAP)

            // 获取设备ID
            val deviceId = DeviceIdUtil.getDeviceId(context)
            try {

                val result = loginRepository.DoLogin(
                    formhash = formhash,
                    referer = referer,
                    loginhash = loginhash,
                    username = username,
                    password = password,
                    v = 1,
                    usemptoken = 1,
                    clienttype = "android",
                    deviceid = deviceId
                )
                if(result is NetworkResult.Success){
                    _doLoginModel.value = result.data  // 这里赋值
                }else if(result is NetworkResult.Loading){

                }else{
                    _error.value = "错误"
                }
                _loading.value = false
            }catch (e: Exception){

            }
        }

    }

}