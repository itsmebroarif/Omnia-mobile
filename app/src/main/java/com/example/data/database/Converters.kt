package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.InvoiceItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @TypeConverter
    fun fromInvoiceItemList(value: List<InvoiceItem>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, InvoiceItem::class.java)
        val adapter = moshi.adapter<List<InvoiceItem>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toInvoiceItemList(value: String?): List<InvoiceItem>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, InvoiceItem::class.java)
        val adapter = moshi.adapter<List<InvoiceItem>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.fromJson(value)
    }
}
