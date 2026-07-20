package com.app.hairwego.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "probabilities",
    foreignKeys = [ForeignKey(
        entity = ScanResultEntity::class,
        parentColumns = ["scan_result_id"],
        childColumns = ["scan_result_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["scan_result_id"])]
)
data class ProbabilityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "scan_result_id")
    val scanResultId: String,

    @ColumnInfo(name = "category")
    val category: String, // "face_shape" or "hair_type"

    @ColumnInfo(name = "label")
    val label: String,    // e.g., "oval", "square", "curly", "straight"

    @ColumnInfo(name = "percentage")
    val percentage: String
)
