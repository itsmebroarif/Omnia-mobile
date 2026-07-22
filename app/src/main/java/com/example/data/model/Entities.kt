package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

data class InvoiceItem(
    val name: String,
    val price: Double,
    val quantity: Int
) : Serializable

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val status: String, // PLANNING, ON_PROGRESS, CHECKING, DONE, FAIL
    val priority: String, // LOW, MEDIUM, HIGH
    val dueDate: Long,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val folder: String = "Uncategorized",
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val frequency: String = "Daily",
    val createdAt: Long = System.currentTimeMillis(),
    val history: List<String> = emptyList(), // Store completed dates in yyyy-MM-dd format
    val streak: Int = 0
) : Serializable

@Entity(tableName = "finance_transactions")
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // INCOME, EXPENSE
    val amount: Double,
    val category: String,
    val note: String,
    val date: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val clientName: String,
    val clientEmail: String,
    val clientAddress: String,
    val issueDate: Long,
    val dueDate: Long,
    val items: List<InvoiceItem> = emptyList(),
    val taxRate: Double = 0.0, // e.g. 10.0 for 10%
    val discount: Double = 0.0, // flat discount or rate
    val isPaid: Boolean = false
) : Serializable
