package com.lib.app

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import com.lib.print.Print
import com.lib.print.PrintOrientation
import com.lib.print.component.*
import com.lib.print.feed
import com.lib.print.font
import com.lib.print.print
import com.lib.print.replaceColor
import androidx.core.graphics.scale
import androidx.core.graphics.createBitmap

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.receipt_card).setOnClickListener {
            val bitmap = testPrintLayout((resources.getDrawable(R.drawable.logo_cashlez, theme) as BitmapDrawable).bitmap.replaceColor())
            findViewById<ImageView>(R.id.result_img).setImageBitmap(bitmap)
        }

        findViewById<Button>(R.id.receipt_card_horizontal).setOnClickListener {
            val bitmap = testPrintHorizontal(
                (resources.getDrawable(R.drawable.logo_cashlez, theme) as BitmapDrawable).bitmap.replaceColor()
            )
            findViewById<ImageView>(R.id.result_img).setImageBitmap(bitmap)
        }

        findViewById<Button>(R.id.receipt_dsl).setOnClickListener {
            val logo =
                (resources.getDrawable(R.drawable.logo_cashlez, theme) as BitmapDrawable)
                    .bitmap
                    .replaceColor()

            findViewById<ImageView>(R.id.result_img).setImageBitmap(
                testPrintDsl(logo)
            )
        }
        findViewById<Button>(R.id.receipt_style_dot).setOnClickListener {
            val img = (resources.getDrawable(R.drawable.img, theme) as BitmapDrawable)
            findViewById<ImageView>(R.id.result_img).setImageBitmap(
                orderedDither(img.bitmap)
            )
        }
    }

    /**
     * Contoh lengkap penggunaan type-safe Kotlin DSL.
     */
    private fun testPrintDsl(logo: Bitmap): Bitmap {
        return print {
            config(
                scale = 2f,
                defaultFont = font(R.font.inconsolata)
            )

            image(logo, align = Align.CENTER, width = 120)
            feed()
            text(
                "TOKO JAYA\nCentral Park\nJakarta Barat",
                align = Align.CENTER,
                fontStyle = FontStyle.BOLD
            )
            feed()

            absolute {
                text("TID: 123456")
                text("MID: 123456789012", align = Align.RIGHT)
            }

            keyValues(
                "BATCH" to "000123",
                "INVOICE" to "000456",
                "REF.NO" to "123456789012",
                textSizePx = 28f,
                useMonospace = true
            )

            feed()
            singleLine(isDash = true)

            flex {
                text(
                    "TOTAL",
                    flex = 0.4f,
                    fontSize = FontSize.LARGE,
                    fontStyle = FontStyle.BOLD
                )
                text(
                    "RP. 200.000",
                    flex = 0.6f,
                    fontSize = FontSize.LARGE,
                    align = Align.RIGHT,
                    fontStyle = FontStyle.BOLD
                )
            }

            doubleLine()
            feed(2.feed())
            text("Terima kasih", align = Align.CENTER)
            text("Powered by PrintBitmap DSL", align = Align.CENTER)
            feed(3.feed())
        }.build(paperWidth = 380)
    }

    private fun testPrintHorizontal(logo: Bitmap) : Bitmap {
        return  Print().config(2f, defaultFont = font(R.font.inconsolata))
            .orientation(PrintOrientation.HORIZONTAL)
            .addHeader(logo).build()
    }

    private fun testPrintLayout(
        logo: Bitmap,
        orientation: PrintOrientation = PrintOrientation.VERTICAL
    ): Bitmap {
        return Print().config(2f, defaultFont = font(R.font.inconsolata))
            .orientation(orientation)
            .addHeader(logo)
            .add(
                LayoutAbsolute(children = arrayListOf(
                PrintText("TID: 123456"),
                PrintText("MID: 123456789012", align = Align.RIGHT),
            ))
            )
            .add(PrintText("CARD TYPE: OFF-US GPN (DIP)"))
            .add(PrintText("1234********9456", fontStyle = FontStyle.BOLD))
            .add(PrintText("Jumadi Janjaya", fontStyle = FontStyle.BOLD))
            .add(PrintText("SETTLED", fontStyle = FontStyle.BOLD))
            .feed()
            .add(LayoutFlex(children = arrayListOf(
                PrintText("REF NO  : 123456789012"),
                PrintText("MAPPR: 123456", align = Align.RIGHT),
            ), flexes = floatArrayOf(0.6f, 0.4f)
            ))
            .add(LayoutAbsolute(children = arrayListOf(
                PrintText("BATCH   : 123456789012"),
                PrintText("INVOICE: 123456", align = Align.RIGHT),
            )))
            .add(LayoutFlex(children = arrayListOf(
                PrintText("DATETIME:"),
                PrintText("22 FEBRUARI 2023/01:15:18 (GMT+07:00)", align = Align.RIGHT)
            ), floatArrayOf(0.3f, 0.7f)
            ))
            .feed(3.feed())
            .add(LayoutAbsolute(children = arrayListOf(
                PrintText("TOTAL  :", FontSize.LARGE, fontStyle = FontStyle.BOLD),
                PrintText("RP. 200.000", FontSize.LARGE, align = Align.RIGHT, fontStyle = FontStyle.BOLD),
            )))
            .add(PrintText("TC:  123456789123"))
            .feed(2.feed())
            .add(PrintText("NO SIGNATURE REQUESTED", align = Align.CENTER))
            .add(PrintText("*** PIN VERIFICATION SUCCESS ***", align = Align.CENTER))
            .add(PrintText("Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim", align = Align.CENTER))
            .feed().addFooter().build(380)
    }


    private fun Print.addHeader(logo: Bitmap) : Print {
        add(PrintImage(logo, Align.CENTER)).feed()
        add(PrintText("Toko Jaya\nCentral Park\nJl Gatot Subroto Kav 12\nJakarta Barat", align = Align.CENTER))
        feed()
        return this
    }

    private fun Print.addFooter() : Print {
        doubleLineLine(true)
        add(PrintText("I agree to pay the total amount above and I have\nrecelved the goods and/or aervloea moordlngly", FontSize.SMALL.size, align = Align.CENTER))
        singleLine()
        feed(3.feed())
        add(PrintText("Powered by PrintBitmap", align = Align.CENTER))
        feed(4.feed())

        return this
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
}
