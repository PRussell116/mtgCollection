package azuroprod.mtgcollectionmanager.screens.addCards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import azuroprod.mtgcollectionmanager.R
import azuroprod.mtgcollectionmanager.screens.components.SearchBar
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import azuroprod.mtgcollectionmanager.ui.theme.buttonGreen
import azuroprod.mtgcollectionmanager.ui.theme.cardBackground
import azuroprod.mtgcollectionmanager.ui.theme.fernBorder
import azuroprod.mtgcollectionmanager.ui.theme.forestBackground
import azuroprod.mtgcollectionmanager.ui.theme.mutedText
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

@Composable
fun AddCardsRoute(
    onBackClick: () -> Unit,
    onScanClick: () -> Unit,
    onAddCollectionClick: (List<AddCardItem>) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddCardsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddCardsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onScanClick = onScanClick,
        onAddCollectionClick = onAddCollectionClick,
        onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
        onQuantityChanged = { id, qty -> viewModel.updateQuantity(id, qty) },
        onAddCardFromSearch = { id, qty -> viewModel.addOrUpdateCard(id, qty) },
        onClearSelection = { viewModel.clearSelection() },
        modifier = modifier
    )
}

@Composable
fun AddCardsScreen(
    uiState: AddCardsUiState,
    onBackClick: () -> Unit,
    onScanClick: () -> Unit,
    onAddCollectionClick: (List<AddCardItem>) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onQuantityChanged: (String, Int) -> Unit,
    onAddCardFromSearch: (String, Int) -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentlyViewedScrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = forestBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Top Bar: Back & Collection title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.collection_label),
                    color = mutedText,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(Modifier.height(8.dp))

            // Header Title & Subtitle
            Text(
                text = stringResource(R.string.add_cards_title),
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.find_cards_subtitle),
                color = mutedText,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(10.dp))

            // Search Bar with search suggestions dropdown/results
            SearchBar(
                query = uiState.searchQuery,
                results = uiState.searchResults,
                onQueryChange = onSearchQueryChange,
                placeholder = stringResource(R.string.search_card_name),
                onAddClick = { id, quantity ->
                    scope.launch {
                        onAddCardFromSearch(id,quantity)

                        recentlyViewedScrollState.animateScrollToItem(0)

                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            // Scan a card button
            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(containerColor = cardBackground),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, fernBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.scan_icon),
                        contentDescription = null,
                        tint = buttonGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.scan_a_card),
                        color = buttonGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section Header
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.recently_viewed),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.choose_printing),
                    color = mutedText,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(12.dp))

            // Selected/Added Cards List (replaces static recently viewed with cards added from search)
            LazyColumn(
                state = recentlyViewedScrollState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(
                    items = uiState.cardItems,
                    key = { it.id }
                ) { item ->
                    CardItemRow(
                        item = item,
                        onQuantityChanged = { newQty ->
                            onQuantityChanged(item.id, newQty)
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            // Bottom Sticky Summary & Action Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${uiState.selectedCount} cards selected",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.clear),
                        color = mutedText,
                        modifier = Modifier.clickable {
                            onClearSelection()
                        }
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.card_details_summary),
                        color = mutedText,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(R.string.edit_details),
                        color = buttonGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable { /* Edit details action */ }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Add to collection button
                Button(
                    onClick = { onAddCollectionClick(uiState.cardItems.filter { it.initialQuantity > 0 }) },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonGreen),
                    shape = RoundedCornerShape(100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.add),
                            tint = Color.Black
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Add ${uiState.selectedCount} cards to collection",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CardItemRow(
    item: AddCardItem,
    onQuantityChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, fernBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Artwork thumbnail placeholder
                Box(
                    modifier = Modifier
                        .width(112.dp)
                        .heightIn(max = 112.dp)
                        .clip(RoundedCornerShape(15))
                        .background(fernBorder),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.img.isNotBlank()) {
                        AsyncImage(
                            contentScale = ContentScale.Inside,
                            model = ImageRequest.Builder(ctx)
                                .data(item.img)
                                .addHeader("Accept", "application/json")
                                .addHeader("User-Agent", "MtgCollectionManager/1.0 (Android App)")
                                .build(),
                            contentDescription = null
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.deck_icon),
                            contentDescription = null,
                            tint = buttonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = item.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.setInfo,
                            color = mutedText,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.dropdown),
                            tint = mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.price,
                        color = buttonGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Quantity selector or Plus button
            if (item.initialQuantity > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(fernBorder.copy(alpha = 0.5f))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = { onQuantityChanged(item.initialQuantity - 1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(R.string.decrease),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = item.initialQuantity.toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = { onQuantityChanged(item.initialQuantity + 1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.increase),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(fernBorder.copy(alpha = 0.5f))
                        .clickable { onQuantityChanged(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun AddCardsScreenPreview() {
    MtgCollectionManagerTheme(darkTheme = true) {
        AddCardsScreen(
            uiState = AddCardsUiState(),
            onBackClick = {},
            onScanClick = {},
            onAddCollectionClick = {},
            onSearchQueryChange = {},
            onQuantityChanged = { _, _ -> },
            onAddCardFromSearch = { _, _ -> },
            onClearSelection = {}
        )
    }
}
