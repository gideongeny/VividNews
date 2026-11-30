package com.gideongeny.scrollable.ui.sports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.theme.EditorialRed
import com.gideongeny.scrollable.ui.theme.LivePulseRed
import com.gideongeny.scrollable.ui.theme.MarketGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

enum class SportCategory(val label: String, val endpoint: String, val isRaceOrIndividual: Boolean = false) {
    PREMIER_LEAGUE("Premier League", "soccer/eng.1/scoreboard"),
    CHAMPIONS_LEAGUE("UCL", "soccer/uefa.champions/scoreboard"),
    NBA("NBA", "basketball/nba/scoreboard"),
    F1("F1 Racing", "racing/f1/scoreboard", isRaceOrIndividual = true),
    TENNIS("ATP Tennis", "tennis/atp/scoreboard", isRaceOrIndividual = true)
}

data class TeamMatchItem(
    val id: String,
    val league: String,
    val statusText: String, // e.g., "LIVE 68'", "FT", "In 2h 15m"
    val isLive: Boolean,
    val isFinished: Boolean,
    val homeName: String,
    val homeBadge: String?,
    val homeScore: String,
    val awayName: String,
    val awayBadge: String?,
    val awayScore: String
)

data class RaceOrIndividualEntry(
    val position: String,
    val name: String,
    val teamOrCountry: String,
    val badgeUrl: String?,
    val metric: String // time, gap, or score
)

data class RaceOrIndividualEvent(
    val id: String,
    val eventTitle: String,
    val statusText: String,
    val isLive: Boolean,
    val entries: List<RaceOrIndividualEntry>
)

object SportsScoreFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchTeamMatches(category: SportCategory): List<TeamMatchItem> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://site.api.espn.com/apis/site/v2/sports/${category.endpoint}"
                val req = Request.Builder().url(url).header("User-Agent", "VividNews/1.0").build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string() ?: return@withContext emptyList()
                    val events = JSONObject(body).optJSONArray("events") ?: return@withContext emptyList()
                    val result = mutableListOf<TeamMatchItem>()
                    for (i in 0 until minOf(events.length(), 10)) {
                        val ev = events.getJSONObject(i)
                        val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                        val competitors = comp.optJSONArray("competitors") ?: continue
                        if (competitors.length() < 2) continue

                        val home = competitors.getJSONObject(0)
                        val away = competitors.getJSONObject(1)
                        val statusObj = comp.optJSONObject("status")
                        val typeObj = statusObj?.optJSONObject("type")
                        val state = typeObj?.optString("state", "pre") ?: "pre"
                        val shortDetail = typeObj?.optString("shortDetail", "") ?: ""
                        val startIso = ev.optString("date", "")

                        val isLive = state == "in"
                        val isFinished = state == "post"
                        val statusDisplay = when {
                            isLive -> "LIVE ${statusObj?.optString("displayClock", shortDetail)}".trim()
                            isFinished -> shortDetail.ifBlank { "FT" }
                            else -> formatCountdown(startIso, shortDetail)
                        }

                        result.add(
                            TeamMatchItem(
                                id = ev.optString("id", "$i"),
                                league = category.label,
                                statusText = statusDisplay,
                                isLive = isLive,
                                isFinished = isFinished,
                                homeName = home.optJSONObject("team")?.optString("shortDisplayName", "Home") ?: "Home",
                                homeBadge = home.optJSONObject("team")?.optString("logo"),
                                homeScore = if (state == "pre") "-" else home.optString("score", "0"),
                                awayName = away.optJSONObject("team")?.optString("shortDisplayName", "Away") ?: "Away",
                                awayBadge = away.optJSONObject("team")?.optString("logo"),
                                awayScore = if (state == "pre") "-" else away.optString("score", "0")
                            )
                        )
                    }
                    result
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun fetchIndividualOrRace(category: SportCategory): List<RaceOrIndividualEvent> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://site.api.espn.com/apis/site/v2/sports/${category.endpoint}"
                val req = Request.Builder().url(url).header("User-Agent", "VividNews/1.0").build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string() ?: return@withContext emptyList()
                    val events = JSONObject(body).optJSONArray("events") ?: return@withContext emptyList()
                    val list = mutableListOf<RaceOrIndividualEvent>()
                    for (i in 0 until minOf(events.length(), 4)) {
                        val ev = events.getJSONObject(i)
                        val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                        val statusType = comp.optJSONObject("status")?.optJSONObject("type")
                        val state = statusType?.optString("state", "pre") ?: "pre"
                        val detail = statusType?.optString("shortDetail", "") ?: ""
                        val competitors = comp.optJSONArray("competitors") ?: continue

                        val entries = mutableListOf<RaceOrIndividualEntry>()
                        for (j in 0 until minOf(competitors.length(), 5)) {
                            val c = competitors.getJSONObject(j)
                            val athlete = c.optJSONObject("athlete") ?: c.optJSONObject("team")
                            val name = athlete?.optString("displayName", "Competitor ${j + 1}") ?: "Competitor ${j + 1}"
                            val team = c.optJSONObject("team")?.optString("shortDisplayName")
                                ?: athlete?.optJSONObject("flag")?.optString("alt", "")
                                ?: ""
                            val badge = athlete?.optString("headshot")
                                ?: athlete?.optJSONObject("flag")?.optString("href")
                                ?: c.optJSONObject("team")?.optString("logo")
                            val score = c.optString("score", "")
                            entries.add(
                                RaceOrIndividualEntry(
                                    position = "P${c.optInt("order", j + 1)}",
                                    name = name,
                                    teamOrCountry = team,
                                    badgeUrl = badge,
                                    metric = score.ifBlank { if (state == "pre") "Scheduled" else "" }
                                )
                            )
                        }
                        list.add(
                            RaceOrIndividualEvent(
                                id = ev.optString("id", "$i"),
                                eventTitle = ev.optString("name", category.label),
                                statusText = if (state == "in") "LIVE" else formatCountdown(ev.optString("date", ""), detail),
                                isLive = state == "in",
                                entries = entries
                            )
                        )
                    }
                    list
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    private fun formatCountdown(iso: String, fallback: String): String {
        return try {
            val start = Instant.parse(iso)
            val now = Instant.now()
            val diff = Duration.between(now, start)
            when {
                diff.isNegative -> fallback.ifBlank { "FT" }
                diff.toHours() < 24 -> {
                    val h = diff.toHours()
                    val m = diff.toMinutes() % 60
                    if (h > 0) "In ${h}h ${m}m" else "In ${m}m"
                }
                else -> {
                    DateTimeFormatter.ofPattern("EEE HH:mm")
                        .withZone(ZoneId.systemDefault())
                        .format(start)
                }
            }
        } catch (_: Exception) {
            fallback.ifBlank { "Upcoming" }
        }
    }
}

