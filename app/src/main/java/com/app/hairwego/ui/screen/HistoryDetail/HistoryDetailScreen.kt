package com.app.hairwego.ui.screen.HistoryDetail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ahmetocak.shoppingapp.presentation.designsystem.theme.HairwegoAppTheme
import com.app.hairwego.ViewModelFactory
import com.app.hairwego.data.local.ProbabilityEntity
import com.app.hairwego.data.local.RecommendationEntity
import com.app.hairwego.data.local.ScanResultEntity
import com.app.hairwego.data.local.ScanResultWithRecomendations
import com.app.hairwego.data.local.TryOnEntity
import java.io.File
import com.app.hairwego.ui.theme.AccentGold
import com.app.hairwego.ui.theme.AccentGoldDark
import com.app.hairwego.ui.theme.DeepPurple
import com.app.hairwego.ui.theme.RichPurple
import android.content.Intent
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import com.app.hairwego.ui.screen.tryon.TryOnActivityScreen

@Composable
fun HistoryDetailScreen(faceScanId: String) {
    val context = LocalContext.current
    val viewModel: HistoryDetailViewModel = viewModel(factory = ViewModelFactory(context))

    LaunchedEffect(faceScanId) {
        viewModel.loadDetail(faceScanId)
    }

    val detail by viewModel.detail.collectAsState()
    val tryOns by viewModel.tryOns.collectAsState()

    HistoryDetailContent(detail, tryOns)
}

@Composable
fun HistoryDetailContent(data: ScanResultWithRecomendations?, tryOns: List<TryOnEntity> = emptyList()) {
    val context = LocalContext.current

    // Trigger animation on composition
    var animationStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animationStarted = true }

    data?.let { data ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Hero Face Image ──────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                ) {
                    AsyncImage(
                        model = File(data.scanResult.scanImage),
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

                    // Gradient overlay at the bottom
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
                            text = "Scan History",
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

            // ── Analysis Result Cards ────────────────────────────────────
            item {
                val faceShapeProbs = data.probabilities.filter { it.category == "face_shape" }
                val hairTypeProbs = data.probabilities.filter { it.category == "hair_type" }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Face Shape Card
                    HistoryAnalysisCard(
                        icon = Icons.Rounded.Face,
                        label = "Face Shape",
                        value = data.scanResult.faceShape,
                        probabilities = faceShapeProbs,
                        animationStarted = animationStarted
                    )

                    // Hair Type Card
                    HistoryAnalysisCard(
                        icon = Icons.Rounded.Grain,
                        label = "Hair Type",
                        value = data.scanResult.hairType,
                        probabilities = hairTypeProbs,
                        animationStarted = animationStarted
                    )
                }
            }

            // ── Section Header: Recommendations ─────────────────────────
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

            // ── Haircut Recommendation Cards ─────────────────────────────
            itemsIndexed(data.recommendations) { index, rec ->
                val tryOn = tryOns.find { it.haircutName == rec.haircutName }
                HistoryHaircutCard(
                    recommendation = rec,
                    index = index,
                    tryOn = tryOn
                ) {
                    val intent = Intent(context, TryOnActivityScreen::class.java).apply {
                        putExtra("scanResultId", rec.scanResultId)
                        putExtra("faceUri", "file://" + data.scanResult.scanImage)
                        putExtra("hairstyleId", rec.haircutId)
                        putExtra("haircutName", rec.haircutName)
                        putExtra("isFromHistory", true)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }
}


// ── Analysis Card (uses ProbabilityEntity list) ──────────────────────────────
@Composable
fun HistoryAnalysisCard(
    icon: ImageVector,
    label: String,
    value: String,
    probabilities: List<ProbabilityEntity> = emptyList(),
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
                if (probabilities.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    probabilities.forEach { prob ->
                        val percentage = prob.percentage
                            .replace("%", "")
                            .trim()
                            .toFloatOrNull()
                            ?.div(100f) ?: 0f

                        val animatedWidth by animateFloatAsState(
                            targetValue = if (animationStarted) percentage else 0f,
                            animationSpec = tween(durationMillis = 800, delayMillis = 200),
                            label = "prob_bar_${prob.label}"
                        )

                        Column(modifier = Modifier.padding(vertical = 3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = prob.label,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = prob.percentage,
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


    // ── Haircut Card (uses RecommendationEntity) ─────────────────────────────────
    @Composable
    fun HistoryHaircutCard(
        recommendation: RecommendationEntity,
        index: Int = 0,
        tryOn: TryOnEntity? = null,
        onTryOnClick: () -> Unit = {}
    ) {
        val localImageFile = File(recommendation.image)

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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                ) {
                    AsyncImage(
                        model = localImageFile,
                        contentDescription = recommendation.haircutName,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter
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

                    // Haircut name on image overlay
                    Text(
                        text = recommendation.haircutName,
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

    @Preview(showBackground = true)
    @Composable
    fun HistoryDetailContentPreview() {
        val sampleData = ScanResultWithRecomendations(
            scanResult = ScanResultEntity(
                scanResultId = "1",
                faceShape = "Oval",
                hairType = "Straight",
                scanDate = "2023-10-27",
                scanImage = "",
                scanImageCropped = ""
            ),
            recommendations = listOf(
                RecommendationEntity(
                    id = 1,
                    scanResultId = "1",
                    haircutId = "",
                    haircutName = "Buzz Cut",
                    description = "A very short haircut where the hair is clipped close to the head.",
                    image = ""
                ),
                RecommendationEntity(
                    id = 2,
                    scanResultId = "1",
                    haircutId = "",
                    haircutName = "Side Part",
                    description = "A classic and versatile haircut suitable for many face shapes.",
                    image = ""
                )
            )
        )
        HairwegoAppTheme {
            HistoryDetailContent(data = sampleData)
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun HistoryHaircutCardPreview() {
        val sampleRecommendation = RecommendationEntity(
            id = 1,
            scanResultId = "1",
            haircutId = "",
            haircutName = "Undercut",
            description = "A haircut that features short hair on the sides and back, and longer hair on top.",
            image = ""
        )
        HairwegoAppTheme {
            HistoryHaircutCard(recommendation = sampleRecommendation)
        }
    }
