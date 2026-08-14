package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiStatus(
    @SerializedName("players") val players: Int,
    @SerializedName("server_version") val serverVersion: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("vip") val vip: Boolean? = null
)
