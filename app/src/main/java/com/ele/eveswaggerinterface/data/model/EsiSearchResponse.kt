package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiSearchResponse(
    @SerializedName("character") val characterIds: List<Int>? = null
)
