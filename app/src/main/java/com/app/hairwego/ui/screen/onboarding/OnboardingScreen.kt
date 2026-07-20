package com.app.hairwego.ui.screen.onboarding

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ahmetocak.shoppingapp.presentation.designsystem.theme.HairwegoAppTheme
import com.app.hairwego.R
import com.app.hairwego.data.local.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─── Color Constants ───────────────────────────────────────────────────────────
private val AccentGold = Color(0xFFF5C62A)
private val DeepPurple = Color(0xFF5B34A3)
private val RichPurple = Color(0xFF9F44D3)
private val DarkBg = Color(0xFF1A1128)
private val LightPurple = Color(0xFFEADDFF)

// ─── Main Onboarding Screen ────────────────────────────────────────────────────

@Composable
fun OnboardingScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val coroutineScope = rememberCoroutineScope()

    val pagerState = rememberPagerState(pageCount = { 4 })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBg, DeepPurple.copy(alpha = 0.3f), DarkBg)
                )
            )
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> OnboardingPage1()
                1 -> OnboardingPage2()
                2 -> OnboardingPage3()
                3 -> OnboardingPage4(
                    onCreateAccount = {
                        coroutineScope.launch {
                            tokenManager.setOnboardingCompleted(true)
                            onNavigateToRegister()
                        }
                    },
                    onLogin = {
                        coroutineScope.launch {
                            tokenManager.setOnboardingCompleted(true)
                            onNavigateToLogin()
                        }
                    },
                    onContinueAsGuest = {
                        coroutineScope.launch {
                            tokenManager.setOnboardingCompleted(true)
                            tokenManager.setGuest(true)
                            onContinueAsGuest()
                        }
                    }
                )
            }
        }

        // Bottom section: Page indicator + Next button (only for pages 0-2)
        if (pagerState.currentPage < 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp, start = 24.dp, end = 24.dp)
            ) {
                // Page Indicator - centered
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(4) { index ->
                        val isSelected = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 28.dp else 8.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "indicator_width"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) AccentGold
                                    else Color.White.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                // Next button - aligned right
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(52.dp)
                        .shadow(8.dp, CircleShape),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = AccentGold
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}


// ─── Page 1: Value Proposition ─────────────────────────────────────────────────

@Composable
private fun OnboardingPage1() {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(
                initialOffsetY = { -it / 4 },
                animationSpec = tween(600)
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.onboarding_screen1),
                contentDescription = "Confident man with sharp haircut",
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600, delayMillis = 300)) + slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = tween(600, delayMillis = 300)
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Discover Your\nPerfect Style.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Unsure which haircut suits you best? HairWeGo delivers personalized recommendations tailored specifically to your unique facial features and hair type.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }
    }
}


// ─── Page 2: AI Analysis ───────────────────────────────────────────────────────

@Composable
private fun OnboardingPage2() {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(
                initialOffsetY = { -it / 4 },
                animationSpec = tween(600)
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.onboarding_screen2),
                contentDescription = "AI face scanning interface",
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600, delayMillis = 300)) + slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = tween(600, delayMillis = 300)
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Smart AI\nScanning.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Simply snap a selfie or upload a photo. Our advanced artificial intelligence instantly and accurately analyzes your face shape and hair texture.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }
    }
}


// ─── Page 3: Virtual Try-On with Before/After Slider ───────────────────────────

@Composable
private fun OnboardingPage3() {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    val beforeImage = ImageBitmap.imageResource(id = R.drawable.original)
    val afterImage = ImageBitmap.imageResource(id = R.drawable.result)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(
                initialOffsetY = { -it / 4 },
                animationSpec = tween(600)
            )
        ) {
            BeforeAfterSlider(
                beforeImage = beforeImage,
                afterImage = afterImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(280.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp))
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600, delayMillis = 300)) + slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = tween(600, delayMillis = 300)
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Try It On\nVirtually.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "See it before you cut it! Powered by advanced generative AI, our virtual try-on lets you instantly visualize exactly how your recommended hairstyles will look on you.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }
    }
}


