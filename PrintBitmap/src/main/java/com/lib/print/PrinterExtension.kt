package com.lib.print

import android.content.Context
import android.content.res.Resources
import android.graphics.*
import android.os.Build
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import com.lib.print.Print.Companion.FEED_SIZE
import androidx.core.graphics.scale


/**
 * Created by Anonim date on 23/02/2023.
 * Bengkulu, Indonesia.
 * Copyright (c) Company. All rights reserved.
 **/
fun Bitmap.scaledBitmap(desiredWidth: Int = 400): Bitmap {
    val scale = desiredWidth.toFloat() / width.toFloat()
    val height = (height * scale).toInt()
    return this.scale(desiredWidth, height, false)
}

fun Bitmap.blackBitmap(): Bitmap {
    val bitmap = Bitmap.createBitmap(this)
    val canvas = Canvas(bitmap)
    val ma = ColorMatrix()
    ma.setSaturation(0f)
    val paint = Paint()
    paint.colorFilter = ColorMatrixColorFilter(ma)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)
    return bitmap
}

fun Bitmap.replaceColor(): Bitmap {
    val width = this.width
    val height = this.height
    val pixels = IntArray(width * height)
    this.getPixels(pixels, 0, 1 * width, 0, 0, width, height)
    for (x in pixels.indices) {
        if (pixels[x] != Color.TRANSPARENT) pixels[x] = Color.BLACK
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

fun Bitmap.replaceColorTransparent(): Bitmap {
    val width = this.width
    val height = this.height
    val pixels = IntArray(width * height)
    this.getPixels(pixels, 0, 1 * width, 0, 0, width, height)
    for (x in pixels.indices) {
        if (pixels[x] == Color.WHITE) pixels[x] = Color.TRANSPARENT
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

fun Int.feed() : Int = this * FEED_SIZE

fun Context.font(@FontRes resId: Int) : Typeface {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        resources.getFont(resId)
    } else {
        ResourcesCompat.getFont(this, resId)?: Typeface.SERIF
    }
}

fun orderedDither(
    source: Bitmap,
    targetWidth: Int = source.width,
    contrast: Float = 1.3f
): Bitmap {

    val scale = targetWidth.toFloat() / source.width
    val height = (source.height * scale).toInt()

    val bitmap = source.scale(targetWidth, height)

    val width = bitmap.width

    val matrix = arrayOf(
        intArrayOf(0,  8,  2, 10),
        intArrayOf(12, 4, 14, 6),
        intArrayOf(3, 11, 1,  9),
        intArrayOf(15, 7, 13, 5)
    )

    val result = createBitmap(width, height)

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    for (y in 0 until height) {
        for (x in 0 until width) {

            val index = y * width + x
            val color = pixels[index]

            val gray =
                0.299f * Color.red(color) +
                        0.587f * Color.green(color) +
                        0.114f * Color.blue(color)

            val adjusted =
                ((gray - 128f) * contrast + 128f)
                    .coerceIn(0f, 255f)

            val threshold =
                (matrix[y % 4][x % 4] + 0.5f) *
                        (255f / 16f)

            pixels[index] =
                if (adjusted > threshold)
                    Color.WHITE
                else
                    Color.BLACK
        }
    }

    result.setPixels(pixels, 0, width, 0, 0, width, height)
    return result
}

