package com.gideongeny.scrollable.data.remote

import android.util.Xml
import com.gideongeny.scrollable.data.local.ArticleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.net.HttpURLConnection
import java.net.URL

object RssParser {
    suspend fun fetchFeed(url: String, sourceName: String): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val articles = mutableListOf<ArticleEntity>()
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            // If some feeds restrict default Java agent, use a common browser user agent
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")

            val inputStream = connection.inputStream
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(inputStream, null)

            var title = ""
            var link = ""
            var description = ""
            var pubDate = ""
            var imageUrl = ""

            var insideItem = false
            var eventType = parser.eventType

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val tagName = parser.name
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (tagName.equals("item", ignoreCase = true) || tagName.equals("entry", ignoreCase = true)) {
                            insideItem = true
                            title = ""; link = ""; description = ""; pubDate = ""; imageUrl = ""
                        } else if (insideItem) {
                            when {
                                tagName.equals("title", ignoreCase = true) -> title = parser.nextText()
                                tagName.equals("link", ignoreCase = true) -> link = parser.nextText()
                                tagName.equals("description", ignoreCase = true) -> {
                                    description = parser.nextText()
                                    // Try to extract image from CDATA/HTML if no image yet
                                    if (imageUrl.isBlank()) {
                                        val imgRegex = "<img[^>]+src\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>".toRegex(RegexOption.IGNORE_CASE)
                                        imgRegex.find(description)?.let { match ->
                                            imageUrl = match.groupValues[1]
                                        }
                                    }
                                }
                                tagName.equals("pubDate", ignoreCase = true) || tagName.equals("updated", ignoreCase = true) -> pubDate = parser.nextText()
                                tagName.equals("media:content", ignoreCase = true) || 
                                tagName.equals("enclosure", ignoreCase = true) ||
                                tagName.equals("media:thumbnail", ignoreCase = true) ||
                                tagName.equals("image", ignoreCase = true) -> {
                                    val urlAttr = parser.getAttributeValue(null, "url")
                                    if (urlAttr != null) {
                                        imageUrl = urlAttr
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (tagName.equals("item", ignoreCase = true) || tagName.equals("entry", ignoreCase = true)) {
                            // cleanup description (remove html tags)
                            val cleanDesc = description.replace(Regex("<.*?>"), "").trim()
                            
                            articles.add(
                                ArticleEntity(
                                    url = link.trim(),
                                    title = title.trim(),
                                    description = cleanDesc,
                                    imageUrl = imageUrl.ifEmpty { null },
                                    publishedAt = pubDate.trim(),
                                    sourceName = sourceName,
                                    content = cleanDesc
                                )
                            )
                            insideItem = false
                        }
                    }
                }
                eventType = parser.next()
            }
            inputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        articles
    }
}
