package com.example.chaching2.fragments.rewards

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.LevelReward
import com.example.chaching2.fragments.rewards.RewardsFragment

class RewardsAdapter(
    private val rewards: List<LevelReward>,
    private val onClick: (LevelReward) -> Unit
) : RecyclerView.Adapter<RewardsAdapter.RewardViewHolder>() {

    inner class RewardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card = view.findViewById<LinearLayout>(R.id.rewardCard)
        val icon = view.findViewById<ImageView>(R.id.rewardIcon)
        val title = view.findViewById<TextView>(R.id.rewardTitle)
        val progress = view.findViewById<ProgressBar>(R.id.rewardProgress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RewardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reward, parent, false)
        return RewardViewHolder(view)
    }

    override fun onBindViewHolder(holder: RewardViewHolder, position: Int) {
        val reward = rewards[position]

        holder.title.text = reward.title
        holder.icon.setImageResource(reward.iconResId)

        if (reward.isUnlocked) {
            holder.card.setBackgroundResource(R.drawable.reward_unlocked)
            holder.progress.progress = 100
            holder.itemView.setOnClickListener { onClick(reward) }
        } else {
            holder.card.setBackgroundResource(R.drawable.reward_locked)
            holder.progress.progress = 0
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount() = rewards.size
}