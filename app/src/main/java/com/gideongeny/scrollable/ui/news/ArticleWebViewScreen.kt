package com.gideongeny.scrollable.ui.news

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

import androidx.hilt.navigation.compose.hiltViewModel
import com.gideongeny.scrollable.ui.library.LibraryViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleWebViewScreen(
    url: String,
    onBack: () -> Unit,
    libraryViewModel: LibraryViewModel = hiltViewModel()
) {
    val savedArticles by libraryViewModel.savedArticles.collectAsState()
    val savedArticleHtml = savedArticles.find { it.url == url }?.offlineHtml

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Reading Article") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground
            )
        )

        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                    if (!savedArticleHtml.isNullOrBlank()) {
                        loadDataWithBaseURL(url, savedArticleHtml, "text/html", "UTF-8", null)
                    } else {
                        loadUrl(url)
                    }
                }
            },
            update = { webView ->
                if (!savedArticleHtml.isNullOrBlank()) {
                    webView.loadDataWithBaseURL(url, savedArticleHtml, "text/html", "UTF-8", null)
                } else {
                    webView.loadUrl(url)
                }
            }
        )
    }
}
