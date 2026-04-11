package com.thevercet.sever.data.database

import androidx.room.TypeConverter
import com.thevercet.sever.data.local.DirectiveClass
import com.thevercet.sever.data.local.DirectiveStatus
import com.thevercet.sever.data.local.ThreatLevel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromDirectiveClass(value: DirectiveClass): String = value.name

    @TypeConverter
    fun toDirectiveClass(value: String): DirectiveClass = DirectiveClass.valueOf(value)

    @TypeConverter
    fun fromThreatLevel(value: ThreatLevel): String = value.name

    @TypeConverter
    fun toThreatLevel(value: String): ThreatLevel = ThreatLevel.valueOf(value)

    @TypeConverter
    fun fromDirectiveStatus(value: DirectiveStatus): String = value.name

    @TypeConverter
    fun toDirectiveStatus(value: String): DirectiveStatus = DirectiveStatus.valueOf(value)

    @TypeConverter
    fun fromPerformanceLog(value: List<Boolean>): String = Gson().toJson(value)

    @TypeConverter
    fun toPerformanceLog(value: String): List<Boolean> {
        val type = object : TypeToken<List<Boolean>>() {}.type
        return Gson().fromJson(value, type)
    }
}
