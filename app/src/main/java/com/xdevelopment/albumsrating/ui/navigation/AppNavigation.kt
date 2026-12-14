package com.xdevelopment.albumsrating.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.xdevelopment.albumsrating.R
import com.xdevelopment.albumsrating.domain.model.UserSession
import com.xdevelopment.albumsrating.ui.screen.profile.ProfileScreen
import com.xdevelopment.albumsrating.ui.screen.search.SearchScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    session: UserSession,
    isCompact: Boolean,
    onSignOutClick: () -> Unit,
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = Routes.Home,
    ) {
        composable<Routes.Home> {
            PlaceholderScreen(
                title = stringResource(R.string.app_section_home),
                subtitle = "Bienvenue ${session.user.displayName ?: session.user.email ?: ""}",
            )
        }

        composable<Routes.Search> {
            SearchScreen(
                isCompact = isCompact,
                onNavigateToAlbum = { albumId ->
                    // TODO: Add route to album details
                }
            )
        }

        composable<Routes.Collection> {
            PlaceholderScreen(
                title = stringResource(R.string.app_section_collection),
                subtitle = "Tes albums notés et favoris",
            )
        }

        composable<Routes.Profile> {
            ProfileScreen(
                session = session,
                onSignOutClick = onSignOutClick,
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}