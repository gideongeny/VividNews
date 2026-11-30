package com.gideongeny.scrollable.ui.news

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.library.LibraryViewModel
import com.gideongeny.scrollable.ui.theme.EditorialRed

private enum class ReaderPaperTheme(val label: String, val bg: Color, val fg: Color, val secondary: Color) {
    SYSTEM("Auto", Color.Unspecified, Color.Unspecified, Color.Unspecified),
    PAPER("Paper", Color(0xFFFAF8F5), Color(0xFF1A1A1A), Color(0xFF5A5A5A)),
    SEPIA("Sepia", Color(0xFFF4ECD8), Color(0xFF3E3022), Color(0xFF6B5B4A)),
    NIGHT("Night", Color(0xFF0E1116), Color(0xFFECEFF4), Color(0xFF94A3B8))
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleWebViewScreen(
    url: String,
    onBack: () -> Unit,
    libraryViewModel: LibraryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val savedArticles by libraryViewModel.savedArticles.collectAsState()
    val savedArticle = savedArticles.find { it.url == url }
    val isSavedOffline = savedArticle != null

    // Default to Native Compose Reader Mode (like Capy Reader / ReadYou); toggle to WebView anytime
    var useWebView by remember { mutableStateOf(false) }
    var extracted by remember { mutableStateOf<ExtractedArticle?>(null) }
    var isLoadingReader by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }

    // Typography & theme controls (inspired by Readest / ReadYou)
    var showTypographySheet by remember { mutableStateOf(false) }
    var fontSizeSp by remember { mutableStateOf(17f) }
    var useSerif by remember { mutableStateOf(true) }
    var paperTheme by remember { mutableStateOf(ReaderPaperTheme.SYSTEM) }

    // TTS Read Aloud
    var isSpeaking by remember { mutableStateOf(false) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { _ -> }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    LaunchedEffect(url, savedArticle?.offlineHtml) {
        isLoadingReader = true
        loadError = false
        try {
            extracted = ArticleExtractor.fetchAndExtract(
                url = url,
                cachedHtml = savedArticle?.offlineHtml
            )
        } catch (_: Exception) {
            loadError = true
            useWebView = true
        }
        isLoadingReader = false
    }

    val bgColor = if (paperTheme == ReaderPaperTheme.SYSTEM) {
        MaterialTheme.colorScheme.background
    } else paperTheme.bg

    val fgColor = if (paperTheme == ReaderPaperTheme.SYSTEM) {
        MaterialTheme.colorScheme.onBackground
    } else paperTheme.fg

    val secondaryColor = if (paperTheme == ReaderPaperTheme.SYSTEM) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    } else paperTheme.secondary

    val bodyFont = if (useSerif) FontFamily.Serif else FontFamily.SansSerif

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = extracted?.title?.take(28)?.let { if (it.length == 28) "$it…" else it } ?: "Article",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                // Offline Download / Saved indicator
                IconButton(onClick = {
                    if (isSavedOffline && savedArticle != null) {
                        libraryViewModel.deleteArticle(savedArticle)
                    } else {
                        libraryViewModel.saveOfflineArticle(
                            url = url,
                            title = extracted?.title ?: "Saved Article",
                            imageUrl = extracted?.heroImageUrl,
                            rawHtml = extracted?.rawHtml
                        )
                    }
                }) {
                    Icon(
                        imageVector = if (isSavedOffline) Icons.Default.DownloadDone else Icons.Default.Download,
                        contentDescription = if (isSavedOffline) "Saved Offline" else "Download Offline",
                        tint = if (isSavedOffline) EditorialRed else fgColor
                    )
                }

