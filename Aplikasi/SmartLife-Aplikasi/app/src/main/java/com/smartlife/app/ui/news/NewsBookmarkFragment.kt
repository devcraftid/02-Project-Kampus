package com.smartlife.app.ui.news

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentNewsBookmarkBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class NewsBookmarkFragment : Fragment() {

    private var _binding: FragmentNewsBookmarkBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewsBookmarkViewModel by viewModels()
    private lateinit var adapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBookmarkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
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
                viewModel.removeBookmark(article)
            }
        )
        binding.rvNewsBookmarks.adapter = adapter

        viewModel.bookmarks.observe(viewLifecycleOwner) { articles ->
            adapter.submitList(articles)
            if (articles.isEmpty()) {
                binding.tvEmpty.visible()
                binding.rvNewsBookmarks.gone()
            } else {
                binding.tvEmpty.gone()
                binding.rvNewsBookmarks.visible()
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

        viewModel.loadBookmarks()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
