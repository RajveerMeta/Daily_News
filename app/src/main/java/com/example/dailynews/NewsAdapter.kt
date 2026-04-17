package com.example.dailynews

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.dailynews.data.model.Article
import com.example.dailynews.databinding.ItemNewsBinding
import java.text.SimpleDateFormat
import java.util.*

class NewsAdapter(private var articleList: List<Article>) : 
    RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    inner class NewsViewHolder(private val binding: ItemNewsBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(article: Article) {
            binding.apply {
                tvNewsTitle.text = article.title ?: "No Title Available"
                
                tvNewsTime.text = formatTime(article.pubDate)
                
                tvNewsSource.text = article.sourceName ?: article.sourceId ?: "Unknown Source"
                
                Glide.with(itemView.context)
                    .load(article.imageUrl)
                    .placeholder(R.drawable.ic_business)
                    .error(R.drawable.ic_business)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .into(ivNewsImage)
                
                root.setOnClickListener {
                    openNewsDetail(article)
                }
            }
        }
        
        private fun openNewsDetail(article: Article) {
            val context = itemView.context
            val intent = Intent(context, NewsDetailActivity::class.java).apply {
                putExtra(NewsDetailActivity.KEY_NEWS_TITLE, article.title ?: "No Title")
                putExtra(NewsDetailActivity.KEY_NEWS_SOURCE, article.sourceName ?: article.sourceId ?: "Unknown Source")
                putExtra(NewsDetailActivity.KEY_NEWS_TIME, formatTime(article.pubDate))
                putExtra(NewsDetailActivity.KEY_NEWS_DESCRIPTION, article.description ?: article.content ?: "No description available")
                putExtra(NewsDetailActivity.KEY_NEWS_IMAGE_URL, article.imageUrl)
            }
            context.startActivity(intent)
        }
        
        private fun formatTime(pubDate: String?): String {
            if (pubDate.isNullOrEmpty()) return "Recently"
            
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val date = sdf.parse(pubDate) ?: return "Recently"
                
                val now = System.currentTimeMillis()
                val diff = now - date.time
                
                val seconds = diff / 1000
                val minutes = seconds / 60
                val hours = minutes / 60
                val days = hours / 24
                
                when {
                    days > 7 -> "${days / 7}w ago"
                    days > 0 -> "${days}d ago"
                    hours > 0 -> "${hours}h ago"
                    minutes > 0 -> "${minutes}m ago"
                    else -> "Just now"
                }
            } catch (e: Exception) {
                "Recently"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = ItemNewsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(articleList[position])
    }

    override fun getItemCount(): Int = articleList.size
    
    fun updateArticles(newArticles: List<Article>) {
        articleList = newArticles
        notifyDataSetChanged()
    }
    
    fun getArticles(): List<Article> = articleList
}
