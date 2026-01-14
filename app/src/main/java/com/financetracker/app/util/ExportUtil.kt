package com.financetracker.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.financetracker.app.data.local.entity.TransactionEntity
import com.financetracker.app.presentation.viewmodel.ReportsData
import com.opencsv.CSVWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class ExportUtil(private val context: Context) {
    
    suspend fun exportToCSV(
        transactions: List<TransactionEntity>,
        fileName: String = "transactions_${System.currentTimeMillis()}.csv"
    ): File = withContext(Dispatchers.IO) {
        val file = File(context.getExternalFilesDir(null), fileName)
        val writer = CSVWriter(FileWriter(file))
        
        // Write header
        writer.writeNext(arrayOf(
            "Date", "Type", "Amount", "Category", "Notes", "Payment Method", "Tags"
        ))
        
        // Write data
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        transactions.forEach { transaction ->
            writer.writeNext(arrayOf(
                dateFormat.format(transaction.date),
                transaction.type.name,
                transaction.amount.toString(),
                transaction.categoryId,
                transaction.notes ?: "",
                transaction.paymentMethod,
                transaction.tags.joinToString(", ")
            ))
        }
        
        writer.close()
        file
    }
    
    suspend fun exportToExcel(
        transactions: List<TransactionEntity>,
        fileName: String = "transactions_${System.currentTimeMillis()}.xlsx"
    ): File = withContext(Dispatchers.IO) {
        val file = File(context.getExternalFilesDir(null), fileName)
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Transactions")
        
        // Create header row
        val headerRow = sheet.createRow(0)
        val headers = arrayOf("Date", "Type", "Amount", "Category", "Notes", "Payment Method", "Tags")
        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).setCellValue(header)
        }
        
        // Write data
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        transactions.forEachIndexed { index, transaction ->
            val row = sheet.createRow(index + 1)
            row.createCell(0).setCellValue(dateFormat.format(transaction.date))
            row.createCell(1).setCellValue(transaction.type.name)
            row.createCell(2).setCellValue(transaction.amount)
            row.createCell(3).setCellValue(transaction.categoryId)
            row.createCell(4).setCellValue(transaction.notes ?: "")
            row.createCell(5).setCellValue(transaction.paymentMethod)
            row.createCell(6).setCellValue(transaction.tags.joinToString(", "))
        }
        
        // Auto-size columns
        headers.indices.forEach { sheet.autoSizeColumn(it) }
        
        file.outputStream().use { workbook.write(it) }
        workbook.close()
        file
    }
    
    suspend fun exportReportsToCSV(
        reportsData: ReportsData,
        currencySymbol: String,
        fileName: String = "report_${System.currentTimeMillis()}.csv"
    ): File = withContext(Dispatchers.IO) {
        val file = File(context.getExternalFilesDir(null), fileName)
        val writer = CSVWriter(FileWriter(file))
        
        // Summary section
        writer.writeNext(arrayOf("MONTHLY SUMMARY"))
        writer.writeNext(arrayOf("Total Income", "$currencySymbol%.2f".format(reportsData.totalIncome)))
        writer.writeNext(arrayOf("Total Expense", "$currencySymbol%.2f".format(reportsData.totalExpense)))
        writer.writeNext(arrayOf("Net Balance", "$currencySymbol%.2f".format(reportsData.netBalance)))
        writer.writeNext(arrayOf(""))
        
        // Category breakdown
        writer.writeNext(arrayOf("SPENDING BREAKDOWN BY CATEGORY"))
        writer.writeNext(arrayOf("Category", "Amount", "Percentage"))
        reportsData.categoryBreakdown.forEach { category ->
            writer.writeNext(arrayOf(
                category.category,
                "$currencySymbol%.2f".format(category.amount),
                "${category.percentage.toInt()}%"
            ))
        }
        writer.writeNext(arrayOf(""))
        
        // Monthly trend
        writer.writeNext(arrayOf("6-MONTH TREND"))
        writer.writeNext(arrayOf("Month", "Income", "Expense"))
        reportsData.monthlyTrend.forEach { month ->
            writer.writeNext(arrayOf(
                month.month,
                "$currencySymbol%.2f".format(month.income),
                "$currencySymbol%.2f".format(month.expense)
            ))
        }
        
        writer.close()
        file
    }
    
    fun shareFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = if (file.extension == "csv") "text/csv" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(shareIntent, "Export Report"))
    }}