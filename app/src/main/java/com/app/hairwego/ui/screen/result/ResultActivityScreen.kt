package com.app.hairwego.ui.screen.result

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.app.hairwego.data.local.HairWeGoDatabase
import com.app.hairwego.data.local.TokenManager
import com.app.hairwego.data.local.TryOnEntity
import com.app.hairwego.data.model.PredictResponse
import com.app.hairwego.data.repository.HistoryRepository
import com.app.hairwego.ui.theme.HairwegoThemeWrapper
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ResultActivityScreen : ComponentActivity() {

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // enableEdgeToEdge()

        val responseJson = intent.getStringExtra("predictResponse")
        val faceUri = intent.getStringExtra("faceUri") ?: ""

        val gson = Gson()
        val predictResponse = gson.fromJson(responseJson, PredictResponse::class.java)

        val tokenManager = TokenManager(applicationContext)
        val dao = HairWeGoDatabase.getDatabase(applicationContext, applicationScope).historyDao()
        val repository = HistoryRepository(applicationContext, tokenManager)

        setContent {
            val scanId = predictResponse.scanResultId ?: ""
            val tryOns by dao.getTryOnsFlow(scanId).collectAsState(initial = emptyList<TryOnEntity>())

            HairwegoThemeWrapper(context = applicationContext) {
                ResultScreen(
                    scanResultId = scanId,
                    faceShape = predictResponse.faceShape,
                    hairType = predictResponse.hairType,
                    predictionConfidence = predictResponse.confidence,
                    faceImage = predictResponse.imageScan,
                    recommendations = predictResponse.rekomendasi,
                    faceUri = faceUri,
                    faceShapeProbabilities = predictResponse.faceShapeProbabilities,
                    hairTypeProbabilities = predictResponse.hairTypeProbabilities,
                    tryOns = tryOns
                )
            }
        }

        applicationScope.launch {
            try {
                repository.fetchAndSaveHistory(dao)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
