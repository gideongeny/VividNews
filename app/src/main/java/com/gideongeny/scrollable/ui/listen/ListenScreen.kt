package com.gideongeny.scrollable.ui.listen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.gideongeny.scrollable.ui.theme.*

// Curated list of top news podcasts with direct audio streams and reliable imagery
data class NewsPodcast(
    val title: String,
    val publisher: String,
    val description: String,
    val imageUrl: String,
    val audioUrl: String,
    val category: String,
    val duration: String
)

val FEATURED_PODCASTS = listOf(
    NewsPodcast(
        "BBC World Service",
        "BBC Live",
        "Live 24/7 global news broadcasting from London.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/BBC_World_Service_logo.svg/640px-BBC_World_Service_logo.svg.png",
        "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service",
        "World",
        "LIVE"
    ),
    NewsPodcast(
        "NPR Live News",
        "National Public Radio",
        "Non-stop live news and cultural programming from the US and beyond.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d7/National_Public_Radio_logo.svg/640px-National_Public_Radio_logo.svg.png",
        "https://npr-ice.streamguys1.com/npr-live",
        "Morning Briefing",
        "LIVE"
    ),
    NewsPodcast(
        "LBC News",
        "Global Media",
        "Rolling UK and global news continuously updated.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6f/LBC_logo_2024.svg/330px-LBC_logo_2024.svg.png",
        "https://media-ice.musicradio.com/LBCUKMP3",
        "Breaking",
        "LIVE"
    ),
    NewsPodcast(
        "WNYC Global Stream",
        "WNYC",
        "Live international news coverage and analysis.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/WNYC_logo.svg/640px-WNYC_logo.svg.png",
        "https://fm939.wnyc.org/wnycfm",
        "Politics",
        "LIVE"
    ),
    NewsPodcast(
        "Sky News Radio",
        "Sky",
        "Live breaking news reports tailored for radio.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/0/07/Sky_News_logo_2020.svg/640px-Sky_News_logo_2020.svg.png",
        "https://icy-e-bz-07-ba.sharp-stream.com/skynews.mp3",
        "Analysis",
        "LIVE"
    ),
    NewsPodcast(
        "RFI Monde",
        "Radio France",
        "World news broadcasting live, centered on Africa and the globe.",
        "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8c/Logo_Radio_France_Internationale.svg/640px-Logo_Radio_France_Internationale.svg.png",
        "https://rfimonde64k.ice.infomaniak.ch/rfimonde-64.mp3",
        "Africa",
        "LIVE"
    )
)

@Composable
fun ListenScreen() {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }

    // In-App ExoPlayer Instance
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    var currentPlayingPodcast by remember { mutableStateOf<NewsPodcast?>(null) }
    var isPlayerPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = object : androidx.media3.common.Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayerPlaying = isPlaying
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    val categories = listOf("All", "Politics", "World", "Analysis", "Morning Briefing", "Africa", "Breaking")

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
            Spacer(Modifier.height(8.dp))
            Text(
                "Top News Podcasts",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
            )

            Spacer(Modifier.height(12.dp))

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
                contentPadding = PaddingValues(bottom = 140.dp), // Extra padding for mini-player
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(filteredPodcasts) { _, podcast ->
                    val isThisPlaying = currentPlayingPodcast == podcast && isPlayerPlaying
                    PodcastCard(
                        podcast = podcast,
                        isPlaying = isThisPlaying,
                        onListen = {
                            if (currentPlayingPodcast == podcast) {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            } else {
                                exoPlayer.setMediaItem(MediaItem.fromUri(podcast.audioUrl))
                                exoPlayer.prepare()
                                exoPlayer.play()
                                currentPlayingPodcast = podcast
                            }
                        }
                    )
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
                            model = podcast.imageUrl,
                            contentDescription = null,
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
                                "Now Playing",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            }
                        ) {
                            Icon(
                                if (isPlayerPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PodcastCard(
    podcast: NewsPodcast,
    isPlaying: Boolean,
    onListen: () -> Unit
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
            AsyncImage(
                model = podcast.imageUrl,
                contentDescription = null,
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
                    Text(
                        podcast.duration,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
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
                    .clickable { onListen() }, // Click handled by parent or here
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
