package com.guild.grid.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.guild.grid.data.local.dao.TableDao
import com.guild.grid.data.local.entity.CellEntity
import com.guild.grid.data.local.entity.ColumnEntity
import com.guild.grid.data.local.entity.RowEntity
import com.guild.grid.data.local.entity.TableEntity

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
}