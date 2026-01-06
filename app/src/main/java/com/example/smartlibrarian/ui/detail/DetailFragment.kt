package com.example.smartlibrarian.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.smartlibrarian.databinding.FragmentDetailBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Fragment for displaying book detail information.
 * Allows users to view full book details, manage favorites, and open Amazon links.
 */
@AndroidEntryPoint
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBookInfo()
        setupListeners()
        observeFavoriteState()
    }

    /**
     * Displays book information from ViewModel.
     */
    private fun setupBookInfo() {
        viewModel.book?.let { book ->
            binding.apply {
                tvDetailTitle.text = book.title
                tvDetailAuthor.text = book.author
                tvDetailRank.text = book.rank.toString()
                tvDetailPrice.text = "¥${book.price}"
                tvDetailIsbn.text = book.isbn
                tvDetailBookId.text = book.bookId.toString()
                tvDetailRelevance.text = "${(book.relevanceScore * 100).toInt()}%"
                tvDetailMatchedAspect.text = book.matchedAspect
                tvDetailReason.text = book.reason
            }
        }
    }

    /**
     * Sets up event listeners for buttons.
     */
    private fun setupListeners() {
        // Back button
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Favorite button
        binding.fabFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }

        // Amazon button
        binding.btnAmazon.setOnClickListener {
            viewModel.book?.let { book ->
                openAmazonLink(book.getAmazonUrl())
            }
        }
    }

    /**
     * Observes favorite state and updates UI accordingly.
     */
    private fun observeFavoriteState() {
        lifecycleScope.launch {
            viewModel.isFavorite.collect { isFavorite ->
                updateFavoriteButton(isFavorite)
            }
        }
    }

    /**
     * Updates the favorite button icon and description.
     *
     * @param isFavorite true if the book is saved as favorite.
     */
    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.fabFavorite.apply {
            if (isFavorite) {
                setImageResource(com.example.smartlibrarian.R.drawable.ic_star)
                contentDescription = "お気に入りから削除"
            } else {
                setImageResource(com.example.smartlibrarian.R.drawable.ic_star_border)
                contentDescription = "お気に入りに追加"
            }
        }

        // Show feedback
        val message = if (isFavorite) "お気に入りに追加しました" else "お気に入りから削除しました"
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    /**
     * Opens the Amazon search link in a browser.
     *
     * @param url The Amazon search URL generated from ISBN.
     */
    private fun openAmazonLink(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Snackbar.make(binding.root, "ブラウザを起動できません", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
