package com.livetv.app.network

import com.livetv.app.model.Channel
import com.livetv.app.model.Category
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object IptvRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // Country-specific playlist URLs (prioritize these for curated content)
    private val COUNTRY_URLS = mapOf(
        "Indonesia" to "https://iptv-org.github.io/iptv/countries/id.m3u",
        "Korea" to "https://iptv-org.github.io/iptv/countries/kr.m3u",
        "Malaysia" to "https://iptv-org.github.io/iptv/countries/my.m3u",
        "Japan" to "https://iptv-org.github.io/iptv/countries/jp.m3u",
        "USA" to "https://iptv-org.github.io/iptv/countries/us.m3u",
        "UK" to "https://iptv-org.github.io/iptv/countries/gb.m3u",
        "China" to "https://iptv-org.github.io/iptv/countries/cn.m3u",
        "Thailand" to "https://iptv-org.github.io/iptv/countries/th.m3u",
        "Philippines" to "https://iptv-org.github.io/iptv/countries/ph.m3u",
        "Singapore" to "https://iptv-org.github.io/iptv/countries/sg.m3u",
        "India" to "https://iptv-org.github.io/iptv/countries/in.m3u",
        "Saudi Arabia" to "https://iptv-org.github.io/iptv/countries/sa.m3u"
    )

    // Category-specific playlist URLs
    private val CATEGORY_URLS = mapOf(
        "Sports" to "https://iptv-org.github.io/iptv/categories/sports.m3u",
        "Movies" to "https://iptv-org.github.io/iptv/categories/movies.m3u",
        "News" to "https://iptv-org.github.io/iptv/categories/news.m3u",
        "Entertainment" to "https://iptv-org.github.io/iptv/categories/entertainment.m3u",
        "Music" to "https://iptv-org.github.io/iptv/categories/music.m3u",
        "Kids" to "https://iptv-org.github.io/iptv/categories/kids.m3u",
        "Documentary" to "https://iptv-org.github.io/iptv/categories/documentary.m3u",
        "Religious" to "https://iptv-org.github.io/iptv/categories/religious.m3u",
        "Business" to "https://iptv-org.github.io/iptv/categories/business.m3u"
    )

    fun fetchM3u(url: String): String? {
        return try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun parseM3u(content: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        val lines = content.lines()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("#EXTINF")) {
                val name = extractAttribute(line, "tvg-name").ifEmpty {
                    line.substringAfterLast(",").trim()
                }
                val logo = extractAttribute(line, "tvg-logo")
                val group = extractAttribute(line, "group-title")
                val tvgId = extractAttribute(line, "tvg-id")
                val country = extractAttribute(line, "tvg-country")
                val language = extractAttribute(line, "tvg-language")
                // Find next URL line
                var j = i + 1
                while (j < lines.size && (lines[j].isBlank() || lines[j].startsWith("#"))) j++
                if (j < lines.size) {
                    val url = lines[j].trim()
                    if (url.startsWith("http")) {
                        channels.add(Channel(
                            id = tvgId.ifEmpty { name },
                            name = name,
                            logo = logo,
                            group = group,
                            url = url,
                            country = country,
                            language = language
                        ))
                    }
                    i = j + 1
                } else {
                    i++
                }
            } else {
                i++
            }
        }
        return channels
    }

    private fun extractAttribute(line: String, attr: String): String {
        val pattern = """$attr="([^"]*)"""".toRegex()
        return pattern.find(line)?.groupValues?.get(1) ?: ""
    }

    fun buildCategories(allChannels: List<Channel>): List<Category> {
        val categories = mutableListOf<Category>()

        // ALL category first
        val allCategory = Category("all", "Semua", "ic_all")
        allCategory.channels.addAll(allChannels)
        categories.add(allCategory)

        return categories
    }

    fun buildCountryCategories(countryChannels: Map<String, List<Channel>>): List<Category> {
        // Country order: Indonesia first, Korea second, etc.
        val orderedCountries = listOf(
            "Indonesia", "Korea", "Malaysia", "Japan", "Thailand",
            "Philippines", "Singapore", "India", "China", "USA", "UK", "Saudi Arabia"
        )
        val categories = mutableListOf<Category>()
        for (country in orderedCountries) {
            val channels = countryChannels[country] ?: continue
            if (channels.isNotEmpty()) {
                val cat = Category(country.lowercase(), country, "ic_country")
                cat.channels.addAll(channels)
                categories.add(cat)
            }
        }
        return categories
    }

    fun buildSportsCategories(sportsChannels: List<Channel>): List<Category> {
        val sportKeywords = mapOf(
            "Football/Soccer" to listOf("football", "soccer", "bola", "sepak"),
            "Badminton" to listOf("badminton"),
            "Boxing" to listOf("boxing", "tinju"),
            "Basketball" to listOf("basketball", "nba"),
            "Tennis" to listOf("tennis"),
            "MotoGP/F1" to listOf("motogp", "formula", "f1", "racing"),
            "Cricket" to listOf("cricket"),
            "All Sports" to listOf()
        )
        val categories = mutableListOf<Category>()
        // Add "All Sports" with all sports channels
        val allSports = Category("all_sports", "All Sports", "ic_sports")
        allSports.channels.addAll(sportsChannels)
        categories.add(allSports)

        for ((sportName, keywords) in sportKeywords) {
            if (sportName == "All Sports") continue
            val filtered = sportsChannels.filter { ch ->
                keywords.any { kw -> ch.name.lowercase().contains(kw) || ch.group.lowercase().contains(kw) }
            }
            if (filtered.isNotEmpty()) {
                val cat = Category(sportName.lowercase(), sportName, "ic_sports")
                cat.channels.addAll(filtered)
                categories.add(cat)
            }
        }
        return categories
    }

    fun buildMovieCategories(movieChannels: List<Channel>): List<Category> {
        val movieKeywords = mapOf(
            "HBO" to listOf("hbo"),
            "Cinemax" to listOf("cinemax"),
            "Netflix" to listOf("netflix"),
            "Disney" to listOf("disney"),
            "Fox Movies" to listOf("fox movies", "fox movie"),
            "Hallmark" to listOf("hallmark"),
            "All Movies" to listOf()
        )
        val categories = mutableListOf<Category>()
        val allMovies = Category("all_movies", "All Movies", "ic_movies")
        allMovies.channels.addAll(movieChannels)
        categories.add(allMovies)

        for ((movieName, keywords) in movieKeywords) {
            if (movieName == "All Movies") continue
            val filtered = movieChannels.filter { ch ->
                keywords.any { kw -> ch.name.lowercase().contains(kw) }
            }
            if (filtered.isNotEmpty()) {
                val cat = Category(movieName.lowercase(), movieName, "ic_movies")
                cat.channels.addAll(filtered)
                categories.add(cat)
            }
        }
        return categories
    }
}
