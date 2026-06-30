package com.guild.grid.presentation.home

private const val MinuteMillis = 60_000L
private const val HourMillis = 60L * MinuteMillis
private const val DayMillis = 24L * HourMillis
private const val WeekMillis = 7L * DayMillis
private const val MonthMillis = 30L * DayMillis
private const val YearMillis = 365L * DayMillis

internal fun formatRelativeUpdatedLabel(
    updatedAtMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val elapsedMillis = (nowMillis - updatedAtMillis).coerceAtLeast(0L)

    return when {
        elapsedMillis < MinuteMillis -> {
            "Atualizado agora"
        }

        elapsedMillis < HourMillis -> {
            val minutes = elapsedMillis / MinuteMillis
            "Atualizado há $minutes min"
        }

        elapsedMillis < DayMillis -> {
            val hours = elapsedMillis / HourMillis
            "Atualizado há $hours h"
        }

        elapsedMillis < WeekMillis -> {
            val days = elapsedMillis / DayMillis
            "Atualizado há ${days.toPluralUnit("dia", "dias")}"
        }

        elapsedMillis < MonthMillis -> {
            val weeks = elapsedMillis / WeekMillis
            "Atualizado há ${weeks.toPluralUnit("semana", "semanas")}"
        }

        elapsedMillis < YearMillis -> {
            val months = elapsedMillis / MonthMillis
            "Atualizado há ${months.toPluralUnit("mês", "meses")}"
        }

        else -> {
            val years = elapsedMillis / YearMillis
            "Atualizado há ${years.toPluralUnit("ano", "anos")}"
        }
    }
}

private fun Long.toPluralUnit(
    singular: String,
    plural: String
): String {
    return if (this == 1L) {
        "$this $singular"
    } else {
        "$this $plural"
    }
}
