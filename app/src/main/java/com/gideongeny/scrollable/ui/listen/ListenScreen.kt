package com.gideongeny.scrollable.ui.listen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gideongeny.scrollable.ui.theme.*
import android.content.ComponentName
import android.content.Intent
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.launch

// Curated list of top news podcasts with direct audio streams and high-quality imagery
data class NewsPodcast(
    val title: String,
    val publisher: String,
    val description: String,
    val imageUrl: String,
    val audioUrl: String,
    val category: String,
    val duration: String
)

private fun logo(id: String) = "file:///android_asset/logos/$id.png"

val FEATURED_PODCASTS = listOf(
    // ── WORLD / GLOBAL ──────────────────────────────────────────────────────
    NewsPodcast(
        "BBC World Service",
        "BBC Live",
        "Live 24/7 global news broadcasting from London.",
        logo("bbc_global"),
        "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service",
        "World",
        "LIVE"
    ),
    NewsPodcast(
        "NPR Live News",
        "National Public Radio",
        "Non-stop live news and cultural programming from the US and beyond.",
        logo("npr_news"),
        "https://npr-ice.streamguys1.com/live.mp3",
        "Morning Briefing",
        "LIVE"
    ),
    NewsPodcast(
        "Sky News Radio",
        "Sky UK",
        "Live rolling news and breaking stories from Sky News.",
        logo("sky_radio"),
        "https://skynewsradio.streamguys1.com/skynewsradio.aac",
        "Breaking",
        "LIVE"
    ),
    NewsPodcast(
        "LBC News UK",
        "Global Media & Entertainment",
        "Rolling UK and global news from LBC's award-winning newsroom.",
        logo("lbc_news"),
        "https://media-ice.musicradio.com/LBCNewsUKMP3",
        "Breaking",
        "LIVE"
    ),

    // ── AFRICA & KENYA ──────────────────────────────────────────────────────
    NewsPodcast(
        "RFI Afrique",
        "Radio France Internationale",
        "Breaking news from Africa and the globe in French and English.",
        logo("rfi_africa"),
        "https://rfimonde64k.ice.infomaniak.ch/rfimonde-64.mp3",
        "Africa",
        "LIVE"
    ),
    NewsPodcast(
        "Voice of America Africa",
        "VOA News",
        "Comprehensive news coverage across the African continent.",
        logo("voa_africa"),
        "https://playerservices.streamtheworld.com/api/livestream-redirect/VOAAFRMP3",
        "Africa",
        "LIVE"
    ),
    NewsPodcast(
        "BBC Africa Today",
        "BBC World Service",
        "In-depth news, interviews and analysis from across the African continent.",
        logo("bbc_africa_today"),
        "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service",
        "Africa",
        "LIVE"
    ),
    NewsPodcast(
        "DW Africa",
        "Deutsche Welle",
        "Stories and perspectives shaping Africa today from DW's Nairobi bureau.",
        logo("dw_africa"),
        "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
        "Africa",
        "LIVE"
    ),

    // ── KENYA (verified working) ─────────────────────────────────────────────
    NewsPodcast(
        "Citizen Radio Kenya",
        "Royal Media Services",
        "Kenya's most trusted news and talk radio live from Nairobi.",
        logo("citizen_radio"),
        "https://stream.zeno.fm/o2t4r73jn38uv",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Nation FM Kenya",
        "Nation Media Group",
        "Live news and current affairs from Kenya's Nation Media Group.",
        logo("nation_fm"),
        "http://stream.radiojar.com/3by7s8eg65quv",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "NRG Radio Kenya",
        "NRG Digital Media",
        "Kenya's hottest hits and entertainment — live from Nairobi.",
        logo("nation_fm"),
        "https://streamingv2.shoutcast.com/nrg-radio-ke",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "KBC Radio Kenya",
        "Kenya Broadcasting Corporation",
        "The national public broadcaster of Kenya — live news and information.",
        logo("bbc_global"),
        "http://stream.zeno.fm/ud2u96xst5quv",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Kameme FM",
        "MediaMax Network",
        "Kenya's leading Kikuyu-language radio — news, music and culture.",
        logo("citizen_radio"),
        "https://kamemefm-atunwadigital.streamguys1.com/kamemefm",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Radio Maisha Kenya",
        "Standard Media Group",
        "Swahili news, music and talk radio from Standard Group Kenya.",
        logo("radio_maisha"),
        "https://stream.zeno.fm/c56v5pqr4p8uv",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Campus Radio Kenya",
        "CRK",
        "Youth-focused radio with news, entertainment and campus life.",
        logo("nation_fm"),
        "https://stream.zenolive.com/mayn36v1v8quv.aac",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Radio Kaya",
        "Radio Kaya",
        "Coastal Kenya's top radio — Swahili & English news, jazz and tarab.",
        logo("radio_maisha"),
        "http://usa9-vn.mixstream.net:8084/;",
        "Kenya",
        "LIVE"
    ),
    NewsPodcast(
        "Hope FM Kenya",
        "Hope FM",
        "Inspirational Christian radio broadcasting from Nairobi.",
        logo("bbc_global"),
        "https://stream.zeno.fm/e34h1cbrmeruv",
        "Kenya",
        "LIVE"
    ),

    // ── POLITICS ────────────────────────────────────────────────────────────
    NewsPodcast(
        "WNYC AM820 Politics",
        "WNYC New York",
        "Live political coverage and in-depth reporting from WNYC.",
        logo("npr_news"),
        "https://fm939.wnyc.org/wnycam",
        "Politics",
        "LIVE"
    ),
    NewsPodcast(
        "France 24 English",
        "France Télévisions",
        "International news in English from France 24 live.",
        logo("france24_en"),
        "https://stream.france24.com/hls/live/2037925/F24_EN_LO_HLS/master.m3u8",
        "World",
        "LIVE"
    ),
    NewsPodcast(
        "TRT World Radio",
        "Turkish Radio and Television",
        "International news perspectives from TRT World live.",
        logo("trt_world"),
        "https://trtworldlive.akamaized.net/hls/live/571320/trtworldlive/master.m3u8",
        "World",
        "LIVE"
    ),
    NewsPodcast(
        "Al Jazeera English Radio",
        "Al Jazeera Media Network",
        "Live radio news from Al Jazeera's global network of correspondents.",
        logo("bbc_global"),
        "https://live-hls-web-aje.getaj.net/AJE/index.m3u8",
        "World",
        "LIVE"
    ),

    // ── ANALYSIS ────────────────────────────────────────────────────────────
    NewsPodcast(
        "DW English Global",
        "Deutsche Welle",
        "Analysis and reporting from one of Europe's top international broadcasters.",
        logo("dw_news"),
        "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
        "Analysis",
        "LIVE"
    )
)


