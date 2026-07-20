package com.app.hairwego.data.repository

import android.content.Context
import com.app.hairwego.data.local.HairWeGoDatabase
import com.app.hairwego.data.local.ScanResultWithRecomendations
import com.app.hairwego.data.local.TryOnEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class HistoryDetailRepository(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob())
    private val dao = HairWeGoDatabase.getDatabase(context, applicationScope).historyDao()

    suspend fun getDetail(resultScanId: String): ScanResultWithRecomendations? {
        return dao.getHistoryDetail(resultScanId)
    }

    suspend fun getTryOns(resultScanId: String): List<TryOnEntity> {
        return dao.getTryOnsByScanResultId(resultScanId)
    }

    fun getTryOnsFlow(resultScanId: String): kotlinx.coroutines.flow.Flow<List<TryOnEntity>> {
        return dao.getTryOnsFlow(resultScanId)
    }
}