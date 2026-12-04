package azuroprod.mtgcollectionmanager

import androidx.annotation.StringRes

enum class AppDestinations(
    @param:StringRes val labelRes: Int
) {
    COLLECTION(R.string.nav_collection),
    DECKS(R.string.nav_decks),
    SCAN(R.string.nav_scan),
    WISHLIST(R.string.nav_wishlist),
    DECKCREATION(R.string.app_name),
    ADDCARDS(R.string.add_cards_title),
    CARDDETAILS(R.string.nav_scan);

    val icon: Int
        get() = when (this) {
            COLLECTION -> R.drawable.grid_icon
            DECKS -> R.drawable.deck_icon
            SCAN -> R.drawable.scan_icon
            WISHLIST -> R.drawable.heart_icon
            DECKCREATION -> R.drawable.grid_icon
            ADDCARDS -> R.drawable.grid_icon
            CARDDETAILS -> R.drawable.grid_icon
        }
}
