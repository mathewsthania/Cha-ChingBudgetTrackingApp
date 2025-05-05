package com.example.chaching2.fragments.rewards


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.example.chaching2.R

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ChallengesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ChallengesFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_challenges, container, false)

        // Making the Arrow Button on the Challenges Page Clickable

        // Finding the Arrow Button Layout and set an Onclick Listener to it so that it can redirect back to the Rewards Page
        val backButton = view.findViewById<LinearLayout>(R.id.challengesArrowButton)
        backButton.setOnClickListener {
            // Navigate back to Rewards Fragment
            val fragment = RewardsFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }

        // Finding the Claim Challenges Points Button Layout and set an Onclick Listener to it so that it can redirect back to
        // the Challenges Page
        val claimPointsButton = view.findViewById<LinearLayout>(R.id.claimChallengePointsButton)
        claimPointsButton.setOnClickListener {
            // Navigate back to Challenge Dialog Fragment
            val dialog = ChallengesDialogFragment()
            dialog.show(parentFragmentManager, "ChallengesDialog")
        }

        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ChallengesFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ChallengesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}