package com.example.chaching2.fragments.overview

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.chaching2.R

// adding in imports for graphs and charts
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate

class OverviewFragment : Fragment(R.layout.fragment_overview) {

    // CHARTS
    private lateinit var donutChart: PieChart
    private lateinit var doubleBarChart1: BarChart
    private lateinit var normalBarChart: BarChart
    private lateinit var doubleBarChart2: BarChart

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showOverCharts(view)
    }

    private fun showOverCharts(view: View){
        donutChart = view.findViewById(R.id.donutChart)
        doubleBarChart1 = view.findViewById(R.id.doubleBarChart1)
        normalBarChart = view.findViewById(R.id.normalBarChart)
        doubleBarChart2 = view.findViewById(R.id.doubleBarChart2)

        setupDonutChart()
        setupDoubleBarChart1()
        setupNormalBarChart()
        setupDoubleBarChart2()
    }

    private fun setupDonutChart() {
        val entries = listOf(
            PieEntry(40f, "Housing"),
            PieEntry(40f, "Food & Groceries"),
            PieEntry(20f, "Healthcare")
        )
        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#FF972B"),// Housing
            Color.parseColor("#FF78BB"), // Food and Groceries
            Color.parseColor("#5EAF5F") // Healthcare
        )

        val data = PieData(dataSet)
        donutChart.data = data
        donutChart.setUsePercentValues(true)
        donutChart.setDrawHoleEnabled(true)
        donutChart.holeRadius = 50f
        donutChart.setEntryLabelColor(Color.BLACK)
        donutChart.setEntryLabelTextSize(12f)
        donutChart.description = Description().apply { text = "" }
        donutChart.invalidate()
    }

    private fun setupDoubleBarChart1() {
        val actual = listOf(BarEntry(0f, 200f), BarEntry(1f, 150f), BarEntry(2f, 300f))
        val planned = listOf(BarEntry(0f, 180f), BarEntry(1f, 100f), BarEntry(2f, 250f))

        val dataSet1 = BarDataSet(actual, "Income").apply {
            color = Color.parseColor("#9CED9C") // green
        }
        val dataSet2 = BarDataSet(planned, "Expense").apply {
            color = Color.parseColor("#d62515") // red
        }

        val data = BarData(dataSet1, dataSet2)
        data.barWidth = 0.4f
        doubleBarChart1.data = data
        doubleBarChart1.groupBars(0f, 0.2f, 0f)
        doubleBarChart1.description.isEnabled = false
        doubleBarChart1.invalidate()
    }

    private fun setupNormalBarChart() {
        val entries = listOf(
            BarEntry(0f, 500f),
            BarEntry(1f, 400f),
            BarEntry(2f, 300f)
        )

        val labels = listOf("Income", "Expenses", "Left"  )
        val dataSet = BarDataSet(entries, "Monthly Spending").apply {
            color = Color.parseColor("#FF78BB") // pink
        }
        val data = BarData(dataSet)
        data.barWidth = 0.5f

        normalBarChart.data = data
        normalBarChart.description.isEnabled = false
        normalBarChart.invalidate()
    }

    private fun setupDoubleBarChart2() {
        val income = listOf(BarEntry(0f, 100f), BarEntry(1f, 80f), BarEntry(2f, 120f))
        val expenses = listOf(BarEntry(0f, 110f), BarEntry(1f, 90f), BarEntry(2f, 130f))

        val dataSet1 = BarDataSet(income, "Income").apply {
            color = Color.parseColor("#9CED9C") // green
        }
        val dataSet2 = BarDataSet(expenses, "Expenses").apply {
            color = Color.parseColor("#d62515") // red
        }

        val data = BarData(dataSet1, dataSet2)
        data.barWidth = 0.4f
        doubleBarChart2.data = data
        doubleBarChart2.groupBars(0f, 0.2f, 0f)
        doubleBarChart2.description.isEnabled = false
        doubleBarChart2.invalidate()
    }
}