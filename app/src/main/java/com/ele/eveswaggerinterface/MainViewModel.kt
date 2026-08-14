package com.ele.eveswaggerinterface

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.ele.eveswaggerinterface.data.EsiService
import com.ele.eveswaggerinterface.data.MarketPagingSource
import com.ele.eveswaggerinterface.data.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class SystemKillDisplay(
    val id: Int,
    val name: String,
    val shipKills: Int,
    val shipJumps: Int,
    val securityStatus: Float,
    val x: Double,
    val y: Double,
    val z: Double,
    var recentKills: List<ZKillData> = emptyList()
)

class MainViewModel : ViewModel() {

    private val esiService: EsiService by lazy {
        Retrofit.Builder()
            .baseUrl(EsiService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EsiService::class.java)
    }

    // Server Selection
    private val _selectedServer = mutableStateOf("tranquility")
    val selectedServer: State<String> = _selectedServer

    private val _status = mutableStateOf<EsiStatus?>(null)
    val status: State<EsiStatus?> = _status

    private val _loading = mutableStateOf(false)
    val loading: State<Boolean> = _loading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _searchResult = mutableStateOf<List<EsiCharacter>>(emptyList())
    val searchResult: State<List<EsiCharacter>> = _searchResult

    private val _topKills = mutableStateOf<List<SystemKillDisplay>>(emptyList())
    val topKills: State<List<SystemKillDisplay>> = _topKills

    private val _factions = mutableStateOf<List<EsiFaction>>(emptyList())
    val factions: State<List<EsiFaction>> = _factions

    private val _races = mutableStateOf<List<EsiRace>>(emptyList())
    val races: State<List<EsiRace>> = _races

    private val _itemDetails = mutableStateOf<EsiTypeInfo?>(null)
    val itemDetails: State<EsiTypeInfo?> = _itemDetails

    // Paging for Market Orders
    private val _marketQuery = MutableStateFlow(Triple(10000002, 34, "tranquility"))
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val marketOrders: Flow<PagingData<EsiMarketOrder>> = _marketQuery.flatMapLatest { query ->
        Pager(PagingConfig(pageSize = 50)) {
            MarketPagingSource(esiService, query.first, query.second, query.third)
        }.flow
    }.cachedIn(viewModelScope)

    private val _marketHistory = mutableStateOf<List<EsiMarketHistory>>(emptyList())
    val marketHistory: State<List<EsiMarketHistory>> = _marketHistory

    private val _marketPrice = mutableStateOf<EsiMarketPrice?>(null)
    val marketPrice: State<EsiMarketPrice?> = _marketPrice

    private val _allianceInfo = mutableStateOf<EsiAlliance?>(null)
    val allianceInfo: State<EsiAlliance?> = _allianceInfo

    private val _corpInfo = mutableStateOf<EsiCorporation?>(null)
    val corpInfo: State<EsiCorporation?> = _corpInfo

    private val _incursions = mutableStateOf<List<EsiIncursion>>(emptyList())
    val incursions: State<List<EsiIncursion>> = _incursions

    private val _campaigns = mutableStateOf<List<EsiSovereigntyCampaign>>(emptyList())
    val campaigns: State<List<EsiSovereigntyCampaign>> = _campaigns

    // UI State for Navigation
    val selectedTab = mutableIntStateOf(0)
    
    // Market Query Helpers
    var currentMarketTypeId = mutableIntStateOf(34)
    var currentRegionId = mutableIntStateOf(10000002)

    fun toggleServer() {
        _selectedServer.value = if (_selectedServer.value == "tranquility") "serenity" else "tranquility"
    }

