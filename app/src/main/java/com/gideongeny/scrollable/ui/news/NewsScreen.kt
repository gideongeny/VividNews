package com.gideongeny.scrollable.ui.news

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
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
    viewModel: NewsViewModel = hiltViewModel(),
    weatherViewModel: WeatherViewModel = hiltViewModel(),
    adManager: AdManager,
    onNavigateToArticle: (String) -> Unit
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            text = "VividNews",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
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
                                isLoading = loadingCities.contains(city.name)
                            )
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
                                    selectedContainerColor = PrimaryGradientEnd,
                                    selectedLabelColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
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
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text(error.localizedMessage ?: "Error loading news", color = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                items(
                    count = articles.itemCount,
                    key = articles.itemKey { it.url }
                ) { index ->
                    val article = articles[index]
                    if (article != null) {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically()
                        ) {
                            ArticleCard(
                                article = article,
                                onClick = {
                                    if (index % 3 == 0) {
                                        adManager.showInterstitialAd(context as android.app.Activity) {
                                            onNavigateToArticle(Uri.encode(article.url))
                                        }
                                    } else {
                                        onNavigateToArticle(Uri.encode(article.url))
                                    }
                                },
                                onSave = {
                                    adManager.showRewardedAd(
                                        activity = context as android.app.Activity,
                                        onRewardEarned = {
                                            viewModel.saveArticle(article) {
                                                showSnackbar = true
                                            }
                                        },
                                        onAdDismissed = {}
                                    )
                                }
                            )
                        }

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
            } // Close else
        } // Close LazyColumn
    } // Close Column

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
    onSave: () -> Unit
) {
    GlassCard(
        modifier = Modifier.clickable { onClick() }
    ) {
        if (!article.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        Text(
            text = article.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        if (!article.description.isNullOrBlank()) {
            Text(
                text = article.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = article.sourceName,
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryGradientEnd
            )
            
            IconButton(onClick = onSave) {
                Icon(Icons.Default.Star, contentDescription = "Save")
            }
        }
    }
}
