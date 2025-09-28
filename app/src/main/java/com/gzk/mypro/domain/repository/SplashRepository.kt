package com.gzk.mypro.domain.repository

import com.gzk.mypro.domain.model.SplashModel
import com.gzk.mypro.network.NetworkResult

interface SplashRepository {
    suspend fun getHostAddr(): NetworkResult<SplashModel>
}