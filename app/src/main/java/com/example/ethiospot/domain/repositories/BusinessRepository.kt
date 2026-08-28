package com.example.ethiospot.domain.repositories

import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.model.CollectionItem
import com.example.ethiospot.data.model.Review
import kotlinx.coroutines.flow.StateFlow

/**
 * Domain-level contract for EthioSpot business discovery, search, and interactions.
 */
interface BusinessRepository {
    val businesses: StateFlow<List<Business>>
    val categories: List<CategoryItem>
    val collections: List<CollectionItem>
    val savedIds: StateFlow<Set<String>>
    val reviews: StateFlow<List<Review>>
    val isDarkMode: StateFlow<Boolean>

    fun getBusiness(id: String): Business?
    fun searchBusinesses(query: String, category: String = "", city: String = ""): List<Business>
    fun toggleSave(businessId: String)
    fun isSaved(businessId: String): Boolean
    fun addReview(businessId: String, author: String, rating: Float, comment: String, tags: List<String>)
    fun toggleDarkMode()
}
