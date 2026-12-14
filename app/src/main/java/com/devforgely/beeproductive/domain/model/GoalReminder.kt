package com.devforgely.beeproductive.domain.model

import java.time.LocalDate
import java.time.ZonedDateTime

fun nextReminderAt(
    scheduledDate: LocalDate,
    timeSlot: HabitTimeSlot,
    repeat: HabitRepeat,
    keepUntilComplete: Boolean,
    now: ZonedDateTime,
): ZonedDateTime? {
    val zone = now.zone
    fun at(day: LocalDate): ZonedDateTime = day.atTime(timeSlot.reminderHour, 0).atZone(zone)
    var day = scheduledDate
    val today = now.toLocalDate()
    if (day.isBefore(today)) day = today
    if (!at(day).isAfter(now)) day = day.plusDays(1)
    repeat(370) {
        if (!day.isBefore(scheduledDate) && dueOn(repeat, scheduledDate, keepUntilComplete, day)) {
            return at(day)
        }
        day = day.plusDays(1)
    }
    return null
}
