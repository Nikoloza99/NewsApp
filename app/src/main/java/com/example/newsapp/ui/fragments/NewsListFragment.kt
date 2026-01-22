package com.example.newsapp.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.newsapp.R
import com.example.newsapp.data.database.NewsDatabase
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.databinding.FragmentNewsListBinding
import com.example.newsapp.ui.adapters.NewsAdapter
import kotlinx.coroutines.launch

class NewsListFragment : Fragment() {
    private var _binding: FragmentNewsListBinding? = null
    private val binding get() = _binding!!

    private lateinit var newsAdapter: NewsAdapter
    private lateinit var repository: NewsRepository
    private var category: String = "general"

    companion object {
        private const val ARG_CATEGORY = "category"
        private const val TAG = "NewsListFragment"

        fun newInstance(category: String) = NewsListFragment().apply {
            arguments = bundleOf(ARG_CATEGORY to category)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = arguments?.getString(ARG_CATEGORY) ?: "general"

        val database = NewsDatabase.getDatabase(requireContext())
        repository = NewsRepository(database.articleDao())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadNews()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter { article ->
            val bundle = bundleOf("article" to article)
            findNavController().navigate(
                R.id.action_homeFragment_to_articleDetailFragment,
                bundle
            )
        }

        binding.recyclerView.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun loadNews() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Log.d(TAG, "Loading news for category: $category")

                val response = repository.getTopHeadlines(category)

                Log.d(TAG, "Response code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val articles = response.body()!!.articles.map { dto ->
                        repository.run { dto.toArticle(category) }
                    }

                    Log.d(TAG, "Articles loaded: ${articles.size}")

                    newsAdapter.submitList(articles)
                    binding.progressBar.visibility = View.GONE

                    if (articles.isEmpty()) {
                        showError("No articles found for $category")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(TAG, "API Error: Code=${response.code()}, Body=$errorBody")

                    showError("Failed to load news\nError: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading news", e)
                showError("Network error: ${e.message}")
            }
        }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.tvError.visibility = View.VISIBLE
        binding.tvError.text = message

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}