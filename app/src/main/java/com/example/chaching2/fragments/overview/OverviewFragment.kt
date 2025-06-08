package com.example.chaching2.fragments.overview

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.util.Log
import android.view.View
import android.widget.NumberPicker
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import com.example.chaching2.databinding.FragmentOverviewBinding
import androidx.core.content.res.ResourcesCompat

// adding in imports for graphs and charts
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.components.Legend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Random

class OverviewFragment : Fragment(R.layout.fragment_overview) {

    // CHARTS
    private lateinit var donutChart: PieChart
    private lateinit var doubleBarChart1: CombinedChart
    private lateinit var doubleBarChart2: BarChart
    private var selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH)
    private var selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR)

    private var _binding: FragmentOverviewBinding? = null
    private val binding get() = _binding!!

    private var isCustomDateRange = false
    private var customStartDate: Date? = null
    private var customEndDate: Date? = null

    private var startDate: Calendar = Calendar.getInstance()
    private var endDate: Calendar = Calendar.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentOverviewBinding.bind(view)

        binding.btnSelectPeriod.setOnClickListener {
            val options = arrayOf("Select Month", "Select Period")
            AlertDialog.Builder(requireContext())
                .setTitle("Choose Filter Type")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> showMonthPickerDialog()
                        1 -> showDateRangePickerDialog()
                    }
                }
                .show()
        }

        val now = Calendar.getInstance()
        val currentMonth = now.get(Calendar.MONTH)
        val currentYear = now.get(Calendar.YEAR)


        updateDonutChartForMonth(currentMonth, currentYear)

        val monthName = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )[currentMonth]

        binding.btnSelectPeriod.text = "$monthName $currentYear"

        showOverCharts(view)
    }

    private fun showOverCharts(view: View) {
        donutChart = view.findViewById(R.id.donutChart)
        doubleBarChart1 = view.findViewById(R.id.doubleBarChart1)
        doubleBarChart2 = view.findViewById(R.id.doubleBarChart2)

        val monthNames = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        val selectedMonthName = monthNames[selectedMonth]

        if (!isCustomDateRange) {
            // Apply filter using selected month
            updateDonutChartForMonth(selectedMonth, selectedYear)
            updateUserProgressionChartForMonth(selectedMonthName, selectedYear.toString())
            updateDoubleBarChart2ForMonth(selectedMonth, selectedYear)
        } else {
            // Apply filter using custom period (already stored in startDate and endDate)
            updateDonutChartForPeriod(startDate.time, endDate.time)
            updateUserProgressionChartForPeriod(startDate.time, endDate.time)
            updateDoubleBarChart2ForPeriod(startDate.time, endDate.time)
        }
    }

    private fun updateDonutChartForMonth(month: Int, year: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.time

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfMonth = calendar.time

        val typeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka_medium)
        val startMillis = startOfMonth.time
        val endMillis = endOfMonth.time

        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereEqualTo("type", "Expense")
            .whereGreaterThanOrEqualTo("date", startMillis)
            .whereLessThanOrEqualTo("date", endMillis)
            .get()
            .addOnSuccessListener { snapshot ->
                val categoryTotals = mutableMapOf<String, Float>()

                for (doc in snapshot.documents) {
                    val category = doc.getString("categoryName") ?: continue
                    val amount = doc.getDouble("amount")?.toFloat() ?: continue
                    categoryTotals[category] = categoryTotals.getOrDefault(category, 0f) + amount
                }

                val entries = ArrayList<PieEntry>()
                val colors = ArrayList<Int>()

                for ((category, amount) in categoryTotals) {
                    entries.add(PieEntry(amount, category))

                    // Specific color for default categories, random for others
                    val color = defaultCategoryColors[category] ?: getRandomColour()
                    colors.add(color)
                }

                if (entries.isEmpty()) {
                    Toast.makeText(requireContext(), "No expenses for this month", Toast.LENGTH_SHORT).show()
                    donutChart.clear()
                    donutChart.invalidate()
                    return@addOnSuccessListener
                }

                val dataSet = PieDataSet(entries, "").apply {
                    this.colors = colors
                    sliceSpace = 2f
                }

                val data = PieData(dataSet).apply {
                    setValueTextSize(12f)
                    setValueTextColor(Color.BLACK)
                    donutChart.setEntryLabelTypeface(typeface)
                    setValueFormatter(PercentFormatter(donutChart))
                }

                donutChart.apply {
                    this.data = data
                    setUsePercentValues(true)
                    setDrawHoleEnabled(true)
                    holeRadius = 50f
                    setHoleColor(Color.WHITE)

                    // Glossy effect
                    setTransparentCircleRadius(55f)
                    setTransparentCircleColor(Color.WHITE)
                    setTransparentCircleAlpha(110)

                    setEntryLabelColor(Color.DKGRAY)
                    setEntryLabelTextSize(12f)
                    setEntryLabelTypeface(typeface)
                    description = Description().apply { text = "" }

                    val centerText = SpannableString("Expenses")
                    centerText.setSpan(CustomTypefaceSpan(typeface!!), 0, centerText.length, 0)

                    donutChart.centerText = centerText
                    donutChart.setCenterTextSize(16f)
                    donutChart.setCenterTextColor(Color.LTGRAY)

                    legend.isEnabled = false
                    animateY(1000, Easing.EaseInOutCubic)
                    invalidate()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load donut chart", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateDonutChartForPeriod(startDate: Date, endDate: Date) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        val typeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka_medium)
        val startMillis = startDate.time
        val endMillis = endDate.time

        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereEqualTo("type", "Expense")
            .whereGreaterThanOrEqualTo("date", startMillis)
            .whereLessThanOrEqualTo("date", endMillis)
            .get()
            .addOnSuccessListener { snapshot ->
                val categoryTotals = mutableMapOf<String, Float>()

                for (doc in snapshot.documents) {
                    val category = doc.getString("categoryName") ?: continue
                    val amount = doc.getDouble("amount")?.toFloat() ?: continue
                    categoryTotals[category] = categoryTotals.getOrDefault(category, 0f) + amount
                }

                val entries = ArrayList<PieEntry>()
                val colors = ArrayList<Int>()

                for ((category, amount) in categoryTotals) {
                    entries.add(PieEntry(amount, category))
                    val color = defaultCategoryColors[category] ?: getRandomColour()
                    colors.add(color)
                }

                if (entries.isEmpty()) {
                    Toast.makeText(requireContext(), "No expenses for this period", Toast.LENGTH_SHORT).show()
                    donutChart.clear()
                    donutChart.invalidate()
                    return@addOnSuccessListener
                }

                val dataSet = PieDataSet(entries, "").apply {
                    this.colors = colors
                    sliceSpace = 2f
                }

                val data = PieData(dataSet).apply {
                    setValueTextSize(12f)
                    setValueTextColor(Color.BLACK)
                    donutChart.setEntryLabelTypeface(typeface)
                    setValueFormatter(PercentFormatter(donutChart))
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

                    val centerText = SpannableString("Expenses")
                    centerText.setSpan(CustomTypefaceSpan(typeface!!), 0, centerText.length, 0)

                    donutChart.centerText = centerText
                    donutChart.setCenterTextSize(16f)
                    donutChart.setCenterTextColor(Color.LTGRAY)

                    legend.isEnabled = false
                    animateY(1000, Easing.EaseInOutCubic)
                    invalidate()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load donut chart", Toast.LENGTH_SHORT).show()
            }
    }


    private fun updateUserProgressionChartForPeriod(start: Date, end: Date) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        val typeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka_medium)

        // Derive month and year strings
        val cal = Calendar.getInstance()
        cal.time = start
        val monthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(cal.time)
        val yearString = cal.get(Calendar.YEAR).toString()

        // Set chart fonts
        doubleBarChart1.xAxis.typeface = typeface
        doubleBarChart1.axisLeft.typeface = typeface
        doubleBarChart1.axisRight.typeface = typeface
        doubleBarChart1.legend.typeface = typeface

        // 1. Fetch actual expenses
        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereEqualTo("type", "Expense")
            .whereGreaterThanOrEqualTo("date", start.time)
            .whereLessThanOrEqualTo("date", end.time)
            .get()
            .addOnSuccessListener { snapshot ->
                val actualMap = mutableMapOf<String, Float>()
                for (doc in snapshot.documents) {
                    val category = doc.getString("categoryName") ?: continue
                    val amount = doc.getDouble("amount")?.toFloat() ?: continue
                    actualMap[category] = actualMap.getOrDefault(category, 0f) + amount
                }

                // 2. Fetch budget data for same month/year
                db.collection("monthly_budgets")
                    .document(userId)
                    .collection("budgets")
                    .whereEqualTo("month", monthName)
                    .whereEqualTo("year", yearString)
                    .get()
                    .addOnSuccessListener { budgetSnap ->
                        val maxGoalMap = mutableMapOf<String, Float>()
                        val minGoalMap = mutableMapOf<String, Float>()
                        var totalMaxAmount = 0f
                        var totalMinAmount = 0f

                        for (doc in budgetSnap.documents) {
                            val category = doc.getString("categoryName") ?: continue
                            val maxAmount = doc.getDouble("maxAmount")?.toFloat() ?: 0f
                            val minAmount = doc.getDouble("minAmount")?.toFloat() ?: 0f

                            maxGoalMap[category] = maxAmount
                            minGoalMap[category] = minAmount
                            totalMaxAmount += maxAmount
                            totalMinAmount += minAmount
                        }

                        val allCategories = (actualMap.keys + maxGoalMap.keys + minGoalMap.keys).toSet().toList()

                        val actualEntries = allCategories.mapIndexed { i, cat ->
                            BarEntry(i.toFloat(), actualMap.getOrDefault(cat, 0f))
                        }

                        val maxGoalEntries = listOf(Entry(-0.5f, totalMaxAmount)) + allCategories.indices.map { i ->
                            Entry(i.toFloat(), totalMaxAmount)
                        }
                        val minGoalEntries = listOf(Entry(-0.5f, totalMinAmount)) + allCategories.indices.map { i ->
                            Entry(i.toFloat(), totalMinAmount)
                        }

                        val actualDataSet = BarDataSet(actualEntries, "Actual Spending").apply {
                            color = Color.parseColor("#FF78BB")
                            valueTypeface = typeface
                        }

                        val maxGoalDataSet = LineDataSet(maxGoalEntries, "Total Max Budget Goal").apply {
                            color = Color.parseColor("#00C853")
                            setDrawCircles(false)
                            valueTypeface = typeface
                            lineWidth = 2f
                            mode = LineDataSet.Mode.HORIZONTAL_BEZIER
                        }

                        val minGoalDataSet = LineDataSet(minGoalEntries, "Total Min Budget Goal").apply {
                            color = Color.parseColor("#87CEFA")
                            setDrawCircles(false)
                            valueTypeface = typeface
                            lineWidth = 2f
                            mode = LineDataSet.Mode.HORIZONTAL_BEZIER
                        }

                        val barData = BarData(actualDataSet).apply { barWidth = 0.5f }
                        val lineData = LineData(maxGoalDataSet, minGoalDataSet)

                        val combinedData = CombinedData().apply {
                            setData(barData)
                            setData(lineData)
                        }

                        doubleBarChart1.apply {
                            data = combinedData

                            xAxis.apply {
                                valueFormatter = IndexAxisValueFormatter(allCategories)
                                position = XAxis.XAxisPosition.BOTTOM
                                granularity = 1f
                                setDrawGridLines(false)
                                labelRotationAngle = -45f
                            }

                            axisLeft.axisMinimum = 0f
                            axisLeft.axisMaximum = maxOf(
                                actualMap.values.maxOrNull() ?: 0f,
                                totalMaxAmount,
                                totalMinAmount
                            ) * 1.1f

                            axisRight.isEnabled = false
                            description.isEnabled = false
                            extraBottomOffset = 60f

                            legend.apply {
                                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                                orientation = Legend.LegendOrientation.HORIZONTAL
                                setDrawInside(false)
                                yOffset = 10f
                            }

                            xAxis.axisMinimum = -0.5f
                            xAxis.axisMaximum = allCategories.size - 0.5f
                            invalidate()
                        }
                    }
            }
    }

    // Helper to get start/end date of the selected month
    private fun getMonthDateRange(monthName: String, yearString: String): Pair<Date, Date> {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val date = sdf.parse("$monthName $yearString") ?: Date()

        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startDate = calendar.time

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val endDate = calendar.time

        return startDate to endDate
    }

    private fun updateDoubleBarChart2ForPeriod(start: Date, end: Date) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        var typeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka_medium)

        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", start.time)
            .whereLessThanOrEqualTo("date", end.time)
            .get()
            .addOnSuccessListener { snapshot ->
                var incomeTotal = 0f
                var expenseTotal = 0f

                for (doc in snapshot.documents) {
                    val type = doc.getString("type") ?: continue
                    val amount = doc.getDouble("amount")?.toFloat() ?: continue
                    if (type == "Income") incomeTotal += amount
                    else if (type == "Expense") expenseTotal += amount
                }

                val entries = listOf(
                    BarEntry(0f, incomeTotal),
                    BarEntry(1f, expenseTotal)
                )

                val dataSet = BarDataSet(entries, "").apply {
                    setColors(Color.parseColor("#9CED9C"), Color.parseColor("#D62515"))
                    valueTypeface = typeface
                    setDrawValues(true)
                }

                val incomeEntry = BarEntry(0f, incomeTotal)
                val expenseEntry = BarEntry(1f, expenseTotal)

                val incomeDataSet = BarDataSet(listOf(incomeEntry), "Income").apply {
                    color = Color.parseColor("#9CED9C")
                    valueTypeface = typeface
                }

                val expenseDataSet = BarDataSet(listOf(expenseEntry), "Expense").apply {
                    color = Color.parseColor("#D62515")
                    valueTypeface = typeface
                }

                val barData = BarData(incomeDataSet, expenseDataSet).apply {
                    barWidth = 0.4f
                }

                doubleBarChart2.apply {
                    data = barData

                    xAxis.apply {
                        valueFormatter = IndexAxisValueFormatter(listOf("Income", "Expense"))
                        position = XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        setDrawGridLines(false)
                        textSize = 12f
                        typeface = typeface
                        axisMinimum = -0.5f
                        axisMaximum = 1.5f
                    }

                    axisLeft.apply {
                        axisMinimum = 0f
                        typeface = typeface
                    }

                    axisRight.isEnabled = false
                    description.isEnabled = false
                    extraBottomOffset = 30f

                    legend.apply {
                        typeface = typeface
                        verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                        horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                        orientation = Legend.LegendOrientation.HORIZONTAL
                        setDrawInside(false)
                        yOffset = 10f
                    }

                    invalidate()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load income/expense data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showMonthPickerDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year_picker, null)
        val monthPicker = dialogView.findViewById<NumberPicker>(R.id.monthPicker)
        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.yearPicker)

        monthPicker.minValue = 0
        monthPicker.maxValue = 11
        monthPicker.displayedValues = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR)
        val currentMonth = now.get(Calendar.MONTH)

        monthPicker.value = currentMonth
        yearPicker.value = currentYear

        yearPicker.minValue = currentYear - 5
        yearPicker.maxValue = currentYear + 5

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setTitle("Select Month and Year")
            .setPositiveButton("OK") { _, _ ->
                val selectedMonth = monthPicker.value
                val selectedYear = yearPicker.value

                this.selectedMonth = selectedMonth
                this.selectedYear = selectedYear
                isCustomDateRange = false // <-- Important to switch mode

                val monthName = monthPicker.displayedValues[selectedMonth]

                updateDonutChartForMonth(selectedMonth, selectedYear)
                updateUserProgressionChartForMonth(monthName, selectedYear.toString())
                updateDoubleBarChart2ForMonth(selectedMonth, selectedYear)

                binding.btnSelectPeriod.text = "$monthName $selectedYear"
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun updateDateRangeButtonText() {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val text = "${sdf.format(startDate.time)} - ${sdf.format(endDate.time)}"
        binding.btnSelectPeriod.text = text
    }

    private fun showDateRangePickerDialog() {
        val context = requireContext()

        DatePickerDialog(context, { _, year, month, dayOfMonth ->
            // User picked start date
            startDate.set(year, month, dayOfMonth, 0, 0, 0)
            startDate.set(Calendar.MILLISECOND, 0)

            // Now open end date picker
            DatePickerDialog(context, { _, y2, m2, d2 ->
                endDate.set(y2, m2, d2, 23, 59, 59)
                endDate.set(Calendar.MILLISECOND, 999)

                // Validate dates: if end < start, reset end to start
                if (endDate.before(startDate)) {
                    endDate.time = startDate.time
                }

                updateDonutChartForPeriod(startDate.time, endDate.time)
                updateUserProgressionChartForPeriod(startDate.time, endDate.time)
                updateDoubleBarChart2ForPeriod(startDate.time, endDate.time)
                updateDateRangeButtonText()

            }, endDate.get(Calendar.YEAR), endDate.get(Calendar.MONTH), endDate.get(Calendar.DAY_OF_MONTH)).show()

        }, startDate.get(Calendar.YEAR), startDate.get(Calendar.MONTH), startDate.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun updateDoubleBarChart2ForMonth(month: Int, year: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.time

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = calendar.time

        updateDoubleBarChart2ForPeriod(start, end)
    }


    private fun updateUserProgressionChartForMonth(monthName: String, yearString: String) {
        val (startDate, endDate) = getMonthDateRange(monthName, yearString)
        updateUserProgressionChartForPeriod(startDate, endDate)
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

    fun getRandomColour(): Int {
        val rnd = Random()
        return Color.rgb(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}