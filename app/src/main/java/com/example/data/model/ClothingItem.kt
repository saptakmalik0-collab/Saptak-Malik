package com.example.data.model

enum class FashionCategory(
    val displayName: String,
    val iconEmoji: String,
    val description: String
) {
    CLOTHING("Clothing", "👕", "Tops, t-shirts, knitwear & casual wear"),
    PANTS("Pants & Jeans", "👖", "Trousers, denim, shorts & leggings"),
    DRESS("Dresses & Gowns", "👗", "Evening dresses, summer gowns & one-pieces"),
    SHIRT("Shirts & Blouses", "👔", "Formal button-downs & collared shirts"),
    JACKET("Jackets & Outerwear", "🧥", "Blazers, leather jackets, coats & hoodies"),
    SHOES("Shoes & Footwear", "👟", "Sneakers, heels, boots & formal shoes"),
    BAG("Bags & Purses", "👜", "Handbags, crossbodies, totes & clutches"),
    JEWELRY("Jewelry", "💍", "Necklaces, rings, earrings & bracelets"),
    WATCH("Watches", "⌚", "Luxury timepieces & smartwatches"),
    GLASSES("Glasses", "🕶️", "Sunglasses & designer eyewear"),
    HAT("Hats & Headwear", "🎩", "Hats, caps, beanies & berets"),
    ACCESSORY("Accessories", "🧣", "Scarves, belts, ties & pocket squares"),
    OTHER("Other Wearable", "✨", "Fashion item");

    companion object {
        fun autoDetectCategory(itemName: String): FashionCategory {
            val name = itemName.lowercase()
            return when {
                name.contains("pant") || name.contains("jean") || name.contains("trouser") || name.contains("short") -> PANTS
                name.contains("dress") || name.contains("gown") || name.contains("skirt") -> DRESS
                name.contains("shirt") || name.contains("blouse") || name.contains("button") -> SHIRT
                name.contains("jacket") || name.contains("coat") || name.contains("blazer") || name.contains("hoodie") -> JACKET
                name.contains("shoe") || name.contains("sneaker") || name.contains("boot") || name.contains("heel") || name.contains("loafer") -> SHOES
                name.contains("bag") || name.contains("purse") || name.contains("tote") || name.contains("clutch") -> BAG
                name.contains("watch") || name.contains("timepiece") -> WATCH
                name.contains("glass") || name.contains("sunglass") || name.contains("eyewear") -> GLASSES
                name.contains("hat") || name.contains("cap") || name.contains("beanie") || name.contains("beret") -> HAT
                name.contains("necklace") || name.contains("ring") || name.contains("earring") || name.contains("bracelet") || name.contains("jewelry") -> JEWELRY
                name.contains("scarf") || name.contains("belt") || name.contains("tie") -> ACCESSORY
                else -> CLOTHING
            }
        }
    }
}

data class ClothingItem(
    val id: String,
    val name: String,
    val category: FashionCategory,
    val imageBase64: String? = null,
    val imageUri: String? = null,
    val color: String = "Classic",
    val brand: String = "Trial Studio",
    val description: String = "",
    val isSample: Boolean = false,
    val isSelected: Boolean = true
)
