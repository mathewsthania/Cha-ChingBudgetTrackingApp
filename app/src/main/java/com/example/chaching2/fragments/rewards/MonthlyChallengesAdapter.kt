package com.example.chaching2.fragments.rewards

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.MonthlyChallenge

class MonthlyChallengesAdapter(private val challenges: List<MonthlyChallenge>) :
    RecyclerView.Adapter<MonthlyChallengesAdapter.ChallengeViewHolder>() {

    class ChallengeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.challengeTitle)
        val icon: ImageView = itemView.findViewById(R.id.challengeStatusIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChallengeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_monthly_challenge, parent, false)
        return ChallengeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChallengeViewHolder, position: Int) {
        val challenge = challenges[position]
        holder.title.text = challenge.name

        // ✅ Add log here to see actual value of isCompleted
        android.util.Log.d("BindAdapter", "${challenge.name} → isCompleted: ${challenge.isCompleted}")

        if (challenge.isCompleted) {
            holder.icon.setImageResource(R.drawable.challenge_completed)
        } else {
            holder.icon.setImageResource(R.drawable.challenge_inompleted)
        }
    }

    override fun getItemCount(): Int = challenges.size
}