    fun fetchStatus() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _status.value = esiService.getStatus(datasource = _selectedServer.value)
            } catch (e: Exception) {
                _error.value = "Status Error: " + (e.message ?: "Unknown error")
            } finally {
                _loading.value = false
            }
        }
    }

    fun searchCharacter(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val searchResponse = esiService.searchCharacter(name, datasource = _selectedServer.value)
                val characterIds = searchResponse.characterIds ?: emptyList()
                val characters = characterIds.take(5).map { id ->
                    esiService.getCharacterInfo(id, datasource = _selectedServer.value)
                }
                _searchResult.value = characters
            } catch (e: Exception) {
                _error.value = "Search Error: " + (e.message ?: "Search failed")
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchUniverseStats() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                supervisorScope {
                    val killsTask = async { esiService.getSystemKills(datasource = _selectedServer.value) }
                    val jumpsTask = async { esiService.getSystemJumps(datasource = _selectedServer.value) }
                    
                    val kills = try { killsTask.await() } catch (e: Exception) { emptyList() }
                    val jumps = try { jumpsTask.await() } catch (e: Exception) { emptyList() }
                    
                    val jumpsMap = jumps.associateBy { it.systemId }
                    // Increased Density: Fetch top 50 active systems
                    val topSystems = kills.sortedByDescending { it.shipKills }.take(50)
                    
                    val displayData = topSystems.map { kill ->
                        async {
                            try {
                                val info = esiService.getSystemInfo(kill.systemId, datasource = _selectedServer.value)
                                val jumpCount = jumpsMap[kill.systemId]?.shipJumps ?: 0
                                // Only fetch zKill for top 5 to save bandwidth
                                val zKills = try {
                                    if (_selectedServer.value == "tranquility" && topSystems.indexOf(kill) < 5) {
                                        esiService.getZKillData("https://zkillboard.com/api/kills/solarSystemID/${kill.systemId}/").take(3)
                                    } else emptyList()
                                } catch (e: Exception) { emptyList() }
                                
                                SystemKillDisplay(
                                    kill.systemId,
                                    info.name, 
                                    kill.shipKills, 
                                    jumpCount,
                                    info.securityStatus,
                                    info.position.x,
                                    info.position.y,
                                    info.position.z,
                                    zKills
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }.awaitAll().filterNotNull()
                    
                    _topKills.value = displayData
                }
            } catch (e: Exception) {
                _error.value = "Stats Error: " + (e.message ?: "Failed to fetch stats")
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchLore() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                supervisorScope {
                    val f = async { esiService.getFactions(datasource = _selectedServer.value) }
                    val r = async { esiService.getRaces(datasource = _selectedServer.value) }
                    _factions.value = try { f.await() } catch (e: Exception) { emptyList() }
                    _races.value = try { r.await() } catch (e: Exception) { emptyList() }
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchItemInfo(typeId: Int) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _itemDetails.value = esiService.getTypeInfo(typeId, datasource = _selectedServer.value)
            } catch (e: Exception) {
                _error.value = "Item Error: " + (e.message ?: "Not found")
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchMarketData(regionId: Int, typeId: Int) {
        _marketQuery.value = Triple(regionId, typeId, _selectedServer.value)
        
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                supervisorScope {
                    val historyTask = async { esiService.getMarketHistory(regionId, typeId, datasource = _selectedServer.value) }
                    val pricesTask = async { esiService.getMarketPrices(datasource = _selectedServer.value) }

                    _marketHistory.value = try { historyTask.await().takeLast(30) } catch (e: Exception) { emptyList() }
                    val allPrices = try { pricesTask.await() } catch (e: Exception) { emptyList() }
                    _marketPrice.value = allPrices.find { it.typeId == typeId }
                }
            } catch (e: Exception) {
                _error.value = "Market Error: " + (e.message ?: "Failed to fetch market data")
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchOrgInfo(id: Int, isAlliance: Boolean) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                if (isAlliance) {
                    _allianceInfo.value = esiService.getAllianceInfo(id, datasource = _selectedServer.value)
                    _corpInfo.value = null
                } else {
                    _corpInfo.value = esiService.getCorporationInfo(id, datasource = _selectedServer.value)
                    _allianceInfo.value = null
                }
            } catch (e: Exception) {
                _error.value = "Org Error: " + (e.message ?: "Not found")
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchGameState() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                supervisorScope {
                    val incursionTask = async { esiService.getIncursions(datasource = _selectedServer.value) }
                    val campaignTask = async { esiService.getSovereigntyCampaigns(datasource = _selectedServer.value) }
                    
                    _incursions.value = try { incursionTask.await() } catch (e: Exception) { emptyList() }
                    _campaigns.value = try { campaignTask.await().take(20) } catch (e: Exception) { emptyList() }
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun navigateToGeography() {
        selectedTab.intValue = 1
    }

    fun navigateToDatabase(typeId: Int) {
        selectedTab.intValue = 2
        fetchItemInfo(typeId)
    }

    fun navigateToMarket(typeId: Int) {
        selectedTab.intValue = 3
        currentMarketTypeId.intValue = typeId
        fetchMarketData(currentRegionId.intValue, typeId)
    }
}
