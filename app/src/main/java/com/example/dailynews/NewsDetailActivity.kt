package com.example.dailynews

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.dailynews.databinding.ActivityNewsDetailBinding

class NewsDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewsDetailBinding
    private var isBookmarked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()
        loadNewsData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_bookmark -> {
                    toggleBookmark()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.selectedItemId = R.id.nav_search

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_search -> {
                    true
                }
                R.id.nav_bookmark -> {
                    Toast.makeText(this, "Bookmark", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_settings -> {
                    Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadNewsData() {
        val newsTitle = intent.getStringExtra(KEY_NEWS_TITLE) ?: "Breaking News: Major Technology Breakthrough Announced Today"
        val newsSource = intent.getStringExtra(KEY_NEWS_SOURCE) ?: "BBC News"
        val newsTime = intent.getStringExtra(KEY_NEWS_TIME) ?: "2h ago"
        val newsDescription = intent.getStringExtra(KEY_NEWS_DESCRIPTION) ?:
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
            "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " +
            "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris.\n\n" +
            "Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. " +
            "Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.\n\n" +
            "Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque laudantium, " +
            "totam rem aperiam, eaque ipsa quae ab illo inventore veritatis et quasi architecto beatae vitae dicta sunt explicabo."

        val newsImageUrl = intent.getStringExtra(KEY_NEWS_IMAGE_URL)

        binding.tvNewsTitle.text = newsTitle
        binding.tvNewsSourceTime.text = "$newsSource • $newsTime"
        binding.tvNewsDescription.text = newsDescription

        loadNewsImage(newsImageUrl)
    }

    private fun loadNewsImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            binding.ivNewsImage.setImageResource(R.drawable.ic_business)
        } else {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_business)
                .error(R.drawable.ic_business)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .into(binding.ivNewsImage)
        }
    }

    private fun toggleBookmark() {
        isBookmarked = !isBookmarked
        val message = if (isBookmarked) {
            "Article bookmarked"
        } else {
            "Bookmark removed"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val KEY_NEWS_TITLE = "news_title"
        const val KEY_NEWS_SOURCE = "news_source"
        const val KEY_NEWS_TIME = "news_time"
        const val KEY_NEWS_DESCRIPTION = "news_description"
        const val KEY_NEWS_IMAGE_URL = "news_image_url"
    }
}
