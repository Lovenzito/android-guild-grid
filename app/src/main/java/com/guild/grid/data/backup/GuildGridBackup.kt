package com.guild.grid.data.backup

const val GUILD_GRID_BACKUP_VERSION = 1

data class GuildGridBackup(
    val version: Int = GUILD_GRID_BACKUP_VERSION,
    val tables: List<BackupTable>,
    val columns: List<BackupColumn>,
    val rows: List<BackupRow>,
    val cells: List<BackupCell>,
    val folders: List<BackupFolder> = emptyList()
)

data class BackupTable(
    val id: String,
    val name: String,
    val templateKey: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val folderId: String?,
    val isFavorite: Boolean
)

data class BackupColumn(
    val id: String,
    val tableId: String,
    val name: String,
    val type: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?
)

data class BackupRow(
    val id: String,
    val tableId: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?
)

data class BackupCell(
    val id: String,
    val tableId: String,
    val rowId: String,
    val columnId: String,
    val value: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class BackupFolder(
    val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?
)
