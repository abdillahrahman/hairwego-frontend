package com.app.hairwego.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class ScanResultWithRecomendations(
    @Embedded val scanResult: ScanResultEntity,

    @Relation(
        parentColumn = "scan_result_id",
        entityColumn = "scan_result_id"
    )
    val recommendations: List<RecommendationEntity>,

    @Relation(
        parentColumn = "scan_result_id",
        entityColumn = "scan_result_id"
    )
    val tryOns: List<TryOnEntity> = emptyList(),

    @Relation(
        parentColumn = "scan_result_id",
        entityColumn = "scan_result_id"
    )
    val probabilities: List<ProbabilityEntity> = emptyList()
)
