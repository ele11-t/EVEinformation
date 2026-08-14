package com.ele.eveswaggerinterface.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.ele.eveswaggerinterface.data.model.EsiMarketOrder

class MarketPagingSource(
    private val esiService: EsiService,
    private val regionId: Int,
    private val typeId: Int,
    private val datasource: String
) : PagingSource<Int, EsiMarketOrder>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, EsiMarketOrder> {
        val position = params.key ?: 1
        return try {
            val response = esiService.getMarketOrders(
                regionId = regionId,
                typeId = typeId,
                page = position,
                datasource = datasource
            )
            val nextKey = if (response.isEmpty()) null else position + 1
            LoadResult.Page(
                data = response,
                prevKey = if (position == 1) null else position - 1,
                nextKey = nextKey
            )
        } catch (exception: Exception) {
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, EsiMarketOrder>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}
