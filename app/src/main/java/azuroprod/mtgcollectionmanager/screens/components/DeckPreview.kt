package azuroprod.mtgcollectionmanager.screens.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

@Composable
fun DeckPreview(
    image: String,
    name: String
){
    val ctx = LocalContext.current
    Column {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(ctx)
                .data(image)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "MtgCollectionManager/1.0 (Android App)")
                .crossfade(true)
                .build(),
            contentDescription = name,
            error = {
                rememberVectorPainter(image = Icons.Default.Warning)
            },
            loading = {
                CircularProgressIndicator()
            }
        )
        Text(name)
    }
}
@Preview
@Composable
private fun DeckPreviewPreview() {
    DeckPreview(
        image = "",
        name = "black lotus"
    )
}