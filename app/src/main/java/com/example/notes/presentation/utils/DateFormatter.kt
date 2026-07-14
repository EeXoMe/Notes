package com.example.notes.presentation.utils

import android.icu.text.DateFormat
import java.text.SimpleDateFormat
import java.util.concurrent.TimeUnit

object DateFormatter {

    private val millisInMinute = TimeUnit.MINUTES.toMillis(1)
    private val millisInHour = TimeUnit.HOURS.toMillis(1)
    private val millisInDay = TimeUnit.DAYS.toMillis(1)
    private val formatter = SimpleDateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)

    fun formatCurrentDate(): String{
        return formatter.format(System.currentTimeMillis())
    }
    fun formatDateToString(timestamp: Long): String{
        val now = System.currentTimeMillis()
        val diff = now - timestamp


        return when{
            diff < millisInMinute -> "Just now"
            diff < millisInHour -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$minutes min ago"
            }
            diff < millisInDay -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours h ago"
            }
            else -> {
                formatter.format(timestamp)
            }
        }
    }
}