package com.app.hairwego.ui.screen.result

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.ahmetocak.shoppingapp.presentation.designsystem.theme.HairwegoAppTheme
import com.app.hairwego.data.local.TokenManager
import com.app.hairwego.data.local.TryOnEntity
import com.app.hairwego.data.model.AiRankedItem
import com.app.hairwego.data.model.AiRecommendRequest
import com.app.hairwego.data.model.HaircutItem
import com.app.hairwego.data.model.RekomendasiItem
import com.app.hairwego.data.remote.retrofit.ApiConfig
import com.app.hairwego.ui.screen.tryon.TryOnActivityScreen
import com.app.hairwego.ui.theme.AccentGold
import com.app.hairwego.ui.theme.AccentGoldDark
import com.app.hairwego.ui.theme.DeepPurple
import com.app.hairwego.ui.theme.RichPurple
import kotlinx.coroutines.launch
import java.io.File


@Composable
fun ResultScreen(
    scanResultId: String,
    faceShape: String,
    hairType: String,
    predictionConfidence: String,
    faceImage: String,
    recommendations: List<RekomendasiItem>,
    faceUri: String,
    faceShapeProbabilities: Map<String, String>? = null,
    hairTypeProbabilities: Map<String, String>? = null,
    tryOns: List<TryOnEntity> = emptyList()
) {

    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var userPrompt by remember { mutableStateOf("") }
    var isAiLoading by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiResult by remember { mutableStateOf<com.app.hairwego.data.model.AiRecommendResponse?>(null) }

    val aiRankedWithFull: List<Pair<RekomendasiItem, AiRankedItem>> = remember(aiResult, recommendations) {
        aiResult?.rankedRecommendations?.mapNotNull { ranked ->
            val original = recommendations.find { it.haircut_id == ranked.haircutId }
            if (original != null) Pair(original, ranked) else null
        } ?: emptyList()
    }

    fun requestAiRecommendation(tokenManager: TokenManager) {
        if (userPrompt.isBlank()) return
        keyboardController?.hide()
        isAiLoading = true
        aiError = null
        aiResult = null



        coroutineScope.launch {
            try {
                val apiService = ApiConfig.getApiService(context, tokenManager)
                val haircutItems = recommendations.map { rec ->
                    HaircutItem(
                        haircutId = rec.haircut_id,
                        haircutName = rec.haircut_name,
                        description = rec.description
                    )
                }
                val response = apiService.getAiRecommendation(
                    AiRecommendRequest(
                        faceShape = faceShape,
                        hairType = hairType,
                        userPrompt = userPrompt,
                        haircuts = haircutItems
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    aiResult = response.body()
                } else {
                    aiError = "Gagal mendapatkan rekomendasi AI. Coba lagi."
                }
            } catch (e: Exception) {
                aiError = "Terjadi kesalahan: ${e.localizedMessage ?: "Koneksi bermasalah"}"
            } finally {
                isAiLoading = false
            }
        }
    }

    val heroImageModel: Any = remember(faceUri, faceImage) {
        when {
            faceUri.isNotBlank() && faceUri.startsWith("content://") -> Uri.parse(faceUri)
            faceUri.isNotBlank() && File(faceUri).exists() -> File(faceUri)
            faceImage.isNotBlank() -> ApiConfig.BASE_URL + faceImage
            else -> ""
        }
    }

    // Trigger animation on composition
    var animationStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animationStarted = true }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── Hero Face Image Card ─────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                AsyncImage(
                    model = heroImageModel,
                    contentDescription = "Detected Face Shape",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 28.dp,
                                bottomEnd = 28.dp
                            )
                        ),
                    contentScale = ContentScale.Crop
                )

                // Gradient overlay at the bottom of the image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .align(Alignment.BottomCenter)
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 28.dp,
                                bottomEnd = 28.dp
                            )
                        )
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Text overlay on gradient
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "Analysis Complete",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentGold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your Face Analysis",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // ── Analysis Result Cards ────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Face Shape Card
                AnalysisCard(
                    icon = Icons.Rounded.Face,
                    label = "Face Shape",
                    value = faceShape,
                    probabilities = faceShapeProbabilities,
                    animationStarted = animationStarted
                )

                // Hair Type Card
                AnalysisCard(
                    icon = Icons.Rounded.Grain,
                    label = "Hair Type",
                    value = hairType,
                    probabilities = hairTypeProbabilities,
                    animationStarted = animationStarted
                )
            }
        }

        // ── Section Header: Recommendations ─────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCut,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Recommended Hairstyles",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            // Decorative accent bar
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, top = 6.dp)
                    .width(60.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(AccentGold, AccentGoldDark.copy(alpha = 0.3f))
                        )
                    )
            )
        }

        item {
            AiPromptSection(
                userPrompt = userPrompt,
                onPromptChange = { userPrompt = it },
                isLoading = isAiLoading,
                errorMessage = aiError,
                hasResult = aiResult != null,
                aiSummary = aiResult?.aiSummary,
                onSubmit = { requestAiRecommendation(tokenManager) },
                onReset = {
                    aiResult = null
                    aiError = null
                    userPrompt = ""
                }
            )
        }

        if (aiResult != null) {
            itemsIndexed(aiRankedWithFull) { index, (original, ranked) ->
                val tryOn = tryOns.find { it.haircutName == original.haircut_name }
                HaircutCard(
                    recommendation = original,
                    index = index,
                    faceUri = faceUri,
                    tryOn = tryOn,
                    aiRankedItem = ranked
                ) {
                    val intent = Intent(context, TryOnActivityScreen::class.java).apply {
                        putExtra("scanResultId", scanResultId)
                        putExtra("faceUri", faceUri)
                        putExtra("hairstyleId", original.haircut_id)
                        putExtra("haircutName", original.haircut_name)
                        putExtra("isFromHistory", false)
                    }
                    context.startActivity(intent)
                }
            }
        } else {
            itemsIndexed(recommendations) { index, item ->
                val tryOn = tryOns.find { it.haircutName == item.haircut_name }
                HaircutCard(
                    recommendation = item,
                    index = index,
                    faceUri = faceUri,
                    tryOn = tryOn,
                    aiRankedItem = null
                ) {
                    val intent = Intent(context, TryOnActivityScreen::class.java).apply {
                        putExtra("scanResultId", scanResultId)
                        putExtra("faceUri", faceUri)
                        putExtra("hairstyleId", item.haircut_id)
                        putExtra("haircutName", item.haircut_name)
                        putExtra("isFromHistory", false)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }
}


// ── Analysis Card Component ──────────────────────────────────────────────────
@Composable
fun AnalysisCard(
    icon: ImageVector,
    label: String,
    value: String,
    probabilities: Map<String, String>? = null,
    animationStarted: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepPurple, RichPurple)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = value,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Probability bars
                if (!probabilities.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    probabilities.forEach { (key, rawValue) ->
                        val percentage = rawValue
                            .replace("%", "")
                            .trim()
                            .toFloatOrNull()
                            ?.div(100f) ?: 0f

                        val animatedWidth by animateFloatAsState(
                            targetValue = if (animationStarted) percentage else 0f,
                            animationSpec = tween(durationMillis = 800, delayMillis = 200),
                            label = "prob_bar_$key"
                        )

                        Column(modifier = Modifier.padding(vertical = 3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = key,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = rawValue,
                                    fontSize = 12.sp,
                                    color = AccentGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedWidth)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(DeepPurple, AccentGold)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun AiPromptSection(
    userPrompt: String,
    onPromptChange: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    hasResult: Boolean,
    aiSummary: String?,
    onSubmit: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DeepPurple.copy(alpha = 0.08f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(DeepPurple, RichPurple))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sesuaikan dengan AI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ceritakan preferensimu untuk rekomendasi yang lebih personal",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
                if (hasResult) {
                    IconButton(onClick = onReset, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Reset",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = userPrompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Misal: gaya rapi untuk kerja kantoran, tidak terlalu pendek...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    cursorColor = AccentGold
                ),
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                enabled = !isLoading,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = userPrompt.isNotBlank() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = if (userPrompt.isNotBlank() && !isLoading)
                                Brush.horizontalGradient(colors = listOf(DeepPurple, RichPurple))
                            else
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DeepPurple.copy(alpha = 0.4f),
                                        RichPurple.copy(alpha = 0.4f)
                                    )
                                ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = AccentGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AI sedang menganalisis...",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasResult) "Perbarui Saran AI" else "Dapatkan Saran AI",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Pesan error
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "⚠️ $errorMessage",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    lineHeight = 18.sp
                )
            }

            // AI Summary setelah ada hasil
            AnimatedVisibility(
                visible = aiSummary != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                if (aiSummary != null) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            AccentGold.copy(alpha = 0.12f),
                                            AccentGoldDark.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = AccentGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ringkasan AI",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentGold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = aiSummary,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 19.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ── Haircut Card Component ───────────────────────────────────────────────────
@Composable
fun HaircutCard(
    recommendation: RekomendasiItem,
    index: Int = 0,
    faceUri: String = "",
    tryOn: TryOnEntity? = null,
    aiRankedItem: AiRankedItem? = null,
    onTryOnClick: () -> Unit = {}
) {
    val fullImageUrl = ApiConfig.BASE_URL + recommendation.image_path
    val context = LocalContext.current

    // Build a cached image request with shimmer placeholder
    val imageRequest = remember(fullImageUrl) {
        ImageRequest.Builder(context)
            .data(fullImageUrl)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(300)
            .build()
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.background(Color.Transparent)) {
            // Haircut image with overlay name
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
            ) {
                SubcomposeAsyncImage(
                    model = imageRequest,
                    contentDescription = recommendation.haircut_name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    loading = {
                        ShimmerPlaceholder(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        )
                    }
                )

                // Gradient overlay at the bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.75f)
                                )
                            )
                        )
                )

                // Number badge
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentGold)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }

                if (aiRankedItem != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepPurple, RichPurple)
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI Pick · ${aiRankedItem.matchScore}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Haircut name on image overlay
                Text(
                    text = recommendation.haircut_name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 25.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Description section
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-16).dp)
                        .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = recommendation.description,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (aiRankedItem != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            DeepPurple.copy(alpha = 0.08f),
                                            RichPurple.copy(alpha = 0.05f)
                                        )
                                    )
                                )
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AccentGold,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = aiRankedItem.aiReason,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (tryOn != null) {
                        // ── Try-On Result Section ──
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Virtual Try-On Result",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = AccentGold
                            )
                        }
                        AsyncImage(
                            model = File(tryOn.resultImagePath),
                            contentDescription = "Try-On Result",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // ── Try-On Button ──
                        Button(
                            onClick = onTryOnClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(DeepPurple, RichPurple)
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = AccentGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Try This Style",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Shimmer Placeholder ──────────────────────────────────────────────────────
@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color.LightGray.copy(alpha = 0.3f),
            Color.LightGray.copy(alpha = 0.6f),
            Color.LightGray.copy(alpha = 0.3f)
        ),
        start = Offset(translateAnim - 500f, translateAnim - 500f),
        end = Offset(translateAnim, translateAnim)
    )

    Box(
        modifier = modifier.background(shimmerBrush)
    )
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    val sampleRecommendations = listOf(
        RekomendasiItem(
            haircut_id = "",
            image_path = "",
            haircut_name = "Buzz Cut",
            description = "A very short haircut where the hair is clipped close to the head."
        ),
        RekomendasiItem(
            haircut_id = "",
            image_path = "",
            haircut_name = "Side Part",
            description = "A classic and versatile haircut suitable for many face shapes."
        )
    )
    HairwegoAppTheme() {
        ResultScreen(
            scanResultId = "asdas",
            faceShape = "Oval",
            hairType = "Straight",
            predictionConfidence = "98%",
            faceImage = "",
            recommendations = sampleRecommendations,
            faceUri = ""
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HaircutCardPreview() {
    val sampleRecommendation = RekomendasiItem(
        haircut_id = "",
        image_path = "",
        haircut_name = "Undercut",
        description = "A haircut that features short hair on the sides and back, and longer hair on top."
    )
    HairwegoAppTheme {
        HaircutCard(recommendation = sampleRecommendation)
    }
}
