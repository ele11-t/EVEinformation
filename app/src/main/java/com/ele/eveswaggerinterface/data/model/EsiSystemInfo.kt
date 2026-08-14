package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiSystemInfo(
    @SerializedName("system_id") val systemId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("security_status") val securityStatus: Float
)
