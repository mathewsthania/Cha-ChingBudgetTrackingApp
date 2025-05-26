package com.example.chaching2.fragments.profile

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R

class ProfileImageDialogFragment : DialogFragment() {
    private var galleryLauncher: ActivityResultLauncher<Intent>? = null
    private lateinit var galleryContainer: View
    private lateinit var iconContainer: View
    private lateinit var galleryText: TextView
    private lateinit var iconText: TextView
    private lateinit var exitButton: LinearLayout
    fun setGalleryLauncher(launcher: ActivityResultLauncher<Intent>) {
        this.galleryLauncher = launcher
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.fragment_profile_image_dialog, null)

        galleryContainer = view.findViewById(R.id.galleryContainer)
        iconContainer = view.findViewById(R.id.iconContainer)
        galleryText = view.findViewById(R.id.selectFromGallery)
        iconText = view.findViewById(R.id.icon)
        exitButton = view.findViewById<LinearLayout>(R.id.exitButton)

        galleryContainer.setOnClickListener {
            highlightSelection(SelectionType.GALLERY)

            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            galleryLauncher?.launch(intent)

            dismiss()
        }

        iconContainer.setOnClickListener {
            highlightSelection(SelectionType.ICON)
            openSelectIconFragment()
            dismiss()
        }

        // Handle Cancel button click
        exitButton.setOnClickListener {
            dismiss()  // Dismiss the dialog when Cancel is clicked
        }

        builder.setView(view)
        return builder.create()
    }

    private fun highlightSelection(selection: SelectionType) {
        val blue = ContextCompat.getColor(requireContext(), R.color.app_blue)
        val transparent = ContextCompat.getColor(requireContext(), android.R.color.transparent)

        when (selection) {
            SelectionType.GALLERY -> {
                galleryContainer.setBackgroundColor(blue)
                galleryText.setTypeface(null, Typeface.BOLD)

                iconContainer.setBackgroundColor(transparent)
                iconText.setTypeface(null, Typeface.NORMAL)
            }
            SelectionType.ICON -> {
                iconContainer.setBackgroundColor(blue)
                iconText.setTypeface(null, Typeface.BOLD)

                galleryContainer.setBackgroundColor(transparent)
                galleryText.setTypeface(null, Typeface.NORMAL)
            }
        }
    }
    private fun openSelectIconFragment() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ProfilePictureSelectFragment())
            .addToBackStack(null)
            .commit()
    }
    enum class SelectionType { GALLERY, ICON }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile_image_dialog, container, false)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ProfileImageDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }

        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"
    }
}