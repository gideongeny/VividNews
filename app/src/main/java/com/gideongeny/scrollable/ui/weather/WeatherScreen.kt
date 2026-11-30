package com.gideongeny.scrollable.ui.weather

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gideongeny.scrollable.data.remote.GLOBAL_CITIES
import com.gideongeny.scrollable.data.remote.WeatherCity
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.components.LiquidGlassPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class WeatherEffectType {
    SUNSHINE, RAIN, STORM, SNOW, CLOUDY
}

data class DailyForecast(
    val dayName: String,
    val conditionLabel: String,
    val effect: WeatherEffectType,
    val tempMax: Double,
    val tempMin: Double
)

data class DetailedCityForecast(
    val currentTemp: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windKmh: Double,
    val conditionLabel: String,
    val effect: WeatherEffectType,
    val weekly: List<DailyForecast>
)

private object OpenMeteoFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchForecast(lat: Double, lon: Double): DetailedCityForecast? =
        withContext(Dispatchers.IO) {
            try {
                val url =
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                        "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
                        "&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto"
                val req = Request.Builder().url(url).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val body = resp.body?.string() ?: return@withContext null
                    val root = JSONObject(body)
                    val cur = root.getJSONObject("current")
                    val curCode = cur.optInt("weather_code", 0)
                    val curTemp = cur.optDouble("temperature_2m", 20.0)
                    val (curLabel, curEffect) = mapWmoCode(curCode, curTemp)

                    val daily = root.getJSONObject("daily")
                    val dates = daily.getJSONArray("time")
                    val codes = daily.getJSONArray("weather_code")
                    val maxes = daily.getJSONArray("temperature_2m_max")
                    val mins = daily.getJSONArray("temperature_2m_min")

                    val weeklyList = mutableListOf<DailyForecast>()
                    for (i in 0 until dates.length()) {
                        val dateStr = dates.getString(i)
                        val dayLabel = if (i == 0) "Today" else {
                            try {
                                LocalDate.parse(dateStr).dayOfWeek
                                    .getDisplayName(TextStyle.SHORT, Locale.getDefault())
                            } catch (_: Exception) {
                                dateStr
                            }
                        }
                        val tMax = maxes.getDouble(i)
                        val tMin = mins.getDouble(i)
                        val (dLabel, dEffect) = mapWmoCode(codes.getInt(i), tMax)
                        weeklyList.add(DailyForecast(dayLabel, dLabel, dEffect, tMax, tMin))
                    }

                    DetailedCityForecast(
                        currentTemp = curTemp,
                        feelsLike = cur.optDouble("apparent_temperature", curTemp),
                        humidity = cur.optInt("relative_humidity_2m", 50),
                        windKmh = cur.optDouble("wind_speed_10m", 10.0),
                        conditionLabel = curLabel,
                        effect = curEffect,
                        weekly = weeklyList
                    )
                }
            } catch (_: Exception) {
                null
            }
        }

    private fun mapWmoCode(code: Int, tempC: Double): Pair<String, WeatherEffectType> = when (code) {
        0, 1 -> "Clear & Sunny" to WeatherEffectType.SUNSHINE
        2, 3 -> "Partly Cloudy" to WeatherEffectType.CLOUDY
        45, 48 -> "Misty / Fog" to WeatherEffectType.CLOUDY
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rain Showers" to WeatherEffectType.RAIN
        71, 73, 75, 77, 85, 86 -> "Snow & Winter" to WeatherEffectType.SNOW
        95, 96, 99 -> "Thunderstorm" to WeatherEffectType.STORM
        else -> if (tempC <= 2.0) "Winter Chill" to WeatherEffectType.SNOW else "Fair" to WeatherEffectType.SUNSHINE
    }
}