@Composable
fun SportsMatchCenterSection(modifier: Modifier = Modifier) {
    var selectedCategory by remember { mutableStateOf(SportCategory.PREMIER_LEAGUE) }
    var teamMatches by remember { mutableStateOf<List<TeamMatchItem>>(emptyList()) }
    var raceEvents by remember { mutableStateOf<List<RaceOrIndividualEvent>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(selectedCategory) {
        isLoading = true
        if (selectedCategory.isRaceOrIndividual) {
            raceEvents = SportsScoreFetcher.fetchIndividualOrRace(selectedCategory)
            teamMatches = emptyList()
        } else {
            teamMatches = SportsScoreFetcher.fetchTeamMatches(selectedCategory)
            raceEvents = emptyList()
        }
        isLoading = false
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MATCH CENTER",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = EditorialRed
            )
            Text(
                text = "Live • Upcoming • Results",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SportCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = EditorialRed)
        } else if (selectedCategory.isRaceOrIndividual) {
            if (raceEvents.isEmpty()) {
                Text(
                    text = "No active ${selectedCategory.label} events right now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(raceEvents, key = { it.id }) { ev ->
                        RaceEventCard(ev)
                    }
                }
            }
        } else {
            if (teamMatches.isEmpty()) {
                Text(
                    text = "No ${selectedCategory.label} fixtures scheduled today.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(teamMatches, key = { it.id }) { match ->
                        TeamMatchCard(match)
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamMatchCard(match: TeamMatchItem) {
    LiquidGlassBox(
        modifier = Modifier.width(260.dp),
        alpha = 0.65f
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                match.isLive -> LivePulseRed.copy(alpha = 0.18f)
                                match.isFinished -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                else -> MarketGreen.copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = match.statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            match.isLive -> LivePulseRed
                            match.isFinished -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            else -> MarketGreen
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TeamColumn(name = match.homeName, badgeUrl = match.homeBadge, modifier = Modifier.weight(1f))
                Text(
                    text = "${match.homeScore} : ${match.awayScore}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                TeamColumn(name = match.awayName, badgeUrl = match.awayBadge, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TeamColumn(name: String, badgeUrl: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = badgeUrl,
            contentDescription = name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .padding(4.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RaceEventCard(event: RaceOrIndividualEvent) {
    LiquidGlassBox(
        modifier = Modifier.width(280.dp),
        alpha = 0.65f
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.eventTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = event.statusText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (event.isLive) LivePulseRed else EditorialRed
                )
            }
            event.entries.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = entry.position,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EditorialRed
                        )
                        if (!entry.badgeUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = entry.badgeUrl,
                                contentDescription = entry.name,
                                modifier = Modifier.size(20.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = entry.metric,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}
