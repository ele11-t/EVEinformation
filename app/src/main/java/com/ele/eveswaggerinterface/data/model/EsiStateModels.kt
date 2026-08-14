package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiIncursion(
    @SerializedName("type") val type: String,
    @SerializedName("state") val state: String,
    @SerializedName("influence") val influence: Float,
    @SerializedName("has_boss") val hasBoss: Boolean,
    @SerializedName("staging_solar_system_id") val stagingSolarSystemId: Int,
    @SerializedName("infested_solar_systems") val infestedSolarSystems: List<Int>
)

data class EsiSovereigntyCampaign(
    @SerializedName("campaign_id") val campaignId: Int,
    @SerializedName("structure_id") val structureId: Long,
    @SerializedName("solar_system_id") val solarSystemId: Int,
    @SerializedName("constellation_id") val constellationId: Int,
    @SerializedName("event_type") val eventType: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("defender_id") val defenderId: Int?,
    @SerializedName("defender_score") val defenderScore: Float?,
    @SerializedName("attackers_score") val attackersScore: Float?
)

data class EsiSovereigntyMap(
    @SerializedName("system_id") val systemId: Int,
    @SerializedName("alliance_id") val allianceId: Int?,
    @SerializedName("corporation_id") val corporationId: Int?,
    @SerializedName("faction_id") val factionId: Int?
)
