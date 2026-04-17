package com.example.dailynews

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dailynews.data.model.Article
import com.example.dailynews.databinding.FragmentSearchBinding
import com.example.dailynews.ui.viewmodel.NewsViewModel

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var newsAdapter: NewsAdapter
    private val viewModel: NewsViewModel by viewModels()
    
    // Store all articles from API
    private var allNewsList: List<Article> = emptyList()
    
    // Store filtered search results
    private var searchResultsList: List<Article> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupSearchListener()
        observeViewModel()
    }


    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(emptyList())
        binding.recyclerViewSearchResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = newsAdapter
            setHasFixedSize(true)
        }
    }


    private fun observeViewModel() {
        viewModel.articles.observe(viewLifecycleOwner) { articles ->
            if (articles.isNotEmpty()) {
                allNewsList = articles
                
                val currentQuery = binding.etSearch.text.toString()
                if (currentQuery.isEmpty()) {
                    searchResultsList = allNewsList
                    updateAdapter()
                } else {
                    performSearch(currentQuery)
                }
            }
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->

        }
        
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun setupSearchListener() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                performSearch(s.toString())
            }
            
            override fun afterTextChanged(s: Editable?) {
            }
        })
    }


    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            searchResultsList = allNewsList
        } else {
            searchResultsList = allNewsList.filter { article ->
                val title = article.title ?: ""
                val description = article.description ?: ""
                val sourceName = article.sourceName ?: ""
                
                title.contains(query, ignoreCase = true) ||
                description.contains(query, ignoreCase = true) ||
                sourceName.contains(query, ignoreCase = true)
            }
        }
        
        updateAdapter()
    }


    private fun updateAdapter() {
        newsAdapter.updateArticles(searchResultsList)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (searchResultsList.isEmpty()) {
            binding.recyclerViewSearchResults.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.VISIBLE
            
            val query = binding.etSearch.text.toString()
            binding.tvEmptyState.text = if (query.isEmpty()) {
                if (allNewsList.isEmpty()) {
                    "No news available. Pull to refresh."
                } else {
                    "Start typing to search news..."
                }
            } else {
                "No results found for \"$query\""
            }
        } else {
            binding.recyclerViewSearchResults.visibility = View.VISIBLE
            binding.emptyStateLayout.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