@Composable
fun ListenScreen() {
    val context = LocalContext.current
    var activeListenTab by remember { mutableStateOf(0) } // 0 = Live Radio, 1 = Podcasts
    var selectedCategory by remember { mutableStateOf("All") }

    var currentPlayingPodcast by remember { mutableStateOf<NewsPodcast?>(null) }
    var isPlayerPlaying by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var controller by remember { mutableStateOf<MediaController?>(null) }
    var controllerFuture by remember { mutableStateOf<ListenableFuture<MediaController>?>(null) }

    DisposableEffect(Unit) {
        val sessionToken = SessionToken(context, ComponentName(context, RadioService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            controller = future.get()
            controller?.addListener(object : androidx.media3.common.Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    isPlayerPlaying = isPlaying
                }
            })
        }, MoreExecutors.directExecutor())
        onDispose {
            MediaController.releaseFuture(future)
        }
    }

    val categories = listOf("All", "Kenya", "Africa", "World", "Politics", "Breaking", "Morning Briefing", "Analysis")

    val filteredPodcasts = if (selectedCategory == "All") FEATURED_PODCASTS
        else FEATURED_PODCASTS.filter { it.category == selectedCategory }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Listen",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Icon(Icons.Default.Mic, contentDescription = null, tint = PrimaryGradientEnd, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (activeListenTab == 0) "Live Radio & News Streams" else "Podcasts • Stream or Download Offline",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(0.55f)
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = activeListenTab == 0,
                    onClick = { activeListenTab = 0 },
                    label = { Text("Live Radio") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EditorialRed,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = activeListenTab == 1,
                    onClick = { activeListenTab = 1 },
                    label = { Text("Podcasts (Offline)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EditorialRed,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(Modifier.height(10.dp))

            if (activeListenTab == 1) {
                PodcastsTabContent(modifier = Modifier.weight(1f))
            } else {
            // Category filters
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories.size) { i ->
                    FilterChip(
                        selected = selectedCategory == categories[i],
                        onClick = { selectedCategory = categories[i] },
                        label = { Text(categories[i]) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryGradientEnd,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero banner — loaded from assets via Coil
                item {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("file:///android_asset/listen_banner.png")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Live Radio & Podcasts",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
                itemsIndexed(filteredPodcasts) { _, podcast ->
                    val isThisPlaying = currentPlayingPodcast == podcast && isPlayerPlaying
                    PodcastCard(
                        podcast = podcast,
                        isPlaying = isThisPlaying,
                        onListen = {
                            if (currentPlayingPodcast == podcast) {
                                if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                            } else {
                                controller?.setMediaItem(MediaItem.fromUri(podcast.audioUrl))
                                controller?.prepare()
                                controller?.play()
                                currentPlayingPodcast = podcast
                            }
                        },
                        onShare = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Listening to ${podcast.title} on VividNews: ${podcast.audioUrl}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share station via"))
                        }
                    )
                }
            }
            }
        }

        // Mini Audio Player at the bottom
        AnimatedVisibility(
            visible = currentPlayingPodcast != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            currentPlayingPodcast?.let { podcast ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryGradientStart.copy(alpha = 0.9f), PrimaryGradientEnd.copy(alpha = 0.9f))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(podcast.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = podcast.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                podcast.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Now Playing • LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (controller?.isPlaying == true) controller?.pause() else controller?.play()
                            }
                        ) {
                            Icon(
                                if (isPlayerPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } // Close Row
                } // Close Box
            } // Close let
        } // Close AnimatedVisibility

        // Scroll to Top FAB
        AnimatedVisibility(
            visible = listState.firstVisibleItemIndex > 0,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 80.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                },
                containerColor = PrimaryGradientEnd,
                contentColor = androidx.compose.ui.graphics.Color.White
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.KeyboardArrowUp,
                    contentDescription = "Scroll to top"
                )
            }
        }
    } // Close Box
}

@Composable
fun PodcastCard(
    podcast: NewsPodcast,
    isPlaying: Boolean,
    onListen: () -> Unit,
    onShare: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(CardBackground.copy(0.95f), SurfaceColor.copy(0.9f))
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(Color.White.copy(0.12f), Color.Transparent)),
                RoundedCornerShape(20.dp)
            )
            .clickable { onListen() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Channel logo/image — using Coil's crossfade for smooth loading
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(podcast.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = podcast.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = podcast.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = podcast.publisher,
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryGradientEnd
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = podcast.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryGradientEnd.copy(0.15f)
                    ) {
                        Text(
                            podcast.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGradientEnd
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            podcast.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(PrimaryGradientStart, PrimaryGradientEnd))
                    )
                    .clickable { onListen() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
