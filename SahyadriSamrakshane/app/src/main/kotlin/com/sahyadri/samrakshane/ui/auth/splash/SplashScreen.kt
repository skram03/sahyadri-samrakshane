package com.sahyadri.samrakshane.ui.auth.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahyadri.samrakshane.ui.theme.ForestGreen
import com.sahyadri.samrakshane.ui.theme.MediumGreen
import com.sahyadri.samrakshane.ui.theme.PaleGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsState()

    // Pulse animation for the logo
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(authState) {
        delay(2000L) // Splash display time
        when (authState) {
            SplashViewModel.AuthState.AUTHENTICATED -> onNavigateToHome()
            SplashViewModel.AuthState.UNAUTHENTICATED -> onNavigateToOnboarding()
            SplashViewModel.AuthState.LOADING -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ForestGreen, MediumGreen, PaleGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon / Logo
            Text(
                text = "🌿",
                fontSize = 80.sp,
                modifier = Modifier.scale(scale)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Sahyadri",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    color = androidx.compose.ui.graphics.Color.White
                )
            )
            Text(
                text = "Samrakshane",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                    letterSpacing = 3.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Protect · Report · Preserve",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f),
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                strokeWidth = 2.dp,
                modifier = Modifier.size(28.dp)
            )
        }

        // Version text at bottom
        Text(
            text = "v1.0.0",
            style = MaterialTheme.typography.labelSmall.copy(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}
