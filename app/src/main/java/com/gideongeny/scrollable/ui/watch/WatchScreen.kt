package com.gideongeny.scrollable.ui.watch

import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.components.LiquidGlassPill
import com.gideongeny.scrollable.ui.theme.LivePulseRed

@OptIn(UnstableApi::class)
@Composable
fun WatchScreen(
    viewModel: WatchViewModel = hiltViewModel(),
    onNavigateToPlayer: (String, String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedRegion by viewModel.selectedRegion.collectAsState()
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }

    val regionTabs = listOf("All") + LiveChannelsRepository.regions
    val channels = (uiState as? WatchUiState.Success)?.videos ?: emptyList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (channels.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { channels.size })

            // Reset to page 0 when region filter changes
            LaunchedEffect(selectedRegion) {
                if (pagerState.currentPage != 0) {
                    pagerState.scrollToPage(0)
                }
            }

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val channel = channels[page]
                val isCurrentPage = pagerState.settledPage == page

                TikTokChannelPage(
                    channel = channel,
                    isActive = isCurrentPage,
                    isMuted = isMuted,
                    onToggleMute = { isMuted = !isMuted },
                    onOpenFullscreen = { onNavigateToPlayer(channel.streamUrl, channel.name) },
                    onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Watch ${channel.name} live on VividNews!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Live TV"))
                    }
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        // Top Liquid Glass Region Filter Strip
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(darkOverlay = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LivePulseRed)
                        )
                        Text(
                            "LIVE TV",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                }
                LiquidGlassPill(darkOverlay = true, onClick = { viewModel.refresh() }) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh channels",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(regionTabs) { region ->
                    val selected = selectedRegion == region
                    LiquidGlassPill(
                        darkOverlay = !selected,
                        onClick = { viewModel.selectRegion(region) }
                    ) {
                        Text(
                            text = region,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color(0xFF0B0D10) else Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun TikTokChannelPage(
    channel: LiveChannel,
    isActive: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    var exoPlayer by remember(channel.streamUrl) { mutableStateOf<ExoPlayer?>(null) }
    var hasStreamError by remember(channel.streamUrl) { mutableStateOf(false) }

    DisposableEffect(isActive, channel.streamUrl) {
        if (isActive) {
            hasStreamError = false
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("VividNews/1.0")
                .setAllowCrossProtocolRedirects(true)
            val hlsSource = HlsMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(Uri.parse(channel.streamUrl)))
            val player = ExoPlayer.Builder(context).build().apply {
                setMediaSource(hlsSource)
                volume = if (isMuted) 0f else 1f
                prepare()
                playWhenReady = true
            }
            exoPlayer = player
            onDispose {
                player.release()
                exoPlayer = null
            }
        } else {
            onDispose { }
        }
    }

    LaunchedEffect(isMuted, exoPlayer) {
        exoPlayer?.volume = if (isMuted) 0f else 1f
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (isActive && exoPlayer != null && !hasStreamError) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                update = { view ->
                    view.player = exoPlayer
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Channel poster / logo backdrop while settling
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF14181F), Color(0xFF090B0E))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(channel.logoUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = channel.name,
                    modifier = Modifier.size(110.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // Bottom gradient scrim for readability
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        // Right-side TikTok-style Liquid Glass Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassBox(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onToggleMute() },
                shape = CircleShape,
                darkOverlay = true,
                alpha = 0.45f
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Mute",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(22.dp)
                )
            }

            LiquidGlassBox(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onOpenFullscreen() },
                shape = CircleShape,
                darkOverlay = true,
                alpha = 0.45f
            ) {
                Icon(
                    imageVector = Icons.Default.Fullscreen,
                    contentDescription = "Fullscreen / PiP",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(24.dp)
                )
            }

            LiquidGlassBox(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onShare() },
                shape = CircleShape,
                darkOverlay = true,
                alpha = 0.45f
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(20.dp)
                )
            }
        }

        // Bottom-left Liquid Glass Channel Info Card
        LiquidGlassBox(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 78.dp, bottom = 96.dp)
                .clickable { onOpenFullscreen() },
            shape = RoundedCornerShape(20.dp),
            darkOverlay = true,
            alpha = 0.44f
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(channel.logoUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(4.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${channel.region} • Swipe up for next channel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
