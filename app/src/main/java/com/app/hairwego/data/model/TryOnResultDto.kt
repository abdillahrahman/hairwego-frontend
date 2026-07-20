package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class TryOnResultDto(
    @SerializedName("tryon_id")
    val tryonId: String,

    @SerializedName("haircut_id")
    val haircutId: String,

    @SerializedName("haircut_name")
    val haircutName: String,

    @SerializedName("result_image")
    val resultImage: String,

    @SerializedName("created_at")
    val createdAt: String
)
