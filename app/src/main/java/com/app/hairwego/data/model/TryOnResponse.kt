package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class TryOnResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("result_image")
    val resultImage: String,

    @SerializedName("hairstyle_name")
    val hairstyleName: String,

    @SerializedName("message")
    val message: String
)
