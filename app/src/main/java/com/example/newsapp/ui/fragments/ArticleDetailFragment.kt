package com.example.newsapp.ui.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.newsapp.R
import com.example.newsapp.data.database.NewsDatabase
import com.example.newsapp.data.model.Article
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.databinding.FragmentArticleDetailBinding
import kotlinx.coroutines.launch

class ArticleDetailFragment : Fragment() {
    private var _binding: FragmentArticleDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: NewsRepository
    private var article: Article? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        article = arguments?.getParcelable("article")

        val database = NewsDatabase.getDatabase(requireContext())
        repository = NewsRepository(database.articleDao())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        article?.let { displayArticle(it) }
    }

    private fun displayArticle(article: Article) {
        binding.apply {
            tvTitle.text = article.title
            tvAuthor.text = "By ${article.author ?: "Unknown"} • ${article.publishedAt}"
            tvContent.text = article.content ?: article.description ?: "No content available"

            Glide.with(requireContext())
                .load(article.urlToImage)
                .placeholder(R.drawable.ic_launcher_background)
                .into(ivArticleImage)

            btnReadMore.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                startActivity(intent)
            }

            btnSave.setOnClickListener {
                saveArticle(article)
            }
        }
    }

    private fun saveArticle(article: Article) {
        lifecycleScope.launch {
            try {
                repository.saveArticle(article)
                Toast.makeText(requireContext(), "Article saved!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error saving article", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}