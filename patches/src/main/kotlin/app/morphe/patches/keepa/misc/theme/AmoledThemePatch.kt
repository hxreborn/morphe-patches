/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.keepa.misc.theme

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.keepa.misc.settings.markPatchApplied
import app.morphe.patches.keepa.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.addStyle
import app.morphe.patches.shared.misc.hostedcomponents.replaceThemeStub
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ASSETS = "assets/app"
private const val VENDOR = "vendor.mjs"
private const val STYLES = "res/values/styles.xml"
private const val NIGHT_STYLES = "res/values-night/styles.xml"
private const val V31_STYLES = "res/values-v31/styles.xml"
private const val COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val BLACK_COLOR = "@android:color/black"
private const val SPLASH_COLOR = "hx_keepa_splash"
private const val STOCK_SPLASH_COLOR = "@color/ns_splash"
private const val SPLASH_ITEM = "windowSplashScreenBackground"
private const val LAUNCH_THEME = "LaunchScreenTheme"
private const val STOCK_SPLASH_STYLE = "HxKeepaStockSplash"
private const val APP_THEME = "AppTheme"
private const val BLACK_THEME = "HxKeepaAmoled"
private const val DIALOG_STYLE = "HxKeepaAmoledDialog"
private const val STOCK_DIALOG_STYLE = "@style/AppTheme.Dialog"

private fun Document.addElement(tag: String, name: String): Element =
    createElement(tag).also {
        it.setAttribute("name", name)
        documentElement.appendChild(it)
    }

private fun Element.addItem(name: String, value: String) {
    val item = ownerDocument.createElement("item")
    item.setAttribute("name", name)
    item.textContent = value
    appendChild(item)
}

private fun Document.style(name: String): Element =
    getElementsByTagName("style").findElementByAttributeValueOrThrow("name", name)

private fun addSplashStyles(): Long {
    document(COLORS).use { it.addElement("color", SPLASH_COLOR).textContent = STOCK_SPLASH_COLOR }
    document(NIGHT_COLORS).use { it.addElement("color", SPLASH_COLOR).textContent = BLACK_COLOR }
    document(V31_STYLES).use { document ->
        val item = document.style(LAUNCH_THEME).getElementsByTagName("item")
            .findElementByAttributeValueOrThrow("name", SPLASH_ITEM)
        if (item.textContent != STOCK_SPLASH_COLOR) {
            throw PatchException("$V31_STYLES: $LAUNCH_THEME does not use $STOCK_SPLASH_COLOR")
        }
        item.textContent = "@color/$SPLASH_COLOR"
    }
    val stockSplash = addStyle(STOCK_SPLASH_STYLE, "@style/$LAUNCH_THEME")
    document(STYLES).use { it.style(STOCK_SPLASH_STYLE).addItem(SPLASH_ITEM, STOCK_SPLASH_COLOR) }
    return stockSplash
}

private fun addBlackTheme(): Long {
    addStyle(DIALOG_STYLE, STOCK_DIALOG_STYLE)
    val blackTheme = addStyle(BLACK_THEME, "@style/$APP_THEME")
    document(NIGHT_STYLES).use { document ->
        document.addElement("style", DIALOG_STYLE).apply {
            setAttribute("parent", STOCK_DIALOG_STYLE)
            addItem("android:background", BLACK_COLOR)
            addItem("colorSurface", BLACK_COLOR)
        }
        document.addElement("style", BLACK_THEME).apply {
            setAttribute("parent", "@style/$APP_THEME")
            addItem("android:windowBackground", BLACK_COLOR)
            addItem("android:alertDialogTheme", "@style/$DIALOG_STYLE")
            addItem("materialAlertDialogTheme", "@style/$DIALOG_STYLE")
        }
    }
    return blackTheme
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.KEEPA)
    dependsOn(removePairipProtectionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("amoledTheme", amoledThemePatch)

        val stockSplash = addSplashStyles()
        val blackTheme = addBlackTheme()
        AppThemeStubFingerprint.classDef.apply {
            replaceResourceIdStubs(ResourceType.STYLE, mapOf("appTheme" to APP_THEME))
            replaceThemeStub("blackTheme", blackTheme)
            replaceThemeStub("stockSplashStyle", stockSplash)
        }

        decode("$ASSETS/*.mjs")
        val scripts = resourceFile(ASSETS).listFiles { file -> file.extension == "mjs" }
            ?: throw PatchException("Could not read the application bundle directory.")
        val sources = scripts.associate { it.name to it.readText() }
        val switched = switchableColors(sources)
        val edited = switched + (VENDOR to selectThemeOnLaunch(switched.getValue(VENDOR)))
        scripts.filter { edited[it.name] != sources[it.name] }.forEach { it.writeText(edited.getValue(it.name)) }
    }
}
