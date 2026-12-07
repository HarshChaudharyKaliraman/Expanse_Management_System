package com.example.studentexpensemanagementsystem.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.studentexpensemanagementsystem.domain.MonthlyReportSummary
import com.example.studentexpensemanagementsystem.domain.YearlyReportSummary
import java.io.File
import java.io.FileOutputStream

/**
 * Generates an offline PDF financial report using Android's PdfDocument API and opens a share sheet.
 */
object PdfReportExporter {

    fun exportAndShareReport(
        context: Context,
        monthlyReport: MonthlyReportSummary,
        yearlyReport: YearlyReportSummary,
        currencySymbol: String
    ): Result<Unit> {
        return runCatching {
            val pdfDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val fileName = "Student_Finance_Report_${monthlyReport.year}_${monthlyReport.month.toString().padStart(2, '0')}.pdf"
            val pdfFile = File(pdfDir, fileName)

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(23, 45, 77)
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(23, 45, 77)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(33, 37, 41)
                textSize = 11.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 10f
            }
            val linePaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                strokeWidth = 1f
            }

            var y = 50f
            val left = 40f
            val right = 555f

            canvas.drawText("Student Expense Management System", left, y, titlePaint)
            y += 20f
            canvas.drawText(
                "Financial Report • ${DateUtils.formatMonthYear(monthlyReport.month, monthlyReport.year)}",
                left,
                y,
                mutedPaint
            )
            y += 14f
            canvas.drawLine(left, y, right, y, linePaint)
            y += 28f

            // Monthly Summary
            canvas.drawText("Monthly Summary (${DateUtils.formatMonthYear(monthlyReport.month, monthlyReport.year)})", left, y, sectionPaint)
            y += 20f
            canvas.drawText("Total Income: ${MoneyUtils.formatPaise(monthlyReport.totalIncomePaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText("Total Expenses: ${MoneyUtils.formatPaise(monthlyReport.totalExpensePaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText("Net Savings: ${MoneyUtils.formatPaise(monthlyReport.netSavingsPaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText(
                "Transactions: ${monthlyReport.totalTransactions} (${monthlyReport.incomeCount} income, ${monthlyReport.expenseCount} expenses)",
                left,
                y,
                bodyPaint
            )
            y += 26f

            canvas.drawText("Monthly Category Breakdown", left, y, sectionPaint)
            y += 18f
            if (monthlyReport.categoryBreakdown.isEmpty()) {
                canvas.drawText("No expenses recorded in this month.", left, y, mutedPaint)
                y += 18f
            } else {
                monthlyReport.categoryBreakdown.take(10).forEach { cat ->
                    canvas.drawText(
                        "• ${cat.category}: ${MoneyUtils.formatPaise(cat.amountPaise, currencySymbol)} (${cat.percentage}%)",
                        left + 8f,
                        y,
                        bodyPaint
                    )
                    y += 16f
                }
            }

            y += 16f
            canvas.drawLine(left, y, right, y, linePaint)
            y += 26f

            // Yearly Summary
            canvas.drawText("Yearly Summary (${yearlyReport.year})", left, y, sectionPaint)
            y += 20f
            canvas.drawText("Yearly Income: ${MoneyUtils.formatPaise(yearlyReport.totalIncomePaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText("Yearly Expenses: ${MoneyUtils.formatPaise(yearlyReport.totalExpensePaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText("Yearly Net Savings: ${MoneyUtils.formatPaise(yearlyReport.netSavingsPaise, currencySymbol)}", left, y, bodyPaint)
            y += 18f
            canvas.drawText("Total Yearly Transactions: ${yearlyReport.totalTransactions}", left, y, bodyPaint)
            y += 24f

            if (yearlyReport.activeMonthsBreakdown.isNotEmpty()) {
                canvas.drawText("Active Months (${yearlyReport.year})", left, y, sectionPaint)
                y += 18f
                yearlyReport.activeMonthsBreakdown.forEach { m ->
                    if (y < 790f) {
                        canvas.drawText(
                            "${m.label}: Income ${MoneyUtils.formatPaise(m.incomePaise, currencySymbol)} | " +
                                "Expense ${MoneyUtils.formatPaise(m.expensePaise, currencySymbol)} | " +
                                "Savings ${MoneyUtils.formatPaise(m.savingsPaise, currencySymbol)}",
                            left + 8f,
                            y,
                            bodyPaint
                        )
                        y += 16f
                    }
                }
            }

            document.finishPage(page)

            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Financial Report - ${DateUtils.formatMonthYear(monthlyReport.month, monthlyReport.year)}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Financial Report"))
        }
    }
}
