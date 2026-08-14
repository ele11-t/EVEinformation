package com.ele.eveswaggerinterface

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.ele.eveswaggerinterface.data.model.EsiCharacter
import com.ele.eveswaggerinterface.data.model.EsiMarketOrder
import com.ele.eveswaggerinterface.data.model.EsiStatus
import com.ele.eveswaggerinterface.ui.theme.EVESwaggerInterfaceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EVESwaggerInterfaceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EsiApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun EsiApp(modifier: Modifier = Modifier, viewModel: MainViewModel = viewModel()) {
    var selectedTab by viewModel.selectedTab
    val tabs = listOf(
        stringResource(R.string.tab_dashboard),
        stringResource(R.string.tab_geography),
        stringResource(R.string.tab_database),
        stringResource(R.string.tab_market),
        stringResource(R.string.tab_orgs),
        stringResource(R.string.tab_state),
        stringResource(R.string.tab_industry),
        stringResource(R.string.tab_lore)
    )

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ) {
                    Text(modifier = Modifier.padding(16.dp), text = title)
                }
            }
        }

        when (selectedTab) {
            0 -> DashboardScreen(viewModel)
            1 -> GeographyScreen(viewModel)
            2 -> DatabaseScreen(viewModel)
            3 -> MarketScreen(viewModel)
            4 -> OrgScreen(viewModel)
            5 -> StateScreen(viewModel)
            6 -> IndustryScreen(viewModel)
            7 -> LoreScreen(viewModel)
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val status by viewModel.status
    val topKills by viewModel.topKills
    val loading by viewModel.loading
    val error by viewModel.error
    val server by viewModel.selectedServer
    val scrollState = rememberScrollState()

    LaunchedEffect(server) {
        viewModel.fetchStatus()
        viewModel.fetchUniverseStats()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Logo",
            modifier = Modifier.size(100.dp)
        )
        Text(text = stringResource(R.string.title_dashboard), style = MaterialTheme.typography.headlineLarge)
        
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "当前服务器: ${if (server == "tranquility") "全球 (Tranquility)" else "国服 (Serenity)"}")
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.toggleServer() }) {
                Text("切换服务器")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        status?.let {
            StatusCard(it)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { viewModel.fetchStatus() }) {
                Text(stringResource(R.string.btn_refresh_status))
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text(text = stringResource(R.string.top_activity), style = MaterialTheme.typography.headlineSmall)
        topKills.take(10).forEach { kill ->
            SystemKillCard(kill) { viewModel.navigateToGeography() }
            kill.recentKills.forEach { zk ->
                Text(
                    text = "• " + stringResource(R.string.zkill_value, zk.zkb.totalValue / 1_000_000),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 24.dp, bottom = 4.dp)
                )
            }
        }
        Button(onClick = { viewModel.fetchUniverseStats() }) {
            Text(stringResource(R.string.btn_refresh_stats))
        }

        if (loading) CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        error?.let { Text(text = stringResource(R.string.error_prefix, it), color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun GeographyScreen(viewModel: MainViewModel) {
    val topKills by viewModel.topKills
    val textMeasurer = rememberTextMeasurer()
    
    // Zoom and Pan states
    var zoom by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = stringResource(R.string.title_geography), style = MaterialTheme.typography.headlineLarge)
        Text(text = "交互式战术雷达 - 双指缩放/单指拖动", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF00E5FF))
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF05070A), RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFF1A222C), RoundedCornerShape(8.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(0.5f, 10f)
                        offset += pan
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp).graphicsLayer(
                scaleX = zoom,
                scaleY = zoom,
                translationX = offset.x,
                translationY = offset.y
            )) {
                if (topKills.isEmpty()) return@Canvas
                
                val w = size.width
                val h = size.height

                // 1. Tactical Grid
                val gridColor = Color(0xFF1A222C)
                val step = 100f
                for (i in -20..20) {
                    drawLine(gridColor, Offset(i * step, -h * 10), Offset(i * step, h * 10), 0.5f)
                    drawLine(gridColor, Offset(-w * 10, i * step), Offset(w * 10, i * step), 0.5f)
                }

                // 2. Data Calculation
                val minX = topKills.minOf { it.x }
                val maxX = topKills.maxOf { it.x }
                val minZ = topKills.minOf { it.z }
                val maxZ = topKills.maxOf { it.z }
                val dx = (maxX - minX).coerceAtLeast(1.0)
                val dz = (maxZ - minZ).coerceAtLeast(1.0)

                // 3. Draw Stars
                topKills.forEach { system ->
                    val px = ((system.x - minX) / dx).toFloat() * w
                    val py = ((system.z - minZ) / dz).toFloat() * h
                    
                    val baseColor = if (system.securityStatus < 0) Color(0xFFFF3D00) else Color(0xFF00E5FF)
                    val radius = (Math.log10(system.shipKills.toDouble() + 1.0).toFloat() * 10f) + 4f

                    // Star Glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to baseColor.copy(alpha = 0.3f),
                            1.0f to Color.Transparent,
                            center = Offset(px, py),
                            radius = radius * 3f
                        ),
                        radius = radius * 3f,
                        center = Offset(px, py)
                    )

                    // Core
                    drawCircle(color = baseColor, radius = radius, center = Offset(px, py))
                    
                    // 4. Collision-aware Labels (Only show labels if zoomed in enough or very high kills)
                    if (zoom > 1.5f || system.shipKills > 10) {
                        val labelText = system.name
                        val fontSize = (10 / zoom).coerceAtLeast(6f).sp
                        drawText(
                            textMeasurer = textMeasurer,
                            text = labelText,
                            topLeft = Offset(px + radius + 2f, py - 10f),
                            style = TextStyle(color = baseColor.copy(alpha = 0.8f), fontSize = fontSize)
                        )
                    }
                }
            }

            // HUD Overlays (Non-zooming)
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Corner Decos
                val decoColor = Color(0xFF00E5FF).copy(alpha = 0.5f)
                val decoLen = 30f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawPath(Path().apply {
                        moveTo(0f, decoLen); lineTo(0f, 0f); lineTo(decoLen, 0f)
                    }, decoColor, style = Stroke(2f))
                    drawPath(Path().apply {
                        moveTo(size.width, size.height - decoLen); lineTo(size.width, size.height); lineTo(size.width - decoLen, size.height)
                    }, decoColor, style = Stroke(2f))
                }
                Text(
                    text = "ZOOM: ${"%.1f".format(zoom)}x",
                    modifier = Modifier.align(Alignment.BottomStart),
                    style = TextStyle(color = Color(0xFF00E5FF).copy(alpha = 0.7f), fontSize = 10.sp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { zoom = 1f; offset = Offset.Zero },
            modifier = Modifier.align(Alignment.End),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A222C))
        ) {
            Text("重置视图", color = Color.White)
        }
    }
}

