package com.example.ethiospot.data.pipeline

import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.model.EthiopianCity
import com.example.ethiospot.data.model.EthiopianRegion
import com.example.ethiospot.data.model.EthiopianSubCity
import com.example.ethiospot.data.model.SubcategoryItem

object EthiopiaHierarchyManager {

    /**
     * Standard Ethiopian Administrative Hierarchy.
     * Configurable and extensible.
     */
    val ethiopianRegions = listOf(
        EthiopianRegion(
            code = "AA",
            name = "Addis Ababa",
            majorCities = listOf(
                EthiopianCity(
                    name = "Addis Ababa",
                    subCities = listOf(
                        EthiopianSubCity("Bole", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05", "Woreda 06", "Woreda 07")),
                        EthiopianSubCity("Kirkos", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05", "Woreda 06")),
                        EthiopianSubCity("Arada", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05")),
                        EthiopianSubCity("Yeka", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05", "Woreda 06")),
                        EthiopianSubCity("Lideta", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05")),
                        EthiopianSubCity("Nifas Silk-Lafto", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05")),
                        EthiopianSubCity("Kolfe Keranio", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05")),
                        EthiopianSubCity("Gullele", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04", "Woreda 05")),
                        EthiopianSubCity("Akaky Kaliti", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04")),
                        EthiopianSubCity("Addis Ketema", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04")),
                        EthiopianSubCity("Lemi Kura", listOf("Woreda 01", "Woreda 02", "Woreda 03", "Woreda 04"))
                    )
                )
            )
        ),
        EthiopianRegion(
            code = "OR",
            name = "Oromia",
            majorCities = listOf(
                EthiopianCity("Adama"),
                EthiopianCity("Bishoftu"),
                EthiopianCity("Jimma"),
                EthiopianCity("Shashemene"),
                EthiopianCity("Burayu"),
                EthiopianCity("Sebeta")
            )
        ),
        EthiopianRegion(
            code = "AM",
            name = "Amhara",
            majorCities = listOf(
                EthiopianCity("Bahir Dar"),
                EthiopianCity("Gondar"),
                EthiopianCity("Dessie"),
                EthiopianCity("Debre Birhan"),
                EthiopianCity("Kombolcha")
            )
        ),
        EthiopianRegion(
            code = "SI",
            name = "Sidama",
            majorCities = listOf(
                EthiopianCity("Hawassa"),
                EthiopianCity("Yirgalem"),
                EthiopianCity("Aleta Wendo")
            )
        ),
        EthiopianRegion(
            code = "TG",
            name = "Tigray",
            majorCities = listOf(
                EthiopianCity("Mekelle"),
                EthiopianCity("Adigrat"),
                EthiopianCity("Shire"),
                EthiopianCity("Axum")
            )
        ),
        EthiopianRegion(
            code = "DD",
            name = "Dire Dawa",
            majorCities = listOf(
                EthiopianCity("Dire Dawa")
            )
        ),
        EthiopianRegion(
            code = "SO",
            name = "Somali",
            majorCities = listOf(
                EthiopianCity("Jijiga"),
                EthiopianCity("Gode"),
                EthiopianCity("Degehabur")
            )
        ),
        EthiopianRegion(
            code = "HA",
            name = "Harari",
            majorCities = listOf(
                EthiopianCity("Harar")
            )
        ),
        EthiopianRegion(
            code = "AF",
            name = "Afar",
            majorCities = listOf(
                EthiopianCity("Semera"),
                EthiopianCity("Awash")
            )
        ),
        EthiopianRegion(
            code = "BE",
            name = "Benishangul-Gumuz",
            majorCities = listOf(
                EthiopianCity("Asosa")
            )
        ),
        EthiopianRegion(
            code = "GA",
            name = "Gambela",
            majorCities = listOf(
                EthiopianCity("Gambela")
            )
        ),
        EthiopianRegion(
            code = "CE",
            name = "Central Ethiopia",
            majorCities = listOf(
                EthiopianCity("Hosanna"),
                EthiopianCity("Butajira"),
                EthiopianCity("Worabe")
            )
        ),
        EthiopianRegion(
            code = "SE",
            name = "South Ethiopia",
            majorCities = listOf(
                EthiopianCity("Arba Minch"),
                EthiopianCity("Wolaita Sodo"),
                EthiopianCity("Dilla"),
                EthiopianCity("Jinka")
            )
        )
    )

    /**
     * Standard Scalable Categories and Subcategories for Ethiopia.
     */
    val defaultCategories = listOf(
        CategoryItem(
            slug = "food-dining",
            name = "Food & Dining",
            icon = "🍽️",
            count = 142,
            subcategories = listOf(
                SubcategoryItem("restaurant", "Restaurant"),
                SubcategoryItem("cafe", "Café & Coffee"),
                SubcategoryItem("bakery", "Bakery & Pastry"),
                SubcategoryItem("fast-food", "Fast Food"),
                SubcategoryItem("traditional-food", "Traditional Ethiopian Food")
            )
        ),
        CategoryItem(
            slug = "healthcare",
            name = "Healthcare",
            icon = "🩺",
            count = 56,
            subcategories = listOf(
                SubcategoryItem("hospital", "Hospital"),
                SubcategoryItem("clinic", "Specialty Clinic"),
                SubcategoryItem("laboratory", "Laboratory & Diagnostic Center"),
                SubcategoryItem("pharmacy", "Pharmacy"),
                SubcategoryItem("dental", "Dental Clinic"),
                SubcategoryItem("diagnostic-center", "Diagnostic Center")
            )
        ),
        CategoryItem(
            slug = "shopping",
            name = "Shopping",
            icon = "🛍️",
            count = 89,
            subcategories = listOf(
                SubcategoryItem("supermarket", "Supermarket & Hypermarket"),
                SubcategoryItem("clothing", "Clothing & Fashion"),
                SubcategoryItem("electronics", "Electronics & Appliances"),
                SubcategoryItem("furniture", "Furniture & Home Decor"),
                SubcategoryItem("cosmetics", "Cosmetics & Beauty")
            )
        ),
        CategoryItem(
            slug = "professional-services",
            name = "Professional Services",
            icon = "⚖️",
            count = 72,
            subcategories = listOf(
                SubcategoryItem("lawyer", "Legal & Advocate"),
                SubcategoryItem("accountant", "Accounting & Audit"),
                SubcategoryItem("consultant", "Business Consultant"),
                SubcategoryItem("engineer", "Engineering & Architecture"),
                SubcategoryItem("photographer", "Photography & Media Studio")
            )
        ),
        CategoryItem(
            slug = "automotive",
            name = "Automotive",
            icon = "🚗",
            count = 43,
            subcategories = listOf(
                SubcategoryItem("car-dealer", "Car Dealer & Showroom"),
                SubcategoryItem("auto-repair", "Auto Repair & Garage"),
                SubcategoryItem("spare-parts", "Spare Parts"),
                SubcategoryItem("car-wash", "Car Wash & Detailing")
            )
        ),
        CategoryItem(
            slug = "accommodation",
            name = "Accommodation",
            icon = "🏨",
            count = 65,
            subcategories = listOf(
                SubcategoryItem("hotel", "Hotel"),
                SubcategoryItem("guest-house", "Guest House"),
                SubcategoryItem("resort", "Resort"),
                SubcategoryItem("lodge", "Lodge & Eco-Stay")
            )
        ),
        CategoryItem(
            slug = "education",
            name = "Education",
            icon = "🎓",
            count = 48,
            subcategories = listOf(
                SubcategoryItem("school", "Primary & Secondary School"),
                SubcategoryItem("college", "College"),
                SubcategoryItem("university", "University"),
                SubcategoryItem("training-center", "Training Center & Language Institute")
            )
        ),
        CategoryItem(
            slug = "technology",
            name = "Technology",
            icon = "💻",
            count = 51,
            subcategories = listOf(
                SubcategoryItem("software-company", "Software & Tech Company"),
                SubcategoryItem("computer-shop", "Computer & Laptop Shop"),
                SubcategoryItem("phone-shop", "Phone & Accessories Shop"),
                SubcategoryItem("internet-service", "Internet Service Provider"),
                SubcategoryItem("electronics-repair", "Electronics & Device Repair")
            )
        )
    )
}
