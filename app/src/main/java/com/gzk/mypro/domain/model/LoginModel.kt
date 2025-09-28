package com.gzk.mypro.domain.model

data class LoginModel(
    val formhash: String,
    val referer: String,
    val loginhash: String,
    val uid: String,
    )

data class DoLoginModel(
    val success: Int,
    val uid: String?,
    val username: String?,
    val mptoken : String?
//    success	Integer	否	操作结果，1表示成功
//uid	String	是	登录成功的用户ID
//operationuid	String	是	登录成功的运营ID
//operationaccount	String	是	运营账户验证标记，值为1
//username	String	是	登录成功的用户名
//mptoken	String	是	用户登录状态标识（usemptoken为1时会有值，否则可能为空
)
