package com.app.hairwego.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_result")
data class ScanResultEntity(
    @PrimaryKey
    @ColumnInfo(name = "scan_result_id")
    val scanResultId: String,

    @ColumnInfo(name = "face_shape")
    val faceShape: String,

    @ColumnInfo(name = "hair_type")
    val hairType: String,

    @ColumnInfo(name = "scan_date")
    val scanDate: String,

    @ColumnInfo(name = "scan_image")
    val scanImage: String,

    @ColumnInfo(name = "scan_image_cropped")
    val scanImageCropped: String
)

