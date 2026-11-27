package azuroprod.mtgcollectionmanager.screens

import azuroprod.mtgcollectionmanager.screens.collection.CardTile
import azuroprod.mtgcollectionmanager.screens.collection.CollectionViewModel
import azuroprod.mtgcollectionmanager.screens.components.DeckPreview
import azuroprod.mtgcollectionmanager.screens.components.SearchBar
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun CollectionScreen(
    onAddDeckClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CollectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        floatingActionButton = {
            Button(
                onClick = onAddDeckClick
            ){
                Text(
                    text = "Add deck"
                )
            }
        }

    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            SearchBar(
                search = viewModel::search
            )

            LazyVerticalGrid(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier

            ){
                items(uiState.decks){
                    DeckPreview(
                        image = it.img ?: "",
                        name = it.name
                    )
                }


                items(uiState.cards){
//                val state= rememberAsyncImagePainter(
//                    model = it.imageUris?.small,
//                )
                    CardTile(
                        url = it.imageUris?.normal.toString(),
                        title = it.name,
                        onClick = {},
                        onMagnify = {},
                        prices = it.prices
                    )


                }

            }

        }

    }
}