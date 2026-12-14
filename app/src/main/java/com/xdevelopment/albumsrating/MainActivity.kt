package com.xdevelopment.albumsrating

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.xdevelopment.albumsrating.ui.screen.auth.AuthLoadingScreen
import com.xdevelopment.albumsrating.ui.screen.auth.AuthUiState
import com.xdevelopment.albumsrating.ui.screen.auth.AuthViewModel
import com.xdevelopment.albumsrating.ui.screen.auth.LoginScreen
import com.xdevelopment.albumsrating.ui.navigation.MainScaffold
import com.xdevelopment.albumsrating.ui.theme.AlbumsRatingTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlbumsRatingTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                AppRoot(windowWidthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}

@Composable
private fun AppRoot(
    windowWidthSizeClass: WindowWidthSizeClass,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by authViewModel.uiState.collectAsState()

    when (val state = uiState) {
        AuthUiState.Loading -> {
            AuthLoadingScreen()
        }
        is AuthUiState.Unauthenticated -> {
            LoginScreen(
                state = state,
                onGoogleSignInClick = authViewModel::onGoogleSignInClick,
                onDismissError = authViewModel::clearError
            )
        }
        is AuthUiState.Authenticated -> {
            MainScaffold(
                session = state.session,
                windowWidthSizeClass = windowWidthSizeClass,
                onSignOutClick = authViewModel::onSignOutClick
            )
        }
    }
}