package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiCharacter(
    @SerializedName("name") val name: String,
    @SerializedName("corporation_id") val corporationId: Int,
    @SerializedName("security_status") val securityStatus: Float? = null
)
