package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskCategory(val label: String) {
  WORK("Work"),
  PERSONAL("Personal"),
  HEALTH("Health"),
  ERRANDS("Errands"),
  FOCUS("Focus");

  companion object {
    fun fromLabel(label: String): TaskCategory =
      entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: PERSONAL
  }
}

enum class TaskFilter {
  ALL,
  PENDING,
  DONE,
}

@Entity(tableName = "tasks")
data class TaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val notes: String = "",
  val category: String = TaskCategory.PERSONAL.label,
  val targetHour: Int,
  val targetMinute: Int,
  val isDone: Boolean = false,
  val alarmEnabled: Boolean = true,
  val snoozedUntilEpochMs: Long? = null,
  val alarmDismissedSignature: String? = null,
  val createdAtEpochMs: Long = System.currentTimeMillis(),
)
