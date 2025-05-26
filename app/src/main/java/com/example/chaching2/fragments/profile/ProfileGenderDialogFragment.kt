package com.example.chaching2.fragments.profile

import android.graphics.Typeface
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [select_category_fragment.newInstance] factory method to
 * create an instance of this fragment.
 */

class ProfileGenderDialogFragment : DialogFragment(){
    var onGenderSelected: ((String) -> Unit)? = null

    private lateinit var femaleContainer: LinearLayout
    private lateinit var otherContainer: LinearLayout
    private lateinit var maleContainer: LinearLayout
    private lateinit var femaleText: TextView
    private lateinit var maleText: TextView
    private lateinit var otherText: TextView


    enum class Gender {
        MALE, FEMALE, OTHER
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // (No need to retrieve arguments for now)
    }
    // making the pop up transparent and so that it displays like a popup
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile_gender_dialog, container, false)

        femaleContainer = view.findViewById(R.id.femaleContainer)
        maleContainer = view.findViewById(R.id.maleContainer)
        otherContainer = view.findViewById(R.id.otherContainer)
        femaleText = view.findViewById(R.id.selectFromGallery)
        maleText = view.findViewById(R.id.icon)
        otherText = view.findViewById(R.id.other)

        femaleContainer.setOnClickListener {
            selectGender(Gender.FEMALE)
            dismiss()
        }

        maleContainer.setOnClickListener {
            selectGender(Gender.MALE)
            dismiss()
        }

        otherContainer.setOnClickListener {
            selectGender(Gender.OTHER)
            dismiss()
        }

        return view
    }

    private fun selectGender(gender: Gender) {
        when (gender) {
            Gender.MALE -> {
                maleContainer.setBackgroundResource(R.color.app_blue)
                maleText.setTypeface(null, Typeface.BOLD)

                femaleContainer.setBackgroundResource(android.R.color.transparent)
                femaleText.setTypeface(null, Typeface.NORMAL)

                otherContainer.setBackgroundResource(android.R.color.transparent)
                otherText.setTypeface(null, Typeface.NORMAL)

                onGenderSelected?.invoke("Male")
            }
            Gender.FEMALE -> {
                femaleContainer.setBackgroundResource(R.color.app_blue)
                femaleText.setTypeface(null, Typeface.BOLD)

                maleContainer.setBackgroundResource(android.R.color.transparent)
                maleText.setTypeface(null, Typeface.NORMAL)

                otherContainer.setBackgroundResource(android.R.color.transparent)
                otherText.setTypeface(null, Typeface.NORMAL)

                onGenderSelected?.invoke("Female")
            }
            Gender.OTHER -> {
                otherContainer.setBackgroundResource(R.color.app_blue)
                otherText.setTypeface(null, Typeface.BOLD)

                femaleContainer.setBackgroundResource(android.R.color.transparent)
                femaleText.setTypeface(null, Typeface.NORMAL)

                maleContainer.setBackgroundResource(android.R.color.transparent)
                maleText.setTypeface(null, Typeface.NORMAL)

                onGenderSelected?.invoke("Other")
            }
        }
    }



    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ProfileGenderDialogFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ProfileGenderDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}