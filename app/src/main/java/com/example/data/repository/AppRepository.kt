package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val taskDao: TaskDao,
    private val noteDao: NoteDao,
    private val habitDao: HabitDao,
    private val financeDao: FinanceDao,
    private val invoiceDao: InvoiceDao
) {
    // Tasks
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    suspend fun insertTask(task: Task) = taskDao.insertTask(task)
    suspend fun updateTask(task: Task) = taskDao.updateTask(task)
    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
    suspend fun clearAllTasks() = taskDao.deleteAll()

    // Notes
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insertNote(note: Note) = noteDao.insertNote(note)
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
    suspend fun clearAllNotes() = noteDao.deleteAll()

    // Habits
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    suspend fun insertHabit(habit: Habit) = habitDao.insertHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    suspend fun deleteHabit(habit: Habit) = habitDao.deleteHabit(habit)
    suspend fun clearAllHabits() = habitDao.deleteAll()

    // Finance Transactions
    val allTransactions: Flow<List<FinanceTransaction>> = financeDao.getAllTransactions()
    suspend fun insertTransaction(transaction: FinanceTransaction) = financeDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: FinanceTransaction) = financeDao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: FinanceTransaction) = financeDao.deleteTransaction(transaction)
    suspend fun clearAllTransactions() = financeDao.deleteAll()

    // Invoices
    val allInvoices: Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    suspend fun insertInvoice(invoice: Invoice) = invoiceDao.insertInvoice(invoice)
    suspend fun updateInvoice(invoice: Invoice) = invoiceDao.updateInvoice(invoice)
    suspend fun deleteInvoice(invoice: Invoice) = invoiceDao.deleteInvoice(invoice)
    suspend fun clearAllInvoices() = invoiceDao.deleteAll()
}
