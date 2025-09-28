package com.gzk.mypro.data.remote.dto.mapper

import com.gzk.mypro.data.remote.dto.response.SplashResponse
import com.gzk.mypro.data.remote.dto.response.UserResponse
import com.gzk.mypro.domain.model.SplashModel
import com.gzk.mypro.domain.model.User

fun SplashResponse.toDoMainModel(): SplashModel{
    return SplashModel(hostapp = this.data.hostapp, hostappcodepd = this.data.hostappcodepd)
}



