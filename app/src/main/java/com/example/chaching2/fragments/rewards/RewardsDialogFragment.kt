package com.example.chaching2.fragments.rewards

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.LevelReward
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RewardsDialogFragment : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_rewards_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.rewardsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.addItemDecoration(VerticalSpaceItemDecoration(26))

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val rewards = listOf(
            LevelReward("Free Coffee", R.drawable.coffee_beans_icon, requiredLevel = 2),
            LevelReward("Free doughnut", R.drawable.donuts_icon_black, requiredLevel = 3),
            LevelReward("20% OFF ZARA", R.drawable.tea_cup_icon, requiredLevel = 4)
        )

        val rewardsRef = FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { snapshot ->
            val userLevel = snapshot.getLong("level")?.toInt() ?: 1

            rewards.forEach {
                it.isUnlocked = userLevel >= it.requiredLevel
            }

            val adapter = RewardsAdapter(rewards) { reward ->
                if (reward.isUnlocked) {
                    showRewardPopup(reward)
                }
            }

            recyclerView.adapter = adapter

        }
    }

    private fun showRewardPopup(reward: LevelReward) {
        when (reward.requiredLevel) {
            2 -> {
                val dialog = ClaimCoffeeFragment()
                dialog.show(parentFragmentManager, "ClaimCoffeeFragment")
            }
            3 -> {
                val dialog = ClaimDonutFragment()
                dialog.show(parentFragmentManager, "ClaimDonutFragment")
            }
            4 -> {
                val dialog = ClaimVoucherFragment()
                dialog.show(parentFragmentManager, "ClaimVoucherFragment")
            }
            else -> {
                // fallback
                AlertDialog.Builder(requireContext())
                    .setTitle("🎁 Reward Unlocked!")
                    .setMessage("You've unlocked: ${reward.title}")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
}