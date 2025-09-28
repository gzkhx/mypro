package com.gzk.mypro.presentation.ui.screen.splash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.domain.model.LoginModel
import com.gzk.mypro.domain.model.SplashModel
import com.gzk.mypro.domain.repository.SplashRepository
import com.gzk.mypro.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val splashRepository: SplashRepository
): ViewModel(){

    private val _splashModel = MutableStateFlow<SplashModel?>(null)
    val splashModel = _splashModel.asStateFlow()

    val _configState = MutableStateFlow<ConfigState>(ConfigState.Loading)
    val configState: StateFlow<ConfigState> = _configState.asStateFlow()

    sealed class ConfigState{
        object Loading: ConfigState()
        object Success: ConfigState()
        data class Error(val message:String): ConfigState()
    }


    init {
        viewModelScope.launch {
            when (val result = splashRepository.getHostAddr()) {
                is NetworkResult.Success ->{
                    _splashModel.value = result.data

                    AppConfig.SERVER_IP = _splashModel.value?.hostapp?:""
                    AppConfig.APPCODE_PD = _splashModel.value?.hostappcodepd?:""
                    _configState.value = ConfigState.Success
                }
                is NetworkResult.Error -> "加载失败"
                else ->{}
            }
        }
    }
//    init {
//        viewModelScope.launch {
//            when(val result = splashRepository.getHostAddr()){
//                is NetworkResult.Success -> _hostApp.value = result.data.hostapp?:""
//                is NetworkResult.Error -> _hostApp.value = "加载失败"
//            }
//        }
//    }

}