package com.guild.grid.core.navigation

object GuildRoutes {
    const val HOME = "home"
    const val CREATE_TABLE = "create_table"
    const val TRASH = "trash"

    private const val TABLE = "table"
    const val TABLE_ID_ARG = "tableID"
    const val TABLE_DETAIL = "$TABLE/{$TABLE_ID_ARG}"

    fun tableDetail(tableID: String): String {
        return "$TABLE/$tableID"
    }
}
