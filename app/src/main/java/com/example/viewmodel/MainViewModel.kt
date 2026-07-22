package com.example.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import com.example.ui.theme.AppAccent
import com.example.util.AppLanguage
import com.example.util.AppStrings
import com.example.util.LocalizationManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

enum class Screen {
    TASKS,
    NOTES,
    FINANCE,
    CALCULATOR,
    INVOICES,
    HABITS,
    TEMPLATES,
    SETTINGS,
    EXPORT_IMPORT
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(
        database.taskDao(),
        database.noteDao(),
        database.habitDao(),
        database.financeDao(),
        database.invoiceDao()
    )

    private val sharedPrefs = application.getSharedPreferences("omnia_prefs", Context.MODE_PRIVATE)

    // UI States
    private val _currentScreen = MutableStateFlow(Screen.TASKS)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(sharedPrefs.getBoolean("dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val savedLangCode = sharedPrefs.getString("app_language", AppLanguage.ID.code) ?: AppLanguage.ID.code
    private val initialLang = AppLanguage.values().find { it.code == savedLangCode } ?: AppLanguage.ID
    private val _appLanguage = MutableStateFlow(initialLang)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    val strings: StateFlow<AppStrings> = _appLanguage
        .map { LocalizationManager.getStrings(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LocalizationManager.getStrings(initialLang))

    private val savedAccentKey = sharedPrefs.getString("app_accent", AppAccent.BLUE.key) ?: AppAccent.BLUE.key
    private val initialAccent = AppAccent.values().find { it.key == savedAccentKey } ?: AppAccent.BLUE
    private val _appAccent = MutableStateFlow(initialAccent)
    val appAccent: StateFlow<AppAccent> = _appAccent.asStateFlow()

    // Database Flows
    val tasks = repository.allTasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notes = repository.allNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val habits = repository.allHabits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val invoices = repository.allInvoices.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Status message for feedback
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun toggleTheme() {
        val nextVal = !_isDarkTheme.value
        _isDarkTheme.value = nextVal
        sharedPrefs.edit().putBoolean("dark_theme", nextVal).apply()
    }

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
        sharedPrefs.edit().putString("app_language", language.code).apply()
    }

    fun setAccent(accent: AppAccent) {
        _appAccent.value = accent
        sharedPrefs.edit().putString("app_accent", accent.key).apply()
    }

    fun openDonateUrl(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://trakteer.id/itsmebroarif/tip?open=true"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error launching donate URL", e)
            showStatus("Gagal membuka link Trakteer: ${e.message}")
        }
    }

    fun showStatus(msg: String) {
        _statusMessage.value = msg
        viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            if (_statusMessage.value == msg) {
                _statusMessage.value = null
            }
        }
    }

