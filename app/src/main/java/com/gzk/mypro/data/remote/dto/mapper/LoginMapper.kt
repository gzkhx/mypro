package com.gzk.mypro.data.remote.dto.mapper

import com.gzk.mypro.data.remote.dto.response.DoLoginResponse
import com.gzk.mypro.data.remote.dto.response.LoginResponse
import com.gzk.mypro.domain.model.DoLoginModel
import com.gzk.mypro.domain.model.LoginModel

fun LoginResponse.toDoMainModel(): LoginModel{
    return LoginModel(
        formhash = this.data.formhash,
        referer = this.data.referer,
        loginhash = this.data.loginhash,
        uid = this.data.uid,
        )
}

fun DoLoginResponse.toDoMainModel(): DoLoginModel{
    return DoLoginModel(
        success = this.data.success,
        uid = this.data.uid,
        username = this.data.username,
        mptoken = this.data.mptoken
    )
}