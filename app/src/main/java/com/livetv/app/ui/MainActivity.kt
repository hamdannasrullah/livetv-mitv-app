package com.livetv.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.livetv.app.R
import com.livetv.app.databinding.ActivityMainBinding
import com.livetv.app.model.Category
import com.livetv.app.model.Channel
import com.livetv.app.network.IptvRepository
import com.livetv.app.player.PlayerActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var channelAdapter: ChannelAdapter

    // Top-level menu tabs
    private val menuTabs = listOf("Negara", "Sports", "Movies", "Berita", "Hiburan", "Musik", "Anak-anak", "Lainnya")
    private var selectedMenuIndex = 0

    // Channels loaded per source
    private val countryChannels = mutableMapOf<String, List<Channel>>()
    private val categoryChannelsMap = mutableMapOf<String, List<Channel>>()

    // Current displayed categories and channels
    private val currentCategories = mutableListOf<Category>()
    private val currentChannels = mutableListOf<Channel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopMenu()
        setupCategoryList()
        setupChannelGrid()
        setupClock()
        loadAllData()
    }

    private fun setupTopMenu() {
        val tabAdapter = TopMenuAdapter(menuTabs) { index ->
            selectedMenuIndex = index
            showTabContent(index)
        }
        binding.rvTopMenu.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvTopMenu.adapter = tabAdapter
    }

    private fun setupCategoryList() {
        categoryAdapter = CategoryAdapter { category ->
            showChannelsForCategory(category)
        }
        binding.rvCategories.layoutManager = LinearLayoutManager(this)
        binding.rvCategories.adapter = categoryAdapter
    }

    private fun setupChannelGrid() {
        channelAdapter = ChannelAdapter { channel ->
            openPlayer(channel)
        }
        val gridLayout = GridLayoutManager(this, 6)
        binding.rvChannels.layoutManager = gridLayout
        binding.rvChannels.adapter = channelAdapter
    }

    private fun setupClock() {
        val handler = android.os.Handler(mainLooper)
        val runnable = object : Runnable {
            override fun run() {
                val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                binding.tvClock.text = sdf.format(java.util.Date())
                handler.postDelayed(this, 60000)
            }
        }
        handler.post(runnable)
    }

    private fun loadAllData() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvStatus.text = "Memuat channel..."

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                // Load country playlists in parallel
                val countryUrls = mapOf(
                    "Indonesia" to "https://iptv-org.github.io/iptv/countries/id.m3u",
                    "Korea" to "https://iptv-org.github.io/iptv/countries/kr.m3u",
                    "Malaysia" to "https://iptv-org.github.io/iptv/countries/my.m3u",
                    "Japan" to "https://iptv-org.github.io/iptv/countries/jp.m3u",
                    "Thailand" to "https://iptv-org.github.io/iptv/countries/th.m3u",
                    "Philippines" to "https://iptv-org.github.io/iptv/countries/ph.m3u",
                    "Singapore" to "https://iptv-org.github.io/iptv/countries/sg.m3u",
                    "India" to "https://iptv-org.github.io/iptv/countries/in.m3u",
                    "China" to "https://iptv-org.github.io/iptv/countries/cn.m3u",
                    "USA" to "https://iptv-org.github.io/iptv/countries/us.m3u",
                    "UK" to "https://iptv-org.github.io/iptv/countries/gb.m3u",
                    "Saudi Arabia" to "https://iptv-org.github.io/iptv/countries/sa.m3u"
                )
                val categoryUrls = mapOf(
                    "Sports" to "https://iptv-org.github.io/iptv/categories/sports.m3u",
                    "Movies" to "https://iptv-org.github.io/iptv/categories/movies.m3u",
                    "News" to "https://iptv-org.github.io/iptv/categories/news.m3u",
                    "Entertainment" to "https://iptv-org.github.io/iptv/categories/entertainment.m3u",
                    "Music" to "https://iptv-org.github.io/iptv/categories/music.m3u",
                    "Kids" to "https://iptv-org.github.io/iptv/categories/kids.m3u",
                    "Documentary" to "https://iptv-org.github.io/iptv/categories/documentary.m3u"
                )

                // Parallel fetch
                val countryDeferreds = countryUrls.map { (name, url) ->
                    async {
                        val content = IptvRepository.fetchM3u(url)
                        if (content != null) {
                            name to IptvRepository.parseM3u(content)
                        } else {
                            name to emptyList()
                        }
                    }
                }
                val categoryDeferreds = categoryUrls.map { (name, url) ->
                    async {
                        val content = IptvRepository.fetchM3u(url)
                        if (content != null) {
                            name to IptvRepository.parseM3u(content)
                        } else {
                            name to emptyList()
                        }
                    }
                }

                countryDeferreds.forEach { d ->
                    val (name, channels) = d.await()
                    countryChannels[name] = channels
                }
                categoryDeferreds.forEach { d ->
                    val (name, channels) = d.await()
                    categoryChannelsMap[name] = channels
                }
            }

            binding.progressBar.visibility = View.GONE
            // Show first tab (Negara / Country) by default
            showTabContent(0)
        }
    }

    private fun showTabContent(tabIndex: Int) {
        currentCategories.clear()
        when (tabIndex) {
            0 -> { // Negara
                val cats = IptvRepository.buildCountryCategories(countryChannels)
                currentCategories.addAll(cats)
                binding.tvSectionTitle.text = "🌏 Negara"
            }
            1 -> { // Sports
                val sportsChannels = categoryChannelsMap["Sports"] ?: emptyList()
                val cats = IptvRepository.buildSportsCategories(sportsChannels)
                currentCategories.addAll(cats)
                binding.tvSectionTitle.text = "⚽ Sports"
            }
            2 -> { // Movies
                val movieChannels = categoryChannelsMap["Movies"] ?: emptyList()
                val cats = IptvRepository.buildMovieCategories(movieChannels)
                currentCategories.addAll(cats)
                binding.tvSectionTitle.text = "🎬 Movies"
            }
            3 -> { // Berita
                val newsChannels = categoryChannelsMap["News"] ?: emptyList()
                val cat = Category("news", "Semua Berita", "ic_news")
                cat.channels.addAll(newsChannels)
                currentCategories.add(cat)
                binding.tvSectionTitle.text = "📺 Berita"
            }
            4 -> { // Hiburan
                val entChannels = categoryChannelsMap["Entertainment"] ?: emptyList()
                val cat = Category("entertainment", "Hiburan", "ic_entertainment")
                cat.channels.addAll(entChannels)
                currentCategories.add(cat)
                binding.tvSectionTitle.text = "🎭 Hiburan"
            }
            5 -> { // Musik
                val musicChannels = categoryChannelsMap["Music"] ?: emptyList()
                val cat = Category("music", "Musik", "ic_music")
                cat.channels.addAll(musicChannels)
                currentCategories.add(cat)
                binding.tvSectionTitle.text = "🎵 Musik"
            }
            6 -> { // Anak-anak
                val kidsChannels = categoryChannelsMap["Kids"] ?: emptyList()
                val cat = Category("kids", "Anak-anak", "ic_kids")
                cat.channels.addAll(kidsChannels)
                currentCategories.add(cat)
                binding.tvSectionTitle.text = "👶 Anak-anak"
            }
            7 -> { // Lainnya
                val docChannels = categoryChannelsMap["Documentary"] ?: emptyList()
                val cat = Category("documentary", "Dokumenter", "ic_doc")
                cat.channels.addAll(docChannels)
                currentCategories.add(cat)
                binding.tvSectionTitle.text = "📖 Lainnya"
            }
        }
        categoryAdapter.submitList(currentCategories.toList())

        // Show first category channels by default
        if (currentCategories.isNotEmpty()) {
            showChannelsForCategory(currentCategories.first())
        }
    }

    private fun showChannelsForCategory(category: Category) {
        currentChannels.clear()
        currentChannels.addAll(category.channels)
        binding.tvChannelCount.text = "${category.name} · ${category.channels.size} channel"
        channelAdapter.submitList(currentChannels.toList())
    }

    private fun openPlayer(channel: Channel) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("channel_name", channel.name)
            putExtra("channel_url", channel.url)
            putExtra("channel_logo", channel.logo)
        }
        startActivity(intent)
    }
}
