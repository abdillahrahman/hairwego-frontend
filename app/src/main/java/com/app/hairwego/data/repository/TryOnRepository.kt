package com.app.hairwego.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.app.hairwego.createCustomTempFile
import com.app.hairwego.data.Result
import com.app.hairwego.data.local.HistoryDao
import com.app.hairwego.data.local.TryOnEntity
import com.app.hairwego.data.local.TokenManager
import com.app.hairwego.data.remote.retrofit.ApiConfig
import com.app.hairwego.downloadAndSaveImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class TryOnRepository(private val context: Context, private val historyDao: HistoryDao) {

    suspend fun performVirtualTryOn(
        scanResultId: String,
        haircutName: String,
        faceImageUriString: String,
        hairstyleId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Check if try-on result already exists for this scan and haircut
            if (scanResultId.isNotEmpty()) {
                val existing = historyDao.getTryOn(scanResultId, haircutName)
                if (existing != null) {
                    return@withContext Result.Success(existing.resultImagePath)
                }
            }

            // 1. Get face image file from local URI
            val faceUri = Uri.parse(faceImageUriString)
            val faceFile = createCustomTempFile(context)
            context.contentResolver.openInputStream(faceUri)?.use { input ->
                FileOutputStream(faceFile).use { output ->
                    input.copyTo(output)
                }
            }

            // 2. Prepare multipart request parts
            val faceReqFile = faceFile.asRequestBody("image/*".toMediaTypeOrNull())
            val userImagePart = MultipartBody.Part.createFormData("user_image", faceFile.name, faceReqFile)

            val hairstyleIdBody = hairstyleId.toRequestBody("text/plain".toMediaTypeOrNull())
            val scanResultIdBody = scanResultId.toRequestBody("text/plain".toMediaTypeOrNull())

            // 3. Call the try-on API via main API service
            val tokenManager = TokenManager(context)
            val apiService = ApiConfig.getApiService(context, tokenManager)
            val apiResponse = apiService.tryOn(userImagePart, hairstyleIdBody, scanResultIdBody)

            if (apiResponse.isSuccessful) {
                val responseBody = apiResponse.body()
                if (responseBody != null && responseBody.status == "success") {
                    // Download the result image from server
                    val resultImageUrl = "${ApiConfig.BASE_URL}${responseBody.resultImage}"
                    val localPath = downloadAndSaveImage(context, resultImageUrl)

                    if (localPath.isEmpty()) {
                        return@withContext Result.Error("Failed to download result image")
                    }

                    // Save to Room DB only if it has a valid scanResultId (accessed from History)
                    if (scanResultId.isNotEmpty()) {
                        val tryOnEntity = TryOnEntity(
                            scanResultId = scanResultId,
                            haircutName = haircutName,
                            resultImagePath = localPath
                        )
                        historyDao.insertTryOn(tryOnEntity)
                    }

                    Result.Success(localPath)
                } else {
                    val errorMsg = responseBody?.message ?: "Unknown error"
                    Result.Error("Try-on failed: $errorMsg")
                }
            } else {
                val errorMsg = apiResponse.errorBody()?.string() ?: "Unknown API Error"
                Log.e("TryOn", "API Call Failed: ${apiResponse.code()} - $errorMsg")
                Result.Error("API Call Failed: ${apiResponse.code()}")
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Result.Error(e.message ?: "An unknown error occurred")
        }
    }
}
