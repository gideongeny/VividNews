package com.gideongeny.scrollable.ui.news

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import com.gideongeny.scrollable.ui.components.LiquidGlassBox
import com.gideongeny.scrollable.ui.components.WeatherDetailDialog
import com.gideongeny.scrollable.data.remote.WeatherCity
import com.gideongeny.scrollable.ui.markets.BusinessMarketsSection
import com.gideongeny.scrollable.ui.sports.SportsMatchCenterSection
import com.gideongeny.scrollable.ui.theme.EditorialRed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import coil.request.ImageRequest
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.paging.compose.itemKey
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.gideongeny.scrollable.ads.AdManager
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.gideongeny.scrollable.ui.components.GlassCard
import com.gideongeny.scrollable.ui.components.SearchBarPremium
import com.gideongeny.scrollable.ui.components.WeatherCard
import com.gideongeny.scrollable.ui.theme.PrimaryGradientEnd
import com.gideongeny.scrollable.ui.theme.TextSecondary
import com.gideongeny.scrollable.ui.weather.WeatherViewModel
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlinx.coroutines.launch

@Composable
fun NewsScreen(
    viewModel: NewsViewModel,
    weatherViewModel: WeatherViewModel,
    adManager: AdManager,
    onNavigateToArticle: (String) -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToWeather: (String) -> Unit = {}
) {
    val articles = viewModel.articlesFlow.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val weatherData by weatherViewModel.weatherData.collectAsState()
    val loadingCities by weatherViewModel.loadingCities.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showSnackbar by remember { mutableStateOf(false) }
    val carouselCities = weatherViewModel.getCitiesForCarousel()
    val listState = rememberLazyListState()

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val textToSpeech = TextToSpeech(context) { _ -> }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    val isRefreshing = articles.loadState.refresh is LoadState.Loading

    // Trending Topics: extract top keywords from loaded headlines
    val trendingTopics = remember(articles.itemCount) {
        val stopWords = setOf(
            "the","a","an","in","on","at","to","of","and","is","are","was","were","has",
            "have","had","for","with","that","this","it","be","by","from","as","not",
            "but","or","can","will","its","more","new","says","said","after","over",
            "up","he","she","they","we","you","i","us","his","her","their","our","your"
        )
        val wordFreq = mutableMapOf<String, Int>()
        for (i in 0 until minOf(articles.itemCount, 30)) {
            val article = articles.peek(i) ?: continue
            val words = article.title.lowercase()
                .replace(Regex("[^a-z\\s]"), " ")
                .split("\\s+".toRegex())
                .filter { it.length > 3 && it !in stopWords }
            words.forEach { wordFreq[it] = (wordFreq[it] ?: 0) + 1 }
        }
        wordFreq.entries.sortedByDescending { it.value }.take(8).map { it.key.replaceFirstChar { c -> c.uppercase() } }
    }

    // State for fullscreen weather dialog
    var selectedWeatherCity by remember { mutableStateOf<WeatherCity?>(null) }
    val selectedCityWeather = selectedWeatherCity?.let { weatherData[it.name] }

    // Show fullscreen weather detail when a city card is tapped
    selectedWeatherCity?.let { city ->
        WeatherDetailDialog(
            city = city,
            temperatureC = selectedCityWeather?.temperatureC,
            weatherIcon = selectedCityWeather?.weatherIcon,
            windSpeed = selectedCityWeather?.windSpeed,
            humidity = selectedCityWeather?.humidity,
            onDismiss = { selectedWeatherCity = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "VIVIDNEWS",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "GLOBAL EDITION • LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EditorialRed
                )
            }
            
            IconButton(onClick = onNavigateToSettings) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        @OptIn(ExperimentalMaterial3Api::class)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() }, // Only refreshes on manual pull
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SearchBarPremium(
                        query = searchQuery,
                        onQueryChange = { 
                            searchQuery = it
                            viewModel.searchNews(it)
                        }
                    )
            
                    Spacer(modifier = Modifier.height(16.dp))
            
                    // Weather Carousel
                    Text(
                        text = "Global Weather",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(carouselCities) { city ->
                            val weather = weatherData[city.name]
                            WeatherCard(
                                city = city,
                                temperatureC = weather?.temperatureC,
                                weatherIcon = weather?.weatherIcon,
                                windSpeed = weather?.windSpeed,
                                isLoading = loadingCities.contains(city.name),
                                onClick = { onNavigateToWeather(city.name) }
                            )
                        }
                    }
            
                    // Trending Topics Section
                    if (trendingTopics.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "TRENDING NOW",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EditorialRed
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(trendingTopics) { topic ->
                                AssistChip(
                                    onClick = { viewModel.searchNews(topic) },
                                    label = { Text(topic, style = MaterialTheme.typography.labelSmall) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = PrimaryGradientEnd.copy(alpha = 0.15f),
                                        labelColor = PrimaryGradientEnd
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
            
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(viewModel.categories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { viewModel.selectCategory(category) },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EditorialRed,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            if (selectedCategory == "Business" && searchQuery.isBlank()) {
                item {
                    BusinessMarketsSection()
                }
            } else if (selectedCategory == "Sports" && searchQuery.isBlank()) {
                item {
                    SportsMatchCenterSection()
                }
            }

            if (articles.loadState.refresh is LoadState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGradientEnd)
                    }
                }
            } else if (articles.loadState.refresh is LoadState.Error) {
                item {
                    val error = (articles.loadState.refresh as LoadState.Error).error
                    val message = error.localizedMessage ?: ""
                    val isRateLimit = message.contains("429") || message.contains("rateLimited", ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isRateLimit) "📰" else "⚠️",
                                style = MaterialTheme.typography.displaySmall
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (isRateLimit)
                                    "News quota reached for today"
                                else
                                    "Couldn't load news",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isRateLimit)
                                    "Our news feed refreshes daily. Please check back later or try a different category."
                                else
                                    "Check your internet connection and try again.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            } else {
                items(
                    count = articles.itemCount,
                    key = articles.itemKey { it.url }
                ) { index ->
                    val article = articles[index]
                    if (article != null) {
                        ArticleCard(
                                article = article,
                                onClick = {
                                    viewModel.saveToHistory(article)
                                    if (index % 3 == 0) {
                                        adManager.showInterstitialAd(context as android.app.Activity) {
                                            onNavigateToArticle(Uri.encode(article.url))
                                        }
                                    } else {
                                        onNavigateToArticle(Uri.encode(article.url))
                                    }
                                },
                                onSave = {
                                    viewModel.saveArticle(article) {
                                        showSnackbar = true
                                    }
                                },
                                onSpeak = {
                                    val text = "${article.title}. ${article.description ?: ""}"
                                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_ID")
                                },
                                onShare = {
                                    val shareIntent = android.content.Intent().apply {
                                        action = android.content.Intent.ACTION_SEND
                                        putExtra(android.content.Intent.EXTRA_TEXT, "${article.title}\n${article.url}")
                                        type = "text/plain"
                                    }
                                    context.startActivity(android.content.Intent.createChooser(shareIntent, "Share News"))
                                }
                            )

                        if ((index + 1) % 5 == 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            InlineBannerAd()
                        }
                    }
                }
                
                if (articles.loadState.append is LoadState.Loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryGradientEnd)
                        }
                    }
                }
            } 
        } 
        } 
    } 

    // Scroll to Top FAB
    AnimatedVisibility(
        visible = listState.firstVisibleItemIndex > 0,
        enter = fadeIn() + expandVertically(),
        exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically(),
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
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Scroll to top"
            )
        }
    }
    } // Close Box

    if (showSnackbar) {
        Snackbar(
            modifier = Modifier.padding(16.dp),
            action = {
                TextButton(onClick = { showSnackbar = false }) {
                    Text("OK", color = PrimaryGradientEnd)
                }
            }
        ) {
            Text("Article Saved to Library!")
        }
    }
}

@Composable
fun InlineBannerAd() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.MEDIUM_RECTANGLE)
                adUnitId = AdManager.NATIVE_AD_UNIT // Using Native Ad ID, though realistically should be NativeAd loader.
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
fun ArticleCard(
    article: ArticleEntity,
    onClick: () -> Unit,
    onSave: () -> Unit,
    onSpeak: () -> Unit,
    onShare: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    LiquidGlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        alpha = 0.68f
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (!article.imageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(article.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(EditorialRed)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = article.sourceName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (!article.description.isNullOrBlank()) {
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val wordCount = (article.content ?: article.description ?: article.title).split("\\s+".toRegex()).size
                val readTime = maxOf(1, wordCount / 200)

                Column {
                    Text(
                        text = article.sourceName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EditorialRed
                    )
                    Text(
                        text = "$readTime min read",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }

                Row {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = onSpeak) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Listen to snippet")
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    } else {
                        IconButton(onClick = onSave) {
                            Icon(Icons.Default.Download, contentDescription = "Download offline")
                        }
                    }
                }
            }
        }
    }
}
