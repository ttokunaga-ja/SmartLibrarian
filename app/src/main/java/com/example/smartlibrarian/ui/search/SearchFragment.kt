package com.example.smartlibrarian.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartlibrarian.R
import com.example.smartlibrarian.databinding.FragmentSearchBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Fragment for book search functionality.
 * Allows users to enter natural language queries and displays book recommendations.
 * Includes search history feature.
 */
@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private lateinit var bookAdapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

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
        setupListeners()
        observeUiState()
        observeSearchHistory()
    }

    /**
     * Sets up RecyclerView with BookAdapter.
     */
    private fun setupRecyclerView() {
        bookAdapter = BookAdapter { book ->
            // Navigate to detail screen with book data
            val action = R.id.action_searchFragment_to_detailFragment
            val bundle = Bundle().apply {
                putParcelable("book", book)
            }
            findNavController().navigate(action, bundle)
        }

        binding.rvBooks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bookAdapter
        }
    }

    /**
     * Sets up event listeners for search input and buttons.
     */
    private fun setupListeners() {
        // Search button click
        binding.btnSearch.setOnClickListener {
            performSearch()
        }

        // Enter key on keyboard
        binding.etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_GO) {
                performSearch()
                return@setOnEditorActionListener true
            }
            false
        }

        // Search input focus for history display
        binding.etSearchQuery.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etSearchQuery.text?.isEmpty() == true) {
                showSearchHistory()
            }
        }
    }

    /**
     * Shows search history as a list of items (simplified approach).
     * In a production app, you'd use a dialog or autocomplete.
     */
    private fun showSearchHistory() {
        val history = viewModel.searchHistory.value
        if (history.isNotEmpty()) {
            val historyText = history.joinToString(" | ")
            Snackbar.make(binding.root, "履歴: $historyText", Snackbar.LENGTH_LONG).show()
        }
    }

    /**
     * Observes search history changes.
     */
    private fun observeSearchHistory() {
        lifecycleScope.launch {
            viewModel.searchHistory.collect { history ->
                // History is automatically updated after each search
            }
        }
    }

    /**
     * Performs the search operation with the current query.
     */
    private fun performSearch() {
        val query = binding.etSearchQuery.text.toString().trim()
        viewModel.searchBooks(query)
    }

    /**
     * Observes UI state changes and updates the UI accordingly.
     */
    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is SearchUiState.Initial -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvBooks.visibility = View.GONE
                    }

                    is SearchUiState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvBooks.visibility = View.GONE
                    }

                    is SearchUiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvBooks.visibility = View.VISIBLE

                        bookAdapter.submitList(state.books)
                    }

                    is SearchUiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvBooks.visibility = View.GONE

                        binding.tvError.text = state.message
                        Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    }

                    is SearchUiState.Empty -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvBooks.visibility = View.GONE
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.main_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_favorites -> {
                navigateToFavorites()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Navigates to the favorites screen.
     */
    private fun navigateToFavorites() {
        val action = R.id.action_searchFragment_to_favoritesFragment
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

