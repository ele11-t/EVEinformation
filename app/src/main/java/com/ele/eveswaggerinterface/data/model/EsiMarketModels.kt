package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiMarketOrder(
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("type_id") val typeId: Int,
    @SerializedName("location_id") val locationId: Long,
    @SerializedName("volume_total") val volumeTotal: Int,
    @SerializedName("volume_remain") val volumeRemain: Int,
    @SerializedName("min_volume") val minVolume: Int,
    @SerializedName("price") val price: Double,
    @SerializedName("is_buy_order") val isBuyOrder: Boolean,
    @SerializedName("duration") val duration: Int,
    @SerializedName("issued") val issued: String,
    @SerializedName("range") val range: String
)

data class EsiMarketPrice(
    @SerializedName("type_id") val typeId: Int,
    @SerializedName("average_price") val averagePrice: Double?,
    @SerializedName("adjusted_price") val adjustedPrice: Double?
)

data class EsiMarketHistory(
    @SerializedName("date") val date: String,
    @SerializedName("order_count") val orderCount: Long,
    @SerializedName("volume") val volume: Long,
    @SerializedName("highest") val highest: Double,
    @SerializedName("lowest") val lowest: Double,
    @SerializedName("average") val average: Double
)
