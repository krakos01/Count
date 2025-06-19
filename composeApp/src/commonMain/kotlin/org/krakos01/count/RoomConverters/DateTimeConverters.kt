package org.krakos01.count.RoomConverters

import androidx.room.TypeConverter
import kotlinx.datetime.LocalDateTime

class DateTimeConverters {
    @TypeConverter
    fun fromString(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it)}
    }

    @TypeConverter
    fun toString(date: LocalDateTime?): String? {
        return date?.toString()
    }
}