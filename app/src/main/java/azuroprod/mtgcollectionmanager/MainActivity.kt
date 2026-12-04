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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import azuroprod.mtgcollectionmanager.screens.addCards.AddCardsRoute
import azuroprod.mtgcollectionmanager.screens.cardDetails.CardDetails
import azuroprod.mtgcollectionmanager.screens.collection.CollectionScreen
import azuroprod.mtgcollectionmanager.screens.deckCreation.DeckCreationScreen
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
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppDestinations.COLLECTION.name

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
            AppDestinations.entries
                .filter { it != AppDestinations.DECKCREATION && it != AppDestinations.ADDCARDS && it != AppDestinations.CARDDETAILS }
                .forEach { dest ->
                    val route = dest.name
                    val selected = currentRoute == route
                    item(
                        icon = {
                            Icon(
                                painterResource(dest.icon),
                                contentDescription = stringResource(dest.labelRes)
                            )
                        },
                        label = { Text(stringResource(dest.labelRes)) },
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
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
                NavHost(
                    navController = navController,
                    startDestination = AppDestinations.COLLECTION.name,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(AppDestinations.COLLECTION.name) {
                        CollectionScreen(
                            onAddDeckClick = {
                                navController.navigate(AppDestinations.DECKCREATION.name)
                            },
                            onAddCardsClick = {
                                navController.navigate(AppDestinations.ADDCARDS.name)
                            },
                            onCardDetailsClick = { card ->
                                navController.navigate("${AppDestinations.CARDDETAILS.name}/${card.id}")
                            }
                        )
                    }
                    composable(AppDestinations.DECKS.name) {
                        Greeting(
                            name = "Decks"
                        )
                    }
                    composable(AppDestinations.SCAN.name) {
                        Greeting(
                            name = "Scan"
                        )
                    }
                    composable(AppDestinations.WISHLIST.name) {
                        Greeting(
                            name = "Wishlist"
                        )
                    }
                    composable(AppDestinations.DECKCREATION.name) {
                        DeckCreationScreen(
                            navigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable(AppDestinations.ADDCARDS.name) {
                        AddCardsRoute(
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onScanClick = {},
                            onAddCollectionClick = {
                                navController.popBackStack()
                            },
                            onCardDetailsClick = { card ->
                                navController.navigate("${AppDestinations.CARDDETAILS.name}/${card.scryfallId}")
                            }
                        )
                    }
                    composable(
                        route = "${AppDestinations.CARDDETAILS.name}/{cardId}",
                        arguments = listOf(navArgument("cardId") { type = NavType.StringType })
                    ) {
                        CardDetails(
                            onBackClick = {
                                navController.popBackStack()
                            }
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
