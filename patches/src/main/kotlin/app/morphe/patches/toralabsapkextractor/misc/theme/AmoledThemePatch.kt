/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.toralabsApkExtractorAmoledDarkThemeExtensionPatch
import app.morphe.util.adoptChild
import app.morphe.util.childElementsSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getNode
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/toralabsapkextractor/theme/AmoledTheme;"
private const val ACTIVITY_CLASS = "Landroid/app/Activity;"
private const val BUNDLE_CLASS = "Landroid/os/Bundle;"
private const val SELECT_BLACK_RESOURCES = "$EXTENSION_CLASS->selectBlackResources($ACTIVITY_CLASS)V"
private const val SHOW_AMOLED_ROW = "$EXTENSION_CLASS->showAmoledRow(${ACTIVITY_CLASS}I)V"
private val APP_CLASS_PREFIXES = listOf("Lcom/toralabs/apkextractor/", "Lcom/zipoapps/premiumhelper/")

private const val BLACK = "#000000"
private const val FLOATING_SURFACE = "#1a1a1a"
private const val DAY_NIGHT_THEME = "Theme.AppCompat.DayNight.DarkActionBar"
private const val FRAMEWORK_DIALOG = "hx_amoled_framework_dialog"
private const val APPCOMPAT_DIALOG = "hx_amoled_appcompat_dialog"
private const val BLACK_COLORS = "res/values-desk-night/colors.xml"
private const val BLACK_STYLES = "res/values-desk-night/styles.xml"
private const val DIALOG_SURFACE = "hx_amoled_dialog_surface"
private const val STOCK_DIALOG_SURFACE = "@color/bg"
private val DIALOG_LAYOUTS = listOf("dialog_appdetails", "dialog_mode", "dialog_naming")

private const val AMOLED_ROW_ID = "hx_rel_amoled"
private const val AMOLED_SWITCH_ID = "hx_switch_amoled"
private const val AMOLED_TITLE_NAME = "hx_amoled_title"
private const val AMOLED_TITLE = "Prefer pure black in dark theme"
private const val ROW_PADDING_DP = "10.0dp"
private const val ROW_MIN_HEIGHT_DP = "60.0dp"
private const val ROW_TEXT_START_DP = "52.0dp"
private const val ROW_TEXT_SIZE_SP = "16.199982sp"

private val SURFACE_COLORS = setOf(
    "bg",
    "colorBg",
    "colorPrimary",
    "colorWhiteBg",
    "ph_app_background_color",
    "ph_gray_background",
    "ph_rate_dialog_background",
    "ph_splash_background",
    "ph_white_background",
    "white_bg",
)

private val THEME_COLOR_NAME = Regex("^theme\\d+$")

private val FLOATING_SURFACE_ITEMS = listOf(
    "android:colorBackground",
    "android:colorBackgroundFloating",
    "colorBackgroundFloating",
).associateWith { FLOATING_SURFACE }

private val DARK_THEME_ITEMS = FLOATING_SURFACE_ITEMS + ("android:windowBackground" to BLACK)

private fun Node.addColor(name: String, value: String) =
    adoptChild("color") {
        setAttribute("name", name)
        textContent = value
    }

private fun Element.addStyle(name: String, parent: String, items: Map<String, String>) =
    adoptChild("style") {
        setAttribute("name", name)
        setAttribute("parent", parent)

        items.forEach { (item, value) ->
            adoptChild("item") {
                setAttribute("name", item)
                textContent = value
            }
        }
    }

private fun createResourceFile(path: String) = resourceFile(path).apply {
    parentFile.mkdirs()
    writeText("<resources />")
}

private fun extendsActivity(classDef: ClassDef) =
    generateSequence(classDef.superclass) { classDefByOrNull(it)?.superclass }
        .any { it == ACTIVITY_CLASS }

