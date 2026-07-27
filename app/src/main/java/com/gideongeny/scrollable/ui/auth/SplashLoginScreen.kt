package com.gideongeny.scrollable.ui.auth

import android.app.Activity.RESULT_OK
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gideongeny.scrollable.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class OnboardingPage(
    val imageRes: Int,
    val title: String,
    val subtitle: String,
    val accentColor: Color
)

val onboardingPages = listOf(
    OnboardingPage(
        imageRes = R.drawable.splash_kenya,
        title = "Kenya News",
        subtitle = "Stay on top of the latest stories from Kenya — politics, culture, and beyond.",
        accentColor = Color(0xFF00A550)
    ),
    OnboardingPage(
        imageRes = R.drawable.splash_africa,
        title = "Africa News",
        subtitle = "Your pulse on the African continent — from Cape Town to Cairo.",
        accentColor = Color(0xFFFFD700)
    ),
    OnboardingPage(
        imageRes = R.drawable.splash_world,
        title = "World News",
        subtitle = "Breaking stories and global headlines delivered fast.",
        accentColor = Color(0xFF1565C0)
    ),
    OnboardingPage(
        imageRes = R.drawable.splash_sports,
        title = "Sports",
        subtitle = "Goals, wins, and live scores from the biggest sports on the planet.",
        accentColor = Color(0xFFE53935)
    )
)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SplashLoginScreen(
    onNavigateToMain: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val totalPages = onboardingPages.size + 1
    val loginPageIndex = onboardingPages.size
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val scope = rememberCoroutineScope()
    
    val context = androidx.compose.ui.platform.LocalContext.current
    val userPreferences = remember { com.gideongeny.scrollable.data.local.UserPreferences(context) }
    val hasSeenOnboarding by userPreferences.hasSeenOnboarding.collectAsState(initial = false)

    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.handleGoogleSignInResult(result.data)
        } else {
            // Cancelled
        }
    }

    // Track whether we've already navigated away so we don't double-navigate
    var navigatedAway by remember { mutableStateOf(false) }

    // This fires every time 'user' changes. The moment Firebase confirms any
    // signed-in user (Google OR anonymous), we go to the main screen.
    LaunchedEffect(user) {
        if (user != null && !navigatedAway) {
            navigatedAway = true
            onNavigateToMain()
        }
    }

    // On first composition: if we've already seen onboarding but have NO user yet,
    // skip straight to the login page. (Returning users who signed out.)
    LaunchedEffect(hasSeenOnboarding) {
        if (hasSeenOnboarding && user == null) {
            pagerState.scrollToPage(loginPageIndex)
        }
    }

    // Auto-scroll through onboarding pages then stop at login
    LaunchedEffect(Unit) {
        if (!hasSeenOnboarding) {
            for (i in 1..loginPageIndex) {
                delay(2400L)
                pagerState.animateScrollToPage(i, animationSpec = tween(700))
            }
            userPreferences.setHasSeenOnboarding(true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page < onboardingPages.size) {
                // Onboarding page with real photo background
                val data = onboardingPages[page]
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = data.imageRes),
                        contentDescription = data.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient overlay bottom-to-top
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to Color.Black.copy(alpha = 0.2f),
                                    1f to Color.Black.copy(alpha = 0.93f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 32.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(data.accentColor, RoundedCornerShape(50))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text("VividNews", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(data.title, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text(data.subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(80.dp))
                    }
                }
            } else {
                // Login page
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF0D0D1A), Color(0xFF12122A))))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // App icon (actual launcher icon, not emoji)
                        Image(
                            painter = painterResource(id = R.mipmap.ic_launcher),
                            contentDescription = "VividNews Logo",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(Modifier.height(24.dp))
                        Text(
                            "VividNews",
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "The fastest, most beautiful\nnews reader in the world.",
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(52.dp))

                        if (isLoading) {
                            CircularProgressIndicator(color = Color(0xFF7C6EF7))
                        } else {
                            // Google Sign-In
                            Button(
                                onClick = {
                                    val intent = viewModel.getGoogleSignInIntent()
                                    googleSignInLauncher.launch(intent)
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_google),
                                        contentDescription = "Google Logo",
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text("Continue with Google", color = Color(0xFF1A1A2E), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = { viewModel.signInAnonymously() },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.8f))
                            ) {
                                Text("Skip for now", style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        if (!error.isNullOrBlank()) {
                            Spacer(Modifier.height(16.dp))
                            Text(error ?: "", color = Color(0xFFFF6B6B), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                        }

                        Spacer(Modifier.height(20.dp))
                        Text(
                            "By continuing you agree to our Terms & Privacy Policy",
                            color = Color.White.copy(alpha = 0.35f),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Dot indicators (only on onboarding pages)
        if (pagerState.currentPage < loginPageIndex) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(totalPages) { i ->
                    val isSelected = pagerState.currentPage == i
                    val width by animateDpAsState(if (isSelected) 24.dp else 8.dp, label = "dot_w")
                    val color by animateColorAsState(if (isSelected) Color.White else Color.White.copy(alpha = 0.35f), label = "dot_c")
                    Box(modifier = Modifier.height(8.dp).width(width).clip(CircleShape).background(color))
                }
            }
        }
    }
}
