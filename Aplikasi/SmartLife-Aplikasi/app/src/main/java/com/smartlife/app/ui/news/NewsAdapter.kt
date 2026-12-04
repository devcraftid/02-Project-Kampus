package com.smartlife.app.ui.news

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartlife.app.data.model.Article
import com.smartlife.app.databinding.ItemNewsVerticalBinding

class NewsAdapter(
    private val onClick: (Article) -> Unit,
    private val onBookmarkToggle: (Article) -> Unit
) : ListAdapter<Article, NewsAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemNewsVerticalBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(article: Article) {
            binding.tvNewsTitle.text = article.title
            binding.tvNewsSource.text = article.source?.name ?: "Unknown Source"
            binding.tvNewsDate.text = article.publishedAt?.take(10) ?: ""
            
            Glide.with(binding.root.context)
                .load(article.urlToImage)
                .centerCrop()
                .into(binding.ivNewsImage)

            binding.btnBookmark.setColorFilter(if (article.isBookmarked) Color.parseColor("#4CAF50") else Color.parseColor("#757575"))

            binding.btnBookmark.setOnClickListener {
                onBookmarkToggle(article)
            }

            binding.root.setOnClickListener {
                onClick(article)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNewsVerticalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(oldItem: Article, newItem: Article) = oldItem.url == newItem.url
            override fun areContentsTheSame(oldItem: Article, newItem: Article) = oldItem == newItem
        }
    }
}
