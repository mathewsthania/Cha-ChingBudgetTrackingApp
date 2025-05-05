package com.example.chaching2.fragments.transactions

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.model.Transaction
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class AddTransactionFragment : Fragment(), AttachFileDialogFragment.attachFileListener {

    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var textViewFileName: TextView
    private lateinit var cameraImageUri: Uri
    private var transactionType: String = "Expense"
    private lateinit var db: AppDatabase

    private var categoryIconResId: Int? = null

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                val fileName = getFileNameFromUri(requireContext(), uri)
                textViewFileName.text = fileName
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            val fileName = getFileNameFromUri(requireContext(), cameraImageUri)
            textViewFileName.text = fileName
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.showNavigation(false)
    }

    override fun onStop() {
        super.onStop()
        (activity as? MainActivity)?.showNavigation(true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let {
                    val fileName = getFileNameFromUri(requireContext(), it)
                    view?.findViewById<TextView>(R.id.fileName)?.text = fileName
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_add_transaction, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        (activity as? MainActivity)?.showNavigation(false)
        db = AppDatabase.getDatabase(requireContext())

        val backButton = view.findViewById<ImageView>(R.id.backbutton_transaction)
        val chooseDate = view.findViewById<ImageButton>(R.id.calendar_icon)

        val dateChosen = view.findViewById<TextView>(R.id.date)
        dateChosen.text = formatTimestampToDate(System.currentTimeMillis())

        val incomeButton = view.findViewById<Button>(R.id.income_button)
        val expenseButton = view.findViewById<Button>(R.id.expense_button)
        val categoryChosen = view.findViewById<TextView>(R.id.select_category)
        val chooseCategory = view.findViewById<ImageButton>(R.id.dropdown_menu_icon)
        val amount = view.findViewById<TextInputEditText>(R.id.amountInput)
        val transNote = view.findViewById<TextInputEditText>(R.id.note)

        val time = view.findViewById<TextView>(R.id.time)
        time.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)

        val addButton = view.findViewById<Button>(R.id.add_button)
        textViewFileName = view.findViewById(R.id.attach_image_receipt)


        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab("home")
            }
        }

        chooseDate.setOnClickListener {
            val calendarDialog = AddTransactionCalendarDialogFragment.newInstance("param1", "param2") { selectedDate ->
                dateChosen.text = selectedDate
            }
            calendarDialog.show(parentFragmentManager, "CalendarDialog")
        }

        textViewFileName.setOnClickListener {
            AttachFileDialogFragment(this).show(parentFragmentManager, "AttachFileDialogFragment")
        }

        incomeButton.setOnClickListener {
            transactionType = "Income"
            incomeButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.bluebackgroundcolour))
            incomeButton.setTextColor(resources.getColor(R.color.bluebuttontextcolor))
            expenseButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.greybuttoncolor))
            expenseButton.setTextColor(resources.getColor(R.color.greybuttontextcolor))
        }

        expenseButton.setOnClickListener {
            transactionType = "Expense"
            expenseButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.bluebackgroundcolour))
            expenseButton.setTextColor(resources.getColor(R.color.bluebuttontextcolor))
            incomeButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.greybuttoncolor))
            incomeButton.setTextColor(resources.getColor(R.color.greybuttontextcolor))
        }

        chooseCategory.setOnClickListener {
            val fragment = SelectCategoryFragment()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        parentFragmentManager.setFragmentResultListener("category_chosen", viewLifecycleOwner) { _, bundle ->
            val category = bundle.getString("category")
            val iconResId = bundle.getInt("iconResId", -1)
            categoryChosen.text = category
            categoryIconResId = if (iconResId != -1) iconResId else null
        }

        addButton.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val userId = sharedPref.getLong("userId", -1)

            if (userId == -1L) {
                Toast.makeText(requireContext(), "No user logged in!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rawDate = dateChosen.text.toString()
            val dateInMillis = try {
                val parsed = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).parse(rawDate)
                parsed?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }

            val transaction = Transaction(
                userId = userId,
                amount = amount.text.toString().toDoubleOrNull() ?: 0.0,
                date = dateInMillis, // Save as timestamp
                time = time.text.toString(),
                type = transactionType,
                receiptImage = textViewFileName.text.toString(),
                categoryName = categoryChosen.text.toString(),
                categoryIcon = categoryIconResId,
                note = transNote.text.toString()
            )

            lifecycleScope.launch {
                db.transactionDAO().insertTransaction(transaction)
                Toast.makeText(requireContext(), "Transaction Saved!", Toast.LENGTH_SHORT).show()
                goToHome()
            }
        }
    }

    override fun onPickFromGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
        pickFileLauncher.launch(intent)
    }

    override fun onTakePicture() {
        val imageFile = createImageFile()
        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            imageFile
        )
        takePictureLauncher.launch(cameraImageUri)
    }

    override fun onPickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*" }
        pickFileLauncher.launch(intent)
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    result = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1) result = result?.substring(cut!! + 1)
        }
        return result ?: "Unknown file"
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Calendar.getInstance().time)
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(imageFileName, ".jpg", storageDir).apply {
            val sharedPref = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            sharedPref.edit().putString("LastImagePath", absolutePath).apply()
        }
    }

    private fun goToHome() {
        val activity = requireActivity() as MainActivity
        activity.setUpNavigation()
        activity.setSelectedTab("home")
    }

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chaching_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }


    private fun convertDateToTimestamp(dateString: String): Long {
        val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return format.parse(dateString)?.time ?: System.currentTimeMillis()
    }

    private fun formatTimestampToDate(timestamp: Long): String {
        val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return format.format(Date(timestamp))
    }
}