@Composable
fun IndustryScreen(viewModel: MainViewModel) {
    val mat1Price by viewModel.marketPrice
    var qty by remember { mutableStateOf("1") }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = stringResource(R.string.title_industry), style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "正在计算: 狂怒者级 (Vexor)", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("生产数量") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                val baseCost = (mat1Price?.averagePrice ?: 5.0) * 150000 * (qty.toIntOrNull() ?: 1)
                val estimatedValue = 12_000_000.0 * (qty.toIntOrNull() ?: 1)
                
                Text(text = stringResource(R.string.material_cost, baseCost))
                Text(text = stringResource(R.string.product_value, estimatedValue))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = stringResource(R.string.profit_label, estimatedValue - baseCost),
                    color = Color.Green,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun DatabaseScreen(viewModel: MainViewModel) {
    var typeIdInput by remember { mutableStateOf("34") }
    val item by viewModel.itemDetails
    val loading by viewModel.loading
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(scrollState)) {
        Text(text = stringResource(R.string.title_database), style = MaterialTheme.typography.headlineLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = typeIdInput,
                onValueChange = { typeIdInput = it },
                label = { Text(stringResource(R.string.item_type_id)) },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { typeIdInput.toIntOrNull()?.let { viewModel.fetchItemInfo(it) } }) {
                Text(stringResource(R.string.btn_lookup))
            }
        }

        if (loading) CircularProgressIndicator()

        item?.let {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = "https://images.evetech.net/types/${it.typeId}/render?size=128",
                        contentDescription = it.name,
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = it.name, style = MaterialTheme.typography.headlineSmall)
                        Button(onClick = { viewModel.navigateToMarket(it.typeId) }) {
                            Text("查看市场行情")
                        }
                    }
                }
                Text(
                    text = it.description.replace(Regex("<.*?>"), ""),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
        CharacterSearchSection(viewModel)
    }
}

