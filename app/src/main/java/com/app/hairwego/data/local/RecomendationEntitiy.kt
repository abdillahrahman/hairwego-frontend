package com.app.hairwego.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recommendations",
    foreignKeys = [ForeignKey(
        entity = ScanResultEntity::class,
        parentColumns = ["scan_result_id"],
        childColumns = ["scan_result_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["scan_result_id"])]
)
data class RecommendationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "scan_result_id")
    val scanResultId: String,

    @ColumnInfo(name = "haircut_id")
    val haircutId: String,

    @ColumnInfo(name = "haircut_name")
    val haircutName: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "image")
    val image: String
)