                // Read Aloud (TTS)
                if (!useWebView && extracted != null) {
                    IconButton(onClick = {
                        if (isSpeaking) {
                            tts?.stop()
                            isSpeaking = false
                        } else {
                            val fullText = buildString {
                                append(extracted?.title ?: "")
                                append(". ")
                                extracted?.blocks?.filterIsInstance<ReaderBlock.Paragraph>()
                                    ?.take(12)
                                    ?.forEach { append(it.text).append(" ") }
                            }
                            tts?.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, "READER_TTS")
                            isSpeaking = true
                        }
                    }) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                            contentDescription = "Listen",
                            tint = if (isSpeaking) EditorialRed else fgColor
                        )
                    }
                }

                // Typography button
                if (!useWebView) {
                    IconButton(onClick = { showTypographySheet = !showTypographySheet }) {
                        Icon(Icons.Default.TextFields, contentDescription = "Typography", tint = fgColor)
                    }
                }

                // Reader vs WebView toggle
                IconButton(onClick = { useWebView = !useWebView }) {
                    Icon(
                        imageVector = if (useWebView) Icons.Default.Article else Icons.Default.Public,
                        contentDescription = if (useWebView) "Native Reader" else "Web View",
                        tint = fgColor
                    )
                }

                // Share
                IconButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$url")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share article via"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = fgColor)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = bgColor,
                titleContentColor = fgColor,
                navigationIconContentColor = fgColor
            )
        )

        AnimatedVisibility(visible = showTypographySheet && !useWebView) {
            LiquidGlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                darkOverlay = paperTheme == ReaderPaperTheme.NIGHT,
                alpha = 0.72f
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Text Size", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalButton(onClick = { fontSizeSp = (fontSizeSp - 1.5f).coerceAtLeast(13f) }) {
                                Text("A-")
                            }
                            Text("${fontSizeSp.toInt()}sp", style = MaterialTheme.typography.labelMedium)
                            FilledTonalButton(onClick = { fontSizeSp = (fontSizeSp + 1.5f).coerceAtMost(24f) }) {
                                Text("A+")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = useSerif,
                            onClick = { useSerif = true },
                            label = { Text("Editorial Serif") }
                        )
                        FilterChip(
                            selected = !useSerif,
                            onClick = { useSerif = false },
                            label = { Text("Clean Sans") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReaderPaperTheme.entries.forEach { theme ->
                            FilterChip(
                                selected = paperTheme == theme,
                                onClick = { paperTheme = theme },
                                label = { Text(theme.label) }
                            )
                        }
                    }
                }
            }
        }

        if (isLoadingReader && !useWebView) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = EditorialRed
            )
        }

        if (useWebView || loadError) {
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewClient = WebViewClient()
                        webChromeClient = WebChromeClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        val offline = savedArticle?.offlineHtml
                        if (!offline.isNullOrBlank()) {
                            loadDataWithBaseURL(url, offline, "text/html", "UTF-8", null)
                        } else {
                            loadUrl(url)
                        }
                    }
                }
            )
        } else {
            val articleData = extracted
            if (articleData != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Offline badge + Source host
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val host = try { Uri.parse(url).host?.removePrefix("www.") ?: "VividNews" } catch (_: Exception) { "VividNews" }
                            Box(
                                modifier = Modifier
                                    .background(EditorialRed, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    host.uppercase(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            if (isSavedOffline) {
                                Text(
                                    "• Available Offline",
                                    color = EditorialRed,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }

                    // Headline
                    item {
                        Text(
                            text = articleData.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 32.sp
                            ),
                            color = fgColor
                        )
                        if (!articleData.byline.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "By ${articleData.byline}",
                                style = MaterialTheme.typography.labelMedium,
                                color = secondaryColor
                            )
                        }
                    }

                    // In-App Video Player (if article contains direct MP4/HLS or embed video)
                    if (!articleData.directVideoUrl.isNullOrBlank()) {
                        item {
                            InAppArticleVideoPlayer(videoUrl = articleData.directVideoUrl)
                        }
                    } else if (!articleData.embedVideoUrl.isNullOrBlank()) {
                        item {
                            EmbeddedArticleVideoPlayer(embedUrl = articleData.embedVideoUrl)
                        }
                    } else if (!articleData.heroImageUrl.isNullOrBlank()) {
                        // Crisp properly-sized 16:9 hero image
                        item {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(articleData.heroImageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = articleData.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }

                    // Native Reader Blocks
                    items(articleData.blocks) { block ->
                        when (block) {
                            is ReaderBlock.Heading -> {
                                Text(
                                    text = block.text,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = fgColor,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            is ReaderBlock.Paragraph -> {
                                Text(
                                    text = block.text,
                                    fontFamily = bodyFont,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.55f).sp,
                                    color = fgColor
                                )
                            }
                            is ReaderBlock.Quote -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .heightIn(min = 36.dp)
                                            .background(EditorialRed)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = block.text,
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = (fontSizeSp + 1f).sp,
                                        lineHeight = ((fontSizeSp + 1f) * 1.5f).sp,
                                        color = secondaryColor
                                    )
                                }
                            }
                            is ReaderBlock.Image -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(block.url)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = block.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    if (!block.caption.isNullOrBlank()) {
                                        Text(
                                            text = block.caption,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = secondaryColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Footer button to open original webpage in-app or browser
                    item {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { useWebView = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("View Original Page")
                            }
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Open in Browser")
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun InAppArticleVideoPlayer(videoUrl: String) {
    val context = LocalContext.current
    val player = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(videoUrl)))
            prepare()
            playWhenReady = false
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = "Article Video • Playing in VividNews",
            style = MaterialTheme.typography.labelSmall,
            color = EditorialRed
        )
    }
}

@Composable
private fun EmbeddedArticleVideoPlayer(embedUrl: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(0.8.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewClient = WebViewClient()
                        webChromeClient = WebChromeClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        loadUrl(embedUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = "Embedded Video • Tap to play in-app",
            style = MaterialTheme.typography.labelSmall,
            color = EditorialRed
        )
    }
}
