package com.example.chaching2.fragments.rewards


import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.MonthlyChallenge
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class ChallengesFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private val db = FirebaseFirestore.getInstance()
    private val uid = FirebaseAuth.getInstance().currentUser?.uid

    private lateinit var adapter: MonthlyChallengesAdapter
    private val challenges = mutableListOf<MonthlyChallenge>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_challenges, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.challengesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val spacingPx = (24 * resources.displayMetrics.density).toInt()
        recyclerView.addItemDecoration(VerticalSpaceItemDecoration(spacingPx))

        adapter = MonthlyChallengesAdapter(challenges)
        recyclerView.adapter = adapter

        loadMonthlyChallenges()

        val backButton = view.findViewById<LinearLayout>(R.id.challengesArrowButton)
        backButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, RewardsFragment())
                .commit()
        }
    }

    private fun loadMonthlyChallenges() {
        if (uid == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val yearMonth = "$year${String.format("%02d", month)}"

        val tempChallenges = listOf(
            MonthlyChallenge(
                "Add Your First Transaction",
                "completedChallenges.first_transaction_$yearMonth"
            ),
            MonthlyChallenge(
                "Add Income for the Month",
                "completedChallenges.add_income_$yearMonth"
            ),
            MonthlyChallenge(
                "Add a Custom Category",
                "completedChallenges.custom_category_added_$yearMonth"
            ),
            MonthlyChallenge(
                "Add a Monthly Budget",
                "completedChallenges.add_monthly_budget_$yearMonth"
            ),
            MonthlyChallenge(
                "3-Day No Spend Streak",
                "completedChallenges.zero_spend_streak_$yearMonth"
            ),
            MonthlyChallenge("7-Day Login Streak", "completedChallenges.streak_7_days_$yearMonth"),
            MonthlyChallenge(
                "14-Day Login Streak",
                "completedChallenges.streak_14_days_$yearMonth"
            ),
            MonthlyChallenge("Add 5 Expenses", "completedChallenges.add_5_expenses_$yearMonth")
        )

        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.addSnapshotListener { doc, error ->
            if (error != null || doc == null || !doc.exists()) {
                Toast.makeText(requireContext(), "Failed to load challenges", Toast.LENGTH_SHORT)
                    .show()
                return@addSnapshotListener
            }

            val dataMap = doc.data ?: emptyMap()

            tempChallenges.forEach {
                it.isCompleted = dataMap[it.keyPrefix] == true
                Log.d("ChallengeCheck", "Key: ${it.keyPrefix}, Completed: ${it.isCompleted}")
            }

            challenges.clear()
            challenges.addAll(tempChallenges)
            adapter.notifyDataSetChanged()
        }
    }
}