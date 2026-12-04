package azuroprod.mtgcollectionmanager.screens.collection

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.screens.components.DeckPreview
import azuroprod.mtgcollectionmanager.screens.components.SearchBar


@Composable
fun CollectionScreen(
    onAddDeckClick: () -> Unit,
    onAddCardsClick: () -> Unit,
    onCardDetailsClick: (CollectionCard) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CollectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.collectionUiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        floatingActionButton = {
            if (uiState.decks.isNotEmpty()){
                Button(
                    onClick = onAddDeckClick
                ){
                    Text(
                        text = "Add deck"
                    )
                }
            }
        }

    ) { innerPadding ->
        Crossfade(
            targetState = uiState.decks.isEmpty(),
        ) { noDecks ->
            if (noDecks){
                CollectionWithNoDecks(
                    onCreateClick = onAddDeckClick,
                    onScanClick = onAddCardsClick,
                    onImportCSVClick = {},
                    onAddCardsClick = onAddCardsClick,
                    totalCollectionValue = uiState.totalCardsValue,
                    totalCardCount = uiState.cardCount,
                    modifier = Modifier.padding(innerPadding)
                )

            } else {
                Column {
                    var searchQuery by remember { mutableStateOf("") }
                    SearchBar(
                        results = emptyList(),
                        query = searchQuery,
                        onQueryChange = {
                            searchQuery = it
                            //viewModel.search(it)
                        },
                        onCardDetailsClick = onCardDetailsClick
                    )

                    LazyVerticalGrid(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.padding(innerPadding)

                    ){
                        items(uiState.decks){
                            DeckPreview(
                                image = it.img ?: "",
                                name = it.name
                            )
                        }


//                        items(uiState.cards){
//                            CardTile(
//                                url = it.imageUris?.normal.toString(),
//                                title = it.name,
//                                onClick = {},
//                                onMagnify = {},
//                                prices = it.prices
//                            )
//                        }
                    }
                }
            }
        }
    }
}
