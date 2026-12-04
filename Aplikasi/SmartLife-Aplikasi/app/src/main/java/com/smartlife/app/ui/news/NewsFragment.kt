package com.smartlife.app.ui.news

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentNewsBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewsViewModel by viewModels()
    private lateinit var adapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnBookmarks.setOnClickListener {
            findNavController().navigate(R.id.newsBookmarkFragment)
        }

        adapter = NewsAdapter(
            onClick = { article ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.url)))
                } catch (e: Exception) {
                    requireContext().toast("Tidak ada browser terpasang")
                }
            },
            onBookmarkToggle = { article ->
                viewModel.toggleBookmark(article)
            }
        )
        binding.rvNews.adapter = adapter

        viewModel.news.observe(viewLifecycleOwner) { articles ->
            adapter.submitList(articles)
            if (articles.isEmpty()) {
                binding.tvEmpty.visible()
                binding.rvNews.gone()
            } else {
                binding.tvEmpty.gone()
                binding.rvNews.visible()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) binding.progressBar.visible() else binding.progressBar.gone()
        }

        viewModel.error.observe(viewLifecycleOwner) {
            if (it != null) {
                requireContext().toast(it)
            }
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    binding.cgCategories.clearCheck()
                    viewModel.searchNews(query)
                }
                true
            } else {
                false
            }
        }

        binding.cgCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            
            val category = when (checkedIds[0]) {
                R.id.chip_business -> "business"
                R.id.chip_entertainment -> "entertainment"
                R.id.chip_health -> "health"
                R.id.chip_science -> "science"
                R.id.chip_sports -> "sports"
                R.id.chip_technology -> "technology"
                else -> null
            }
            binding.etSearch.text?.clear()
            viewModel.loadTopHeadlines(category)
        }

        // Load initially
        viewModel.loadTopHeadlines()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
