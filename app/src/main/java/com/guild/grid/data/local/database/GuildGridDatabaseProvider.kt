package com.guild.grid.data.local.database

import android.content.Context
import androidx.room.Room

object GuildGridDatabaseProvider {

    private const val DATABASE_NAME = "guild_grid.db"

    @Volatile
    private var instance: GuildGridDatabase? = null

    fun getDatabase(context: Context): GuildGridDatabase {
        return instance ?: synchronized(this) {
            instance ?: createDatabase(context).also { database ->
                instance = database
            }
        }
    }

    private fun createDatabase(context: Context): GuildGridDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            GuildGridDatabase::class.java,
            DATABASE_NAME
        ).build()
    }
}