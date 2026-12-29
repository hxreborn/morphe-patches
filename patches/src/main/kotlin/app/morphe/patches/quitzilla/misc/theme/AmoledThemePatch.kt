/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.util.childElementsSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BLACK = 0xFF000000L
private const val RAISED_SURFACE = 0xFF1A1A1AL
private const val CONTROL_SURFACE = 0xFF2A2A2AL
private const val DIVIDER = 0x33FFFFFFL

private const val COLORS = "res/values/colors.xml"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val DYNAMIC_NIGHT_COLORS = "res/values-night-v31/colors.xml"
private const val STYLES = "res/values/styles.xml"
private const val REASON_EDITOR_LAYOUT = "res/layout/activity_reason_edit.xml"

private const val TEXT_COLOR_DEFAULT_BIT = 0x4L
private const val ICON_TINT_DEFAULT_BIT = 0x8L

private const val RAISED_SURFACE_COLOR = "@color/cardBackground"

private val NIGHT_COLOR_VALUES = mapOf(
    "backgroundColor" to BLACK,
    "cardBackgroundBelow" to BLACK,
    "cardBackground" to RAISED_SURFACE,
    "surfaceContainerHigh" to RAISED_SURFACE,
    "markedItemList" to CONTROL_SURFACE,
    "dividerColor" to DIVIDER,
)

private val BOTTOM_BAR_COLOR_VALUES = mapOf("app_color_black" to BLACK)

private val DYNAMIC_WIDGET_COLOR_VALUES = mapOf("glance_colorWidgetBackground" to BLACK)

private val COMPOSE_COLOR_VALUES = listOf(BLACK, RAISED_SURFACE, BLACK, RAISED_SURFACE, CONTROL_SURFACE, DIVIDER)

private val DIALOG_BACKGROUND_ITEMS = mapOf(
    "ThemeOverlay.Quitzilla.DatePicker" to "colorSurfaceContainerHigh",
    "ThemeOverlay.Quitzilla.MaterialAlertDialog" to "colorSurfaceContainerHigh",
    "ThemeOverlay.Quitzilla.TimePicker" to "colorSurfaceContainerHigh",
    "Widget.Quitzilla.BottomSheet" to "backgroundTint",
)

private val BACKUP_DIALOGS = listOf(
    "BackupOptionsSheet",
    "RestoreOptionsSheet",
    "DriveBackupPickerSheet",
    "RestoreConfirmDialog",
    "LoadingDialog",
)

private fun setColors(path: String, colors: Map<String, Long>) = document(path).use { document ->
    val elements = document.getElementsByTagName("color")
    colors.forEach { (name, argb) ->
        elements.findElementByAttributeValueOrThrow("name", name).textContent = "#%08x".format(argb)
    }
}

private fun raiseDialogBackgrounds() = document(STYLES).use { document ->
    val styles = document.getElementsByTagName("style")
    DIALOG_BACKGROUND_ITEMS.forEach { (style, item) ->
        styles.findElementByAttributeValueOrThrow("name", style).childElementsSequence()
            .single { it.getAttribute("name") == item }
            .textContent = RAISED_SURFACE_COLOR
    }
}

private fun MutableMethod.replaceLiteral(index: Int, value: Long) {
    val stock = getInstruction<OneRegisterInstruction>(index)
    val hex = "0x%x".format(value)
    replaceInstruction(
        index,
        if (stock.opcode.setsWideRegister()) "const-wide v${stock.registerA}, ${hex}L" else "const v${stock.registerA}, $hex",
    )
}

private fun blackenWidgets() = WidgetThemeFingerprint.match().run {
    val (background, surface, onSurfaceVariant) = instructionMatches.map { it.index }
    val trackRegister = method.getInstruction<OneRegisterInstruction>(background).registerA

    method.addInstruction(onSurfaceVariant, "const-wide v$trackRegister, 0x%xL".format(CONTROL_SURFACE))
    method.replaceLiteral(surface, BLACK)
    method.replaceLiteral(background, BLACK)
}

