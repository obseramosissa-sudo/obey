package com.example.ethiospot.domain.usecases

import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.domain.repositories.BusinessRepository

/**
 * Clean domain use cases for business discovery
 */
class SearchBusinessesUseCase(private val repository: BusinessRepository) {
    operator fun invoke(query: String, category: String = "", city: String = ""): List<Business> {
        return repository.searchBusinesses(query, category, city)
    }
}

class GetFeaturedBusinessesUseCase(private val repository: BusinessRepository) {
    operator fun invoke(): List<Business> {
        return repository.businesses.value.filter { it.featured || it.verified }
    }
}

class ToggleFavoriteUseCase(private val repository: BusinessRepository) {
    operator fun invoke(businessId: String) {
        repository.toggleSave(businessId)
    }
}

class GetCategoriesUseCase(private val repository: BusinessRepository) {
    operator fun invoke(): List<CategoryItem> {
        return repository.categories
    }
}
