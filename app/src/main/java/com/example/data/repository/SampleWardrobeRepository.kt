package com.example.data.repository

import com.example.data.model.ClothingItem
import com.example.data.model.FashionCategory
import com.example.util.ImageUtils

data class SampleModel(
    val id: String,
    val name: String,
    val gender: String,
    val description: String,
    val imageBase64: String
)

object SampleWardrobeRepository {

    val sampleModels: List<SampleModel> by lazy {
        listOf(
            SampleModel(
                id = "model_sophia",
                name = "Sophia S.",
                gender = "Female",
                description = "Studio Portrait • Neutral Lighting",
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSamplePersonBitmap("Female", "Studio"))
            ),
            SampleModel(
                id = "model_lucas",
                name = "Lucas V.",
                gender = "Male",
                description = "Editorial Portrait • Clean Stance",
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSamplePersonBitmap("Male", "Editorial"))
            ),
            SampleModel(
                id = "model_maya",
                name = "Maya L.",
                gender = "Female",
                description = "High Fashion • Minimal Studio",
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSamplePersonBitmap("Female", "Runway"))
            )
        )
    }

    val sampleGarments: List<ClothingItem> by lazy {
        listOf(
            ClothingItem(
                id = "garment_jacket_01",
                name = "Italian Biker Leather Jacket",
                category = FashionCategory.JACKET,
                color = "Black",
                brand = "Milano Studio",
                description = "Supple full-grain nappa leather with asymmetrical silver zippers",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("JACKET", 0xFF18181B.toInt(), "Leather Jacket"))
            ),
            ClothingItem(
                id = "garment_dress_01",
                name = "Silk Emerald Evening Gown",
                category = FashionCategory.DRESS,
                color = "Green",
                brand = "Maison L'Étoile",
                description = "Floor-length pure silk satin with draped cowl neckline",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("DRESS", 0xFF047857.toInt(), "Silk Gown"))
            ),
            ClothingItem(
                id = "garment_hoodie_01",
                name = "Cyberpunk Violet Oversized Hoodie",
                category = FashionCategory.CLOTHING,
                color = "Purple",
                brand = "Neo Tokyo",
                description = "Heavyweight 450gsm organic cotton with subtle neon accents",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("CLOTHING", 0xFF7C3AED.toInt(), "Violet Hoodie"))
            ),
            ClothingItem(
                id = "garment_pants_01",
                name = "Raw Selvedge Denim Jeans",
                category = FashionCategory.PANTS,
                color = "Blue",
                brand = "Kuroki Denim",
                description = "14oz Japanese raw indigo denim with classic straight cut",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("PANTS", 0xFF1E3A8A.toInt(), "Raw Denim"))
            ),
            ClothingItem(
                id = "garment_shirt_01",
                name = "Crisp Poplin Button-Down Shirt",
                category = FashionCategory.SHIRT,
                color = "White",
                brand = "Atelier Oxford",
                description = "Tailored pinpoint cotton shirt with reinforced spread collar",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("SHIRT", 0xFFF8FAFC.toInt(), "White Shirt"))
            ),
            ClothingItem(
                id = "garment_shoes_01",
                name = "Architectural Platform Sneakers",
                category = FashionCategory.SHOES,
                color = "White",
                brand = "Veloce Lab",
                description = "Sculpted EVA foam sole with calfskin leather panelling",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("SHOES", 0xFFE2E8F0.toInt(), "Sneakers"))
            ),
            ClothingItem(
                id = "garment_watch_01",
                name = "18K Gold Royal Chronograph",
                category = FashionCategory.WATCH,
                color = "Gold",
                brand = "Geneva Haute",
                description = "Solid gold case with sapphire crystal and sunburst dial",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("WATCH", 0xFFF59E0B.toInt(), "Gold Watch"))
            ),
            ClothingItem(
                id = "garment_glasses_01",
                name = "Titanium Hexagonal Sunglasses",
                category = FashionCategory.GLASSES,
                color = "Black",
                brand = "Optique Luxe",
                description = "Ultralight titanium frame with polarized gradient dark lenses",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("GLASSES", 0xFF0F172A.toInt(), "Sunglasses"))
            ),
            ClothingItem(
                id = "garment_bag_01",
                name = "Structured Crimson Crossbody Bag",
                category = FashionCategory.BAG,
                color = "Red",
                brand = "Valentia Roma",
                description = "Pebbled calf leather with polished gold turnlock clasp",
                isSample = true,
                imageBase64 = ImageUtils.bitmapToBase64(ImageUtils.createSampleGarmentBitmap("BAG", 0xFFBE123C.toInt(), "Crossbody Bag"))
            )
        )
    }
}