@Composable
fun MarketScreen(viewModel: MainViewModel) {
    var regionIdInput by viewModel.currentRegionId
    var typeIdInput by viewModel.currentMarketTypeId
    val price by viewModel.marketPrice
    val history by viewModel.marketHistory
    val loading by viewModel.loading
    val orders = viewModel.marketOrders.collectAsLazyPagingItems()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = stringResource(R.string.title_market), style = MaterialTheme.typography.headlineLarge)
        
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = regionIdInput.toString(),
                onValueChange = { regionIdInput = it.toIntOrNull() ?: 0 },
                label = { Text(stringResource(R.string.region_id)) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = typeIdInput.toString(),
                onValueChange = { typeIdInput = it.toIntOrNull() ?: 0 },
                label = { Text(stringResource(R.string.item_type_id)) },
                modifier = Modifier.weight(1f)
            )
        }
        
        Button(
            onClick = { viewModel.fetchMarketData(regionIdInput, typeIdInput) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(stringResource(R.string.btn_fetch_market))
        }

        if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                price?.let {
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://images.evetech.net/types/${it.typeId}/icon?size=64",
                                contentDescription = "Item Icon",
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.size(16.dp))
                            Column {
                                it.averagePrice?.let { avg -> Text(stringResource(R.string.market_avg_price, avg)) }
                                it.adjustedPrice?.let { adj -> Text(stringResource(R.string.market_adj_price, adj)) }
                            }
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Text(text = stringResource(R.string.market_history), style = MaterialTheme.typography.titleLarge)
                }
                items(history.size) { index ->
                    val it = history[index]
                    Text(text = stringResource(R.string.history_date, it.date, it.average), style = MaterialTheme.typography.bodySmall)
                }
                item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
            }

            item {
                Text(text = stringResource(R.string.market_orders), style = MaterialTheme.typography.titleLarge)
            }

            items(count = orders.itemCount) { index ->
                orders[index]?.let { MarketOrderCard(it) }
            }

            when (val state = orders.loadState.append) {
                is LoadState.Loading -> {
                    item { CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally)) }
                }
                is LoadState.Error -> {
                    item { Text(text = "加载更多失败: ${state.error.message}", color = Color.Red) }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun OrgScreen(viewModel: MainViewModel) {
    var idInput by remember { mutableStateOf("") }
    val alliance by viewModel.allianceInfo
    val corp by viewModel.corpInfo
    val loading by viewModel.loading
    val error by viewModel.error
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(scrollState)) {
        Text(text = stringResource(R.string.title_orgs), style = MaterialTheme.typography.headlineLarge)
        OutlinedTextField(
            value = idInput,
            onValueChange = { idInput = it },
            label = { Text(stringResource(R.string.org_id_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Button(
                onClick = { idInput.toIntOrNull()?.let { viewModel.fetchOrgInfo(it, true) } },
                modifier = Modifier.weight(1f).padding(end = 4.dp)
            ) { Text(stringResource(R.string.btn_fetch_alliance)) }
            Button(
                onClick = { idInput.toIntOrNull()?.let { viewModel.fetchOrgInfo(it, false) } },
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            ) { Text(stringResource(R.string.btn_fetch_corp)) }
        }

        if (loading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        error?.let { Text(text = it, color = Color.Red) }

        alliance?.let {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = "https://images.evetech.net/alliances/${idInput}/logo?size=128",
                        contentDescription = "Alliance Logo",
                        modifier = Modifier.size(100.dp)
                    )
                    Text(text = stringResource(R.string.org_name, it.name, it.ticker), style = MaterialTheme.typography.headlineSmall)
                    Text(text = stringResource(R.string.org_founded, it.dateFounded))
                    Text(text = stringResource(R.string.org_ceo, it.creatorId))
                }
            }
        }

        corp?.let {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = "https://images.evetech.net/corporations/${idInput}/logo?size=128",
                            contentDescription = "Corp Logo",
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        Text(text = stringResource(R.string.org_name, it.name, it.ticker), style = MaterialTheme.typography.headlineSmall)
                    }
                    Text(text = stringResource(R.string.org_members, it.memberCount))
                    Text(text = stringResource(R.string.org_tax, it.taxRate))
                    it.dateFounded?.let { date -> Text(stringResource(R.string.org_founded, date)) }
                    Text(text = stringResource(R.string.org_ceo, it.ceoId))
                    it.description?.let { desc ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = desc.replace(Regex("<.*?>"), ""), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun StateScreen(viewModel: MainViewModel) {
    val incursions by viewModel.incursions
    val campaigns by viewModel.campaigns
    val loading by viewModel.loading
    val error by viewModel.error
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) { viewModel.fetchGameState() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(scrollState)) {
        Text(text = stringResource(R.string.title_state), style = MaterialTheme.typography.headlineLarge)
        Button(onClick = { viewModel.fetchGameState() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_refresh_state))
        }

        if (loading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
        error?.let { Text(text = it, color = Color.Red) }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(R.string.incursions_label), style = MaterialTheme.typography.titleLarge)
        incursions.forEach { incursion ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.incursion_info, incursion.type, incursion.state, incursion.influence * 100),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(text = "集结星系 ID: ${incursion.stagingSolarSystemId}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(R.string.sovereignty_label), style = MaterialTheme.typography.titleLarge)
        campaigns.forEach { campaign ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.campaign_info, campaign.solarSystemId, campaign.eventType),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = stringResource(R.string.campaign_time, campaign.startTime), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun MarketOrderCard(order: EsiMarketOrder) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val typeText = if (order.isBuyOrder) stringResource(R.string.order_type_buy) else stringResource(R.string.order_type_sell)
            val typeColor = if (order.isBuyOrder) Color(0xFF4CAF50) else Color(0xFFF44336)
            
            Text(text = typeText, color = typeColor, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(end = 8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.order_price, order.price), style = MaterialTheme.typography.titleMedium)
                Text(text = stringResource(R.string.order_volume, order.volumeRemain), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun CharacterSearchSection(viewModel: MainViewModel) {
    val searchResult by viewModel.searchResult
    var searchQuery by remember { mutableStateOf("") }

    Text(text = stringResource(R.string.character_search), style = MaterialTheme.typography.headlineSmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text(stringResource(R.string.character_name)) },
            modifier = Modifier.weight(1f)
        )
        Button(onClick = { viewModel.searchCharacter(searchQuery) }) {
            Text(stringResource(R.string.btn_search))
        }
    }
    searchResult.forEach { CharacterCard(it) }
}

@Composable
fun LoreScreen(viewModel: MainViewModel) {
    val factions by viewModel.factions
    val races by viewModel.races
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) { viewModel.fetchLore() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(scrollState)) {
        Text(text = stringResource(R.string.title_lore), style = MaterialTheme.typography.headlineLarge)
        
        Text(text = stringResource(R.string.factions), style = MaterialTheme.typography.titleLarge)
        factions.forEach { faction ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = faction.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = faction.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(R.string.races), style = MaterialTheme.typography.titleLarge)
        races.forEach { race ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = race.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = race.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun StatusCard(status: EsiStatus) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = stringResource(R.string.server_status), style = MaterialTheme.typography.titleMedium)
            Text(text = stringResource(R.string.players, status.players))
            Text(text = stringResource(R.string.version, status.serverVersion))
        }
    }
}

@Composable
fun SystemKillCard(kill: SystemKillDisplay, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = kill.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.sec_status, kill.securityStatus),
                    color = getSecurityColor(kill.securityStatus),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = stringResource(R.string.kills_count, kill.shipKills), color = MaterialTheme.colorScheme.error)
                Text(text = stringResource(R.string.jumps_count, kill.shipJumps), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun CharacterCard(character: EsiCharacter) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://images.evetech.net/characters/${character.name}/portrait?size=128",
                contentDescription = "Character Portrait",
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.size(16.dp))
            Column {
                Text(text = character.name, style = MaterialTheme.typography.titleLarge)
                Text(text = stringResource(R.string.corp_id, character.corporationId))
            }
        }
    }
}

fun getSecurityColor(sec: Float): Color {
    return when {
        sec >= 0.5f -> Color(0xFF00FF00)
        sec > 0.0f -> Color(0xFFFFFF00)
        else -> Color(0xFFFF0000)
    }
}
