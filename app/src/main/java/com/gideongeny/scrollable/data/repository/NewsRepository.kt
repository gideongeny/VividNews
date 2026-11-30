package com.gideongeny.scrollable.data.repository

import com.gideongeny.scrollable.data.local.ArticleDao
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.gideongeny.scrollable.data.local.HistoryEntity
import com.gideongeny.scrollable.data.remote.ArticleDto
import com.gideongeny.scrollable.data.remote.NewsApi
import com.gideongeny.scrollable.data.remote.NewsPagingSource
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.gideongeny.scrollable.BuildConfig
import com.gideongeny.scrollable.data.remote.GNewsApi
import com.gideongeny.scrollable.data.remote.NewsDataApi
import com.gideongeny.scrollable.data.remote.MediaStackApi
import kotlin.random.Random

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

@Singleton
class NewsRepository @Inject constructor(
    private val api: NewsApi,
    private val gNewsApi: GNewsApi,
    private val newsDataApi: NewsDataApi,
    private val mediaStackApi: MediaStackApi,
    private val dao: ArticleDao,
    private val okHttpClient: OkHttpClient,
    @ApplicationContext private val context: Context,
    private val moshi: Moshi
) {
    // In-memory cache — news is served from here on tab switch (no reload)
    private val cache = mutableMapOf<String, List<ArticleEntity>>()
    // Track whether we've done a fresh fetch for each category this session
    private val fetchedThisSession = mutableSetOf<String>()

    fun getNews(category: String, forceRefresh: Boolean = false): Flow<PagingData<ArticleEntity>> = flow {
        // 1. Serve from memory cache immediately (instant render, no spinner)
        val cached = cache[category]
        if (!cached.isNullOrEmpty() && !forceRefresh) {
            emit(PagingData.from(cached))
            // Only fetch fresh data if we haven't done so this session
            if (category in fetchedThisSession) return@flow
        } else {
            // Emit Loading state so the UI shows a spinner while fetching
            emit(androidx.paging.PagingData.empty(
                sourceLoadStates = androidx.paging.LoadStates(
                    refresh = androidx.paging.LoadState.Loading,
                    prepend = androidx.paging.LoadState.NotLoading(true),
                    append = androidx.paging.LoadState.NotLoading(true)
                )
            ))
        }

        // 2. Serve from disk cache (survives cold boots)
        if (cached.isNullOrEmpty()) {
            try {
                val file = File(context.cacheDir, "news_cache_${category}.json")
                if (file.exists()) {
                    val json = file.readText()
                    val type = Types.newParameterizedType(List::class.java, ArticleEntity::class.java)
                    val adapter = moshi.adapter<List<ArticleEntity>>(type)
                    val diskCache = adapter.fromJson(json)
                    if (!diskCache.isNullOrEmpty()) {
                        cache[category] = diskCache
                        emit(PagingData.from(diskCache))
                        if (!forceRefresh && category in fetchedThisSession) return@flow
                    }
                }
            } catch (e: Exception) { e.printStackTrace() }
        }

        val feeds = when (category) {
            "Home", "Top Headlines" -> listOf(
                "https://feeds.reuters.com/reuters/topNews" to "Reuters",
                "https://rss.app/feeds/tvCETMz7J8HvgNQV.xml" to "AP News",
                "https://www.theguardian.com/world/rss" to "The Guardian",
                "https://feeds.npr.org/1001/rss.xml" to "NPR News",
                "https://abcnews.go.com/abcnews/topstories" to "ABC News",
                "https://feeds.nbcnews.com/nbcnews/public/news" to "NBC News",
                "http://feeds.bbci.co.uk/news/world/rss.xml" to "BBC News",
                "https://www.aljazeera.com/xml/rss/all.xml" to "Al Jazeera",
                "http://rss.cnn.com/rss/edition.rss" to "CNN",
                "https://rss.dw.com/rdf/rss-en-all" to "DW News",
                "https://feeds.a.dj.com/rss/RSSWorldNews.xml" to "WSJ World",
                "https://rss.nytimes.com/services/xml/rss/nyt/World.xml" to "NY Times World",
                "https://www.voanews.com/api/zrepkq-eit\$oe" to "VOA",
                "https://rss.euronews.com/en/news.rss" to "Euronews",
                "https://timesofindia.indiatimes.com/rssfeeds/296589292.cms" to "Times of India",
                "https://www.independent.co.uk/rss" to "The Independent",
                "https://feeds.skynews.com/feeds/rss/world.xml" to "Sky News"
            )
            "Kenya" -> listOf(
                "https://www.the-star.co.ke/rss" to "The Star Kenya",
                "https://www.standardmedia.co.ke/rss/headlines.php" to "Standard Media",
                "https://allafrica.com/tools/headlines/rdf/kenya/headlines.rdf" to "AllAfrica Kenya",
                "https://nation.africa/kenya/rss.xml" to "Nation Africa",
                "https://www.kbc.co.ke/feed/" to "KBC Kenya",
                "https://www.capitalfm.co.ke/news/feed/" to "Capital FM Kenya",
                "https://www.citizen.digital/feed" to "Citizen Digital",
                "https://kenya.shafaqna.com/en/feed/" to "Shafaqna Kenya",
                "https://www.businessdailyafrica.com/rss" to "Business Daily Africa"
            )
            "Africa" -> listOf(
                "http://feeds.bbci.co.uk/news/world/africa/rss.xml" to "BBC Africa",
                "https://allafrica.com/tools/headlines/rdf/africa/headlines.rdf" to "AllAfrica",
                "https://www.voanews.com/api/zrepkq-eit\$oe" to "VOA Africa",
                "https://www.theguardian.com/world/africa/rss" to "Guardian Africa",
                "https://rss.dw.com/rdf/rss-en-africa" to "DW Africa",
                "https://www.africanews.com/feed/rss/" to "Africa News",
                "https://www.premiumtimesng.com/feed" to "Premium Times Nigeria",
                "https://www.dailymaverick.co.za/dmrss/" to "Daily Maverick SA",
                "https://www.thecitizen.co.tz/tanzania/news-feed" to "The Citizen Tanzania",
                "https://www.monitor.co.ug/monitor/feed" to "Daily Monitor Uganda"
            )
            "Sports" -> listOf(
                "http://feeds.bbci.co.uk/sport/rss.xml" to "BBC Sport",
                "https://www.espn.com/espn/rss/news" to "ESPN",
                "https://www.theguardian.com/sport/rss" to "Guardian Sport",
                "https://feeds.skysports.com/skysports/news" to "Sky Sports",
                "https://www.the-star.co.ke/sports/rss" to "Star Sports Kenya",
                "https://rss.nytimes.com/services/xml/rss/nyt/Sports.xml" to "NY Times Sports",
                "https://bleacherreport.com/articles/feed" to "Bleacher Report",
                "https://www.cbssports.com/rss/headlines" to "CBS Sports",
                "https://sports.yahoo.com/rss/" to "Yahoo Sports",
                "https://www.sportingnews.com/rss" to "Sporting News",
                "https://www.goal.com/feeds/en/news" to "Goal.com",
                "https://feeds.bbci.co.uk/sport/football/rss.xml" to "BBC Football"
            )
            "Breaking News" -> listOf(
                "http://rss.cnn.com/rss/cnn_latest.rss" to "CNN Breaking",
                "https://www.aljazeera.com/xml/rss/all.xml" to "Al Jazeera",
                "https://feeds.reuters.com/reuters/topNews" to "Reuters Breaking",
                "https://feeds.nbcnews.com/nbcnews/public/news" to "NBC Breaking",
                "https://feeds.skynews.com/feeds/rss/home.xml" to "Sky News Breaking",
                "https://rss.euronews.com/en/news.rss" to "Euronews Breaking"
            )
            "Politics" -> listOf(
                "http://feeds.bbci.co.uk/news/politics/rss.xml" to "BBC Politics",
                "https://www.theguardian.com/politics/rss" to "Guardian Politics",
                "https://feeds.npr.org/1014/rss.xml" to "NPR Politics",
                "https://www.the-star.co.ke/news/rss" to "The Star Kenya News",
                "https://rss.nytimes.com/services/xml/rss/nyt/Politics.xml" to "NY Times Politics",
                "https://feeds.a.dj.com/rss/RSSPoliticsUS.xml" to "WSJ Politics",
                "https://www.politico.com/rss/politics08.xml" to "Politico",
                "https://thehill.com/feed/" to "The Hill",
                "https://feeds.feedburner.com/thedailybeast/articles" to "The Daily Beast"
            )
            "Entertainment" -> listOf(
                "http://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml" to "BBC Entertainment",
                "https://www.theguardian.com/culture/rss" to "Guardian Culture",
                "https://feeds.npr.org/1008/rss.xml" to "NPR Arts",
                "https://variety.com/feed/" to "Variety",
                "https://deadline.com/feed/" to "Deadline",
                "https://www.hollywoodreporter.com/feed/" to "Hollywood Reporter",
                "https://people.com/feed/" to "People Magazine",
                "https://ew.com/feed/" to "Entertainment Weekly",
                "https://www.rollingstone.com/feed/" to "Rolling Stone"
            )
            "Art" -> listOf(
                "https://www.theguardian.com/artanddesign/rss" to "Guardian Art & Design",
                "https://feeds.npr.org/1008/rss.xml" to "NPR Arts & Life",
                "https://hyperallergic.com/feed/" to "Hyperallergic",
                "https://www.artnews.com/feed/" to "ARTnews",
                "https://www.dezeen.com/feed/" to "Dezeen Design"
            )
            "Health" -> listOf(
                "http://feeds.bbci.co.uk/news/health/rss.xml" to "BBC Health",
                "https://www.theguardian.com/society/health/rss" to "Guardian Health",
                "https://feeds.npr.org/1128/rss.xml" to "NPR Health",
                "https://rss.nytimes.com/services/xml/rss/nyt/Health.xml" to "NY Times Health",
                "https://www.medicalnewstoday.com/rss/news.xml" to "Medical News Today",
                "https://feeds.webmd.com/rss/rss.aspx?RSSSource=RSS_PUBLIC" to "WebMD",
                "https://www.healthline.com/rss/news" to "Healthline",
                "https://www.who.int/rss-feeds/news-english.xml" to "WHO News"
            )
            "Technology" -> listOf(
                "https://feeds.arstechnica.com/arstechnica/index" to "Ars Technica",
                "https://www.theguardian.com/technology/rss" to "Guardian Tech",
                "https://feeds.wired.com/wired/index" to "Wired",
                "https://techcrunch.com/feed/" to "TechCrunch",
                "https://www.theverge.com/rss/index.xml" to "The Verge",
                "https://feeds.feedburner.com/venturebeat/SZYF" to "VentureBeat",
                "https://www.technologyreview.com/feed/" to "MIT Tech Review",
                "https://www.engadget.com/rss.xml" to "Engadget",
                "https://rss.nytimes.com/services/xml/rss/nyt/Technology.xml" to "NY Times Tech",
                "https://feeds.a.dj.com/rss/RSSWSJD.xml" to "WSJ Tech"
            )
            "Business" -> listOf(
                "https://feeds.reuters.com/reuters/businessNews" to "Reuters Business",
                "https://feeds.a.dj.com/rss/RSSMarketsMain.xml" to "WSJ Markets",
                "https://rss.nytimes.com/services/xml/rss/nyt/Business.xml" to "NY Times Business",
                "https://www.theguardian.com/business/rss" to "Guardian Business",
                "https://feeds.bloomberg.com/markets/news.rss" to "Bloomberg",
                "https://fortune.com/feed/" to "Fortune",
                "https://www.forbes.com/business/feed/" to "Forbes Business",
                "https://www.businessinsider.com/rss" to "Business Insider"
            )
            "Science" -> listOf(
                "https://rss.nytimes.com/services/xml/rss/nyt/Science.xml" to "NY Times Science",
                "https://feeds.npr.org/1007/rss.xml" to "NPR Science",
                "https://www.theguardian.com/science/rss" to "Guardian Science",
                "https://feeds.reuters.com/reuters/scienceNews" to "Reuters Science",
                "https://www.newscientist.com/feed/home/" to "New Scientist",
                "https://www.sciencenews.org/feed" to "Science News",
                "https://phys.org/rss-feed/breaking/" to "Phys.org",
                "https://www.nasa.gov/rss/dyn/breaking_news.rss" to "NASA"
            )
            "Asia" -> listOf(
                "http://feeds.bbci.co.uk/news/world/asia/rss.xml" to "BBC Asia",
                "https://www.theguardian.com/world/asia/rss" to "Guardian Asia",
                "https://feeds.reuters.com/reuters/asiaPacificNews" to "Reuters Asia",
                "https://rss.nytimes.com/services/xml/rss/nyt/AsiaPacific.xml" to "NY Times Asia",
                "https://www.scmp.com/rss/4/feed" to "SCMP",
                "https://asia.nikkei.com/rss/feed/nar" to "Nikkei Asia",
                "https://timesofindia.indiatimes.com/rssfeeds/296589292.cms" to "Times of India"
            )
            "Europe" -> listOf(
                "http://feeds.bbci.co.uk/news/world/europe/rss.xml" to "BBC Europe",
                "https://www.theguardian.com/world/europe-news/rss" to "Guardian Europe",
                "https://feeds.reuters.com/reuters/europeanSquaredNews" to "Reuters Europe",
                "https://rss.euronews.com/en/news.rss" to "Euronews",
                "https://rss.nytimes.com/services/xml/rss/nyt/Europe.xml" to "NY Times Europe",
                "https://rss.dw.com/rdf/rss-en-eu" to "DW Europe"
            )
            "Americas" -> listOf(
                "http://feeds.bbci.co.uk/news/world/us_and_canada/rss.xml" to "BBC Americas",
                "https://www.theguardian.com/us-news/rss" to "Guardian US",
                "https://feeds.npr.org/1003/rss.xml" to "NPR US",
                "https://feeds.reuters.com/Reuters/domesticNews" to "Reuters Americas",
                "https://rss.nytimes.com/services/xml/rss/nyt/Americas.xml" to "NY Times Americas",
                "https://feeds.a.dj.com/rss/RSSWorldNews.xml" to "WSJ Americas"
            )
            "Oceania" -> listOf(
                "http://feeds.bbci.co.uk/news/world/australia/rss.xml" to "BBC Oceania",
                "https://www.theguardian.com/australia-news/rss" to "Guardian Australia",
                "https://www.abc.net.au/news/feed/51120/rss.xml" to "ABC Australia",
                "https://www.nzherald.co.nz/arc/outboundfeeds/rss/section/nz-news/?outputType=xml" to "NZ Herald"
            )
            else -> listOf(
                "https://feeds.reuters.com/reuters/topNews" to "Reuters",
                "http://feeds.bbci.co.uk/news/world/rss.xml" to "BBC News"
            )
        }

        val allArticles = withContext(Dispatchers.IO) {
            // Fetch ALL feeds in parallel — much faster than sequential
            coroutineScope {
                val deferredResults = feeds.map { (url, source) ->
                    async {
                        try {
                            com.gideongeny.scrollable.data.remote.RssParser.fetchFeed(url, source)
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }
                }
                val list = deferredResults.awaitAll().flatten().toMutableList()

                // Add API Articles (rotate to save rate limits)
                try {
                    when (Random.nextInt(4)) {
                        0 -> {
                            val apiKey = BuildConfig.GNEWS_API_KEY
                            if (apiKey.isNotEmpty()) {
                                val res = gNewsApi.getTopHeadlines(apiKey, lang = "en")
                                list.addAll(res.articles.mapNotNull { it.toArticleEntity() })
                            }
                        }
                        1 -> {
                            val apiKey = BuildConfig.NEWSDATA_API_KEY
                            if (apiKey.isNotEmpty()) {
                                val res = newsDataApi.getLatestNews(apiKey, language = "en")
                                list.addAll(res.results.mapNotNull { it.toArticleEntity() })
                            }
                        }
                        2 -> {
                            val apiKey = BuildConfig.MEDIASTACK_API_KEY
                            if (apiKey.isNotEmpty()) {
                                val res = mediaStackApi.getNews(apiKey, languages = "en", limit = 15)
                                list.addAll(res.data.mapNotNull { it.toArticleEntity() })
                            }
                        }
                        3 -> {
                            val apiKey = BuildConfig.NEWSAPI_API_KEY
                            if (apiKey.isNotEmpty()) {
                                val res = api.getTopHeadlines(apiKey = apiKey)
                                list.addAll(res.articles.mapNotNull { it.toArticleEntity() })
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                list
            }
        }

        // Shuffle to mix sources, filter blanks
        val final = allArticles
            .filter { it.title.isNotBlank() && it.url.isNotBlank() }
            .distinctBy { it.url }
            .shuffled()

        // Cache and emit
        cache[category] = final
        fetchedThisSession.add(category)

        // Save to disk cache for fast boot (all categories, not just Home)
        try {
            val file = File(context.cacheDir, "news_cache_${category}.json")
            val type = Types.newParameterizedType(List::class.java, ArticleEntity::class.java)
            val adapter = moshi.adapter<List<ArticleEntity>>(type)
            val json = adapter.toJson(final.take(100)) // limit disk size
            file.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        emit(PagingData.from(final))
    }

    /**
     * Pre-warm: fetches the given categories in parallel and populates the
     * in-memory + disk cache. Called from NewsViewModel.init so news is ready
     * by the time the user finishes the splash screen.
     */
    suspend fun prewarm(categories: List<String>) {
        withContext(Dispatchers.IO) {
            coroutineScope {
                categories
                    .filter { it !in fetchedThisSession } // skip already cached
                    .map { category ->
                        async {
                            try {
                                // Collect the flow to trigger the fetch+cache logic
                                getNews(category, forceRefresh = false).collect {}
                            } catch (_: Exception) {}
                        }
                    }.awaitAll()
            }
        }
    }

    fun searchNews(query: String): Flow<PagingData<ArticleEntity>> = flow {
        val feeds = listOf(
            "http://feeds.bbci.co.uk/news/world/rss.xml" to "BBC News",
            "https://www.aljazeera.com/xml/rss/all.xml" to "Al Jazeera"
        )
        val allArticles = withContext(Dispatchers.IO) {
            val list = mutableListOf<ArticleEntity>()
            for ((url, source) in feeds) {
                list.addAll(com.gideongeny.scrollable.data.remote.RssParser.fetchFeed(url, source))
            }
            list
        }
        val filtered = allArticles.filter {
            it.title.contains(query, ignoreCase = true) || it.description?.contains(query, ignoreCase = true) == true
        }
        emit(PagingData.from(filtered))
    }

    // Local DB Operations for Library
    fun getSavedArticles(): Flow<List<ArticleEntity>> = dao.getSavedArticles()
    
    suspend fun saveArticle(article: ArticleEntity) {
        var htmlContent: String? = null
        try {
            withContext(Dispatchers.IO) {
                val request = Request.Builder()
                    .url(article.url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()
                val response = okHttpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    htmlContent = response.body?.string()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val finalArticle = article.copy(
            savedAt = System.currentTimeMillis(),
            offlineHtml = htmlContent
        )
        dao.saveArticle(finalArticle)
    }
    
    suspend fun deleteArticle(article: ArticleEntity) = dao.deleteArticle(article)
    
    fun isArticleSaved(url: String): Flow<Boolean> = dao.isArticleSaved(url)

    suspend fun saveToHistory(article: ArticleEntity) {
        val historyEntity = HistoryEntity(
            url = article.url,
            title = article.title,
            sourceName = article.sourceName,
            imageUrl = article.imageUrl
        )
        dao.saveToHistory(historyEntity)
    }

    fun getReadingHistory(): Flow<List<HistoryEntity>> = dao.getReadingHistory()
}

// Extension to map API schema to our Local/UI schema
fun ArticleDto.toArticleEntity(): ArticleEntity? {
    if (url.isNullOrBlank() || title.isNullOrBlank() || title == "[Removed]") return null
    return ArticleEntity(
        url = url,
        title = title,
        description = description,
        imageUrl = urlToImage,
        sourceName = source?.name ?: "Unknown",
        publishedAt = publishedAt ?: "",
        content = content
    )
}

fun com.gideongeny.scrollable.data.remote.GNewsArticle.toArticleEntity(): ArticleEntity? {
    if (url.isBlank() || title.isBlank()) return null
    return ArticleEntity(
        url = url,
        title = title,
        description = description,
        imageUrl = image,
        sourceName = source.name,
        publishedAt = publishedAt,
        content = content
    )
}

fun com.gideongeny.scrollable.data.remote.NewsDataArticle.toArticleEntity(): ArticleEntity? {
    if (link.isBlank() || title.isBlank()) return null
    return ArticleEntity(
        url = link,
        title = title,
        description = description,
        imageUrl = image_url,
        sourceName = source_id ?: "NewsData",
        publishedAt = pubDate,
        content = content
    )
}

fun com.gideongeny.scrollable.data.remote.MediaStackArticle.toArticleEntity(): ArticleEntity? {
    if (url.isBlank() || title.isBlank()) return null
    return ArticleEntity(
        url = url,
        title = title,
        description = description,
        imageUrl = image,
        sourceName = source ?: "MediaStack",
        publishedAt = published_at,
        content = null
    )
}
