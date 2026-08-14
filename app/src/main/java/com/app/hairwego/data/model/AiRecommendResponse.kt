package com.app.hairwego.data.model

import com.google.gson.annotations.SerializedName

data class AiRecommendResponse(
    @field:SerializedName("ai_summary")
    val aiSummary: String,

    @field:SerializedName("ranked_recommendations")
    val rankedRecommendations: List<AiRankedItem>
)

data class AiRankedItem(
    @field:SerializedName("haircut_id")
    val haircutId: String,

    @field:SerializedName("haircut_name")
    val haircutName: String,

    @field:SerializedName("ai_reason")
    val aiReason: String,

    @field:SerializedName("match_score")
    val matchScore: Int
)
