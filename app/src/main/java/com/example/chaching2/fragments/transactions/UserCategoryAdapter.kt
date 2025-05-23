package com.example.chaching2.fragments.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.data.model.UserCategory
import com.example.chaching2.R

class UserCategoryAdapter(
    private var categories: List<UserCategory>,
    private val onCategoryClick: (UserCategory) -> Unit
) : RecyclerView.Adapter<UserCategoryAdapter.UserCategoryViewHolder>() {

    inner class UserCategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val iconImageView: ImageView = itemView.findViewById(R.id.category_icon)
        val nameTextView: TextView = itemView.findViewById(R.id.category_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserCategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return UserCategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserCategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.nameTextView.text = category.categoryName
        holder.iconImageView.setImageResource(category.iconResId)

        holder.itemView.setOnClickListener {
            onCategoryClick(category)
        }
    }

    override fun getItemCount(): Int = categories.size

    fun updateCategories(newCategories: List<UserCategory>) {
        categories = newCategories
        notifyDataSetChanged()
    }
}