    // --- Task Actions ---
    fun addTask(title: String, description: String, status: String, priority: String, dueDate: Long) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                status = status,
                priority = priority,
                dueDate = dueDate
            )
            repository.insertTask(task)
            showStatus("Tugas berhasil ditambahkan")
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            showStatus("Tugas dihapus")
        }
    }

    // --- Note Actions ---
    fun addNote(title: String, content: String, folder: String) {
        viewModelScope.launch {
            val note = Note(
                title = title,
                content = content,
                folder = folder,
                updatedAt = System.currentTimeMillis()
            )
            repository.insertNote(note)
            showStatus("Catatan berhasil disimpan")
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
            showStatus("Catatan dihapus")
        }
    }

    // --- Habit Actions ---
    fun addHabit(name: String, frequency: String) {
        viewModelScope.launch {
            val habit = Habit(name = name, frequency = frequency)
            repository.insertHabit(habit)
            showStatus("Kebiasaan baru ditambahkan")
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
            showStatus("Kebiasaan dihapus")
        }
    }

    fun toggleHabitDate(habit: Habit, dateString: String) {
        viewModelScope.launch {
            val currentHistory = habit.history.toMutableList()
            if (currentHistory.contains(dateString)) {
                currentHistory.remove(dateString)
            } else {
                currentHistory.add(dateString)
            }
            val calculatedStreak = calculateStreak(currentHistory)
            val updatedHabit = habit.copy(
                history = currentHistory,
                streak = calculatedStreak
            )
            repository.updateHabit(updatedHabit)
        }
    }

    private fun calculateStreak(history: List<String>): Int {
        if (history.isEmpty()) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val completedDates = history.mapNotNull {
            try { sdf.parse(it) } catch (e: Exception) { null }
        }.map {
            val cal = Calendar.getInstance()
            cal.time = it
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.toSet()

        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var checkDate = todayCal.timeInMillis
        val oneDayMs = 24 * 60 * 60 * 1000L

        val todayCompleted = completedDates.contains(checkDate)
        val yesterdayCompleted = completedDates.contains(checkDate - oneDayMs)

        if (!todayCompleted && !yesterdayCompleted) {
            return 0
        }

        var streak = 0
        var currentCheck = if (todayCompleted) checkDate else (checkDate - oneDayMs)

        while (completedDates.contains(currentCheck)) {
            streak++
            currentCheck -= oneDayMs
        }
        return streak
    }

    // --- Finance Actions ---
    fun addTransaction(type: String, amount: Double, category: String, note: String, date: Long) {
        viewModelScope.launch {
            val transaction = FinanceTransaction(
                type = type,
                amount = amount,
                category = category,
                note = note,
                date = date
            )
            repository.insertTransaction(transaction)
            showStatus("Transaksi berhasil dicatat")
        }
    }

    fun deleteTransaction(transaction: FinanceTransaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            showStatus("Transaksi dihapus")
        }
    }

    // --- Invoice Actions ---
    fun addInvoice(invoice: Invoice) {
        viewModelScope.launch {
            repository.insertInvoice(invoice)
            showStatus("Invoice berhasil dibuat")
        }
    }

    fun updateInvoice(invoice: Invoice) {
        viewModelScope.launch {
            repository.updateInvoice(invoice)
        }
    }

    fun deleteInvoice(invoice: Invoice) {
        viewModelScope.launch {
            repository.deleteInvoice(invoice)
            showStatus("Invoice dihapus")
        }
    }

    // --- Local Reminder Setup ---
    fun scheduleReminder(context: Context, title: String, message: String, delayMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, com.example.receiver.ReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("message", message)
            putExtra("id", System.currentTimeMillis().toInt() % 100000)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (System.currentTimeMillis() % 100000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = System.currentTimeMillis() + (delayMinutes * 60 * 1000L)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        showStatus("Pengingat dijadwalkan dalam $delayMinutes menit")
    }

    // --- Export & Backup Actions ---

    // Export PDF Invoice
    fun exportInvoicePdf(context: Context, invoice: Invoice) {
        try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                textSize = 24f
                isFakeBoldText = true
            }
            val headerPaint = Paint().apply {
                textSize = 14f
                isFakeBoldText = true
            }
            val textPaint = Paint().apply {
                textSize = 12f
            }
            val labelPaint = Paint().apply {
                textSize = 12f
                isFakeBoldText = true
            }
            val linePaint = Paint().apply {
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }

            // Draw content
            canvas.drawText("INVOICE", 40f, 60f, titlePaint)
            canvas.drawText("Nomor Invoice: ${invoice.invoiceNumber}", 40f, 90f, labelPaint)
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            canvas.drawText("Tanggal Terbit: ${sdf.format(Date(invoice.issueDate))}", 40f, 110f, textPaint)
            canvas.drawText("Jatuh Tempo: ${sdf.format(Date(invoice.dueDate))}", 40f, 130f, textPaint)

            canvas.drawText("Kepada Klien:", 40f, 170f, labelPaint)
            canvas.drawText(invoice.clientName, 40f, 190f, textPaint)
            canvas.drawText(invoice.clientEmail, 40f, 210f, textPaint)
            canvas.drawText(invoice.clientAddress, 40f, 230f, textPaint)

            // Items Table Header
            canvas.drawLine(40f, 270f, 555f, 270f, linePaint)
            canvas.drawText("Nama Item", 45f, 290f, labelPaint)
            canvas.drawText("Harga", 300f, 290f, labelPaint)
            canvas.drawText("Jumlah", 400f, 290f, labelPaint)
            canvas.drawText("Total", 480f, 290f, labelPaint)
            canvas.drawLine(40f, 305f, 555f, 305f, linePaint)

            var currentY = 325f
            var subtotal = 0.0
            for (item in invoice.items) {
                val totalItem = item.price * item.quantity
                subtotal += totalItem
                canvas.drawText(item.name, 45f, currentY, textPaint)
                canvas.drawText("Rp ${item.price}", 300f, currentY, textPaint)
                canvas.drawText("${item.quantity}", 400f, currentY, textPaint)
                canvas.drawText("Rp $totalItem", 480f, currentY, textPaint)
                currentY += 25f
            }

            canvas.drawLine(40f, currentY, 555f, currentY, linePaint)
            currentY += 25f

            val tax = subtotal * (invoice.taxRate / 100.0)
            val grandTotal = subtotal + tax - invoice.discount

            canvas.drawText("Subtotal:", 300f, currentY, labelPaint)
            canvas.drawText("Rp $subtotal", 480f, currentY, textPaint)
            currentY += 25f

            canvas.drawText("Pajak (${invoice.taxRate}%):", 300f, currentY, labelPaint)
            canvas.drawText("Rp $tax", 480f, currentY, textPaint)
            currentY += 25f

            canvas.drawText("Diskon:", 300f, currentY, labelPaint)
            canvas.drawText("Rp ${invoice.discount}", 480f, currentY, textPaint)
            currentY += 25f

            canvas.drawText("Grand Total:", 300f, currentY, titlePaint)
            canvas.drawText("Rp $grandTotal", 480f, currentY, titlePaint)

            pdfDoc.finishPage(page)

            // Save PDF
            val file = File(context.cacheDir, "Invoice_${invoice.invoiceNumber}.pdf")
            pdfDoc.writeTo(FileOutputStream(file))
            pdfDoc.close()

            shareFile(context, file, "application/pdf")
            showStatus("PDF Invoice berhasil diekspor")
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error exporting PDF", e)
            showStatus("Gagal mengekspor PDF")
        }
    }

    // Export Finance Report PDF
    fun exportFinanceReportPdf(context: Context) {
        val currentTxList = transactions.value
        if (currentTxList.isEmpty()) {
            showStatus("Tidak ada data transaksi untuk diekspor")
            return
        }

        try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                textSize = 22f
                isFakeBoldText = true
            }
            val labelPaint = Paint().apply {
                textSize = 12f
                isFakeBoldText = true
            }
            val textPaint = Paint().apply {
                textSize = 11f
            }
            val linePaint = Paint().apply {
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }

            canvas.drawText("LAPORAN KEUANGAN OMNIA", 40f, 60f, titlePaint)
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            canvas.drawText("Tanggal Cetak: $dateStr", 40f, 85f, textPaint)

            var totalIncome = 0.0
            var totalExpense = 0.0
            for (tx in currentTxList) {
                if (tx.type == "INCOME") totalIncome += tx.amount else totalExpense += tx.amount
            }

            canvas.drawText("RINGKASAN:", 40f, 130f, labelPaint)
            canvas.drawText("Total Pemasukan: Rp $totalIncome", 40f, 155f, textPaint)
            canvas.drawText("Total Pengeluaran: Rp $totalExpense", 40f, 175f, textPaint)
            canvas.drawText("Saldo Bersih: Rp ${totalIncome - totalExpense}", 40f, 195f, labelPaint)

            canvas.drawLine(40f, 220f, 555f, 220f, linePaint)
            canvas.drawText("Tanggal", 45f, 240f, labelPaint)
            canvas.drawText("Jenis", 150f, 240f, labelPaint)
            canvas.drawText("Kategori", 250f, 240f, labelPaint)
            canvas.drawText("Jumlah", 450f, 240f, labelPaint)
            canvas.drawLine(40f, 255f, 555f, 255f, linePaint)

            var currentY = 275f
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            
            // Draw up to 15 recent transactions for PDF space reasons
            val displayList = currentTxList.take(15)
            for (tx in displayList) {
                canvas.drawText(sdf.format(Date(tx.date)), 45f, currentY, textPaint)
                canvas.drawText(if (tx.type == "INCOME") "Pemasukan" else "Pengeluaran", 150f, currentY, textPaint)
                canvas.drawText(tx.category, 250f, currentY, textPaint)
                canvas.drawText("Rp ${tx.amount}", 450f, currentY, textPaint)
                currentY += 22f
            }

            if (currentTxList.size > 15) {
                canvas.drawText("... dan ${currentTxList.size - 15} transaksi lainnya.", 45f, currentY, textPaint)
            }

            pdfDoc.finishPage(page)

            val file = File(context.cacheDir, "Laporan_Keuangan_Omnia.pdf")
            pdfDoc.writeTo(FileOutputStream(file))
            pdfDoc.close()

            shareFile(context, file, "application/pdf")
            showStatus("Laporan Keuangan berhasil diekspor")
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error exporting report PDF", e)
            showStatus("Gagal mengekspor Laporan")
        }
    }

    // Export Document/Letter/Report Template as PDF
    fun exportDocumentTemplatePdf(context: Context, title: String, contentText: String) {
        try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                textSize = 16f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                textSize = 10f
            }

            canvas.drawText(title.uppercase(), 40f, 50f, titlePaint)

            var currentY = 80f
            val lines = contentText.split("\n")
            for (line in lines) {
                // Multi-line text wrapping at 500px width
                if (line.isEmpty()) {
                    currentY += 14f
                    continue
                }
                var remaining = line
                while (remaining.isNotEmpty()) {
                    val count = bodyPaint.breakText(remaining, true, 515f, null)
                    val chunk = remaining.substring(0, count)
                    canvas.drawText(chunk, 40f, currentY, bodyPaint)
                    remaining = remaining.substring(count)
                    currentY += 15f
                    if (currentY > 800f) {
                        break // A4 bottom safety
                    }
                }
            }

            pdfDoc.finishPage(page)

            val fileName = "${title.replace("[^a-zA-Z0-9]".toRegex(), "_")}.pdf"
            val file = File(context.cacheDir, fileName)
            pdfDoc.writeTo(FileOutputStream(file))
            pdfDoc.close()

            shareFile(context, file, "application/pdf")
            showStatus("Dokumen $title berhasil dicetak ke PDF!")
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error exporting document template PDF", e)
            showStatus("Gagal mencetak dokumen PDF")
        }
    }

    // Export Finance CSV
    fun exportTransactionsCsv(context: Context) {
        val currentTxList = transactions.value
        if (currentTxList.isEmpty()) {
            showStatus("Tidak ada data transaksi untuk diekspor")
            return
        }

        try {
            val csvBuilder = StringBuilder()
            csvBuilder.append("ID,Type,Amount,Category,Note,Date\n")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            for (tx in currentTxList) {
                csvBuilder.append("${tx.id},${tx.type},${tx.amount},\"${tx.category.replace("\"", "\"\"")}\",\"${tx.note.replace("\"", "\"\"")}\",${sdf.format(Date(tx.date))}\n")
            }

            val file = File(context.cacheDir, "Transaksi_Keuangan_Omnia.csv")
            FileOutputStream(file).use { out ->
                out.write(csvBuilder.toString().toByteArray())
            }

            shareFile(context, file, "text/csv")
            showStatus("CSV Transaksi berhasil diekspor")
        } catch (e: Exception) {
            Log.e("MainViewModel", "CSV Export error", e)
            showStatus("Gagal mengekspor CSV")
        }
    }

    // Export JSON Backup
    fun exportBackupJson(context: Context) {
        try {
            val backupData = BackupData(
                tasks = tasks.value,
                notes = notes.value,
                habits = habits.value,
                transactions = transactions.value,
                invoices = invoices.value
            )
            val adapter = moshi.adapter(BackupData::class.java)
            val jsonString = adapter.toJson(backupData)

            val file = File(context.cacheDir, "OmniaApp_Backup.json")
            FileOutputStream(file).use { out ->
                out.write(jsonString.toByteArray())
            }

            shareFile(context, file, "application/json")
            showStatus("Cadangan data JSON siap diekspor")
        } catch (e: Exception) {
            Log.e("MainViewModel", "JSON backup error", e)
            showStatus("Gagal membuat cadangan JSON")
        }
    }

    // Import JSON Backup
    fun importBackupJson(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val jsonString = inputStream?.bufferedReader()?.use { it.readText() }
                if (jsonString.isNullOrEmpty()) {
                    showStatus("File cadangan kosong atau tidak valid")
                    return@launch
                }

                val adapter = moshi.adapter(BackupData::class.java)
                val backupData = adapter.fromJson(jsonString)
                if (backupData == null) {
                    showStatus("Struktur data cadangan tidak cocok")
                    return@launch
                }

                // Restore to database (Overwrite style)
                repository.clearAllTasks()
                repository.clearAllNotes()
                repository.clearAllHabits()
                repository.clearAllTransactions()
                repository.clearAllInvoices()

                backupData.tasks.forEach { repository.insertTask(it.copy(id = 0)) }
                backupData.notes.forEach { repository.insertNote(it.copy(id = 0)) }
                backupData.habits.forEach { repository.insertHabit(it.copy(id = 0)) }
                backupData.transactions.forEach { repository.insertTransaction(it.copy(id = 0)) }
                backupData.invoices.forEach { repository.insertInvoice(it.copy(id = 0)) }

                showStatus("Pemulihan data cadangan berhasil!")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Import backup error", e)
                showStatus("Gagal memulihkan data cadangan")
            }
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserIntent = Intent.createChooser(intent, "Bagikan data ekspor")
        chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)
    }
}
