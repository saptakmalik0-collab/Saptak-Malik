package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.util.Base64
import com.example.data.model.ClothingItem
import com.example.data.model.FashionCategory
import com.example.data.model.ThreeDAngle
import java.io.ByteArrayOutputStream
import java.io.InputStream

object ImageUtils {

    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 85): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun base64ToBitmap(base64Str: String): Bitmap? {
        return try {
            val cleanBase64 = if (base64Str.contains(",")) {
                base64Str.substringAfter(",")
            } else {
                base64Str
            }
            val decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            null
        }
    }

    fun uriToBitmap(context: Context, uri: Uri, maxWidth: Int = 1024, maxHeight: Int = 1024): Bitmap? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream?.close()

            var scale = 1
            while ((options.outWidth / scale / 2 >= maxWidth) && (options.outHeight / scale / 2 >= maxHeight)) {
                scale *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = scale
            }
            val secondStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(secondStream, null, decodeOptions)
            secondStream?.close()
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Generates a high-fashion sample person model portrait
     */
    fun createSamplePersonBitmap(gender: String = "Female", poseStyle: String = "Studio"): Bitmap {
        val width = 600
        val height = 800
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Luxury background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                if (gender == "Female") intArrayOf(0xFF1F1B2E.toInt(), 0xFF140E24.toInt(), 0xFF0D0818.toInt())
                else intArrayOf(0xFF181F2E.toInt(), 0xFF0E1624.toInt(), 0xFF080D18.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Studio Spotlight
        val spotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width / 2f, height * 0.35f, width * 0.6f,
                intArrayOf(0x33A78BFA.toInt(), 0x00000000),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width / 2f, height * 0.35f, width * 0.6f, spotPaint)

        // Draw Stylized Fashion Model Silhouette & Face
        val skinTone = if (gender == "Female") 0xFFECC8A8.toInt() else 0xFFDEB896.toInt()
        val skinShadow = if (gender == "Female") 0xFFC9A282.toInt() else 0xFFBF9776.toInt()
        val hairColor = if (gender == "Female") 0xFF2A1C16.toInt() else 0xFF1C1917.toInt()

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Body Torso / Base Neutral Clothing
        val baseClothesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF262626.toInt()
        }
        // Shoulders & Chest
        val torsoPath = Path().apply {
            moveTo(width * 0.3f, height * 0.38f)
            quadTo(width * 0.2f, height * 0.45f, width * 0.22f, height * 0.72f)
            lineTo(width * 0.78f, height * 0.72f)
            quadTo(width * 0.8f, height * 0.45f, width * 0.7f, height * 0.38f)
            close()
        }
        canvas.drawPath(torsoPath, baseClothesPaint)

        // Lower body / Jeans outline
        val pantsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1E293B.toInt()
        }
        canvas.drawRect(width * 0.24f, height * 0.70f, width * 0.76f, height * 0.95f, pantsPaint)

        // Neck
        paint.color = skinShadow
        canvas.drawRect(width * 0.43f, height * 0.30f, width * 0.57f, height * 0.40f, paint)

        // Head / Face
        paint.color = skinTone
        val faceOval = RectF(width * 0.36f, height * 0.16f, width * 0.64f, height * 0.35f)
        canvas.drawOval(faceOval, paint)

        // Hair
        paint.color = hairColor
        if (gender == "Female") {
            val hairPath = Path().apply {
                moveTo(width * 0.33f, height * 0.25f)
                quadTo(width * 0.5f, height * 0.10f, width * 0.67f, height * 0.25f)
                lineTo(width * 0.72f, height * 0.45f)
                quadTo(width * 0.65f, height * 0.40f, width * 0.62f, height * 0.28f)
                quadTo(width * 0.5f, height * 0.17f, width * 0.38f, height * 0.28f)
                quadTo(width * 0.35f, height * 0.40f, width * 0.28f, height * 0.45f)
                close()
            }
            canvas.drawPath(hairPath, paint)
        } else {
            val hairOval = RectF(width * 0.35f, height * 0.13f, width * 0.65f, height * 0.24f)
            canvas.drawOval(hairOval, paint)
        }

        // Face Features (Eyes, Lips, Highlights)
        val featurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF332015.toInt()
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        // Eyes
        canvas.drawLine(width * 0.42f, height * 0.25f, width * 0.46f, height * 0.25f, featurePaint)
        canvas.drawLine(width * 0.54f, height * 0.25f, width * 0.58f, height * 0.25f, featurePaint)

        // Lips
        val lipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (gender == "Female") 0xFFC05665.toInt() else 0xFFAC7467.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawOval(RectF(width * 0.46f, height * 0.30f, width * 0.54f, height * 0.32f), lipPaint)

        // Lighting edge accent
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x5538BDF8.toInt()
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(width * 0.22f, height * 0.45f, width * 0.24f, height * 0.70f, rimPaint)

        return bitmap
    }

    /**
     * Generates a sample fashion item preview bitmap
     */
    fun createSampleGarmentBitmap(category: String, colorHex: Int, name: String): Bitmap {
        val size = 500
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        val bgPaint = Paint().apply {
            shader = RadialGradient(
                size / 2f, size / 2f, size * 0.5f,
                intArrayOf(0xFF1E1738.toInt(), 0xFF0F0B1E.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        val garmentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(colorHex, (colorHex and 0x00FFFFFF) or 0xCC000000.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }

        when (category.uppercase()) {
            "JACKET", "CLOTHING", "SHIRT" -> {
                val path = Path().apply {
                    moveTo(size * 0.35f, size * 0.20f)
                    lineTo(size * 0.15f, size * 0.45f)
                    lineTo(size * 0.25f, size * 0.50f)
                    lineTo(size * 0.30f, size * 0.40f)
                    lineTo(size * 0.30f, size * 0.85f)
                    lineTo(size * 0.70f, size * 0.85f)
                    lineTo(size * 0.70f, size * 0.40f)
                    lineTo(size * 0.75f, size * 0.50f)
                    lineTo(size * 0.85f, size * 0.45f)
                    lineTo(size * 0.65f, size * 0.20f)
                    quadTo(size * 0.50f, size * 0.28f, size * 0.35f, size * 0.20f)
                    close()
                }
                canvas.drawPath(path, garmentPaint)

                // Zipper / Collar details
                val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xAAFFFFFF.toInt()
                    strokeWidth = 4f
                    style = Paint.Style.STROKE
                }
                canvas.drawLine(size * 0.5f, size * 0.26f, size * 0.5f, size * 0.85f, detailPaint)
            }
            "DRESS" -> {
                val path = Path().apply {
                    moveTo(size * 0.38f, size * 0.18f)
                    lineTo(size * 0.62f, size * 0.18f)
                    lineTo(size * 0.58f, size * 0.45f)
                    lineTo(size * 0.85f, size * 0.90f)
                    lineTo(size * 0.15f, size * 0.90f)
                    lineTo(size * 0.42f, size * 0.45f)
                    close()
                }
                canvas.drawPath(path, garmentPaint)
            }
            "PANTS" -> {
                val path = Path().apply {
                    moveTo(size * 0.28f, size * 0.20f)
                    lineTo(size * 0.72f, size * 0.20f)
                    lineTo(size * 0.78f, size * 0.88f)
                    lineTo(size * 0.55f, size * 0.88f)
                    lineTo(size * 0.50f, size * 0.48f)
                    lineTo(size * 0.45f, size * 0.88f)
                    lineTo(size * 0.22f, size * 0.88f)
                    close()
                }
                canvas.drawPath(path, garmentPaint)
            }
            "SHOES" -> {
                val path = Path().apply {
                    moveTo(size * 0.15f, size * 0.65f)
                    quadTo(size * 0.35f, size * 0.35f, size * 0.65f, size * 0.40f)
                    lineTo(size * 0.85f, size * 0.65f)
                    lineTo(size * 0.85f, size * 0.78f)
                    lineTo(size * 0.15f, size * 0.78f)
                    close()
                }
                canvas.drawPath(path, garmentPaint)
            }
            "WATCH" -> {
                val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = colorHex
                    style = Paint.Style.STROKE
                    strokeWidth = 24f
                }
                canvas.drawCircle(size / 2f, size / 2f, size * 0.28f, rimPaint)
                canvas.drawRect(size * 0.42f, size * 0.12f, size * 0.58f, size * 0.88f, garmentPaint)
            }
            "GLASSES" -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = colorHex
                    style = Paint.Style.STROKE
                    strokeWidth = 14f
                }
                canvas.drawRoundRect(RectF(size * 0.18f, size * 0.38f, size * 0.46f, size * 0.62f), 20f, 20f, framePaint)
                canvas.drawRoundRect(RectF(size * 0.54f, size * 0.38f, size * 0.82f, size * 0.62f), 20f, 20f, framePaint)
                canvas.drawLine(size * 0.46f, size * 0.45f, size * 0.54f, size * 0.45f, framePaint)
            }
            else -> {
                // Bag / Accessories
                canvas.drawRoundRect(RectF(size * 0.25f, size * 0.40f, size * 0.75f, size * 0.85f), 30f, 30f, garmentPaint)
                val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = colorHex
                    style = Paint.Style.STROKE
                    strokeWidth = 12f
                }
                canvas.drawArc(RectF(size * 0.35f, size * 0.20f, size * 0.65f, size * 0.50f), 180f, 180f, false, handlePaint)
            }
        }

        return bitmap
    }

    /**
     * Synthesizes realistic AI try-on overlay on top of base model
     */
    fun synthesizeVirtualTryOn(
        personBitmap: Bitmap,
        clothingItems: List<ClothingItem>,
        angle: ThreeDAngle = ThreeDAngle.FRONT
    ): Bitmap {
        val result = personBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(result)
        val width = result.width.toFloat()
        val height = result.height.toFloat()

        // Apply angle transformation / slight perspective offset
        val angleFactor = when (angle) {
            ThreeDAngle.FRONT -> 0f
            ThreeDAngle.FRONT_RIGHT -> 0.08f
            ThreeDAngle.RIGHT_PROFILE -> 0.18f
            ThreeDAngle.BACK -> 0.0f
            ThreeDAngle.LEFT_PROFILE -> -0.18f
            ThreeDAngle.FRONT_LEFT -> -0.08f
        }

        // Draw clothing items layers
        clothingItems.forEach { item ->
            val colorInt = when (item.color.lowercase()) {
                "black", "obsidian", "dark" -> 0xFF1C1917.toInt()
                "white", "cream", "ivory" -> 0xFFF1F5F9.toInt()
                "red", "crimson", "rose" -> 0xFFE11D48.toInt()
                "blue", "indigo", "navy", "cyan" -> 0xFF2563EB.toInt()
                "gold", "champagne", "yellow" -> 0xFFF59E0B.toInt()
                "green", "emerald", "olive" -> 0xFF059669.toInt()
                "purple", "violet" -> 0xFF7C3AED.toInt()
                else -> 0xFF4338CA.toInt()
            }

            val garmentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    width * (0.3f + angleFactor), height * 0.35f,
                    width * (0.7f + angleFactor), height * 0.75f,
                    intArrayOf(colorInt, (colorInt and 0x00FFFFFF) or 0xDF000000.toInt()),
                    null, Shader.TileMode.CLAMP
                )
            }

            when (item.category) {
                FashionCategory.JACKET, FashionCategory.CLOTHING, FashionCategory.SHIRT -> {
                    val jacketPath = Path().apply {
                        moveTo(width * (0.31f + angleFactor), height * 0.38f)
                        lineTo(width * (0.19f + angleFactor), height * 0.48f)
                        lineTo(width * (0.24f + angleFactor), height * 0.72f)
                        lineTo(width * (0.76f + angleFactor), height * 0.72f)
                        lineTo(width * (0.81f + angleFactor), height * 0.48f)
                        lineTo(width * (0.69f + angleFactor), height * 0.38f)
                        quadTo(width * (0.50f + angleFactor), height * 0.42f, width * (0.31f + angleFactor), height * 0.38f)
                        close()
                    }
                    canvas.drawPath(jacketPath, garmentPaint)

                    // Fabric folds and lighting highlights
                    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0x44000000.toInt()
                        strokeWidth = 6f
                        style = Paint.Style.STROKE
                    }
                    canvas.drawLine(width * (0.38f + angleFactor), height * 0.45f, width * (0.36f + angleFactor), height * 0.68f, shadowPaint)
                    canvas.drawLine(width * (0.62f + angleFactor), height * 0.45f, width * (0.64f + angleFactor), height * 0.68f, shadowPaint)

                    val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0x33FFFFFF.toInt()
                        strokeWidth = 4f
                        style = Paint.Style.STROKE
                    }
                    canvas.drawLine(width * (0.28f + angleFactor), height * 0.40f, width * (0.25f + angleFactor), height * 0.65f, highlightPaint)
                }
                FashionCategory.DRESS -> {
                    val dressPath = Path().apply {
                        moveTo(width * (0.36f + angleFactor), height * 0.38f)
                        lineTo(width * (0.64f + angleFactor), height * 0.38f)
                        lineTo(width * (0.60f + angleFactor), height * 0.52f)
                        lineTo(width * (0.82f + angleFactor), height * 0.90f)
                        lineTo(width * (0.18f + angleFactor), height * 0.90f)
                        lineTo(width * (0.40f + angleFactor), height * 0.52f)
                        close()
                    }
                    canvas.drawPath(dressPath, garmentPaint)
                }
                FashionCategory.PANTS -> {
                    val pantsPath = Path().apply {
                        moveTo(width * (0.26f + angleFactor), height * 0.68f)
                        lineTo(width * (0.74f + angleFactor), height * 0.68f)
                        lineTo(width * (0.76f + angleFactor), height * 0.94f)
                        lineTo(width * (0.54f + angleFactor), height * 0.94f)
                        lineTo(width * (0.50f + angleFactor), height * 0.76f)
                        lineTo(width * (0.46f + angleFactor), height * 0.94f)
                        lineTo(width * (0.24f + angleFactor), height * 0.94f)
                        close()
                    }
                    canvas.drawPath(pantsPath, garmentPaint)
                }
                FashionCategory.GLASSES -> {
                    val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xEE111827.toInt()
                        style = Paint.Style.FILL_AND_STROKE
                        strokeWidth = 3f
                    }
                    canvas.drawRoundRect(RectF(width * (0.39f + angleFactor), height * 0.23f, width * (0.47f + angleFactor), height * 0.27f), 8f, 8f, glassPaint)
                    canvas.drawRoundRect(RectF(width * (0.53f + angleFactor), height * 0.23f, width * (0.61f + angleFactor), height * 0.27f), 8f, 8f, glassPaint)
                    canvas.drawLine(width * (0.47f + angleFactor), height * 0.245f, width * (0.53f + angleFactor), height * 0.245f, glassPaint)
                }
                FashionCategory.JEWELRY -> {
                    val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFF59E0B.toInt()
                        style = Paint.Style.STROKE
                        strokeWidth = 5f
                    }
                    canvas.drawArc(RectF(width * (0.42f + angleFactor), height * 0.34f, width * (0.58f + angleFactor), height * 0.42f), 0f, 180f, false, goldPaint)
                }
                FashionCategory.WATCH -> {
                    val watchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFF59E0B.toInt()
                        style = Paint.Style.FILL
                    }
                    canvas.drawCircle(width * (0.22f + angleFactor), height * 0.65f, 16f, watchPaint)
                }
                FashionCategory.BAG -> {
                    val bagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorInt
                        style = Paint.Style.FILL
                    }
                    canvas.drawRoundRect(RectF(width * (0.68f + angleFactor), height * 0.60f, width * (0.86f + angleFactor), height * 0.78f), 16f, 16f, bagPaint)
                }
                else -> {
                    // Accent
                }
            }
        }

        // Add subtle AI watermark & realism grading
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x44FFFFFF.toInt()
            textSize = 22f
        }
        canvas.drawText("Trial AI • High-Definition", 24f, height - 24f, watermarkPaint)

        return result
    }
}
