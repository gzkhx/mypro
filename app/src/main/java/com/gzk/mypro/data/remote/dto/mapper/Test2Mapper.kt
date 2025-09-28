package com.gzk.mypro.data.remote.dto.mapper

import com.gzk.mypro.data.remote.dto.response.Test2Response
import com.gzk.mypro.domain.model.Test2Model

fun Test2Response.toDoMainModel(): Test2Model{
    return Test2Model(hostapp = this.data.hostapp)
}