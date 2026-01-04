package com.soundflux.data.room

import androidx.room.TypeConverter

class RoomConverters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String =
        value?.joinToString(separator = "|") ?: ""

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        value?.takeIf { it.isNotBlank() }?.split("|") ?: emptyList()

    @TypeConverter
    fun fromLongList(value: List<Long>?): String =
        value?.joinToString(separator = "|") { long ->
            "0x${long.toString(16)}"
        } ?: ""

    @TypeConverter
    fun toLongList(value: String?): List<Long> =
        value?.takeIf { it.isNotBlank() }
            ?.split("|")
            ?.mapNotNull { token ->
                token.removePrefix("0x").removePrefix("#").let {
                    runCatching { it.toLong(16) }.getOrNull()
                }
            } ?: emptyList()
}

