package com.nutricore.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision

/**
 * Lightweight, high-FPS offline image loader using AsyncImage (zero subcomposition overhead)
 * with cached ImageRequest and RGB_565 hardware bitmaps for buttery 60fps scrolling & taps.
 */
@Composable
fun NutriFoodImage(
    imageAsset: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val request = remember(imageAsset) {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/$imageAsset")
            .allowRgb565(true)
            .precision(Precision.INEXACT)
            .build()
    }
    val fallbackBrush = remember(imageAsset) {
        when {
            imageAsset.contains("fish") -> Brush.linearGradient(listOf(Color(0xFFFEE2E2), Color(0xFFFCE7F3)))
            imageAsset.contains("keerai") || imageAsset.contains("moringa") -> Brush.linearGradient(listOf(Color(0xFFE8F0FE), Color(0xFFFCE7F3)))
            else -> Brush.linearGradient(listOf(Color(0xFFEEF3FA), Color(0xFFE8F0FE)))
        }
    }

    Box(modifier = modifier.background(fallbackBrush)) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.matchParentSize()
        )
    }
}
