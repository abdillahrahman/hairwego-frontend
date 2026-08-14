package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class AiRecommendRequest(
    @field:SerializedName("face_shape")
    val faceShape: String,

    @field:SerializedName("hair_type")
    val hairType: String,

    @field:SerializedName("user_prompt")
    val userPrompt: String,

    @field:SerializedName("haircuts")
    val haircuts: List<HaircutItem>
)

data class HaircutItem(
    @field:SerializedName("haircut_id")
    val haircutId: String,

    @field:SerializedName("haircut_name")
    val haircutName: String,

    @field:SerializedName("description")
    val description: String
)