@Composable
fun WeatherScreen(
    initialCityName: String? = null,
    onBack: (() -> Unit)? = null
) {
    val featuredCities = remember {
        GLOBAL_CITIES.distinctBy { it.name }.take(20)
    }
    var selectedCity by remember(initialCityName) {
        mutableStateOf(
            GLOBAL_CITIES.find { it.name.equals(initialCityName, ignoreCase = true) }
                ?: GLOBAL_CITIES.find { it.name == "Nairobi" }
                ?: GLOBAL_CITIES.first()
        )
    }
    var forecast by remember { mutableStateOf<DetailedCityForecast?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(selectedCity) {
        isLoading = true
        forecast = OpenMeteoFetcher.fetchForecast(selectedCity.latitude, selectedCity.longitude)
        isLoading = false
    }

    val activeEffect = forecast?.effect ?: WeatherEffectType.SUNSHINE

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0D12))) {
        // City skyline background image
        AsyncImage(
            model = selectedCity.imageUrl,
            contentDescription = selectedCity.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric gradient scrim tuned to weather type
        val scrimTop = when (activeEffect) {
            WeatherEffectType.SUNSHINE -> Color(0xFF0F2942).copy(alpha = 0.58f)
            WeatherEffectType.RAIN -> Color(0xFF0E1B2A).copy(alpha = 0.72f)
            WeatherEffectType.STORM -> Color(0xFF0B0E17).copy(alpha = 0.80f)
            WeatherEffectType.SNOW -> Color(0xFF1A293B).copy(alpha = 0.65f)
            WeatherEffectType.CLOUDY -> Color(0xFF1B222C).copy(alpha = 0.68f)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(scrimTop, Color(0xFF07090D).copy(alpha = 0.88f))
                    )
                )
        )

        // Live animated weather particle Canvas (Rain drops, Lightning, Snowflakes, Sunshine rays, Clouds)
        WeatherParticleCanvas(
            effect = activeEffect,
            modifier = Modifier.fillMaxSize()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar + City switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (onBack != null) {
                        LiquidGlassPill(darkOverlay = true, onClick = onBack) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Back", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else {
                        Text(
                            text = "Weather",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    LiquidGlassPill(darkOverlay = true) {
                        Text(
                            text = "${selectedCity.name}, ${selectedCity.country}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(featuredCities, key = { it.name }) { city ->
                        val isSel = city.name == selectedCity.name
                        LiquidGlassPill(
                            darkOverlay = !isSel,
                            onClick = { selectedCity = city }
                        ) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSel) Color(0xFF0B0D10) else Color.White
                            )
                        }
                    }
                }
            }

            // Hero Current Weather Display
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = selectedCity.name,
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    if (isLoading && forecast == null) {
                        Spacer(Modifier.height(16.dp))
                        CircularProgressIndicator(color = Color.White)
                    } else if (forecast != null) {
                        val f = forecast!!
                        Text(
                            text = "${f.currentTemp.toInt()}°",
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Thin,
                            color = Color.White
                        )
                        Text(
                            text = f.conditionLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        f.weekly.firstOrNull()?.let { today ->
                            Text(
                                text = "H:${today.tempMax.toInt()}°  L:${today.tempMin.toInt()}°",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }

            // Atmospheric Metrics Row (Feels Like, Humidity, Wind)
            forecast?.let { f ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricGlassTile(
                            icon = { Icon(Icons.Default.Thermostat, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                            label = "FEELS LIKE",
                            value = "${f.feelsLike.toInt()}°C",
                            modifier = Modifier.weight(1f)
                        )
                        MetricGlassTile(
                            icon = { Icon(Icons.Default.WaterDrop, null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp)) },
                            label = "HUMIDITY",
                            value = "${f.humidity}%",
                            modifier = Modifier.weight(1f)
                        )
                        MetricGlassTile(
                            icon = { Icon(Icons.Default.Air, null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp)) },
                            label = "WIND",
                            value = "${f.windKmh.toInt()} km/h",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 7-Day Weekly Forecast Card
                item {
                    LiquidGlassBox(
                        modifier = Modifier.fillMaxWidth(),
                        darkOverlay = true,
                        alpha = 0.45f
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "7-DAY FORECAST",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            val weekMin = f.weekly.minOfOrNull { it.tempMin } ?: 0.0
                            val weekMax = (f.weekly.maxOfOrNull { it.tempMax } ?: 30.0).coerceAtLeast(weekMin + 1.0)

                            f.weekly.forEachIndexed { idx, day ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = day.dayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.width(58.dp)
                                    )
                                    Text(
                                        text = day.conditionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${day.tempMin.toInt()}°",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.width(34.dp)
                                    )
                                    // Temperature range bar
                                    Box(
                                        modifier = Modifier
                                            .width(74.dp)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color.White.copy(alpha = 0.15f))
                                    ) {
                                        val startFrac = ((day.tempMin - weekMin) / (weekMax - weekMin)).toFloat().coerceIn(0f, 1f)
                                        val endFrac = ((day.tempMax - weekMin) / (weekMax - weekMin)).toFloat().coerceIn(startFrac + 0.08f, 1f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(endFrac)
                                                .padding(start = (startFrac * 50).dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF38BDF8), Color(0xFFF59E0B))
                                                    )
                                                )
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${day.tempMax.toInt()}°",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                if (idx < f.weekly.lastIndex) {
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricGlassTile(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassBox(modifier = modifier, darkOverlay = true, alpha = 0.42f) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                icon()
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            }
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
        }
    }
}

private data class WeatherParticle(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val drift: Float
)

@Composable
private fun WeatherParticleCanvas(effect: WeatherEffectType, modifier: Modifier = Modifier) {
    val particles = remember(effect) {
        val count = when (effect) {
            WeatherEffectType.RAIN, WeatherEffectType.STORM -> 95
            WeatherEffectType.SNOW -> 70
            WeatherEffectType.CLOUDY -> 14
            WeatherEffectType.SUNSHINE -> 10
        }
        List(count) {
            WeatherParticle(
                xFrac = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.4f + Random.nextFloat() * 0.9f,
                size = 2f + Random.nextFloat() * 5f,
                drift = (Random.nextFloat() - 0.5f) * 0.15f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "weatherAnim")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weatherProgress"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (effect) {
            WeatherEffectType.RAIN, WeatherEffectType.STORM -> {
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed * 2.2f) % 1f) * h
                    val x = ((p.xFrac + progress * 0.08f) % 1f) * w
                    drawLine(
                        color = Color(0xFFA5D8FF).copy(alpha = 0.48f),
                        start = Offset(x, y),
                        end = Offset(x - 6f, y + 18f + p.size * 2f),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round
                    )
                }
                // Subtle periodic lightning flash in STORM mode
                if (effect == WeatherEffectType.STORM && (progress in 0.42f..0.44f || progress in 0.46f..0.475f)) {
                    drawRect(color = Color.White.copy(alpha = 0.18f))
                }
            }

            WeatherEffectType.SNOW -> {
                particles.forEach { p ->
                    val y = ((p.yOffset + progress * p.speed * 0.85f) % 1f) * h
                    val sway = sin((progress * 6.28f + p.yOffset * 10f).toDouble()).toFloat() * 18f
                    val x = (p.xFrac * w + sway).coerceIn(0f, w)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.72f),
                        radius = p.size,
                        center = Offset(x, y)
                    )
                }
            }

            WeatherEffectType.SUNSHINE -> {
                val sunCenter = Offset(w * 0.85f, h * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFDE047).copy(alpha = 0.38f * pulse),
                            Color(0xFFF59E0B).copy(alpha = 0.12f * pulse),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = w * 0.55f
                    ),
                    radius = w * 0.55f,
                    center = sunCenter
                )
                for (i in 0 until 8) {
                    val angle = (i * 45f + progress * 30f) * (Math.PI / 180.0)
                    val endX = sunCenter.x + cos(angle).toFloat() * w * 0.45f
                    val endY = sunCenter.y + sin(angle).toFloat() * w * 0.45f
                    drawLine(
                        color = Color(0xFFFEF08A).copy(alpha = 0.10f * pulse),
                        start = sunCenter,
                        end = Offset(endX, endY),
                        strokeWidth = 24f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherEffectType.CLOUDY -> {
                particles.forEach { p ->
                    val x = ((p.xFrac + progress * 0.25f) % 1.2f - 0.1f) * w
                    val y = p.yOffset * h * 0.45f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = 70f + p.size * 18f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
