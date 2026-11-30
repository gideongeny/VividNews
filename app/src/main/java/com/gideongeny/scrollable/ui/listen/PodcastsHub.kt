package com.gideongeny.scrollable.ui.listen

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.theme.EditorialRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class PodcastEpisode(
    val id: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val durationLabel: String,
    val directAudioUrl: String? = null, // Direct MP3/M4A if RSS, or resolved via Piped
    val youtubeVideoId: String? = null  // Open-source YouTube Piped ID
)

object PodcastRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Open-source Piped instances for YouTube podcast discovery & audio stream extraction
    private val pipedInstances = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://piped-api.garudalinux.org"
    )

    val curatedPodcasts = listOf(
        PodcastEpisode(
            id = "yt_ted_daily",
            title = "Global News & Ideas Daily",
            channelName = "NPR News Now",
            thumbnailUrl = "https://media.npr.org/assets/img/2018/08/03/npr_news_now_square.png",
            durationLabel = "5 min",
            directAudioUrl = "https://play.podtrac.com/npr-500005/edge1.pod.npr.org/anon.npr-mp3/npr/news/newscast.mp3"
        ),
        PodcastEpisode(
            id = "bbc_global_podcast",
            title = "BBC Global News Podcast",
            channelName = "BBC World Service",
            thumbnailUrl = "https://ichef.bbci.co.uk/images/ic/640x640/p02909s7.jpg",
            durationLabel = "30 min",
            directAudioUrl = "https://open.live.bbc.co.uk/mediaselector/6/redir/version/2.0/mediaset/audio-nondrm-download/proto/https/vpid/p02nq0gn.mp3"
        )
    )

    private fun trySearchInstance(base: String, encoded: String): List<PodcastEpisode>? {
        return try {
            val req = Request.Builder()
                .url("$base/search?q=$encoded&filter=videos")
                .header("User-Agent", "VividNews/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val items: JSONArray = JSONObject(body).optJSONArray("items") ?: return null
                val list = mutableListOf<PodcastEpisode>()
                for (i in 0 until minOf(items.length(), 15)) {
                    val obj = items.getJSONObject(i)
                    val url = obj.optString("url", "")
                    val videoId = url.substringAfter("v=", "")
                    if (videoId.isBlank()) continue
                    val durSec = obj.optInt("duration", 0)
                    val durLabel = if (durSec > 0) "${durSec / 60} min" else "Podcast"
                    list.add(
                        PodcastEpisode(
                            id = "yt_$videoId",
                            title = obj.optString("title", "Podcast Episode"),
                            channelName = obj.optString("uploaderName", "YouTube Podcast"),
                            thumbnailUrl = obj.optString("thumbnail", ""),
                            durationLabel = durLabel,
                            youtubeVideoId = videoId
                        )
                    )
                }
                list.takeIf { it.isNotEmpty() }
            }
        } catch (_: Exception) { null }
    }

    private fun tryResolveFromInstance(base: String, vid: String): String? {
        return try {
            val req = Request.Builder().url("$base/streams/$vid").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val streams = JSONObject(body).optJSONArray("audioStreams") ?: return null
                var bestUrl: String? = null
                var bestBitrate = -1
                for (i in 0 until streams.length()) {
                    val s = streams.getJSONObject(i)
                    val url = s.optString("url", "")
                    val bitrate = s.optInt("bitrate", 0)
                    if (url.isNotBlank() && bitrate > bestBitrate) {
                        bestBitrate = bitrate
                        bestUrl = url
                    }
                }
                bestUrl
            }
        } catch (_: Exception) { null }
    }

    suspend fun searchYouTubePodcasts(query: String): List<PodcastEpisode> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode("$query podcast", "UTF-8")
        for (base in pipedInstances) {
            val result = trySearchInstance(base, encoded)
            if (result != null) return@withContext result
        }
        curatedPodcasts
    }

    suspend fun resolveAudioStreamUrl(episode: PodcastEpisode): String? = withContext(Dispatchers.IO) {
        if (!episode.directAudioUrl.isNullOrBlank()) return@withContext episode.directAudioUrl
        val vid = episode.youtubeVideoId ?: return@withContext null
        for (base in pipedInstances) {
            val result = tryResolveFromInstance(base, vid)
            if (result != null) return@withContext result
        }
        null
    }

    fun getOfflineFile(context: Context, episodeId: String): File {
        val dir = File(context.filesDir, "podcasts")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$episodeId.m4a")
    }

    fun isDownloaded(context: Context, episodeId: String): Boolean {
        val f = getOfflineFile(context, episodeId)
        return f.exists() && f.length() > 1024L
    }

    suspend fun downloadEpisode(context: Context, episode: PodcastEpisode): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val streamUrl = resolveAudioStreamUrl(episode) ?: return@withContext false
                val target = getOfflineFile(context, episode.id)
                val req = Request.Builder().url(streamUrl).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext false
                    val body = resp.body ?: return@withContext false
                    body.byteStream().use { input ->
                        target.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    true
                }
            } catch (_: Exception) {
                false
            }
        }
}

