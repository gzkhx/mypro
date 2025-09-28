package com.gzk.mypro.presentation.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gzk.mypro.domain.model.MessageModel
import com.gzk.mypro.domain.model.MessageModelCity
import com.gzk.mypro.domain.repository.MessageRepository
import com.gzk.mypro.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    val messageRepository: MessageRepository
): ViewModel(){

    private val _loadFlag = MutableStateFlow(true)
    val loadFlag = _loadFlag.asStateFlow()


    private val _page = MutableStateFlow(1)
    val page = _page.asStateFlow()

    private val _nextPage = MutableStateFlow(0)
    val nextPage = _nextPage.asStateFlow()

    private val _messageModel = MutableStateFlow<MessageModel?>(null)
    val messageModel = _messageModel.asStateFlow()

//    init {
//        GetMessageData(1)
//    }

    fun GetMessageData(index: Int){
        viewModelScope.launch {
            if(index==1){
                _page.value = 1
            }else{
                _page.value = _page.value + 1
            }
            System.out.println(_page.value.toString() + "=============="+(_messageModel?.value?.frequent_cities?.size.toString()))
            _loadFlag.value = true
            val result = messageRepository.GetMessageData(_page.value)
            if(result is NetworkResult.Success){
                val newData = result.data
                if(_page.value==1){
                    _messageModel.value = result.data
                }else{
                    val currentData = _messageModel.value
                    if (currentData != null && newData != null) {
                        // 创建新的合并数据
                        val mergedAllCities = currentData.all_cities.toMutableMap()

                        // 合并all_cities中的数据
                        newData.all_cities.forEach { (key, newCities) ->
                            val existingCities = mergedAllCities[key] ?: emptyList()
                            val mergedCities = existingCities + newCities
                            mergedAllCities[key] = mergedCities
                        }

                        // 创建新的MessageResponseData对象
                        _messageModel.value = currentData.copy(
                            all_cities = mergedAllCities,
                            frequent_cities = if (index == 1) newData.frequent_cities else currentData.frequent_cities,
                            hot_cities = if (index == 1) newData.hot_cities else currentData.hot_cities,
//                            recommend_cities = if (index == 1) newData.recommend_cities else currentData.recommend_cities
                        )
                    } else {
                        // 如果当前数据为空，直接使用新数据
                        _messageModel.value = newData
                    }
                }

            }else if(result is NetworkResult.Loading){
                _page.value = _page.value -1
            }else{
                _page.value = _page.value -1
            }
            _loadFlag.value = false
//            System.out.println("_page.value="+_page.value)
            if(_page.value < 10){
                _nextPage.value = 1
            }else{
                _nextPage.value = 0
            }

        }
    }
}