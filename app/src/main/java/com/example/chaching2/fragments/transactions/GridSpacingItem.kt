package com.example.chaching2.fragments.transactions

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridSpacingItemDecoration(
    private val spanCount: Int,
    private val spacingBetweenItems: Int,  // e.g., 15dp
    private val edgeSpacing: Int           // e.g., 20dp
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val column = position % spanCount

        // Total spacing to distribute between items
        val halfSpacing = spacingBetweenItems / 2

        when (column) {
            0 -> {
                outRect.left = edgeSpacing
                outRect.right = halfSpacing
            }
            else -> {
                outRect.left = halfSpacing
                outRect.right = edgeSpacing
            }
        }

        // Optional: vertical spacing
        if (position >= spanCount) {
            outRect.top = spacingBetweenItems
        }
    }
}