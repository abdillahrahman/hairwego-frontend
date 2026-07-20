package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class PredictResponse(

	@field:SerializedName("scan_result_id")
	val scanResultId: String? = null,

	@field:SerializedName("image_scan")
	val imageScan: String,

	@field:SerializedName("face_shape_confidence")
	val confidence: String,

	@field:SerializedName("face_shape")
	val faceShape: String,

	@field:SerializedName("hair_type")
	val hairType: String,


	@field:SerializedName("rekomendasi")
	val rekomendasi: List<RekomendasiItem>,

	@field:SerializedName("face_shape_probabilities")
	val faceShapeProbabilities: Map<String, String>? = null,

	@field:SerializedName("hair_type_probabilities")
	val hairTypeProbabilities: Map<String, String>? = null
)

data class RekomendasiItem(

	@field:SerializedName("haircut_id")
	val haircut_id: String,

	@field:SerializedName("image_path")
	val image_path: String,

	@field:SerializedName("haircut_name")
	val haircut_name: String,

	@field:SerializedName("description")
	val description: String
)
