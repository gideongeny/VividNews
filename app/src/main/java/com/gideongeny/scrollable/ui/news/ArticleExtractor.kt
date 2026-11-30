package com.gideongeny.scrollable.ui.news

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

sealed class ReaderBlock {
    data class Heading(val text: String, val level: Int = 2) : ReaderBlock()
    data class Paragraph(val text: String) : ReaderBlock()
    data class Quote(val text: String) : ReaderBlock()
    data class Image(val url: String, val caption: String? = null) : ReaderBlock()
}

data class ExtractedArticle(
    val title: String,
    val byline: String?,
    val heroImageUrl: String?,
    val directVideoUrl: String?,
    val embedVideoUrl: String?,
    val blocks: List<ReaderBlock>,
    val rawHtml: String
)

object ArticleExtractor {

    suspend fun fetchAndExtract(url: String, cachedHtml: String? = null): ExtractedArticle =
        withContext(Dispatchers.IO) {
            val doc: Document = if (!cachedHtml.isNullOrBlank()) {
                Jsoup.parse(cachedHtml, url)
            } else {
                Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
                    .timeout(12_000)
                    .followRedirects(true)
                    .get()
            }
            extractFromDocument(doc, url)
        }

    fun extractFromDocument(doc: Document, baseUrl: String): ExtractedArticle {
        val title = doc.selectFirst("meta[property=og:title]")?.attr("content")?.takeIf { it.isNotBlank() }
            ?: doc.selectFirst("h1")?.text()?.takeIf { it.isNotBlank() }
            ?: doc.title()

        val byline = doc.selectFirst("meta[name=author]")?.attr("content")?.takeIf { it.isNotBlank() }
            ?: doc.selectFirst("[rel=author], .byline, .author-name")?.text()?.takeIf { it.isNotBlank() }

        val heroImageUrl = doc.selectFirst("meta[property=og:image]")?.attr("abs:content")?.takeIf { it.isNotBlank() }
            ?: doc.selectFirst("article img, main img")?.attr("abs:src")?.takeIf { it.isNotBlank() }

        // Detect direct video stream (mp4 / m3u8) or embedded video (YouTube / Dailymotion / Vimeo)
        var directVideoUrl: String? = doc.selectFirst("meta[property=og:video:url], meta[property=og:video]")
            ?.attr("abs:content")
            ?.takeIf { it.endsWith(".mp4", true) || it.contains(".m3u8", true) }

        if (directVideoUrl == null) {
            directVideoUrl = doc.select("video source[src], video[src]")
                .mapNotNull { it.attr("abs:src").takeIf { s -> s.isNotBlank() } }
                .firstOrNull { !it.startsWith("blob:") }
        }

        val embedVideoUrl: String? = if (directVideoUrl == null) {
            doc.select("iframe[src]")
                .mapNotNull { it.attr("abs:src").takeIf { s -> s.isNotBlank() } }
                .firstOrNull { src ->
                    src.contains("youtube.com/embed", true) ||
                        src.contains("youtube-nocookie.com/embed", true) ||
                        src.contains("player.vimeo.com", true) ||
                        src.contains("dailymotion.com/embed", true) ||
                        src.contains("jwplayer", true) ||
                        src.contains("brightcove", true)
                }
        } else null

        val contentRoot: Element = doc.selectFirst("article")
            ?: doc.selectFirst("[itemprop=articleBody], .article-body, .post-content, .entry-content, .story-body, main")
            ?: doc.body()

        // Clone so we don't mutate doc before rawHtml if needed
        val cleanRoot = contentRoot.clone()
        cleanRoot.select("script, style, nav, header, footer, aside, form, .ad, .ads, .advertisement, .social-share, .related-posts, .comments").remove()

        val blocks = mutableListOf<ReaderBlock>()
        val seenText = mutableSetOf<String>()
        val seenImages = mutableSetOf<String>()
        heroImageUrl?.let { seenImages.add(it) }

        cleanRoot.select("h1, h2, h3, p, blockquote, figure, img").forEach { el ->
            when (el.tagName().lowercase()) {
                "h1", "h2", "h3" -> {
                    val text = el.text().trim()
                    if (text.length > 3 && text != title && seenText.add(text)) {
                        val lvl = el.tagName().drop(1).toIntOrNull() ?: 2
                        blocks.add(ReaderBlock.Heading(text, lvl))
                    }
                }
                "blockquote" -> {
                    val text = el.text().trim()
                    if (text.length > 10 && seenText.add(text)) {
                        blocks.add(ReaderBlock.Quote(text))
                    }
                }
                "p" -> {
                    val text = el.text().trim()
                    if (text.length > 25 && seenText.add(text)) {
                        blocks.add(ReaderBlock.Paragraph(text))
                    }
                }
                "img" -> {
                    val src = el.attr("abs:src").ifBlank { el.attr("abs:data-src") }
                    if (src.startsWith("http") &&
                        !src.contains("avatar", true) &&
                        !src.contains("logo", true) &&
                        !src.contains("icon", true) &&
                        seenImages.add(src)
                    ) {
                        val caption = el.attr("alt").takeIf { it.length > 8 }
                        blocks.add(ReaderBlock.Image(src, caption))
                    }
                }
            }
        }

        // Fallback if paragraph tags were nested in divs
        if (blocks.isEmpty()) {
            val fallbackText = cleanRoot.text().trim()
            if (fallbackText.isNotBlank()) {
                fallbackText.split(Regex("(?<=[.!?])\\s+(?=[A-Z])"))
                    .chunked(3)
                    .forEach { chunk ->
                        blocks.add(ReaderBlock.Paragraph(chunk.joinToString(" ")))
                    }
            }
        }

        return ExtractedArticle(
            title = title,
            byline = byline,
            heroImageUrl = heroImageUrl,
            directVideoUrl = directVideoUrl,
            embedVideoUrl = embedVideoUrl,
            blocks = blocks,
            rawHtml = doc.outerHtml()
        )
    }
}
