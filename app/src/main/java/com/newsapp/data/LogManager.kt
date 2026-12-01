package com.newsapp.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object LogManager {
    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private val timeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    @Volatile private var logFile: File? = null

    fun init(context: Context) {
        if (logFile == null) {
            logFile = File(context.applicationContext.filesDir, "app.log")
        }
    }

    fun log(tag: String, message: String) {
        val time = LocalTime.now().format(timeFormat)
        val newLog = "[$time] [$tag]: $message"
        _logs.update { current -> (listOf(newLog) + current).take(200) }
        android.util.Log.d(tag, message)
        try {
            val f = logFile ?: return
            if (f.length() > 2_000_000) f.writeText("")
            f.appendText("${System.currentTimeMillis()}|$newLog\n")
        } catch (_: Exception) {}
    }

    fun clear() {
        _logs.value = emptyList()
        try { logFile?.writeText("") } catch (_: Exception) {}
    }

    fun readFileLog(): String = try {
        logFile?.readText() ?: "(лог-файл не ініціалізовано)"
    } catch (e: Exception) {
        "Помилка читання: ${e.message}"
    }
}
