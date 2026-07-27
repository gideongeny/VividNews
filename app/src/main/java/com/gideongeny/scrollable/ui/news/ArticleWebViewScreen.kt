package com.gideongeny.scrollable.ui.news

import android.content.Intent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.gideongeny.scrollable.ui.library.LibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import androidx.compose.runtime.*
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleWebViewScreen(
    url: String,
    onBack: () -> Unit,
    libraryViewModel: LibraryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val savedArticles by libraryViewModel.savedArticles.collectAsState()
    val savedArticleHtml = savedArticles.find { it.url == url }?.offlineHtml
    
    var isReaderMode by remember { mutableStateOf(false) }
    var readerHtml by remember { mutableStateOf<String?>(null) }
    var isLoadingReader by remember { mutableStateOf(false) }
    var isTranslating by remember { mutableStateOf(false) }
    var translatedHtml by remember { mutableStateOf<String?>(null) }
    var isTranslated by remember { mutableStateOf(false) }

    LaunchedEffect(isReaderMode, url) {
        if (isReaderMode && readerHtml == null) {
            isLoadingReader = true
            try {
                withContext(Dispatchers.IO) {
                    val doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0")
                        .timeout(10000).get()
                    
                    val articleNode = doc.select("article").first() 
                        ?: doc.select(".post-content, .entry-content, .article-content, .content, main").first() 
                        ?: doc.body()
                        
                    articleNode.select("script, style, nav, header, footer, iframe, aside, .ad, .advertisement").remove()
                    val title = doc.title()
                    readerHtml = "<html><head><style>body{font-family: sans-serif; line-height: 1.6; padding: 16px; color: #333;} img{max-width: 100%; height: auto;} h1{font-size: 24px;}</style></head><body><h1>$title</h1>${articleNode.html()}</body></html>"
                }
            } catch (e: Exception) {
                readerHtml = "<html><body><h3>Failed to load Reader Mode.</h3></body></html>"
            }
            isLoadingReader = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Reading Article") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                // Reader Mode Toggle
                IconButton(onClick = { isReaderMode = !isReaderMode }) {
                    Icon(
                        Icons.Default.Article, 
                        contentDescription = "Reader Mode",
                        tint = if (isReaderMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                    )
                }
                // Translate button (ML Kit – English -> Swahili)
                IconButton(
                    onClick = {
                        if (isTranslated) {
                            isTranslated = false
                        } else {
                            isTranslating = true
                            val htmlToTranslate = readerHtml ?: "<html><body><p>Enable Reader Mode first to translate.</p></body></html>"
                            // Extract visible text from HTML, translate, then re-wrap
                            val plainText = htmlToTranslate.replace(Regex("<[^>]*>"), " ").trim()
                            val options = TranslatorOptions.Builder()
                                .setSourceLanguage(TranslateLanguage.ENGLISH)
                                .setTargetLanguage(TranslateLanguage.SWAHILI)
                                .build()
                            val translator = Translation.getClient(options)
                            translator.translate(plainText.take(5000))
                                .addOnSuccessListener { translated ->
                                    translatedHtml = "<html><head><style>body{font-family:sans-serif;line-height:1.6;padding:16px;color:#333;}</style></head><body><p>$translated</p></body></html>"
                                    isTranslated = true
                                    isTranslating = false
                                }
                                .addOnFailureListener {
                                    isTranslating = false
                                }
                        }
                    }
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            Icons.Default.Translate,
                            contentDescription = "Translate",
                            tint = if (isTranslated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                // Share button — sends the article URL to WhatsApp, Twitter, etc.
                IconButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out this article: $url")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share article via"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share article")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground
            )
        )

        if (isLoadingReader) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                when {
                    isTranslated && translatedHtml != null ->
                        webView.loadDataWithBaseURL(url, translatedHtml!!, "text/html", "UTF-8", null)
                    isReaderMode && readerHtml != null ->
                        webView.loadDataWithBaseURL(url, readerHtml!!, "text/html", "UTF-8", null)
                    !savedArticleHtml.isNullOrBlank() ->
                        webView.loadDataWithBaseURL(url, savedArticleHtml, "text/html", "UTF-8", null)
                    else -> if (webView.url != url) webView.loadUrl(url)
                }
            }
        )
    }
}
