package com.lib.print

import android.graphics.Typeface
import com.lib.print.component.Align
import com.lib.print.component.BasePrint
import com.lib.print.component.FontSize
import com.lib.print.component.FontStyle
import com.lib.print.component.LayoutAbsolute
import com.lib.print.component.LayoutFlex
import com.lib.print.component.LayoutKeyValue
import com.lib.print.component.PrintImage
import com.lib.print.component.PrintText
import com.lib.print.component.PrintTextFont

/**
 * Marks PrintBitmap's type-safe Kotlin DSL scopes.
 *
 * The marker prevents accidentally adding a receipt-level item (for example a
 * feed) while configuring a nested layout.
 */
@DslMarker
annotation class PrintBitmapDsl

/**
 * Creates a [Print] using the type-safe Kotlin DSL.
 *
 * The returned instance can still be extended with the regular builder API and
 * rendered later by calling [Print.build].
 */
fun print(block: PrintScope.() -> Unit): Print =
    Print().dsl(block)

/**
 * Adds DSL content to an existing [Print] instance.
 *
 * This is useful when migrating an existing chained builder incrementally.
 */
fun Print.dsl(block: PrintScope.() -> Unit): Print = apply {
    PrintScope(this).apply(block)
}

@PrintBitmapDsl
class PrintScope internal constructor(
    private val target: Print
) : ComponentScope({ target.add(it) }) {

    fun config(
        scale: Float = 1f,
        defaultFont: Typeface? = null,
        defaultTextSize: Float? = null
    ) {
        target.config(scale, defaultFont, defaultTextSize)
    }

    fun orientation(orientation: PrintOrientation) {
        target.orientation(orientation)
    }

    fun horizontal() {
        target.horizontal()
    }

    fun vertical() {
        target.vertical()
    }

    fun feed(size: Int = Print.FEED_SIZE) {
        target.feed(size)
    }

    fun singleLine(isDash: Boolean = false) {
        target.singleLine(isDash)
    }

    fun doubleLine(isDash: Boolean = false) {
        target.doubleLineLine(isDash)
    }
}

@PrintBitmapDsl
open class ComponentScope internal constructor(
    private val append: (BasePrint) -> Unit
) {
    /**
     * Adds any custom [BasePrint] component to the current scope.
     */
    fun item(component: BasePrint) {
        append(component)
    }

    fun text(
        value: String,
        fontSize: FontSize = FontSize.NORMAL,
        align: Align = Align.LEFT,
        fontStyle: FontStyle = FontStyle.NORMAL,
        typeface: Typeface? = null
    ) {
        append(createText(value, fontSize.size, align, fontStyle, typeface))
    }

    fun text(
        value: String,
        fontSize: Int,
        align: Align = Align.LEFT,
        fontStyle: FontStyle = FontStyle.NORMAL,
        typeface: Typeface? = null
    ) {
        append(createText(value, fontSize, align, fontStyle, typeface))
    }

    fun <T> image(
        value: T,
        align: Align = Align.LEFT,
        width: Int = 200
    ) {
        append(PrintImage(value, align, width))
    }

    fun absolute(block: ComponentScope.() -> Unit) {
        val children = mutableListOf<BasePrint>()
        ComponentScope(children::add).apply(block)
        append(LayoutAbsolute(children))
    }

    fun flex(block: FlexScope.() -> Unit) {
        val scope = FlexScope().apply(block)
        append(scope.build())
    }

    fun keyValues(
        rows: List<Pair<String, String>>,
        textSizePx: Float = 22f,
        gapDp: Float = 4f,
        lineSpacingPx: Int = 6,
        useMonospace: Boolean = false
    ) {
        append(
            LayoutKeyValue(
                rows = rows,
                textSizePx = textSizePx,
                gapDp = gapDp,
                lineSpacingPx = lineSpacingPx,
                useMonospace = useMonospace
            )
        )
    }

    fun keyValues(
        vararg rows: Pair<String, String>,
        textSizePx: Float = 22f,
        gapDp: Float = 4f,
        lineSpacingPx: Int = 6,
        useMonospace: Boolean = false
    ) {
        keyValues(rows.toList(), textSizePx, gapDp, lineSpacingPx, useMonospace)
    }
}

@PrintBitmapDsl
class FlexScope internal constructor() {
    private val children = mutableListOf<BasePrint>()
    private val flexes = mutableListOf<Float>()

    fun item(component: BasePrint, flex: Float = 1f) {
        require(flex >= 0f) { "Flex harus >= 0" }
        children += component
        flexes += flex
    }

    fun text(
        value: String,
        flex: Float = 1f,
        fontSize: FontSize = FontSize.NORMAL,
        align: Align = Align.LEFT,
        fontStyle: FontStyle = FontStyle.NORMAL,
        typeface: Typeface? = null
    ) {
        item(createText(value, fontSize.size, align, fontStyle, typeface), flex)
    }

    fun text(
        value: String,
        fontSize: Int,
        flex: Float = 1f,
        align: Align = Align.LEFT,
        fontStyle: FontStyle = FontStyle.NORMAL,
        typeface: Typeface? = null
    ) {
        item(createText(value, fontSize, align, fontStyle, typeface), flex)
    }

    fun <T> image(
        value: T,
        flex: Float = 1f,
        align: Align = Align.LEFT,
        width: Int = 200
    ) {
        item(PrintImage(value, align, width), flex)
    }

    fun absolute(flex: Float = 1f, block: ComponentScope.() -> Unit) {
        val children = mutableListOf<BasePrint>()
        ComponentScope(children::add).apply(block)
        item(LayoutAbsolute(children), flex)
    }

    fun flex(flex: Float = 1f, block: FlexScope.() -> Unit) {
        item(FlexScope().apply(block).build(), flex)
    }

    fun keyValues(
        rows: List<Pair<String, String>>,
        flex: Float = 1f,
        textSizePx: Float = 22f,
        gapDp: Float = 4f,
        lineSpacingPx: Int = 6,
        useMonospace: Boolean = false
    ) {
        item(
            LayoutKeyValue(
                rows = rows,
                textSizePx = textSizePx,
                gapDp = gapDp,
                lineSpacingPx = lineSpacingPx,
                useMonospace = useMonospace
            ),
            flex
        )
    }

    internal fun build(): LayoutFlex =
        LayoutFlex(children, flexes.toFloatArray())
}

private fun createText(
    value: String,
    fontSize: Int,
    align: Align,
    fontStyle: FontStyle,
    typeface: Typeface?
): BasePrint =
    if (typeface == null) {
        PrintText(value, fontSize, align, fontStyle)
    } else {
        PrintTextFont(typeface, value, fontSize, align, fontStyle)
    }
