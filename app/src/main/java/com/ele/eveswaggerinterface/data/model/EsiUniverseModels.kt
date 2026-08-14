package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiSystemJumps(
    @SerializedName("system_id") val systemId: Int,
    @SerializedName("ship_jumps") val shipJumps: Int
)

data class EsiTypeInfo(
    @SerializedName("type_id") val typeId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("group_id") val groupId: Int
)

data class EsiFaction(
    @SerializedName("faction_id") val factionId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("solar_system_id") val solarSystemId: Int?
)

data class EsiRace(
    @SerializedName("race_id") val raceId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String
)

data class EsiPosition(
    val x: Double,
    val y: Double,
    val z: Double
)

data class EsiSystemFull(
    @SerializedName("system_id") val systemId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("security_status") val securityStatus: Float,
    @SerializedName("position") val position: EsiPosition,
    @SerializedName("constellation_id") val constellationId: Int
)
