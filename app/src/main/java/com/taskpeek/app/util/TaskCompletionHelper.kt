package com.taskpeek.app.util

import android.content.Context
import com.taskpeek.app.data.AppDatabase
import com.taskpeek.app.data.Task
import com.taskpeek.app.overlay.TaskOverlayManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object TaskCompletionHelper {

    private val dbDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

    /**
     * Marks a task completed/incomplete, generates the next occurrence if completing a repeating task,
     * and refreshes the unlock overlay cache.
     */
    suspend fun setCompleted(context: Context, database: AppDatabase, task: Task, isCompleted: Boolean) {
        val completedTime = if (isCompleted) System.currentTimeMillis() else 0L
        database.taskDao().setTaskCompletedWithTime(task.id, isCompleted, completedTime)

        if (isCompleted && task.repeatSchedule != "Does not repeat" && task.repeatSchedule.isNotBlank()) {
            scheduleNextOccurrence(database, task)
        }

        TaskOverlayManager.invalidateCache()
        TaskOverlayManager.warmCache(context)
    }

    private suspend fun scheduleNextOccurrence(database: AppDatabase, task: Task) {
        val baseDate = try {
            LocalDate.parse(task.date, dbDateFormatter)
        } catch (e: Exception) {
            LocalDate.now()
        }

        val nextDate = when (task.repeatSchedule) {
            "Daily" -> baseDate.plusDays(1)
            "Weekly" -> baseDate.plusWeeks(1)
            "Monthly" -> baseDate.plusMonths(1)
            else -> return
        }

        val nextDateStr = nextDate.format(dbDateFormatter)
        val existingOnNextDate = database.taskDao().getTasksForDate(nextDateStr)
        val alreadyExists = existingOnNextDate.any {
            it.title == task.title && !it.isCompleted
        }
        if (!alreadyExists) {
            database.taskDao().insertTask(
                task.copy(
                    id = 0,
                    date = nextDateStr,
                    isCompleted = false,
                    completedAt = 0L,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}
