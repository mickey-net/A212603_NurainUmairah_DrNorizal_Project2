
package com.example.a212603_NurainUmairah_drnorizal_Project2.data

/** The five things a user can post from the "+" menu. */
enum class PostCategory(val label: String, val description: String) {
    Free("Free", "Give away food or items you no longer need"),
    Sell("Sell", "List an item and set your price"),
    Lend("Lend", "Let neighbours borrow something for a while"),
    Wanted("Wanted", "Ask the community for something you need"),
    Forum("Forum", "Start a discussion or ask a question")
}

/** Only used by the "Free" flow (Food vs Non-food). */
enum class ItemType(val label: String) {
    Food("Food"),
    NonFood("Non-food")
}

/** Data class shared by every screen. */
data class Listing(
    val category: PostCategory? = null,
    val itemType: ItemType? = null,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val pickupAddress: String = "",
    val pickupLatitude: Double? = null,
    val pickupLongitude: Double? = null,
    val price: Float = 0f,
    val pickupTime: String = "",
    val id: Int = 0,
    val ownerId: Int = 0,
    val cloudId: String? = null,
    val ownerUid: String? = null
)

/** The six category cards on the Home screen. */
enum class HomeCategory(val title: String, val description: String) {
    FreeFood("Free food", "Share or discover food that is available for free."),
    FreeNonFood("Free non-food", "Share useful items that are no longer needed."),
    ForSale("For sale", "Find affordable second-hand or other listed items."),
    Borrow("Borrow", "Find items that can be borrowed from the community."),
    Wanted("Wanted", "Post or discover items that people are looking for."),
    Forum("Forum", "Start or join discussions with the community.");

    fun matches(listing: Listing): Boolean = when (this) {
        FreeFood -> listing.category == PostCategory.Free && listing.itemType == ItemType.Food
        FreeNonFood -> listing.category == PostCategory.Free && listing.itemType == ItemType.NonFood
        ForSale -> listing.category == PostCategory.Sell
        Borrow -> listing.category == PostCategory.Lend
        Wanted -> listing.category == PostCategory.Wanted
        Forum -> listing.category == PostCategory.Forum
    }
}
