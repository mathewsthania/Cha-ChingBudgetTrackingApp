package com.example.chaching2.fragments.transactions

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R

class AttachFileDialogFragment(private val listener: attachFileListener) : DialogFragment() {
    private var galleryLauncher: ActivityResultLauncher<Intent>? = null
    private lateinit var galleryContainer: View
    private lateinit var galleryText: TextView
    private lateinit var fileNameText: TextView

    fun setGalleryLauncher(launcher: ActivityResultLauncher<Intent>) {
        this.galleryLauncher = launcher
    }

    interface attachFileListener {
        fun onPickFromGallery()
        fun onTakePicture()
        fun onPickFile()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_attach_file_dialog, container, false)

        view.findViewById<TextView>(R.id.selectFromGallery).setOnClickListener {
            listener?.onPickFromGallery()
            dismiss()
        }

        view.findViewById<TextView>(R.id.takePicture).setOnClickListener {
            listener?.onTakePicture()
            dismiss()
        }

        view.findViewById<TextView>(R.id.fileName).setOnClickListener {
            listener?.onPickFile()
            dismiss()
        }
        return view
    }

    enum class SelectionType { GALLERY }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }


}