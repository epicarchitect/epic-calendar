package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.LocalDate

interface SelectableDates {
    fun isSelectableDate(date: LocalDate): Boolean

    companion object {
        val All: SelectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = true
        }
    }
}
