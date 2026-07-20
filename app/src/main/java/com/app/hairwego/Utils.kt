package com.app.hairwego

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.app.hairwego.data.local.RecommendationEntity
import com.app.hairwego.data.local.ScanResultEntity
import com.app.hairwego.data.local.TryOnEntity
import com.app.hairwego.data.model.HistoryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.app.hairwego.data.local.ProbabilityEntity
import com.app.hairwego.data.remote.retrofit.ApiConfig

private const val MAXIMAL_SIZE = 1000000 //1 MB
private const val FILENAME_FORMAT = "yyyyMMdd_HHmmss"
private val timeStamp: String = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(Date())


@RequiresApi(Build.VERSION_CODES.Q)
fun File.reduceFileImage(): File {
    val originalFile = this
    val rotatedBitmap = BitmapFactory.decodeFile(originalFile.path)?.getRotatedBitmap(originalFile)

    if (rotatedBitmap == null) {
        Log.e("REDUCE_ERROR", "Failed to decode or rotate bitmap")
        return originalFile // fallback
    }

    var compressQuality = 100
    var streamLength: Int
    var compressedBytes: ByteArray

    do {
        val bmpStream = ByteArrayOutputStream()
        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, compressQuality, bmpStream)
        compressedBytes = bmpStream.toByteArray()
        streamLength = compressedBytes.size
        compressQuality -= 5
    } while (streamLength > MAXIMAL_SIZE && compressQuality > 5)

    val reducedFile = File(originalFile.parent, "reduced_${originalFile.name}")
    FileOutputStream(reducedFile).use { it.write(compressedBytes) }

    Log.d(
        "REDUCE_DEBUG",
        "Compressed ${originalFile.length()} → ${reducedFile.length()} bytes (quality: $compressQuality)"
    )

    return reducedFile
}


@RequiresApi(Build.VERSION_CODES.Q)
fun Bitmap.getRotatedBitmap(file: File): Bitmap? {
    val orientation = ExifInterface(file).getAttributeInt(
        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED
    )
    return when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(this, 90F)
        ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(this, 180F)
        ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(this, 270F)
        ExifInterface.ORIENTATION_NORMAL -> this
        else -> this
    }
}


fun rotateImage(source: Bitmap, angle: Float): Bitmap {
    val matrix = Matrix()
    matrix.postRotate(angle)
    return Bitmap.createBitmap(
        source, 0, 0, source.width, source.height, matrix, true
    )
}


fun createCustomTempFile(context: Context): File {
    val filesDir = context.externalCacheDir
    return File.createTempFile(timeStamp, ".jpg", filesDir)
}

data class MappedHistory(
    val scans: List<ScanResultEntity>,
    val recommendations: List<RecommendationEntity>,
    val tryOns: List<TryOnEntity>,
    val probabilities: List<ProbabilityEntity>
)

suspend fun mapToEntities(
    context: Context,
    response: HistoryResponse
): MappedHistory {
    val scanEntities = mutableListOf<ScanResultEntity>()
    val recommendationEntities = mutableListOf<RecommendationEntity>()
    val tryOnEntities = mutableListOf<TryOnEntity>()
    val probabilityEntities = mutableListOf<ProbabilityEntity>()


    response.forEach { (timestamp, scanList) ->
        scanList.forEach { dto ->
            val localPathScanImage =
                downloadAndSaveImage(context, "${ApiConfig.BASE_URL}${dto.scanImage}")
            val localPathScanImageCropped =
                downloadAndSaveImage(context, "${ApiConfig.BASE_URL}${dto.scanImageCropped}")
            val scanEntity = ScanResultEntity(
                scanResultId = dto.scanResultId,
                faceShape = dto.faceShape,
                hairType = dto.hairType,
                scanImage = localPathScanImage,
                scanImageCropped = localPathScanImageCropped,
                scanDate = dto.scanDate
            )
            scanEntities.add(scanEntity)

            dto.faceShapeProbabilities?.forEach { (label, percentage) ->
                probabilityEntities.add(
                    ProbabilityEntity(
                        scanResultId = dto.scanResultId,
                        category = "face_shape",
                        label = label,
                        percentage = percentage
                    )
                )
            }

            dto.hairTypeProbabilities?.forEach { (label, percentage) ->
                probabilityEntities.add(
                    ProbabilityEntity(
                        scanResultId = dto.scanResultId,
                        category = "hair_type",
                        label = label,
                        percentage = percentage
                    )
                )
            }

            dto.recommendations.forEach { rec ->
                val localPath =
                    downloadAndSaveImage(context, "${ApiConfig.BASE_URL}${rec.imagePath}")
                val recommendationEntity = RecommendationEntity(
                    scanResultId = dto.scanResultId,
                    haircutId = rec.haircutId,
                    haircutName = rec.haircutName,
                    description = rec.description,
                    image = localPath
                )
                recommendationEntities.add(recommendationEntity)
            }
            
            dto.tryonResults?.forEach { tryon ->
                val localPath =
                    downloadAndSaveImage(context, "${ApiConfig.BASE_URL}${tryon.resultImage}")
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val parsedTime = try {
                    dateFormat.parse(tryon.createdAt)?.time ?: System.currentTimeMillis()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }
                
                tryOnEntities.add(
                    TryOnEntity(
                        scanResultId = dto.scanResultId,
                        haircutName = tryon.haircutName,
                        resultImagePath = localPath,
                        createdAt = parsedTime
                    )
                )
            }
        }
    }

    return MappedHistory(scanEntities, recommendationEntities, tryOnEntities, probabilityEntities)
}

suspend fun downloadAndSaveImage(context: Context, imageUrl: String): String {
    return withContext(Dispatchers.IO) {
        try {
            val encodedUrl = imageUrl.replace(" ", "%20")
            val fileName = encodedUrl.substringAfterLast("/")
            val file = File(context.filesDir, fileName)
            
            if (file.exists() && file.length() > 0) {
                return@withContext file.absolutePath
            }

            val url = URL(encodedUrl)
            val connection = url.openConnection()
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()

            val input = connection.getInputStream()

            val output = FileOutputStream(file)
            input.copyTo(output)
            output.close()
            input.close()

            file.absolutePath
        } catch (e: Exception) {
            Log.e("ImageDownload", "Failed to download: $imageUrl", e)
            e.printStackTrace()
            ""
        }
    }
}




