package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiSystemKills(
    @SerializedName("system_id") val systemId: Int,
    @SerializedName("ship_kills") val shipKills: Int,
    @SerializedName("npc_kills") val npcKills: Int,
    @SerializedName("pod_kills") val podKills: Int
)
