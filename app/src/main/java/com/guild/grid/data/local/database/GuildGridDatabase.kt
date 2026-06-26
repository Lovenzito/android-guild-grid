package com.guild.grid.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.guild.grid.data.local.dao.TableDao
import com.guild.grid.data.local.entity.CellEntity
import com.guild.grid.data.local.entity.ColumnEntity
import com.guild.grid.data.local.entity.RowEntity
import com.guild.grid.data.local.entity.TableEntity
import com.guild.grid.data.local.dao.CellDao
import com.guild.grid.data.local.dao.ColumnDao
import com.guild.grid.data.local.dao.RowDao

@Database(
    entities = [
        TableEntity::class,
        ColumnEntity::class,
        RowEntity::class,
        CellEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GuildGridDatabase : RoomDatabase() {

    abstract fun tableDao(): TableDao

    abstract fun columnDao(): ColumnDao

    abstract fun rowDao(): RowDao

    abstract fun cellDao(): CellDao
}