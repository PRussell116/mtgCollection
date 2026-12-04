package azuroprod.mtgcollectionmanager.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarDefaults.inputFieldColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.screens.addCards.CardItemRow
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import azuroprod.mtgcollectionmanager.ui.theme.buttonGreen
import azuroprod.mtgcollectionmanager.ui.theme.cardBackground
import azuroprod.mtgcollectionmanager.ui.theme.fernBorder
import azuroprod.mtgcollectionmanager.ui.theme.mutedText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<CollectionCard>,
    onCardDetailsClick: (CollectionCard) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search card name…",
    onAddClick: (String, Int) -> Unit = { _, _ -> },
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(results) {
        if (results.isNotEmpty()) {
            expanded = true
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = SearchBarDefaults.colors(
                containerColor = Color.Transparent,
                dividerColor = Color.Transparent
            ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = { expanded = false },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text(placeholder, color = mutedText) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = mutedText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBackground, RoundedCornerShape(16.dp))
                        .border(1.dp, fernBorder, RoundedCornerShape(16.dp)),
                    colors = inputFieldColors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = buttonGreen,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    )
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(
                    items = results,
                    key = { it.name }
                ) { item ->
                    CardItemRow(
                        item = item,
                        onQuantityChanged = { newQty ->
                            onAddClick(item.name, newQty)
                            expanded = false
                        },
                        onCardDetailsClick = {
                            onCardDetailsClick(item)
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SearchBarPreview() {
    MtgCollectionManagerTheme(true) {
        SearchBar(
            query = "",
            onQueryChange = {},
            results = emptyList(),
            onCardDetailsClick = {}
        )
    }
}
