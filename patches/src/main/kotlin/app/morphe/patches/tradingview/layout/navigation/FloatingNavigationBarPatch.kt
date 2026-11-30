/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tradingview.layout.navigation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findElementByAttributeValueOrThrow

private const val DIVIDER_VIEW = "com.tradingview.tradingviewapp.core.view.custom.DividerView"
private const val PILL_DRAWABLE = "hx_tradingview_floating_navigation"
private const val SIDE_MARGIN = "12dp"
private const val VERTICAL_MARGIN = "8dp"

private val PILL_XML = """
    <?xml version="1.0" encoding="utf-8"?>
    <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
        <corners android:radius="1000dp" />
        <solid android:color="?colorBackground" />
        <stroke android:width="1dp" android:color="?colorDividerOnSurface" />
    </shape>
""".trimIndent()

@Suppress("unused")
val floatingNavigationBarPatch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating rounded bar.",
    default = false,
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)

    execute {
        resourceFile("res/drawable/$PILL_DRAWABLE.xml").writeText(PILL_XML)
        document("res/layout/fragment_main.xml").use { document ->
            val elements = document.getElementsByTagName("*")
            val container = elements.findElementByAttributeValueOrThrow("android:id", "@id/main_cbo_bottom")
            val navigation = elements.findElementByAttributeValueOrThrow("android:id", "@id/main_btv")
            val divider = container.getElementsByTagName(DIVIDER_VIEW).item(0)
                ?: throw PatchException("No divider in the tab bar")
            container.removeChild(divider)
            navigation.setAttribute("android:background", "@drawable/$PILL_DRAWABLE")
            navigation.setAttribute("android:layout_marginStart", SIDE_MARGIN)
            navigation.setAttribute("android:layout_marginEnd", SIDE_MARGIN)
            navigation.setAttribute("android:layout_marginTop", VERTICAL_MARGIN)
            navigation.setAttribute("android:layout_marginBottom", VERTICAL_MARGIN)
        }
    }
}
