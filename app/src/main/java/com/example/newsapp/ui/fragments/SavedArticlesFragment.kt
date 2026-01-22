package com.example.newsapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.newsapp.R
import com.example.newsapp.data.database.NewsDatabase
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.databinding.FragmentNewsListBinding
import com.example.newsapp.ui.adapters.NewsAdapter

class SavedArticlesFragment : Fragment() {
    private var _binding: FragmentNewsListBinding? = null
    private val binding get() = _binding!!

    private lateinit var newsAdapter: NewsAdapter
    private lateinit var repository: NewsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        observeSavedArticles()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter { article ->
            val bundle = bundleOf("article" to article)
            findNavController().navigate(
                R.id.action_savedArticlesFragment_to_articleDetailFragment,
                bundle
            )
        }

        binding.recyclerView.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun observeSavedArticles() {
        repository.getSavedArticles().observe(viewLifecycleOwner) { articles ->
            if (articles.isEmpty()) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = "No saved articles"
            } else {
                binding.tvError.visibility = View.GONE
                newsAdapter.submitList(articles)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}