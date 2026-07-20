package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class ScanResultDto(
    @SerializedName("scan_result_id")
    val scanResultId: String,

    @SerializedName("face_shape")
    val faceShape: String,

    @SerializedName("hair_type")
    val hairType: String,

    @SerializedName("scan_image")
    val scanImage: String,

    @SerializedName("scan_image_cropped")
    val scanImageCropped: String,

    @SerializedName("scan_date")
    val scanDate: String,

    @SerializedName("recommendations")
    val recommendations: List<RecommendationDto>,

    @SerializedName("tryon_results")
    val tryonResults: List<TryOnResultDto>? = null,

    @SerializedName("face_shape_probabilities")
    val faceShapeProbabilities: Map<String, String>? = null,

    @SerializedName("hair_type_probabilities")
    val hairTypeProbabilities: Map<String, String>? = null
)

