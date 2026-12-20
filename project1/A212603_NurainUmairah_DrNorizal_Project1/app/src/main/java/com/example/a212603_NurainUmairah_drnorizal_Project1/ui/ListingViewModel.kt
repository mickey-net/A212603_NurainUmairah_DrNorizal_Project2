package com.example.a212603_NurainUmairah_drnorizal_Project1.ui

import androidx.lifecycle.ViewModel
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.ItemType
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project1.data.PostCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Task 2: holds the Listing being created (the "draft") and every listing
 * that has been submitted. All screens read from the same instance.
 */
class ListingViewModel : ViewModel() {

    private val _draft = MutableStateFlow(Listing())
    val draft: StateFlow<Listing> = _draft.asStateFlow()

    private val _posted = MutableStateFlow<List<Listing>>(emptyList())
    val posted: StateFlow<List<Listing>> = _posted.asStateFlow()

    /** Called when a category is picked in the bottom sheet. Starts a fresh draft. */
    fun startPost(category: PostCategory) {
        // Like Olio: For Sale and Wanted are non-food only, so no Food/Non-food page is needed.
        val type = if (category == PostCategory.Sell || category == PostCategory.Wanted) {
            ItemType.NonFood
        } else {
            null
        }
        _draft.value = Listing(category = category, itemType = type)
    }

    fun setItemType(type: ItemType) = _draft.update { it.copy(itemType = type) }
    fun setTitle(value: String) = _draft.update { it.copy(title = value) }
    fun setDescription(value: String) = _draft.update { it.copy(description = value) }
    fun setLocation(value: String) = _draft.update { it.copy(location = value) }
    fun setPrice(value: String) = _draft.update { it.copy(price = value) }
    fun setPickupTime(value: String) = _draft.update { it.copy(pickupTime = value) }

    /** Saves the draft into the posted list. */
    fun submit() {
        _posted.update { current ->
            val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
            current + _draft.value.copy(id = nextId)
        }
    }

    fun deletePost(id: Int) {
        _posted.update { current ->
            current.filterNot { it.id == id }
        }
    }

    fun reset() {
        _draft.value = Listing()
    }
}