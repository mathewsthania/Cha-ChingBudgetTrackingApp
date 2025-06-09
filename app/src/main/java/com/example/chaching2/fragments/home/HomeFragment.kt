package com.example.chaching2.fragments.home

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.chaching.fragments.home.RecentCategoryAdapter
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.databinding.FragmentHomeBinding
import com.example.chaching2.fragments.authentication.SessionManager
import com.example.chaching2.fragments.transactions.AddTransactionFragment
import com.example.chaching2.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import java.util.*
import android.text.SpannableString
import android.util.Log
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.fragments.overview.CustomTypefaceSpan
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import nl.dionsegijn.konfetti.xml.KonfettiView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recentCategoryAdapter: RecentCategoryAdapter

    private lateinit var incomeAdapter: IncomeAdapter
    private lateinit var AddedIncomeList : RecyclerView

    private val incomeList = mutableListOf<Transaction>()
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var expenseList: MutableList<Transaction>
    private var userCategoryList: MutableList<Category> = mutableListOf()
    private lateinit var recently_added_loading: ImageView

    private lateinit var donutChart: PieChart

    private val db = FirebaseFirestore.getInstance()
    private val currentUserUid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        recently_added_loading = binding.recentlyAddedLoading
        val sessionManager = SessionManager(requireContext())
        val name = sessionManager.getName()
        binding.name.text = "Hi, ${name ?: "there"} 👋"

        setupButtons()
        setupRecentCategoryRecyclerView()
        setupExpenseRecyclerView()
        setupIncomeRecyclerView()

        fetchCurrentMonthExpenses()
        fetchCurrentMonthExpenses()
        fetchCurrentMonthIncome()
        fetchUserCategories()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        donutChart = binding.ExpensesDonutChart

        setupBudgetProgressBar()

        val konfettiView = view.findViewById<KonfettiView>(R.id.konfettiView)

        parentFragmentManager.setFragmentResultListener("transaction_added", viewLifecycleOwner) { _, bundle ->
            val showConfetti = bundle.getBoolean("showConfetti", false)
            if (showConfetti) {
                showConfetti(konfettiView)
            }
            fetchCurrentMonthExpenses()
        }

        binding.SeeAllExpenses.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AllExpensesFragment())
                .commit()
            (activity as? MainActivity)?.showNavigation(false)
        }
    }


    private fun setupButtons() {
        binding.searchbarButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchFragment())
                .commit()
            (activity as? MainActivity)?.showNavigation(false)
        }

        binding.addTransactionsButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddTransactionFragment())
                .commit()
        }

        binding.assistantButton.setOnClickListener {
            val assistantDialog = AssistantDialogFragment()
            assistantDialog.show(parentFragmentManager, "AssistantDialog")
        }
    }

    private fun setupRecentCategoryRecyclerView() {
        val categoriesList = listOf(
            Category("Food & Groceries", R.drawable.category_food_and_groceries),
            Category("Savings", R.drawable.category_savings_image),
            Category("Healthcare", R.drawable.category_healthcare),
            Category("Housing", R.drawable.category_housing),
            Category("Transportation", R.drawable.category_transportation),
            Category("Lifestyle", R.drawable.category_lifestyle),
            Category("Entertainment & Leisure", R.drawable.category_entertainment_and_leisure),
            Category("Income", R.drawable.category_income),
            Category("My Custom DefaultCategory", R.drawable.category_choose_icon1_2)
        )
        recentCategoryAdapter = RecentCategoryAdapter(requireContext(), categoriesList)
        binding.recentCategoryRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recentCategoryRecyclerView.adapter = recentCategoryAdapter
    }

    private fun setupExpenseRecyclerView() {
        expenseList = mutableListOf()
        expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
        binding.AddedExpensesList.layoutManager = LinearLayoutManager(requireContext())
        binding.AddedExpensesList.adapter = expenseAdapter
    }

    private fun setupIncomeRecyclerView() {
        incomeAdapter = IncomeAdapter(requireContext(), incomeList, userCategoryList)
        binding.AddedIncomeList.layoutManager = LinearLayoutManager(requireContext())
        binding.AddedIncomeList.adapter = incomeAdapter
    }

    private fun fetchCurrentMonthExpenses() {
        val uid = currentUserUid ?: return

        recently_added_loading.visibility = View.VISIBLE
        Glide.with(this).asGif().load(R.drawable.recently_added_loading).into(recently_added_loading)

        val calendar = Calendar.getInstance()

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthEnd = calendar.timeInMillis

        db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", monthStart)
            .whereLessThan("date", monthEnd)
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { querySnapshot ->
                expenseList.clear()
                for (document in querySnapshot.documents) {
                    val transaction = document.toObject(Transaction::class.java)
                    if (transaction != null && transaction.type == "Expense") {
                        expenseList.add(transaction)
                    }
                }
                expenseAdapter.notifyDataSetChanged()

                if (isAdded) {
                    updateDonutChartWithRecentExpenses()
                }

                // Hide loading gif when done
                recently_added_loading.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Log.e("HomeFragment", "Failed to fetch expenses: ${e.message}")
                recently_added_loading.visibility = View.GONE
            }
    }


    private fun updateDonutChartWithRecentExpenses() {
        if (expenseList.isEmpty()) {
            donutChart.clear()
            donutChart.invalidate()
            Toast.makeText(requireContext(), "No recent expenses to display.", Toast.LENGTH_SHORT).show()
            return
        }

        val categoryMap = mutableMapOf<String, Float>()
        for (expense in expenseList) {
            val category = expense.categoryName ?: "Other"
            val amount = expense.amount?.toFloat() ?: 0f
            if (amount > 0f) {
                categoryMap[category] = categoryMap.getOrDefault(category, 0f) + amount
            }
        }

        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()

        for ((category, total) in categoryMap) {
            entries.add(PieEntry(total, category))
            val color = defaultCategoryColors[category] ?: getRandomColor()
            colors.add(color)
        }

        if (entries.isEmpty()) {
            donutChart.clear()
            donutChart.invalidate()
            Toast.makeText(requireContext(), "No recent expenses to display.", Toast.LENGTH_SHORT).show()
            return
        }

        val typeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka_medium)
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            sliceSpace = 2f
        }

        val data = PieData(dataSet).apply {
            setValueTextSize(12f)
            setValueTextColor(Color.BLACK)
            setValueFormatter(PercentFormatter(donutChart))
            donutChart.setEntryLabelTypeface(typeface)
        }

        donutChart.apply {
            this.data = data
            setUsePercentValues(true)
            setDrawHoleEnabled(true)
            holeRadius = 50f
            setHoleColor(Color.WHITE)
            setTransparentCircleRadius(55f)
            setTransparentCircleColor(Color.WHITE)
            setTransparentCircleAlpha(110)
            setEntryLabelColor(Color.DKGRAY)
            setEntryLabelTextSize(12f)
            setEntryLabelTypeface(typeface)
            description = Description().apply { text = "" }

            val centerText = SpannableString("Recent Expenses")
            centerText.setSpan(CustomTypefaceSpan(typeface!!), 0, centerText.length, 0)
            setCenterText(centerText)
            setCenterTextSize(16f)
            setCenterTextColor(Color.LTGRAY)

            legend.isEnabled = false
            animateY(1000, Easing.EaseInOutCubic)
            invalidate()
        }
    }

    private fun fetchCurrentMonthIncome() {
        val uid = currentUserUid ?: return

        recently_added_loading.visibility = View.VISIBLE
        Glide.with(this).asGif().load(R.drawable.recently_added_loading).into(recently_added_loading)

        val calendar = Calendar.getInstance()

        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthEnd = calendar.timeInMillis

        db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", monthStart)
            .whereLessThan("date", monthEnd)
            .orderBy("date", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                incomeList.clear()
                for (document in querySnapshot.documents) {
                    val transaction = document.toObject(Transaction::class.java)
                    if (transaction != null && transaction.type == "Income") {
                        incomeList.add(transaction)
                    }
                }
                incomeAdapter.notifyDataSetChanged()

                recently_added_loading.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Log.e("HomeFragment", "Failed to fetch income: ${e.message}")
                recently_added_loading.visibility = View.GONE
            }
    }

    private fun fetchUserCategories() {
        currentUserUid?.let { uid ->
            db.collection("user_categories").document(uid).collection("categories")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (_binding == null) return@addOnSuccessListener

                    userCategoryList.clear()
                    for (document in snapshot.documents) {
                        val category = document.toObject(Category::class.java)
                        category?.let { userCategoryList.add(it) }
                    }

                    // Re-initialize adapter with updated category list
                    expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
                    binding.AddedExpensesList.adapter = expenseAdapter
                    expenseAdapter.notifyDataSetChanged()

                    fetchCurrentMonthExpenses()
                }
        }
    }

    private fun setupBudgetProgressBar() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        val calendar = Calendar.getInstance()
        val currentMonth = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()) ?: "January"
        val currentYear = calendar.get(Calendar.YEAR).toString()

        val (startDate, endDate) = getMonthDateRange(currentMonth, currentYear)

        // 1. Fetch budgets
        db.collection("monthly_budgets")
            .document(userId)
            .collection("budgets")
            .whereEqualTo("month", currentMonth)
            .whereEqualTo("year", currentYear)
            .get()
            .addOnSuccessListener { budgetSnap ->
                var minGoalTotal = 0f
                var maxGoalTotal = 0f
                for (doc in budgetSnap.documents) {
                    minGoalTotal += doc.getDouble("minAmount")?.toFloat() ?: 0f
                    maxGoalTotal += doc.getDouble("maxAmount")?.toFloat() ?: 0f
                }

                // 2. Fetch actual expenses
                db.collection("transactions")
                    .document(userId)
                    .collection("user_transactions")
                    .whereEqualTo("type", "Expense")
                    .whereGreaterThanOrEqualTo("date", startDate.time)
                    .whereLessThanOrEqualTo("date", endDate.time)
                    .get()
                    .addOnSuccessListener { transactionSnap ->
                        var totalExpenses = 0f
                        for (doc in transactionSnap.documents) {
                            totalExpenses += doc.getDouble("amount")?.toFloat() ?: 0f
                        }

                        // 3. Calculate progress percentage
                        val maxRange = maxGoalTotal - minGoalTotal
                        val progressPercent = if (maxGoalTotal > 0f) {
                            (totalExpenses / maxGoalTotal).coerceIn(0f, 1f)
                        } else 0f

                        val progressBar = view?.findViewById<View>(R.id.progressExpense)
                        val container = view?.findViewById<FrameLayout>(R.id.progressBarBackground)
                        val label = view?.findViewById<TextView>(R.id.tvExpenseLabel)

                        container?.post {
                            val fullWidth = container.width
                            val barWidth = (progressPercent * fullWidth).toInt().coerceAtLeast(4)

                            Log.d("ProgressBarDebug", "Spent=$totalExpenses Max=$maxGoalTotal Percent=$progressPercent Width=$barWidth")

                            val anim = ValueAnimator.ofInt(0, barWidth)
                            anim.duration = 600
                            anim.addUpdateListener { valueAnimator ->
                                val newWidth = valueAnimator.animatedValue as Int
                                progressBar?.layoutParams = progressBar?.layoutParams?.apply {
                                    width = newWidth
                                }
                                progressBar?.requestLayout()
                            }
                            anim.start()

                            label?.text = "R %.2f".format(totalExpenses)
                        }

                        // Update text (optional)
                        view?.findViewById<TextView>(R.id.tvExpenseLabel)?.text = "R %.2f".format(totalExpenses)
                    }
            }
    }

    private fun getMonthDateRange(monthName: String, year: String): Pair<Date, Date> {
        val calendar = Calendar.getInstance()
        val monthIndex = SimpleDateFormat("MMMM", Locale.ENGLISH).parse(monthName)?.let {
            Calendar.getInstance().apply { time = it }.get(Calendar.MONTH)
        } ?: 0

        calendar.set(Calendar.YEAR, year.toInt())
        calendar.set(Calendar.MONTH, monthIndex)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.time

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = calendar.time

        return start to end
    }

    private fun showConfetti(konfettiView: KonfettiView) {
        konfettiView.start(
            listOf(
                Party(
                    emitter = Emitter(duration = 2, TimeUnit.SECONDS).max(300),
                    position = Position.Relative(0.5, 0.0), // Top center
                    spread = 360,
                    speed = 20f, // Single float value instead of range
                    angle = 270, // Downward
                    shapes = listOf(Shape.Circle, Shape.Square),
                    colors = listOf(
                        Color.YELLOW,
                        Color.MAGENTA,
                        Color.CYAN,
                        Color.GREEN
                    )
                )
            )
        )
    }

    val defaultCategoryColors = mapOf(
        "Food & Groceries" to Color.parseColor("#FFCBE5"),
        "Housing" to Color.parseColor("#FFB149"),
        "Lifestyle" to Color.parseColor("#F6FF4E"),
        "Healthcare" to Color.parseColor("#9CED9C"),
        "Transportion" to Color.parseColor("#798BED"),
        "Entertainment" to Color.parseColor("#FF6455"),
        "Party" to Color.parseColor("#C4E3FF")
    )

    private fun getRandomColor(): Int {
        val rnd = java.util.Random()
        return Color.rgb(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}