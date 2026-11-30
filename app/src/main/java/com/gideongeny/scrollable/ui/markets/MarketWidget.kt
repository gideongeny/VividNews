package com.gideongeny.scrollable.ui.markets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.theme.MarketGreen
import com.gideongeny.scrollable.ui.theme.MarketRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class StockQuote(
    val symbol: String,
    val displayName: String,
    val price: Double,
    val previousClose: Double,
    val changePercent: Double,
    val currency: String,
    val points: List<Double>
)

object MarketFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    val defaultSymbols = listOf(
        "^GSPC" to "S&P 500",
        "^IXIC" to "NASDAQ",
        "^DJI" to "DOW 30",
        "^FTSE" to "FTSE 100",
        "AAPL" to "Apple",
        "NVDA" to "NVIDIA",
        "BTC-USD" to "Bitcoin"
    )

    suspend fun fetchQuotes(): List<StockQuote> = withContext(Dispatchers.IO) {
        defaultSymbols.mapNotNull { (symbol, name) ->
            fetchSingleQuote(symbol, name)
        }
    }

    suspend fun fetchSingleQuote(symbol: String, displayName: String): StockQuote? =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://query1.finance.yahoo.com/v8/finance/chart/$symbol?range=1d&interval=15m"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val body = resp.body?.string() ?: return@withContext null
                    val json = JSONObject(body)
                    val result = json.getJSONObject("chart")
                        .getJSONArray("result")
                        .getJSONObject(0)
                    val meta = result.getJSONObject("meta")
                    val price = meta.optDouble("regularMarketPrice", 0.0)
                    val prevClose = meta.optDouble("chartPreviousClose", price)
                    val currency = meta.optString("currency", "USD")
                    val changePct = if (prevClose > 0.0) ((price - prevClose) / prevClose) * 100.0 else 0.0

                    val closes = result.getJSONObject("indicators")
                        .getJSONArray("quote")
                        .getJSONObject(0)
                        .optJSONArray("close")

                    val pts = mutableListOf<Double>()
                    if (closes != null) {
                        for (i in 0 until closes.length()) {
                            if (!closes.isNull(i)) {
                                pts.add(closes.getDouble(i))
                            }
                        }
                    }
                    if (pts.isEmpty() && price > 0.0) {
                        pts.add(prevClose)
                        pts.add(price)
                    }
                    StockQuote(
                        symbol = symbol,
                        displayName = displayName,
                        price = price,
                        previousClose = prevClose,
                        changePercent = changePct,
                        currency = currency,
                        points = pts
                    )
                }
            } catch (_: Exception) {
                null
            }
        }
}

@Composable
fun BusinessMarketsSection(modifier: Modifier = Modifier) {
    var quotes by remember { mutableStateOf<List<StockQuote>>(emptyList()) }
    var selectedSymbol by remember { mutableStateOf("^GSPC") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        val fetched = MarketFetcher.fetchQuotes()
        quotes = fetched
        if (fetched.isNotEmpty() && fetched.none { it.symbol == selectedSymbol }) {
            selectedSymbol = fetched.first().symbol
        }
        isLoading = false
    }

    val activeQuote = quotes.find { it.symbol == selectedSymbol } ?: quotes.firstOrNull()

    LiquidGlassBox(
        modifier = modifier.fillMaxWidth(),
        alpha = 0.65f
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MARKETS LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Global Exchanges",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (activeQuote != null) {
                    val isUp = activeQuote.changePercent >= 0
                    val badgeColor = if (isUp) MarketGreen else MarketRed
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%s%.2f%%",
                                if (isUp) "+" else "",
                                activeQuote.changePercent
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor
                        )
                    }
                }
            }

            if (isLoading && quotes.isEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (activeQuote != null) {
                // Ticker selector strip (Apple Stocks style)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quotes, key = { it.symbol }) { q ->
                        val selected = q.symbol == activeQuote.symbol
                        val up = q.changePercent >= 0
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                                )
                                .clickable { selectedSymbol = q.symbol }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = q.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.2f (%s%.2f%%)",
                                    q.price,
                                    if (up) "+" else "",
                                    q.changePercent
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (up) MarketGreen else MarketRed
                            )
                        }
                    }
                }

                // Selected Stock Header + Scrubbing Chart
                var scrubbedIndex by remember(activeQuote.symbol) { mutableStateOf<Int?>(null) }
                val displayPrice = scrubbedIndex?.let { idx ->
                    activeQuote.points.getOrNull(idx)
                } ?: activeQuote.price

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = activeQuote.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = activeQuote.symbol,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.2f %s", displayPrice, activeQuote.currency),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                AppleStyleStockChart(
                    points = activeQuote.points,
                    previousClose = activeQuote.previousClose,
                    isPositive = activeQuote.changePercent >= 0,
                    scrubbedIndex = scrubbedIndex,
                    onScrub = { scrubbedIndex = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                )
            } else {
                Text(
                    text = "Market feed temporarily unavailable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun AppleStyleStockChart(
    points: List<Double>,
    previousClose: Double,
    isPositive: Boolean,
    scrubbedIndex: Int?,
    onScrub: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return
    val lineColor = if (isPositive) MarketGreen else MarketRed
    val minVal = minOf(points.minOrNull() ?: 0.0, previousClose)
    val maxVal = maxOf(points.maxOrNull() ?: 1.0, previousClose)
    val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

    Canvas(
        modifier = modifier.pointerInput(points) {
            detectHorizontalDragGestures(
                onDragEnd = { onScrub(null) },
                onDragCancel = { onScrub(null) },
                onHorizontalDrag = { change, _ ->
                    val ratio = (change.position.x / size.width).coerceIn(0f, 1f)
                    val idx = (ratio * (points.size - 1)).toInt().coerceIn(0, points.size - 1)
                    onScrub(idx)
                }
            )
        }
    ) {
        val w = size.width
        val h = size.height
        val padY = 8.dp.toPx()
        val usableH = (h - padY * 2).coerceAtLeast(1f)

        fun yFor(value: Double): Float {
            val norm = ((value - minVal) / range).toFloat()
            return h - padY - (norm * usableH)
        }

        // Dashed previous-close reference line
        val prevY = yFor(previousClose)
        drawLine(
            color = Color.Gray.copy(alpha = 0.45f),
            start = Offset(0f, prevY),
            end = Offset(w, prevY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { idx, value ->
            val x = (idx.toFloat() / (points.size - 1)) * w
            val y = yFor(value)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == points.lastIndex) {
                fillPath.lineTo(x, h)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)
            )
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        scrubbedIndex?.let { idx ->
            val sx = (idx.toFloat() / (points.size - 1)) * w
            val sy = yFor(points[idx])
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(sx, 0f),
                end = Offset(sx, h),
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(
                color = lineColor,
                radius = 5.dp.toPx(),
                center = Offset(sx, sy)
            )
        }
    }
}
