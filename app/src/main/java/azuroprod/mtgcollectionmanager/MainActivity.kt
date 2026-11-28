package azuroprod.mtgcollectionmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import azuroprod.mtgcollectionmanager.screens.collection.CollectionScreen
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import azuroprod.mtgcollectionmanager.ui.theme.buttonGreen
import azuroprod.mtgcollectionmanager.ui.theme.fernBorder
import azuroprod.mtgcollectionmanager.ui.theme.forestBackground
import azuroprod.mtgcollectionmanager.ui.theme.mossNavigation
import azuroprod.mtgcollectionmanager.ui.theme.sageText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MtgCollectionManagerTheme {
                MtgCollectionManagerApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun MtgCollectionManagerApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.COLLECTION) }

    val myNavigationSuiteItemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            indicatorColor = mossNavigation,
            selectedIconColor = buttonGreen,
            selectedTextColor = buttonGreen,
            unselectedIconColor = sageText,
            unselectedTextColor = sageText
        )
    )

    NavigationSuiteScaffold(
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = forestBackground,
        ),
        navigationSuiteItems = {
            AppDestinations.entries.forEach { dest ->
                item(
                    icon = {
                        Icon(
                            painterResource(dest.icon),
                            contentDescription = stringResource(dest.labelRes)
                        )
                    },
                    label = { Text(stringResource(dest.labelRes)) },
                    selected = dest == currentDestination,
                    onClick = { currentDestination = dest },
                    colors = myNavigationSuiteItemColors
                )
            }
        }
    ) {
        Scaffold(
            containerColor = forestBackground,
            modifier = Modifier
                .fillMaxSize()
        ) { innerPadding ->
            Box(Modifier.padding(innerPadding).fillMaxSize()) {
                when(currentDestination){
                    AppDestinations.COLLECTION -> {
                        CollectionScreen(
                            onAddDeckClick = {
                                // Navigate to deck creation if needed
                            }
                        )
                    }
                    AppDestinations.DECKS -> {
                        Greeting(
                            name = "Decks"
                        )
                    }
                    AppDestinations.SCAN -> {
                        Greeting(
                            name = "Scan"
                        )
                    }
                    AppDestinations.WISHLIST -> {
                        Greeting(
                            name = "Wishlist"
                        )
                    }
                }

                // Divider line separating content and navigation suite items
                HorizontalDivider(
                    color = fernBorder,
                    thickness = 1.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MtgCollectionManagerApp()
}
