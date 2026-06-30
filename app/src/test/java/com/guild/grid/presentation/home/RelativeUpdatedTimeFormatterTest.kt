package com.guild.grid.presentation.home

import org.junit.Assert.assertEquals
import org.junit.Test

class RelativeUpdatedTimeFormatterTest {

    private val nowMillis = 1_700_000_000_000L

    @Test
    fun formatsRecentUpdatesAsNow() {
        assertEquals(
            "Atualizado agora",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - 59_000L,
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsFutureClockSkewAsNow() {
        assertEquals(
            "Atualizado agora",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis + 10_000L,
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsMinutes() {
        assertEquals(
            "Atualizado há 1 min",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - 60_000L,
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 12 min",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (12L * 60_000L),
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsHours() {
        assertEquals(
            "Atualizado há 1 h",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (60L * 60_000L),
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 8 h",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (8L * 60L * 60_000L),
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsDays() {
        assertEquals(
            "Atualizado há 1 dia",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - dayMillis,
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 6 dias",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (6L * dayMillis),
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsWeeks() {
        assertEquals(
            "Atualizado há 1 semana",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (7L * dayMillis),
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 4 semanas",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (29L * dayMillis),
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsMonths() {
        assertEquals(
            "Atualizado há 1 mês",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (30L * dayMillis),
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 11 meses",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (11L * 30L * dayMillis),
                nowMillis = nowMillis
            )
        )
    }

    @Test
    fun formatsYears() {
        assertEquals(
            "Atualizado há 1 ano",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (365L * dayMillis),
                nowMillis = nowMillis
            )
        )
        assertEquals(
            "Atualizado há 2 anos",
            formatRelativeUpdatedLabel(
                updatedAtMillis = nowMillis - (2L * 365L * dayMillis),
                nowMillis = nowMillis
            )
        )
    }
}

private const val dayMillis = 24L * 60L * 60_000L
