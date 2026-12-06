package com.exitcreations.exit.passenger.tourism

data class CategorySpec(
    val number: String,
    val title: String,
    val countKey: String,
    val listingFilter: String
)

object CategoryMapping {
    val categories = listOf(
        CategorySpec("01", "Places to see", "PLACES_TO_SEE", "SPOTS"),
        CategorySpec("02", "Eat & drink", "EAT_DRINK", "FOOD"),
        CategorySpec("03", "Stay local", "STAY_LOCAL", "STAY"),
        CategorySpec("04", "Things to do", "THINGS_TO_DO", "ACTIVITY")
    )

    fun formatCount(countMap: Map<String, Int>?, countKey: String): String {
        if (countMap == null) return "—"
        val count = countMap[countKey]
        return if (count != null) "$count FOUND" else "—"
    }

    fun mapCategoryDisplay(rawCategory: String): String {
        return when (rawCategory.uppercase()) {
            "RESTAURANT", "RESTRO", "FOOD", "EAT_DRINK", "CAFE" -> "RESTAURANT"
            "HOMESTAY", "HOTEL", "RESORT", "STAY", "STAY_LOCAL" -> "HOMESTAY"
            "TOURIST_SPOT", "SPOTS", "PLACES_TO_SEE" -> "TOURIST SPOT"
            "ACTIVITY", "THINGS_TO_DO" -> "ACTIVITY"
            else -> rawCategory.replace("_", " ").uppercase()
        }
    }
}
