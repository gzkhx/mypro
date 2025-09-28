package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.Test2Model
import com.gzk.mypro.network.NetworkResult

interface Test2Repository {
    suspend fun GetHostAddr(): NetworkResult<Test2Model>
}