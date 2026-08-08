package com.example.ui.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale("en", "PK")).apply {
        maximumFractionDigits = 0
    }

    fun formatCurrency(amount: Double): String {
        return try {
            "Rs. ${numberFormat.format(amount)}"
        } catch (e: Exception) {
            "Rs. ${amount.toInt()}"
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
