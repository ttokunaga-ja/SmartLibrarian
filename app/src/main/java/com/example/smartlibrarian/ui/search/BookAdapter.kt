package com.example.smartlibrarian.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.databinding.ItemBookBinding

/**
 * RecyclerView Adapter for displaying book recommendations.
 * Uses ListAdapter with DiffUtil for efficient updates.
 */
class BookAdapter(
    private val onItemClick: (BookRecommendation) -> Unit
) : ListAdapter<BookRecommendation, BookAdapter.BookViewHolder>(BookDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder for book recommendation items.
     * Manages UI binding and interaction logic for expanding/collapsing recommendation reason.
     */
    class BookViewHolder(
        private val binding: ItemBookBinding,
        private val onItemClick: (BookRecommendation) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private var isExpanded = false

        fun bind(book: BookRecommendation) {
            binding.apply {
                tvRank.text = book.rank.toString()
                tvTitle.text = book.title
                tvAuthor.text = book.author
                tvPrice.text = "¥${book.price}"
                tvRelevance.text = "${(book.relevanceScore * 100).toInt()}%"
                tvReason.text = book.reason

                // Set initial state
                isExpanded = false
                updateReasonDisplay()

                // Expand/Collapse button listener
                btnExpandReason.setOnClickListener {
                    isExpanded = !isExpanded
                    updateReasonDisplay()
                }

                // Item click listener for detail navigation
                root.setOnClickListener {
                    onItemClick(book)
                }
            }
        }

        private fun updateReasonDisplay() {
            binding.apply {
                if (isExpanded) {
                    tvReason.maxLines = Int.MAX_VALUE
                    tvReason.ellipsize = null
                    btnExpandReason.text = "▼ 推薦文を隠す"
                } else {
                    tvReason.maxLines = 2
                    tvReason.ellipsize = android.text.TextUtils.TruncateAt.END
                    btnExpandReason.text = "▶ 推薦文を表示"
                }
            }
        }
    }

    /**
     * DiffUtil.ItemCallback for efficient list updates.
     */
    class BookDiffCallback : DiffUtil.ItemCallback<BookRecommendation>() {
        override fun areItemsTheSame(
            oldItem: BookRecommendation,
            newItem: BookRecommendation
        ): Boolean = oldItem.bookId == newItem.bookId

        override fun areContentsTheSame(
            oldItem: BookRecommendation,
            newItem: BookRecommendation
        ): Boolean = oldItem == newItem
    }
}
