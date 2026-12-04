package com.smartlife.app.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartlife.app.data.model.Article
import com.smartlife.app.databinding.ItemNewsHorizontalBinding

class DashboardNewsAdapter(
    private val onClick: (Article) -> Unit
) : ListAdapter<Article, DashboardNewsAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemNewsHorizontalBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(article: Article) {
            binding.tvNewsTitle.text = article.title
            binding.tvNewsSource.text = article.source?.name ?: "Unknown Source"
            
            Glide.with(binding.root.context)
                .load(article.urlToImage)
                .centerCrop()
                .into(binding.ivNewsImage)

            binding.root.setOnClickListener {
                onClick(article)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNewsHorizontalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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