private fun colorSchemeGetters() = ColorSchemeFingerprint.match().run {
    instructionMatches.mapNotNull { it.instruction.getReference<FieldReference>() }
        .map { colorGetterFingerprint(it).match(classDef).method }
}

private fun raiseBackupDialogs(surface: MutableMethod, raisedSurface: MutableMethod) =
    BACKUP_DIALOGS.forEach { name ->
        backupDialogFingerprint(name, surface).match().run {
            val index = instructionMatches.last().index
            val colors = method.getInstruction<FiveRegisterInstruction>(index).registerC
            method.replaceInstruction(index, "invoke-virtual { v$colors }, ${descriptor(raisedSurface)}")
        }
    }

private fun MutableClass.addOpaqueOnSurface(currentScheme: MethodReference, onSurface: MutableMethod): String {
    val theme = currentScheme.definingClass
    val themeInstance = classDefBy(theme).staticFields.single { it.type == theme }

    return addStaticMethod(
        "opaqueOnSurface",
        listOf(currentScheme.parameterTypes.first().toString()),
        "J",
        5,
        """
            sget-object v0, ${descriptor(themeInstance)}
            const/4 v1, 0x0
            invoke-virtual { v0, p0, v1 }, ${descriptor(currentScheme)}
            move-result-object v0
            invoke-virtual { v0 }, ${descriptor(onSurface)}
            move-result-wide v0
            const-wide/high16 v2, -0x100000000000000L
            or-long/2addr v0, v2
            return-wide v0
        """,
    )
}

private fun MutableMethod.replaceDefaultColor(index: Int, composer: String, color: String) {
    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, "invoke-static/range { $composer .. $composer }, $color")
    addInstruction(index + 1, "move-result-wide v$register")
}

private fun recolorPremiumPlaceholder(onSurface: MutableMethod) {
    val placeholder = premiumPlaceholderFingerprint(onSurface.definingClass).match()
    val (currentScheme, titleMask, titleColor, descriptionMask) = placeholder.instructionMatches.drop(1)
    val opaqueOnSurface = placeholder.classDef.addOpaqueOnSurface(
        currentScheme.instruction.getReference<MethodReference>()!!,
        onSurface,
    )

    placeholder.method.apply {
        replaceLiteral(descriptionMask.index, DESCRIPTION_DEFAULT_MASK xor TEXT_COLOR_DEFAULT_BIT)
        replaceLiteral(titleMask.index, TITLE_DEFAULT_MASK xor TEXT_COLOR_DEFAULT_BIT)
        replaceDefaultColor(titleColor.index, parameterRegister(4), opaqueOnSurface)
    }
    PremiumCloseIconFingerprint.match().run {
        val (mask, tint) = instructionMatches.drop(1)
        method.replaceLiteral(mask.index, CLOSE_ICON_DEFAULT_MASK xor ICON_TINT_DEFAULT_BIT)
        method.replaceDefaultColor(tint.index, method.parameterRegister(0), opaqueOnSurface)
    }
}

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.QUITZILLA)

    execute {
        setColors(NIGHT_COLORS, NIGHT_COLOR_VALUES)
        setColors(DYNAMIC_NIGHT_COLORS, DYNAMIC_WIDGET_COLOR_VALUES)
        setColors(COLORS, BOTTOM_BAR_COLOR_VALUES)
        raiseDialogBackgrounds()
        document(REASON_EDITOR_LAYOUT).use {
            it.documentElement.setAttribute("android:background", "?colorSurface")
        }

        QuitzillaThemeFingerprint.match().run {
            instructionMatches.drop(1).zip(COMPOSE_COLOR_VALUES).forEach { (stockColor, value) ->
                method.replaceLiteral(stockColor.index, value)
            }
        }
        blackenWidgets()

        val (surface, onSurface, surfaceContainer) = colorSchemeGetters()
        raiseBackupDialogs(surface, raisedSurface = surfaceContainer)
        recolorPremiumPlaceholder(onSurface)
    }
}
