package com.app.hairwego.data.repository

import android.content.Context
import com.app.hairwego.data.local.HistoryDao
import com.app.hairwego.data.local.TokenManager
import com.app.hairwego.data.remote.retrofit.ApiConfig
import com.app.hairwego.mapToEntities

class HistoryRepository(
    private val context: Context,
    private val tokenManager: TokenManager
) {
    suspend fun fetchAndSaveHistory(dao: HistoryDao) {
        val apiService = ApiConfig.getApiService(context, tokenManager)
        val response = apiService.getHistory()
        val mapped = mapToEntities(context, response)

        mapped.scans.forEach { dao.insertScanResult(it) }
        dao.insertRecommendations(mapped.recommendations)
        mapped.tryOns.forEach { dao.insertTryOn(it) }
        dao.insertProbabilities(mapped.probabilities)
    }

    fun isHistoryFetched(): Boolean {
        val prefs = context.getSharedPreferences("history_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("isHistoryFetched", false)
    }

    fun setHistoryFetched(fetched: Boolean) {
        val prefs = context.getSharedPreferences("history_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("isHistoryFetched", fetched).apply()
    }

    suspend fun clearLocalHistory(dao: HistoryDao) {
        dao.clearAllProbabilities()
        dao.clearAllTryOns()
        dao.clearAllRecommendations()
        dao.clearAllScanResult()
        setHistoryFetched(false)
    }

    suspend fun deleteHistoryById(id: String, dao: HistoryDao): Boolean {
        val apiService = ApiConfig.getApiService(context, tokenManager)
        val response = apiService.deleteHistory(id)
        return if (response.isSuccessful) {
            dao.deleteHistoryAndRecommendations(id)
            true
        } else {
            false
        }
    }

}