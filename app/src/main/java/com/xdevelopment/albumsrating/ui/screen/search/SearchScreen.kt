package com.xdevelopment.albumsrating.ui.screen.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier
            .fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (val state = uiState) {
                is SearchUiState.Idle -> {
                    Column(

                    ) {
                        Text(
                            text = "C'est la recherche ici",
                        )

                        Button(
                            onClick = { viewModel.fetchAlbumsTest() },
                        ) {
                            Text(
                                text = "Tester API",
                            )
                        }
                    }
                }

                is SearchUiState.Loading -> {
                    CircularProgressIndicator()
                }

                is SearchUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                is SearchUiState.Empty -> {
                    Text(
                        text = "C'est vide",
                    )
                }

                is SearchUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
//                            CustomSearchBar(
//                                value = state.searchQuery,
//                                onValueChange = { viewModel.onSearchQueryChange(it) },
//                                onCrossClick = { viewModel.onSearchQueryChange("") },
//                                placeHolder = "Rechercher parmis les gares...",
//                                keyboardOptions = KeyboardOptions(
//                                    keyboardType = KeyboardType.Text,
//                                    imeAction = ImeAction.Search,
//                                ),
//                                keyboardActions = KeyboardActions(
//                                    onSearch = { viewModel.onSearchQueryChange(state.searchQuery) }
//                                ),
//                            )
                        }

                        items(state.albums) { album ->
                            Text(album.title)
                        }
                    }
                }
            }
        }
    }
}