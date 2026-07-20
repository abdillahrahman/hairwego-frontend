package com.app.hairwego.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

import androidx.room.ForeignKey

@Entity(
    tableName = "try_ons",
    foreignKeys = [ForeignKey(
        entity = ScanResultEntity::class,
        parentColumns = ["scan_result_id"],
        childColumns = ["scan_result_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["scan_result_id"]), Index(value = ["haircut_name"])]
)
data class TryOnEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "scan_result_id")
    val scanResultId: String,

    @ColumnInfo(name = "haircut_name")
    val haircutName: String,

    @ColumnInfo(name = "result_image_path")
    val resultImagePath: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