// ─── Before/After Slider Component ─────────────────────────────────────────────

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BeforeAfterSlider(
    beforeImage: ImageBitmap,
    afterImage: ImageBitmap,
    modifier: Modifier = Modifier
) {
    var sliderPosition by remember { mutableFloatStateOf(0.5f) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.clip(RoundedCornerShape(16.dp) ) ) {
        val totalWidth = constraints.maxWidth.toFloat()
        val maxWidthDp = with(density) { constraints.maxWidth.toDp() }

        // Draw before image, then clip the after image
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawImage(
                beforeImage,
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
            clipRect(left = size.width * sliderPosition) {
                drawImage(
                    afterImage,
                    dstSize = IntSize(size.width.toInt(), size.height.toInt())
                )
            }
        }

        // Draggable overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        sliderPosition = (sliderPosition + delta / totalWidth)
                            .coerceIn(0f, 1f)
                    }
                )
        ) {
            // Divider line
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .offset { IntOffset((sliderPosition * totalWidth).toInt(), 0) }
                    .background(AccentGold)
            )

            // Drag handle (circle)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        IntOffset(
                            (sliderPosition * totalWidth - with(density) { 20.dp.toPx() }).toInt(),
                            0
                        )
                    }
                    .size(40.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(AccentGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Drag to compare",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // "BEFORE" label
        Text(
            text = "BEFORE",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        // "AFTER" label
        Text(
            text = "AFTER",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AccentGold)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            color = Color.Black,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


// ─── Page 4: Call to Action ────────────────────────────────────────────────────

@Composable
private fun OnboardingPage4(
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }
    LaunchedEffect(Unit) {
        delay(200)
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(
                initialOffsetY = { -it / 4 },
                animationSpec = tween(600)
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // App Logo
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "HairWeGo Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "HairWeGo",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = AccentGold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600, delayMillis = 300)) + slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = tween(600, delayMillis = 300)
            )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Ready for a\nNew Look?",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Create an account to save your scan history and favorite styles, or jump right in to explore!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600, delayMillis = 500)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(600, delayMillis = 500)
            )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Primary: Create Account
                Button(
                    onClick = onCreateAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGold,
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary: Log In
                OutlinedButton(
                    onClick = onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(AccentGold, RichPurple)
                        )
                    )
                ) {
                    Text(
                        text = "Log In",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Ghost: Continue as Guest
                TextButton(onClick = onContinueAsGuest) {
                    Text(
                        text = "Continue as Guest",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}


// ─── Previews ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, backgroundColor = 0xFF1A1128, name = "Full Onboarding")
@Composable
private fun OnboardingScreenPreview() {
    HairwegoAppTheme {
        OnboardingScreen(
            onNavigateToRegister = {},
            onNavigateToLogin = {},
            onContinueAsGuest = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1128, name = "Page 1 - Value Proposition")
@Composable
private fun OnboardingPage1Preview() {
    HairwegoAppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBg, DeepPurple.copy(alpha = 0.3f), DarkBg)
                    )
                )
        ) {
            OnboardingPage1()
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1128, name = "Page 2 - AI Scanning")
@Composable
private fun OnboardingPage2Preview() {
    HairwegoAppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBg, DeepPurple.copy(alpha = 0.3f), DarkBg)
                    )
                )
        ) {
            OnboardingPage2()
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1128, name = "Page 3 - Before/After")
@Composable
private fun OnboardingPage3Preview() {
    HairwegoAppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBg, DeepPurple.copy(alpha = 0.3f), DarkBg)
                    )
                )
        ) {
            OnboardingPage3()
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1128, name = "Page 4 - Call to Action")
@Composable
private fun OnboardingPage4Preview() {
    HairwegoAppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBg, DeepPurple.copy(alpha = 0.3f), DarkBg)
                    )
                )
        ) {
            OnboardingPage4(
                onCreateAccount = {},
                onLogin = {},
                onContinueAsGuest = {}
            )
        }
    }
}
