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
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.Transaction
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import android.util.Base64
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.os.bundleOf
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.InputStream
import com.example.chaching2.fragments.home.calculateLevel


class AddTransactionFragment : Fragment(), AttachFileDialogFragment.attachFileListener {

    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var textViewFileName: TextView
    private lateinit var cameraImageUri: Uri
    private var transactionType: String = "Expense"

    private var categoryIconResId: Int? = null
    private var fileUri: Uri? = null
    private var selectedCategoryName: String? = null
    private var selectedDate: String? = null

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                fileUri = uri
                val fileName = getFileNameFromUri(requireContext(), uri)
                textViewFileName.text = fileName
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        fileUri?.let { outState.putString("fileUri", it.toString()) }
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

        if (selectedDate == null){
            selectedDate = formatTimestampToDate(System.currentTimeMillis())
        }
        dateChosen.text = selectedDate

        time.text =
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time)

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.HOME)
            }
        }

        chooseDate.setOnClickListener {
            AddTransactionCalendarDialogFragment.newInstance(selectedDate) { selected ->
                dateChosen.text = selected
                selectedDate = selected
            }.show(parentFragmentManager, "CalendarDialog")
        }

        if (savedInstanceState != null) {
            val uriString = savedInstanceState.getString("fileUri")
            fileUri = if (uriString != null) Uri.parse(uriString) else null

            // Restore UI related to fileUri
            fileUri?.let {
                val fileName = getFileNameFromUri(requireContext(), it)
                textViewFileName.text = fileName
            }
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

            val bundle = Bundle().apply {
                putString("fileUri", fileUri?.toString())
            }
            fragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        parentFragmentManager.setFragmentResultListener(
            "category_chosen",
            viewLifecycleOwner
        ) { _, bundle ->
            val category = bundle.getString("category")
            val iconResId = bundle.getInt("iconResId", -1)

            selectedCategoryName = category
            categoryIconResId = if (iconResId != -1) iconResId else null

            categoryChosen.text = category ?: "Select Category"
        }

        addButton.setOnClickListener {

            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null) {
                Toast.makeText(requireContext(), "User not logged in!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rawDate = selectedDate ?: dateChosen.text.toString()
            val amountText = amount.text.toString()

            // excpetion handling for date
            if (rawDate.isBlank()) {
                Toast.makeText(requireContext(), "Please select a date.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // exception handling for amount
            val parsedAmount = amountText.toDoubleOrNull()
            if (parsedAmount == null || parsedAmount <= 0) {
                Toast.makeText(requireContext(), "Please enter a valid amount.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            // exception handling for category
            if (selectedCategoryName.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Please select a category.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            addButton.isEnabled = false

            // If exception handling is passed
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val dateInMillis: Long = try {
                format.parse(rawDate)?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                e.printStackTrace()
                System.currentTimeMillis()
            }

            val baseTransaction = Transaction(
                userId = 0,
                uid = uid,
                amount = parsedAmount,
                date = dateInMillis,
                time = time.text.toString(),
                type = transactionType,
                receiptImage = "",
                categoryName = selectedCategoryName!!,
                categoryIcon = categoryIconResId,
                note = transNote.text.toString()
            )

            if (fileUri != null) {
                // Try to convert Uri to base64 and save with image
                try {
                    requireContext().contentResolver.openInputStream(fileUri!!)?.use { inputStream ->
                        val base64Image = uriToBase64(inputStream)
                        if (base64Image != null) {
                            val transaction = baseTransaction.copy(receiptImage = base64Image)
                            saveToFirebaseDatabase(uid, transaction)
                        } else {
                            Toast.makeText(requireContext(), "Failed to convert image.", Toast.LENGTH_SHORT).show()
                            addButton.isEnabled = true
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Selected file is invalid or missing.", Toast.LENGTH_SHORT).show()
                    addButton.isEnabled = true
                }
            } else {
                saveToFirebaseDatabase(uid, baseTransaction)
            }
        }
    }

    private fun saveToFirebaseDatabase(uid: String, transaction: Transaction) {
        val db = FirebaseFirestore.getInstance()
        val docRef = db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .document() // Auto-generates a unique ID

        docRef.set(transaction)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Transaction Saved!", Toast.LENGTH_SHORT).show()

                completeFirstTransactionChallenge(uid) {
                    checkFiveExpensesChallenge(uid) {
                        checkIncomeChallenge(uid) {
                            parentFragmentManager.setFragmentResult(
                                "transaction_added",
                                bundleOf("showConfetti" to true)
                            )
                            goToHome()
                        }
                    }
                }
            }
            .addOnFailureListener { error ->
                Toast.makeText(requireContext(), "Failed to save transaction: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }

    fun uriToBase64(inputStream: InputStream): String? {
        return try {
            val bytes = inputStream.readBytes()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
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

        val bundle = Bundle().apply {
            putBoolean("showConfetti", true)
        }
        activity.supportFragmentManager.setFragmentResult("transaction_added", bundle)

        activity.setUpNavigation()
        activity.setSelectedTab(NavBarTabs.HOME)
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

    fun completeFirstTransactionChallenge(userId: String, onComplete: () -> Unit) {
        val calendar = Calendar.getInstance()
        val yearMonth = "${calendar.get(Calendar.YEAR)}${String.format("%02d", calendar.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.first_transaction_$yearMonth"

        val rewardsRef = FirebaseFirestore.getInstance()
            .collection("users").document(userId)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { doc ->
            val data = doc.data ?: emptyMap<String, Any>()
            val alreadyDone = data[challengeKey] as? Boolean ?: false

            if (!alreadyDone) {
                val currentPoints = (data["points"] as? Long) ?: 0L
                val newPoints = currentPoints + 25
                val newLevel = calculateLevel(newPoints)

                val updates = mapOf(
                    "points" to newPoints,
                    "level" to newLevel,
                    challengeKey to true
                )

                rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                    Toast.makeText(requireContext(), "🎉 First transaction challenge complete! +25 points", Toast.LENGTH_SHORT).show()
                    onComplete()
                }
            } else {
                // Silent skip – no toast
                onComplete()
            }
        }.addOnFailureListener {
            // Also silent on failure
            onComplete()
        }
    }

    private fun checkFiveExpensesChallenge(uid: String, onComplete: () -> Unit) {
        val db = FirebaseFirestore.getInstance()

        val now = Calendar.getInstance()
        val yearMonth = "${now.get(Calendar.YEAR)}${String.format("%02d", now.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.add_5_expenses_$yearMonth"

        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .whereEqualTo("type", "Expense")
            .whereGreaterThanOrEqualTo("date", startOfMonth)
            .get()
            .addOnSuccessListener { snapshot ->
                val expenseCount = snapshot.size()
                if (expenseCount >= 5) {
                    val rewardsRef = db.collection("users").document(uid)
                        .collection("rewards").document("progress")

                    rewardsRef.get().addOnSuccessListener { doc ->
                        val data = doc.data ?: emptyMap<String, Any>()
                        val alreadyCompleted = data[challengeKey] as? Boolean ?: false

                        if (!alreadyCompleted) {
                            val currentPoints = (data["points"] as? Long) ?: 0L
                            val newPoints = currentPoints + 25
                            val newLevel = calculateLevel(newPoints)

                            val updates = mapOf(
                                "points" to newPoints,
                                "level" to newLevel,
                                challengeKey to true
                            )

                            rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                                if (isAdded) {
                                    Toast.makeText(
                                        requireContext(),
                                        "🎯 5 Expenses Challenge complete! +25 points",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                onComplete()
                            }.addOnFailureListener { onComplete() }
                        } else {
                            onComplete()
                        }
                    }.addOnFailureListener { onComplete() }
                } else {
                    onComplete()
                }
            }.addOnFailureListener { onComplete() }
    }

    private fun checkIncomeChallenge(uid: String, onComplete: () -> Unit) {
        val db = FirebaseFirestore.getInstance()

        val now = Calendar.getInstance()
        val yearMonth = "${now.get(Calendar.YEAR)}${String.format("%02d", now.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.add_income_$yearMonth"

        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .whereEqualTo("type", "Income")
            .whereGreaterThanOrEqualTo("date", startOfMonth)
            .get()
            .addOnSuccessListener { snapshot ->
                val hasIncome = snapshot.size() > 0
                if (hasIncome) {
                    val rewardsRef = db.collection("users").document(uid)
                        .collection("rewards").document("progress")

                    rewardsRef.get().addOnSuccessListener { doc ->
                        val data = doc.data ?: emptyMap<String, Any>()
                        val alreadyCompleted = data[challengeKey] as? Boolean ?: false

                        if (!alreadyCompleted) {
                            val currentPoints = (data["points"] as? Long) ?: 0L
                            val newPoints = currentPoints + 25
                            val newLevel = calculateLevel(newPoints)

                            val updates = mapOf(
                                "points" to newPoints,
                                "level" to newLevel,
                                challengeKey to true
                            )

                            rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                                if (isAdded) {
                                    Toast.makeText(
                                        requireContext(),
                                        "💸 Income challenge complete! +25 points",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                onComplete()
                            }
                        } else {
                            onComplete()
                        }
                    }.addOnFailureListener { onComplete() }
                } else {
                    onComplete()
                }
            }
            .addOnFailureListener { onComplete() }
    }
}