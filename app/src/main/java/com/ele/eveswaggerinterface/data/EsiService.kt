package com.ele.eveswaggerinterface.data

import com.ele.eveswaggerinterface.data.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface EsiService {
    @GET("latest/status/")
    suspend fun getStatus(
        @Query("datasource") datasource: String = "tranquility"
    ): EsiStatus

    @GET("latest/search/")
    suspend fun searchCharacter(
        @Query("search") search: String,
        @Query("categories") categories: String = "character",
        @Query("datasource") datasource: String = "tranquility",
        @Query("strict") strict: Boolean = false,
        @Query("language") language: String = "zh"
    ): EsiSearchResponse

    @GET("latest/characters/{character_id}/")
    suspend fun getCharacterInfo(
        @Path("character_id") characterId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): EsiCharacter

    @GET("latest/universe/system_kills/")
    suspend fun getSystemKills(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiSystemKills>

    @GET("latest/universe/system_jumps/")
    suspend fun getSystemJumps(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiSystemJumps>

    @GET("latest/universe/systems/{system_id}/")
    suspend fun getSystemInfo(
        @Path("system_id") systemId: Int,
        @Query("datasource") datasource: String = "tranquility",
        @Query("language") language: String = "zh"
    ): EsiSystemFull

    @GET("latest/universe/types/{type_id}/")
    suspend fun getTypeInfo(
        @Path("type_id") typeId: Int,
        @Query("datasource") datasource: String = "tranquility",
        @Query("language") language: String = "zh"
    ): EsiTypeInfo

    @GET("latest/universe/factions/")
    suspend fun getFactions(
        @Query("datasource") datasource: String = "tranquility",
        @Query("language") language: String = "zh"
    ): List<EsiFaction>

    @GET("latest/universe/races/")
    suspend fun getRaces(
        @Query("datasource") datasource: String = "tranquility",
        @Query("language") language: String = "zh"
    ): List<EsiRace>

    @GET("latest/markets/{region_id}/orders/")
    suspend fun getMarketOrders(
        @Path("region_id") regionId: Int,
        @Query("order_type") orderType: String = "all",
        @Query("type_id") typeId: Int? = null,
        @Query("page") page: Int = 1,
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiMarketOrder>

    @GET("latest/markets/prices/")
    suspend fun getMarketPrices(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiMarketPrice>

    @GET("latest/markets/{region_id}/history/")
    suspend fun getMarketHistory(
        @Path("region_id") regionId: Int,
        @Query("type_id") typeId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiMarketHistory>

    @GET("latest/alliances/")
    suspend fun getAlliances(
        @Query("datasource") datasource: String = "tranquility"
    ): List<Int>

    @GET("latest/alliances/{alliance_id}/")
    suspend fun getAllianceInfo(
        @Path("alliance_id") allianceId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): EsiAlliance

    @GET("latest/alliances/{alliance_id}/corporations/")
    suspend fun getAllianceCorporations(
        @Path("alliance_id") allianceId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): List<Int>

    @GET("latest/corporations/{corporation_id}/")
    suspend fun getCorporationInfo(
        @Path("corporation_id") corporationId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): EsiCorporation

    @GET("latest/corporations/{corporation_id}/icons/")
    suspend fun getCorporationIcons(
        @Path("corporation_id") corporationId: Int,
        @Query("datasource") datasource: String = "tranquility"
    ): EsiCorporationIcons

    @GET("latest/incursions/")
    suspend fun getIncursions(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiIncursion>

    @GET("latest/sovereignty/map/")
    suspend fun getSovereigntyMap(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiSovereigntyMap>

    @GET("latest/sovereignty/campaigns/")
    suspend fun getSovereigntyCampaigns(
        @Query("datasource") datasource: String = "tranquility"
    ): List<EsiSovereigntyCampaign>

    @GET
    suspend fun getZKillData(@Url url: String): List<ZKillData>

    companion object {
        const val BASE_URL = "https://esi.evetech.net/"
    }
}
