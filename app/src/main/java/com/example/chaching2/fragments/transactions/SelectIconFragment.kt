package com.example.chaching2.fragments.transactions

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.os.bundleOf
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import kotlin.properties.Delegates

class SelectIconFragment : Fragment() {

    private var selectedIconResId by Delegates.notNull<Int>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_select_icon, container, false)

        val iconViews = listOf<ImageView>(
            rootView.findViewById(R.id.icon1),
            rootView.findViewById(R.id.icon2),
            rootView.findViewById(R.id.icon3),
            rootView.findViewById(R.id.icon4),
            rootView.findViewById(R.id.icon5),
            rootView.findViewById(R.id.icon6),
            rootView.findViewById(R.id.icon7),
            rootView.findViewById(R.id.icon8),
            rootView.findViewById(R.id.icon9),
            rootView.findViewById(R.id.icon10),
            rootView.findViewById(R.id.icon11),
            rootView.findViewById(R.id.icon12),
            rootView.findViewById(R.id.icon13),
            rootView.findViewById(R.id.icon14),
            rootView.findViewById(R.id.icon15),
            rootView.findViewById(R.id.icon16),
            rootView.findViewById(R.id.icon17),
            rootView.findViewById(R.id.icon18),
            rootView.findViewById(R.id.icon19),
            rootView.findViewById(R.id.icon20),
            rootView.findViewById(R.id.icon21),
            rootView.findViewById(R.id.icon22),
            rootView.findViewById(R.id.icon23),
            rootView.findViewById(R.id.icon24),
            rootView.findViewById(R.id.icon25),
            rootView.findViewById(R.id.icon26),
            rootView.findViewById(R.id.icon27),
            rootView.findViewById(R.id.icon28),

            )
        iconViews.forEachIndexed { index, imageView ->
            imageView.setOnClickListener {
                selectedIconResId = getIconResourceByIndex(index)
                sendIconBack()
            }
        }
        // Inflate the layout for this fragment
        return rootView
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.showNavigation(false)

        val backButton = view.findViewById<ImageView>(R.id.backbutton_transaction)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
    private fun getIconResourceByIndex(index: Int): Int {
        val iconImageViews = listOf(
            R.drawable.category_choose_icon,
            R.drawable.category_choose_icon2,
            R.drawable.category_choose_icon3,
            R.drawable.category_choose_icon4,
            R.drawable.category_choose_icon5,
            R.drawable.category_choose_icon6,
            R.drawable.category_choose_icon7,
            R.drawable.category_choose_icon8,
            R.drawable.category_choose_icon9,
            R.drawable.category_choose_icon1_0,
            R.drawable.category_choose_icon1_1,
            R.drawable.category_choose_icon1_2,
            R.drawable.category_choose_icon1_3,
            R.drawable.category_choose_icon1_4,
            R.drawable.category_choose_icon1_5,
            R.drawable.category_choose_icon1_6,
            R.drawable.category_choose_icon1_7,
            R.drawable.category_choose_icon1_8,
            R.drawable.category_choose_icon1_9,
            R.drawable.category_choose_icon2_0,
            R.drawable.category_choose_icon2_1,
            R.drawable.category_choose_icon2_2,
            R.drawable.category_choose_icon2_3,
            R.drawable.category_choose_icon2_4,
            R.drawable.category_choose_icon2_5,
            R.drawable.category_choose_icon2_6,
            R.drawable.category_choose_icon2_7,
            R.drawable.category_choose_icon2_8
        )

        return iconImageViews[index]
    }

    private fun sendIconBack() {
        parentFragmentManager.setFragmentResult(
            "iconRequestKey", // Change this if needed
            bundleOf("selectedIcon" to selectedIconResId) // Key should match what the receiver listens for
        )
        parentFragmentManager.popBackStack()
    }
}