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
import com.google.firebase.storage.FirebaseStorage
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.model.Transaction
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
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
    private var fileUri: Uri? = null

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                fileUri = uri
                val fileName = getFileNameFromUri(requireContext(), uri)
                textViewFileName.text = fileName
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            fileUri = cameraImageUri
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

        galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let {
                    fileUri = it
                    val fileName = getFileNameFromUri(requireContext(), it)
                    view?.findViewById<TextView>(R.id.fileName)?.text = fileName
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_add_transaction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())
        val backButton = view.findViewById<ImageView>(R.id.backbutton_transaction)
        val chooseDate = view.findViewById<ImageButton>(R.id.calendar_icon)
        val dateChosen = view.findViewById<TextView>(R.id.date)
        val incomeButton = view.findViewById<Button>(R.id.income_button)
        val expenseButton = view.findViewById<Button>(R.id.expense_button)
        val categoryChosen = view.findViewById<TextView>(R.id.select_category)
        val chooseCategory = view.findViewById<ImageButton>(R.id.dropdown_menu_icon)
        val amount = view.findViewById<TextInputEditText>(R.id.amountInput)
        val transNote = view.findViewById<TextInputEditText>(R.id.note)
        val time = view.findViewById<TextView>(R.id.time)
        val addButton = view.findViewById<Button>(R.id.add_button)

        textViewFileName = view.findViewById(R.id.attach_image_receipt)
        dateChosen.text = formatTimestampToDate(System.currentTimeMillis())
        time.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.HOME)
            }
        }

        chooseDate.setOnClickListener {
            AddTransactionCalendarDialogFragment.newInstance("param1", "param2") {
                dateChosen.text = it
            }.show(parentFragmentManager, "CalendarDialog")
        }

        textViewFileName.setOnClickListener {
            AttachFileDialogFragment(this).show(parentFragmentManager, "AttachFileDialogFragment")
        }

        incomeButton.setOnClickListener {
            transactionType = "Income"
            incomeButton.setStyled(true)
            expenseButton.setStyled(false)
        }

        expenseButton.setOnClickListener {
            transactionType = "Expense"
            incomeButton.setStyled(false)
            expenseButton.setStyled(true)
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
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).parse(rawDate)?.time
            } catch (e: Exception) {
                System.currentTimeMillis()
            } ?: System.currentTimeMillis()

            val baseTransaction = Transaction(
                userId = userId,
                amount = amount.text.toString().toDoubleOrNull() ?: 0.0,
                date = dateInMillis,
                time = time.text.toString(),
                type = transactionType,
                receiptImage = "",
                categoryName = categoryChosen.text.toString(),
                categoryIcon = categoryIconResId,
                note = transNote.text.toString()
            )

            if (fileUri != null) {
                val storageRef = FirebaseStorage.getInstance().reference
                    .child("receipts/${UUID.randomUUID()}")
                storageRef.putFile(fileUri!!)
                    .addOnSuccessListener {
                        storageRef.downloadUrl.addOnSuccessListener { uri ->
                            val transaction = baseTransaction.copy(receiptImage = uri.toString())
                            saveToFirebaseDatabase(transaction)
                            insertToLocalDB(transaction)
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                saveToFirebaseDatabase(baseTransaction)
                insertToLocalDB(baseTransaction)
            }
        }
    }

    private fun insertToLocalDB(transaction: Transaction) {
        lifecycleScope.launch {
            db.transactionDAO().insertTransaction(transaction)
            Toast.makeText(requireContext(), "Transaction Saved!", Toast.LENGTH_SHORT).show()
            goToHome()
        }
    }

    private fun saveToFirebaseDatabase(transaction: Transaction) {
        val ref = FirebaseDatabase.getInstance().getReference("transactions").push()
        ref.setValue(transaction)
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
            context.contentResolver.query(uri, null, null, null, null)?.use {
                if (it.moveToFirst()) {
                    result = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                }
            }
        }
        if (result == null) {
            result = uri.path?.substringAfterLast('/')
        }
        return result ?: "Unknown file"
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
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
        activity.setSelectedTab(NavBarTabs.HOME)
    }

    /*companion object {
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
    }*/


    private fun convertDateToTimestamp(dateString: String): Long {
        val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return format.parse(dateString)?.time ?: System.currentTimeMillis()
    }

    private fun formatTimestampToDate(timestamp: Long): String {
        val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return format.format(Date(timestamp))
    }

    private fun Button.setStyled(selected: Boolean) {
        val bgColor = if (selected) R.color.bluebackgroundcolour else R.color.greybuttoncolor
        val textColor = if (selected) R.color.bluebuttontextcolor else R.color.greybuttontextcolor
        backgroundTintList = ColorStateList.valueOf(resources.getColor(bgColor))
        setTextColor(resources.getColor(textColor))
    }
}