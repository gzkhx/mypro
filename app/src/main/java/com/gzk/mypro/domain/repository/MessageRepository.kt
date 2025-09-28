package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.MessageModel
import com.gzk.mypro.network.NetworkResult

interface MessageRepository  {

    suspend fun GetMessageData(page: Int): NetworkResult<MessageModel>
}