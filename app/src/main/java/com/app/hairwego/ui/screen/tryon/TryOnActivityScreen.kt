package com.app.hairwego.ui.screen.tryon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.app.hairwego.ui.theme.HairwegoThemeWrapper

class TryOnActivityScreen : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scanResultId = intent.getStringExtra("scanResultId") ?: ""
        val faceUri = intent.getStringExtra("faceUri") ?: ""
        val hairstyleId = intent.getStringExtra("hairstyleId") ?: ""
        val haircutName = intent.getStringExtra("haircutName") ?: ""
        val isFromHistory = intent.getBooleanExtra("isFromHistory", false)

        setContent {
            HairwegoThemeWrapper(context = applicationContext) {
                TryOnScreen(
                    scanResultId = scanResultId,
                    haircutName = haircutName,
                    faceUri = faceUri,
                    hairstyleId = hairstyleId,
                    isFromHistory = isFromHistory,
                    onBack = { finish() }
                )
            }
        }
    }
}
