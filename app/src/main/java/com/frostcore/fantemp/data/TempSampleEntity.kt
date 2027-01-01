package com.frostcore.fantemp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "temp_samples")
data class TempSampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val batteryTempC: Float,
    val cpuTempC: Float? = null,
    val batteryLevel: Int = 0
)