@Composable
fun PodcastsTabContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("world news") }
    var episodes by remember { mutableStateOf(PodcastRepository.curatedPodcasts) }
    var isSearching by remember { mutableStateOf(false) }
    var activeEpisode by remember { mutableStateOf<PodcastEpisode?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var downloadingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var downloadedIds by remember {
        mutableStateOf(
            PodcastRepository.curatedPodcasts
                .filter { PodcastRepository.isDownloaded(context, it.id) }
                .map { it.id }
                .toSet()
        )
    }

    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    LaunchedEffect(Unit) {
        isSearching = true
        val ytResults = PodcastRepository.searchYouTubePodcasts("world news")
        episodes = (PodcastRepository.curatedPodcasts + ytResults).distinctBy { it.id }
        downloadedIds = episodes.filter { PodcastRepository.isDownloaded(context, it.id) }.map { it.id }.toSet()
        isSearching = false
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search bar for open-source YouTube Podcasts
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search podcasts (News, Tech, Business, Sports)...") },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = {
                    scope.launch {
                        isSearching = true
                        val res = PodcastRepository.searchYouTubePodcasts(searchQuery.ifBlank { "world news" })
                        episodes = res
                        downloadedIds = res.filter { PodcastRepository.isDownloaded(context, it.id) }.map { it.id }.toSet()
                        isSearching = false
                    }
                }) {
                    Icon(Icons.Default.Search, contentDescription = "Search Podcasts")
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        if (isSearching) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = EditorialRed)
            Spacer(Modifier.height(8.dp))
        }

        // Mini-player when an episode is selected
        activeEpisode?.let { ep ->
            LiquidGlassBox(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                alpha = 0.72f
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = ep.thumbnailUrl,
                        contentDescription = ep.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            ep.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (ep.id in downloadedIds) "${ep.channelName} • Offline" else ep.channelName,
                            style = MaterialTheme.typography.labelSmall,
                            color = EditorialRed
                        )
                    }
                    IconButton(onClick = {
                        if (isPlaying) {
                            player.pause()
                            isPlaying = false
                        } else {
                            player.play()
                            isPlaying = true
                        }
                    }) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause"
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(episodes, key = { it.id }) { ep ->
                val isDownloaded = ep.id in downloadedIds
                val isDownloading = ep.id in downloadingIds
                val isCurrent = activeEpisode?.id == ep.id

                LiquidGlassBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch {
                                activeEpisode = ep
                                val localFile = PodcastRepository.getOfflineFile(context, ep.id)
                                val uri = if (localFile.exists() && localFile.length() > 1024L) {
                                    Uri.fromFile(localFile)
                                } else {
                                    val resolved = PodcastRepository.resolveAudioStreamUrl(ep) ?: return@launch
                                    Uri.parse(resolved)
                                }
                                player.setMediaItem(MediaItem.fromUri(uri))
                                player.prepare()
                                player.playWhenReady = true
                                isPlaying = true
                            }
                        },
                    alpha = 0.60f
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = ep.thumbnailUrl,
                            contentDescription = ep.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ep.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${ep.channelName} • ${ep.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        if (isDownloading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = EditorialRed)
                        } else {
                            IconButton(onClick = {
                                if (!isDownloaded) {
                                    scope.launch {
                                        downloadingIds = downloadingIds + ep.id
                                        val ok = PodcastRepository.downloadEpisode(context, ep)
                                        downloadingIds = downloadingIds - ep.id
                                        if (ok) downloadedIds = downloadedIds + ep.id
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                                    contentDescription = if (isDownloaded) "Downloaded" else "Download for offline",
                                    tint = if (isDownloaded) EditorialRed else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent && isPlaying) EditorialRed else EditorialRed.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCurrent && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isCurrent && isPlaying) Color.White else EditorialRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
