package com.orionst.homebookkeeper.core.database

import androidx.room.TypeConverter

internal class Converters {
    @TypeConverter
    fun fromListToString(list: List<String>?): String {
        return list?.joinToString(";;;").orEmpty()
    }

    @TypeConverter
    fun fromStringToList(value: String?): List<String> {
        return if (!value.isNullOrBlank()) {
            value
                .split(";;;")
                .filter { it.isNotBlank() }
        } else {
            emptyList()
        }
    }
}
