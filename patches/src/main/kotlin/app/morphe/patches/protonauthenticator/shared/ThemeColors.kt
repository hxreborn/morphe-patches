/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.shared

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val COLOR_SCHEME_CHANGED_FLAGS = 6

internal object DarkThemeColor {
    const val BACKGROUND_GRADIENT_TOP = 0xFF2D2A28L
    const val BACKGROUND_GRADIENT_BOTTOM = 0xFF161514L
    const val BACKGROUND_TOP_BAR = 0xF9252525L
    const val ICON_BACKGROUND = 0xFF24212BL
    const val MENU_LIST_BACKGROUND = 0xFF373535L
    const val SURFACE_CONTAINER_HIGH = 0xFF2B2930L
}

internal enum class ThemeColor {
    BACKGROUND_GRADIENT_TOP,
    BACKGROUND_GRADIENT_BOTTOM,
    BACKGROUND_TOP_BAR,
    ICON_BACKGROUND,
    MENU_LIST_BACKGROUND,
    MENU_LIST_BORDER,
    SURFACE_CONTAINER_HIGH,
}

private fun Instruction.accessesField(opcode: Opcode, field: FieldReference) =
    this.opcode == opcode && getReference<FieldReference>()?.let {
        it.definingClass == field.definingClass && it.name == field.name
    } == true

private fun darkThemeColorFields(): Map<ThemeColor, FieldReference> {
    val writes = DarkThemeColorsFingerprint.instructionMatches.filter { it.instruction.opcode == Opcode.SPUT_WIDE }
    return ThemeColor.entries.zip(writes) { color, write -> color to write.instruction.getReference<FieldReference>()!! }
        .toMap()
}

internal fun themeColorsType() = DarkThemeColorsFingerprint.originalClassDef.superclass
    ?: throw PatchException("Dark theme colors have no superclass")

private fun ClassDef.getterReading(field: FieldReference) = methods.firstOrNull { method ->
    method.returnType == "J" && method.parameterTypes.isEmpty() &&
        method.implementation?.instructions?.any { it.accessesField(Opcode.SGET_WIDE, field) } == true
}

private fun themeColorGetter(color: ThemeColor): Method {
    val field = darkThemeColorFields().getValue(color)
    val dark = DarkThemeColorsFingerprint.originalClassDef
    return dark.getterReading(field) ?: classDefBy(themeColorsType()).getterReading(field)
        ?: throw PatchException("No getter reads $field")
}

private fun lightThemeColorFields(light: ClassDef) = ThemeColor.entries.associateWith { color ->
    val getter = themeColorGetter(color).name
    light.methods.singleOrNull { it.name == getter && it.returnType == "J" && it.parameterTypes.isEmpty() }
        ?.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
            instruction.takeIf { it.opcode == Opcode.SGET_WIDE }?.getReference<FieldReference>()
        }
        ?: throw PatchException("No $color getter $getter in ${light.type}")
}

internal fun forEachThemeColorWrite(colors: Set<ThemeColor>, write: (MutableMethod, Int, ThemeColor) -> Unit) {
    val light = lightThemeColorsFingerprint(themeColorsType(), DarkThemeColorsFingerprint.originalClassDef.type)
    listOf(
        DarkThemeColorsFingerprint.method to darkThemeColorFields(),
        light.method to lightThemeColorFields(light.originalClassDef),
    ).forEach { (initializer, fields) ->
        colors.map { color ->
            val field = fields.getValue(color)
            val index = initializer.instructions.indexOfFirst { it.accessesField(Opcode.SPUT_WIDE, field) }
            if (index < 0) throw PatchException("No write of $field in ${descriptor(initializer)}")
            index to color
        }.sortedByDescending { (index) -> index }.forEach { (index, color) -> write(initializer, index, color) }
    }
}

internal fun themeColorReadInstructions(color: ThemeColor, composer: String): String {
    val themeColors = themeColorsType()
    val colorScheme = colorSchemeFingerprint(themeColors, composer).originalMethod
    val getterName = themeColorGetter(color).name
    val getter = classDefBy(themeColors).methods.singleOrNull { it.name == getterName && it.parameterTypes.isEmpty() }
        ?: throw PatchException("No $color getter $getterName in $themeColors")

    val (changedFlagsArgument, loadChangedFlags) = when (colorScheme.parameterTypes.size) {
        1 -> "" to ""
        2 -> ", v1" to "const/4 v1, $COLOR_SCHEME_CHANGED_FLAGS"
        else -> throw PatchException("Unexpected color scheme accessor ${descriptor(colorScheme)}")
    }
    val (loadReceiver, invoke) = if (AccessFlags.STATIC.isSet(colorScheme.accessFlags)) {
        "" to "invoke-static { p0$changedFlagsArgument }"
    } else {
        val theme = classDefBy(colorScheme.definingClass)
        val instance = theme.fields.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == theme.type }
            ?: throw PatchException("No instance field in ${theme.type}")
        "sget-object v0, ${descriptor(instance)}" to "invoke-virtual { v0, p0$changedFlagsArgument }"
    }

    return """
        $loadReceiver
        $loadChangedFlags
        $invoke, ${descriptor(colorScheme)}
        move-result-object v0
        invoke-virtual { v0 }, ${descriptor(getter)}
        move-result-wide v0
    """
}
