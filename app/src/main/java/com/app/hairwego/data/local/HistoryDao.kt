package com.app.hairwego.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanResult(scan: ScanResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<RecommendationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTryOn(tryOn: TryOnEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProbabilities(probabilities: List<ProbabilityEntity>)

    @Query("SELECT * FROM try_ons WHERE scan_result_id = :scanResultId AND haircut_name = :haircutName LIMIT 1")
    suspend fun getTryOn(scanResultId: String, haircutName: String): TryOnEntity?

    @Query("SELECT * FROM try_ons WHERE scan_result_id = :scanResultId")
    suspend fun getTryOnsByScanResultId(scanResultId: String): List<TryOnEntity>

    @Query("SELECT * FROM try_ons WHERE scan_result_id = :scanResultId")
    fun getTryOnsFlow(scanResultId: String): Flow<List<TryOnEntity>>

    @Transaction
    @Query("SELECT * FROM scan_result ORDER BY scan_date DESC")
    fun getAllHistory(): Flow<List<ScanResultWithRecomendations>>

    @Transaction
    @Query("SELECT * FROM scan_result WHERE scan_result_id = :scanResultId")
    suspend fun getHistoryDetail(scanResultId: String): ScanResultWithRecomendations?

    @Query("DELETE FROM scan_result")
    suspend fun clearAllScanResult()

    @Query("DELETE FROM recommendations")
    suspend fun clearAllRecommendations()

    @Query("DELETE FROM try_ons")
    suspend fun clearAllTryOns()

    @Query("DELETE FROM probabilities")
    suspend fun clearAllProbabilities()

    @Query("DELETE FROM scan_result WHERE scan_result_id = :id")
    suspend fun deleteHistoryById(id: String)

    @Query("DELETE FROM recommendations WHERE scan_result_id = :id")
    suspend fun deleteRecommendationsByScanResultId(id: String)

    @Query("DELETE FROM try_ons WHERE scan_result_id = :id")
    suspend fun deleteTryOnsByScanResultId(id: String)

    @Transaction
    suspend fun deleteHistoryAndRecommendations(id: String) {
        deleteTryOnsByScanResultId(id)
        deleteRecommendationsByScanResultId(id)
        deleteHistoryById(id)
    }

}