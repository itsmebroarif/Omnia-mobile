package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupData(
    val tasks: List<Task> = emptyList(),
    val notes: List<Note> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val transactions: List<FinanceTransaction> = emptyList(),
    val invoices: List<Invoice> = emptyList()
)