private fun ClassDef.onCreateOrNull() = methods.firstOrNull {
    it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf(BUNDLE_CLASS)
}

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Adds a pure black option to the dark theme.",
) {
    dependsOn(toralabsApkExtractorAmoledDarkThemeExtensionPatch)
    compatibleWith(AppCompatibilities.TORALABS_APK_EXTRACTOR)

    execute {
        val surfaceColors = document("res/values-night/colors.xml").use { document ->
            document.getNode("resources").childElementsSequence()
                .map { it.getAttribute("name") }
                .filter { it in SURFACE_COLORS || THEME_COLOR_NAME.matches(it) }
                .toList()
        }

        if (surfaceColors.isEmpty()) {
            throw PatchException("Could not find the app's dark surface colors")
        }

        val stockParent = document("res/values-night/styles.xml").use { document ->
            document.getNode("resources").childElementsSequence()
                .firstOrNull { it.getAttribute("name") == DAY_NIGHT_THEME }
                ?.getAttribute("parent")
                ?: throw PatchException("Could not find the dark $DAY_NIGHT_THEME style")
        }

        createResourceFile(BLACK_COLORS)
        document(BLACK_COLORS).use { document ->
            val resources = document.getNode("resources")

            surfaceColors.forEach { name -> resources.addColor(name, BLACK) }
            resources.addColor(DIALOG_SURFACE, FLOATING_SURFACE)
        }

        document("res/values/colors.xml").use { document ->
            document.getNode("resources").addColor(DIALOG_SURFACE, STOCK_DIALOG_SURFACE)
        }

        DIALOG_LAYOUTS.forEach { layout ->
            document("res/layout/$layout.xml").use { document ->
                val root = document.documentElement
                if (root.getAttribute("android:background") != STOCK_DIALOG_SURFACE) {
                    throw PatchException("Could not find the $layout dialog background")
                }
                root.setAttribute("android:background", "@color/$DIALOG_SURFACE")
            }
        }

        createResourceFile(BLACK_STYLES)
        document(BLACK_STYLES).use { document ->
            val resources = document.getNode("resources") as Element

            resources.addStyle(
                FRAMEWORK_DIALOG,
                "@android:style/Theme.Material.Dialog.Alert",
                FLOATING_SURFACE_ITEMS,
            )

            resources.addStyle(
                APPCOMPAT_DIALOG,
                "@style/ThemeOverlay.AppCompat.Dialog.Alert",
                FLOATING_SURFACE_ITEMS,
            )

            resources.addStyle(
                DAY_NIGHT_THEME,
                stockParent,
                DARK_THEME_ITEMS + mapOf(
                    "android:alertDialogTheme" to "@style/$FRAMEWORK_DIALOG",
                    "alertDialogTheme" to "@style/$APPCOMPAT_DIALOG",
                ),
            )
        }

        document("res/values/strings.xml").use { document ->
            document.getNode("resources").adoptChild("string") {
                setAttribute("name", AMOLED_TITLE_NAME)
                textContent = AMOLED_TITLE
            }
        }

        document("res/layout/activity_settings.xml").use { document ->
            val rows = document.getElementsByTagName("RelativeLayout")
            val themeRow = rows.findElementByAttributeValueOrThrow("android:id", "@id/rel_theme")
            val colorRow = rows.findElementByAttributeValueOrThrow("android:id", "@id/rel_color")

            val amoledRow = document.createElement("RelativeLayout").apply {
                setAttribute("android:id", "@+id/$AMOLED_ROW_ID")
                setAttribute("android:background", "?android:selectableItemBackground")
                setAttribute("android:padding", ROW_PADDING_DP)
                setAttribute("android:layout_width", "match_parent")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:minHeight", ROW_MIN_HEIGHT_DP)
                setAttribute("android:layout_below", "@id/rel_theme")

                adoptChild("androidx.appcompat.widget.SwitchCompat") {
                    setAttribute("android:id", "@+id/$AMOLED_SWITCH_ID")
                    setAttribute("android:layout_width", "wrap_content")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:layout_alignParentRight", "true")
                    setAttribute("android:layout_centerVertical", "true")
                }

                adoptChild("TextView") {
                    setAttribute("android:textSize", ROW_TEXT_SIZE_SP)
                    setAttribute("android:textColor", "@color/textcolor")
                    setAttribute("android:layout_width", "wrap_content")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:layout_marginLeft", ROW_TEXT_START_DP)
                    setAttribute("android:text", "@string/$AMOLED_TITLE_NAME")
                    setAttribute("android:layout_alignParentLeft", "true")
                    setAttribute("android:layout_toLeftOf", "@id/$AMOLED_SWITCH_ID")
                    setAttribute("android:layout_centerVertical", "true")
                }
            }

            themeRow.parentNode.insertBefore(amoledRow, themeRow.nextSibling)
            colorRow.setAttribute("android:layout_below", "@id/$AMOLED_ROW_ID")
        }

        val switchId = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("id", AMOLED_ROW_ID)
            publicIds.createPublicId("id", AMOLED_SWITCH_ID)
            publicIds.createPublicId("string", AMOLED_TITLE_NAME)
            publicIds.getDefinedIds().getValue("id" to AMOLED_SWITCH_ID)
        }

        SettingsCreateFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }

            addInstructions(
                returnIndex,
                """
                    const t0, $switchId
                    invoke-static { p0, t0 }, $SHOW_AMOLED_ROW
                """,
            )
        }

        var hookedActivityCount = 0

        classDefForEach { classDef ->
            if (APP_CLASS_PREFIXES.none { classDef.type.startsWith(it) }) return@classDefForEach

            val onCreate = classDef.onCreateOrNull() ?: return@classDefForEach
            if (!extendsActivity(classDef)) return@classDefForEach

            mutableClassDefBy(classDef).findMutableMethodOf(onCreate).addInstructions(
                0,
                "invoke-static { p0 }, $SELECT_BLACK_RESOURCES",
            )
            hookedActivityCount++
        }

        if (hookedActivityCount == 0) {
            throw PatchException("Could not find any activity to select the black resources for")
        }
    }
}
