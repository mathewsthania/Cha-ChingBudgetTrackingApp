package com.example.chaching2.fragments.transactions

import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import com.example.chaching2.R
import com.google.android.material.textfield.TextInputEditText
import androidx.fragment.app.activityViewModels
import com.example.chaching2.data.viewmodel.SharedCategoryViewModel

private var selectedIconRes:Int = R.drawable.category_choose_icon1_8

class AddNewCategoryFragment : Fragment() {

    private val viewModel: SharedCategoryViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentFragmentManager.setFragmentResultListener("icon_selected_result", this) { _, bundle ->
            val iconResId = bundle.getInt("iconResId")
            // Do something with it, like show it in an ImageView
            view?.findViewById<ImageView>(R.id.iconPlaceHolder)?.setImageResource(iconResId)
            selectedIconRes = iconResId
        }
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_new_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Back Button OnClick Listener
        val backButton = view.findViewById<ImageView>(R.id.backbutton)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        //Choose Icon OnClick Listener
        val chooseIcon = view?.findViewById<androidx.cardview.widget.CardView>(R.id.choose_icon)
        chooseIcon?.setOnClickListener {
            val openIcons = parentFragmentManager.beginTransaction()
            openIcons.replace(R.id.fragment_container, SelectIconFragment())
            openIcons.addToBackStack(null)
            openIcons.commit()
        }
        //Save Button OnClick Listener -- Includes listener for saving category name
        val saveButton = view?.findViewById<Button>(R.id.save_button1)
        saveButton?.setOnClickListener {
            val name = view.findViewById<TextInputEditText>(R.id.catNameInput)?.text.toString()
            val result = Bundle().apply {
                putString("category_name", name)
                putInt("category_icon", selectedIconRes)
            }
            parentFragmentManager.setFragmentResult("new_category_result", result)

            parentFragmentManager.popBackStack()
        }
    }
}