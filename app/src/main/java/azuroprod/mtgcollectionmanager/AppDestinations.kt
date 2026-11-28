package azuroprod.mtgcollectionmanager

import androidx.annotation.StringRes

enum class AppDestinations(
    @StringRes val labelRes: Int
) {
    COLLECTION(R.string.nav_collection),
    DECKS(R.string.nav_decks),
    SCAN(R.string.nav_scan),
    WISHLIST(R.string.nav_wishlist);

    val icon: Int
        get() = when (this) {
            COLLECTION -> R.drawable.grid_icon
            DECKS -> R.drawable.deck_icon
            SCAN -> R.drawable.scan_icon
            WISHLIST -> R.drawable.heart_icon
        }
}
