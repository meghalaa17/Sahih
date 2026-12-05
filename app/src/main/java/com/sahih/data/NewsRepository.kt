package com.sahih.data

import com.sahih.engine.Lang

/** FR08.1: current Malaysian scam news from the public Google News RSS feed. */
class NewsRepository(private val api: NewsApi = NewsApi.create()) {
    suspend fun getScamNews(lang: Lang): List<NewsItem> {
        val feed = if (lang == Lang.MS) {
            api.searchNews(query = "penipuan OR scam NSRC OR CCID Malaysia", lang = "ms-MY", ceid = "MY:ms")
        } else {
            api.searchNews(query = "scam Malaysia NSRC OR CCID OR \"senior citizen\"")
        }
        return feed.channel?.items.orEmpty().map {
            NewsItem(
                title = it.title.substringBeforeLast(" - ").trim(),
                link = it.link,
                source = it.source?.value ?: "Google News",
                pubDate = it.pubDate.take(16),
            )
        }.take(8)
    }
}
