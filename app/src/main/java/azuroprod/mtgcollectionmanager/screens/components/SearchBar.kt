package azuroprod.mtgcollectionmanager.screens.components

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun SearchBar(
    search: (String) -> Unit,
    modifier: Modifier = Modifier.Companion
) {
    val textFieldState = rememberTextFieldState()
    TextField(
        state = textFieldState
    )
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .debounce(750.milliseconds)
            .distinctUntilChanged()
            .collect { query ->
                search(query)
            }
    }


}