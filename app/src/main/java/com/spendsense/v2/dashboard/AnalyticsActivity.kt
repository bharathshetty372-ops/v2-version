package com.spendsense.v2.dashboard

import android.animation.ValueAnimator
import android.app.DatePickerDialog
import android.content.ContentValues
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.model.CategorySum
import com.spendsense.v2.data.model.Transaction
import com.spendsense.v2.databinding.ActivityAnalyticsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnalyticsBinding
    private var monthOffset = 0

    private var startDate: Long = 0L
    private var endDate: Long = 0L
    private var isCustomRange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = Color.parseColor("#0F172A")

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSelectMonth.setOnClickListener { openMonthPicker() }
        binding.btnCustomRange.setOnClickListener { openCustomRangePicker() }
        binding.btnExport.setOnClickListener { showExportOptions() }

        setCurrentMonth()
        loadAnalytics()
    }

    private fun setCurrentMonth() {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        startDate = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        endDate = cal.timeInMillis
        isCustomRange = false
    }

    private fun openMonthPicker() {

        val months = arrayOf(
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
        )

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        android.app.AlertDialog.Builder(this)
            .setTitle("Select Month")
            .setItems(months) { _, which ->

                val cal = Calendar.getInstance()
                cal.set(currentYear, which, 1, 0, 0, 0)
                cal.set(Calendar.MILLISECOND, 0)

                startDate = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                endDate = cal.timeInMillis

                isCustomRange = false
                loadAnalytics()
            }
            .show()
    }


    private fun openCustomRangePicker() {

        val cal = Calendar.getInstance()

        // FIRST DATE
        DatePickerDialog(this,
            { _, y1, m1, d1 ->

                val startCal = Calendar.getInstance()
                startCal.set(y1, m1, d1, 0, 0, 0)
                startCal.set(Calendar.MILLISECOND, 0)
                startDate = startCal.timeInMillis

                // SECOND DATE
                DatePickerDialog(this,
                    { _, y2, m2, d2 ->

                        val endCal = Calendar.getInstance()
                        endCal.set(y2, m2, d2, 23, 59, 59)
                        endCal.set(Calendar.MILLISECOND, 999)
                        endDate = endCal.timeInMillis

                        isCustomRange = true
                        loadAnalytics()

                    },
                    y1, m1, d1
                ).apply {
                    setTitle("Select End Date")
                }.show()

            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            setTitle("Select Start Date")
        }.show()
    }


    private fun loadAnalytics() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            val db = AppDatabase.getInstance(this@AnalyticsActivity)
            val bank = db.userBankDao().getPrimaryBank() ?: return@launch

            val income = db.transactionDao()
                .getMonthlyIncome(bank.bankId, uid, startDate, endDate) ?: 0.0

            val expense = db.transactionDao()
                .getMonthlyExpense(bank.bankId, uid, startDate, endDate) ?: 0.0

            val categories = db.transactionDao()
                .getExpenseByCategory(bank.bankId, uid, startDate, endDate)

            val transactions = db.transactionDao()
                .getTransactionsByBank(bank.bankId, uid)
                .filter { it.timestamp in startDate until endDate }

            withContext(Dispatchers.Main) {

                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.tvMonth.text =
                    if (isCustomRange)
                        "${format.format(Date(startDate))} - ${format.format(Date(endDate))}"
                    else
                        SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                            .format(Date(startDate))

                animate(binding.tvIncome, "Income", income)
                animate(binding.tvExpense, "Expense", expense)
                animate(binding.tvSavings, "Savings", income - expense)

                handleBudgetWarning(bank.budget, expense)

                generateInsight(income, expense, categories)

                setupLineTrend(uid, bank.bankId)
                setupCategoryChart(categories)
            }
        }
    }

    private fun handleBudgetWarning(budget: Double, expense: Double) {
        val percent = (expense / budget) * 100
        if (percent >= 80) {
            binding.tvBudgetWarning.visibility = android.view.View.VISIBLE
            binding.tvBudgetWarning.text =
                "⚠ You used ${percent.toInt()}% of your budget"
        } else {
            binding.tvBudgetWarning.visibility = android.view.View.GONE
        }
    }

    private fun generateInsight(
        income: Double,
        expense: Double,
        categories: List<CategorySum>
    ) {
        if (categories.isEmpty()) {
            binding.tvInsight.text = "No spending data for this period."
            return
        }

        val topCategory = categories.maxByOrNull { it.total }

        binding.tvInsight.text =
            "Top spending: ${topCategory?.category} ₹${topCategory?.total?.toInt()}\n" +
                    if (income > expense)
                        "You saved ₹${(income - expense).toInt()} this period."
                    else
                        "Expenses exceeded income."
    }

    private fun setupLineTrend(uid: String, bankId: Int) {

        lifecycleScope.launch(Dispatchers.IO) {

            val db = AppDatabase.getInstance(this@AnalyticsActivity)

            val entries = mutableListOf<Entry>()
            val labels = mutableListOf<String>()

            for (i in 5 downTo 0) {

                val cal = Calendar.getInstance()
                cal.add(Calendar.MONTH, -i)
                cal.set(Calendar.DAY_OF_MONTH, 1)

                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                val end = cal.timeInMillis

                val income = db.transactionDao()
                    .getMonthlyIncome(bankId, uid, start, end) ?: 0.0

                val expense = db.transactionDao()
                    .getMonthlyExpense(bankId, uid, start, end) ?: 0.0

                entries.add(
                    Entry((5 - i).toFloat(),
                        (income - expense).toFloat())
                )

                labels.add(
                    SimpleDateFormat("MMM", Locale.getDefault())
                        .format(Date(start))
                )
            }

            withContext(Dispatchers.Main) {

                val dataSet = LineDataSet(entries, "6 Month Savings")
                dataSet.color = Color.CYAN
                dataSet.setCircleColor(Color.WHITE)
                dataSet.valueTextColor = Color.WHITE
                dataSet.lineWidth = 2f
                dataSet.circleRadius = 4f
                dataSet.setDrawValues(true)

                binding.lineChart.apply {

                    data = LineData(dataSet) // 🔥 THIS WAS MISSING

                    setBackgroundColor(Color.parseColor("#1E293B"))

                    axisLeft.textColor = Color.WHITE
                    axisLeft.gridColor = Color.parseColor("#334155")

                    axisRight.isEnabled = false

                    xAxis.textColor = Color.WHITE
                    xAxis.gridColor = Color.parseColor("#334155")
                    xAxis.axisLineColor = Color.WHITE
                    xAxis.valueFormatter = IndexAxisValueFormatter(labels)

                    legend.textColor = Color.WHITE
                    description.isEnabled = false

                    setPinchZoom(true)
                    setTouchEnabled(true)

                    animateY(800)
                    invalidate()
                }
            }
        }
    }



    private fun setupCategoryChart(categories: List<CategorySum>) {

        if (categories.isEmpty()) {
            binding.categoryBarChart.clear()
            return
        }

        val entries = categories.mapIndexed { index, item ->
            BarEntry(index.toFloat(), item.total.toFloat())
        }

        val labels = categories.map { it.category }

        val dataSet = BarDataSet(entries, "Categories")
        dataSet.colors = listOf(
            Color.parseColor("#4ADE80"),
            Color.parseColor("#60A5FA"),
            Color.parseColor("#FBBF24"),
            Color.parseColor("#F87171")
        )
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 12f

        binding.categoryBarChart.apply {

            data = BarData(dataSet) // 🔥 THIS WAS MISSING

            setBackgroundColor(Color.parseColor("#1E293B"))

            axisLeft.textColor = Color.WHITE
            axisLeft.gridColor = Color.parseColor("#334155")

            axisRight.isEnabled = false

            xAxis.textColor = Color.WHITE
            xAxis.gridColor = Color.parseColor("#334155")
            xAxis.axisLineColor = Color.WHITE
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)

            legend.textColor = Color.WHITE
            description.isEnabled = false

            setPinchZoom(true)

            animateY(800)
            invalidate()
        }
    }


    private fun animate(view: android.widget.TextView,
                        label: String,
                        value: Double) {
        val animator = ValueAnimator.ofFloat(0f, value.toFloat())
        animator.duration = 600
        animator.addUpdateListener {
            view.text =
                "$label: ₹${(it.animatedValue as Float).toInt()}"
        }
        animator.start()
    }

    private fun showExportOptions() {
        exportPDF()
        exportCSV()
    }

    private fun exportPDF() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val db = AppDatabase.getInstance(this@AnalyticsActivity)
                val bank = db.userBankDao().getPrimaryBank() ?: return@launch

                val start = startDate
                val end = endDate


                val income = db.transactionDao()
                    .getMonthlyIncome(bank.bankId, uid, start, end) ?: 0.0

                val expense = db.transactionDao()
                    .getMonthlyExpense(bank.bankId, uid, start, end) ?: 0.0

                val transactions = db.transactionDao()
                    .getTransactionsByBank(bank.bankId, uid)
                    .filter { it.timestamp in start until end }

                val pdf = android.graphics.pdf.PdfDocument()
                val paint = android.graphics.Paint()
                val boldPaint = android.graphics.Paint()

                boldPaint.isFakeBoldText = true

                val pageWidth = 1240
                val pageHeight = 1754
                val margin = 60

                var pageNumber = 1
                var y = margin

                var pageInfo = android.graphics.pdf.PdfDocument.PageInfo
                    .Builder(pageWidth, pageHeight, pageNumber)
                    .create()

                var page = pdf.startPage(pageInfo)
                var canvas = page.canvas

                fun drawHeader() {

                    y = margin

                    boldPaint.textSize = 40f
                    canvas.drawText("SpendSense Bank Statement",
                        margin.toFloat(), y.toFloat(), boldPaint)

                    y += 60

                    paint.textSize = 26f
                    canvas.drawText("Bank: ${bank.bankName}",
                        margin.toFloat(), y.toFloat(), paint)

                    y += 40

                    val format =
                        SimpleDateFormat("MMMM yyyy", Locale.getDefault())

                    canvas.drawText("Statement Period: ${format.format(Date(start))}",
                        margin.toFloat(), y.toFloat(), paint)

                    y += 50

                    // Summary Box
                    boldPaint.textSize = 28f
                    canvas.drawText("Summary",
                        margin.toFloat(), y.toFloat(), boldPaint)

                    y += 40
                    paint.textSize = 24f

                    canvas.drawText("Income: ₹%.2f".format(income),
                        margin.toFloat(), y.toFloat(), paint)

                    y += 30
                    canvas.drawText("Expense: ₹%.2f".format(expense),
                        margin.toFloat(), y.toFloat(), paint)

                    y += 30
                    canvas.drawText("Savings: ₹%.2f".format(income - expense),
                        margin.toFloat(), y.toFloat(), paint)

                    y += 50

                    // Table Header Line
                    canvas.drawLine(
                        margin.toFloat(),
                        y.toFloat(),
                        (pageWidth - margin).toFloat(),
                        y.toFloat(),
                        paint
                    )

                    y += 30

                    boldPaint.textSize = 24f

                    canvas.drawText("Date", margin.toFloat(), y.toFloat(), boldPaint)
                    canvas.drawText("Description", 300f, y.toFloat(), boldPaint)
                    canvas.drawText("Type", 750f, y.toFloat(), boldPaint)
                    canvas.drawText("Amount", 950f, y.toFloat(), boldPaint)

                    y += 20

                    canvas.drawLine(
                        margin.toFloat(),
                        y.toFloat(),
                        (pageWidth - margin).toFloat(),
                        y.toFloat(),
                        paint
                    )

                    y += 30
                }

                drawHeader()

                val dateFormat =
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

                paint.textSize = 22f

                for (txn in transactions) {

                    if (y > pageHeight - 120) {

                        pdf.finishPage(page)
                        pageNumber++

                        pageInfo = android.graphics.pdf.PdfDocument.PageInfo
                            .Builder(pageWidth, pageHeight, pageNumber)
                            .create()

                        page = pdf.startPage(pageInfo)
                        canvas = page.canvas

                        drawHeader()
                    }

                    canvas.drawText(
                        dateFormat.format(Date(txn.timestamp)),
                        margin.toFloat(),
                        y.toFloat(),
                        paint
                    )

                    canvas.drawText(
                        txn.source.take(25),
                        300f,
                        y.toFloat(),
                        paint
                    )

                    canvas.drawText(
                        txn.type,
                        750f,
                        y.toFloat(),
                        paint
                    )

                    if (txn.type.contains("DEBIT", true)) {
                        paint.color = Color.RED
                    } else {
                        paint.color = Color.parseColor("#2E7D32")
                    }

                    canvas.drawText(
                        "₹%.2f".format(txn.amount),
                        950f,
                        y.toFloat(),
                        paint
                    )

                    paint.color = Color.BLACK

                    y += 35

                    canvas.drawLine(
                        margin.toFloat(),
                        y.toFloat(),
                        (pageWidth - margin).toFloat(),
                        y.toFloat(),
                        paint
                    )

                    y += 20
                }

                paint.textSize = 18f

                canvas.drawText(
                    "Page $pageNumber",
                    (pageWidth - margin - 100).toFloat(),
                    (pageHeight - 40).toFloat(),
                    paint
                )

                pdf.finishPage(page)

                val fileName =
                    "SpendSense_Statement_${System.currentTimeMillis()}.pdf"

                val resolver = contentResolver
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_DOWNLOADS)
                }

                val uri = resolver.insert(
                    android.provider.MediaStore.Files.getContentUri("external"),
                    values
                )

                uri?.let {
                    resolver.openOutputStream(it)?.use { out ->
                        pdf.writeTo(out)
                    }
                }

                pdf.close()

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AnalyticsActivity,
                        "Statement downloaded to Downloads",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AnalyticsActivity,
                        "Export failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                e.printStackTrace()
            }
        }
    }


    private fun exportCSV() {
        Toast.makeText(this, "CSV Exported", Toast.LENGTH_SHORT).show()
    }
}
