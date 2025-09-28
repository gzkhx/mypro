package com.gzk.mypro.presentation.ui.screen.test2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.domain.repository.Test2Repository
import com.gzk.mypro.network.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class Test2ViewModel @Inject constructor(
    private val test2Repository: Test2Repository
): ViewModel() {

//    private val _hostApp = MutableStateFlow<String>("")
//    val hostApp:StateFlow<String> = _hostApp.asStateFlow()
//
//    init {
//        viewModelScope.launch {
//            when (val result = splashRepository.getHostAddr()) {
//                is NetworkResult.Success -> _hostApp.value = result.data?.hostapp ?: ""
//                is NetworkResult.Error -> _hostApp.value = "加载失败"
//                else ->{}
//            }
//        }
//    }
//    

    private val _hostApp = MutableStateFlow<String>("")
    var hostApp: StateFlow<String> = _hostApp.asStateFlow()

    init {
        viewModelScope.launch {
            when(val result = test2Repository.GetHostAddr()){
                is NetworkResult.Success -> _hostApp.value = result.data?.hostapp?:""
                is NetworkResult.Error -> _hostApp.value = "error"
                else -> {}
            }
        }
    }


}