/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val PALETTE_WRITE_DISTANCE = 3
private const val ANDROID_VIEW_GROUP_KEY = -0x6a521d79
private const val ANDROID_VIEW_FACTORY_PARAMETER = 0
private const val ANDROID_VIEW_UPDATE_PARAMETER = 2
private const val ANDROID_VIEW_LEADING_PARAMETERS = 4

internal fun resourceIdRead(
    type: ResourceType,
    name: String,
    location: InstructionLocation = InstructionLocation.MatchAfterAnywhere(),
): InstructionFilter = anyInstruction(
    fieldAccess(name = name, type = "I", opcode = Opcode.SGET),
    resourceLiteral(type, name),
    location = location,
)

private fun paletteWrite() = fieldAccess(opcode = Opcode.SPUT_WIDE, type = "J", location = MatchAfterWithin(PALETTE_WRITE_DISTANCE))

internal object DarkThemeColorsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        literal(DarkThemeColor.BACKGROUND_GRADIENT_TOP), paletteWrite(),
        literal(DarkThemeColor.BACKGROUND_GRADIENT_BOTTOM), paletteWrite(),
        literal(DarkThemeColor.BACKGROUND_TOP_BAR), paletteWrite(),
        literal(DarkThemeColor.ICON_BACKGROUND), paletteWrite(),
        literal(DarkThemeColor.MENU_LIST_BACKGROUND), paletteWrite(),
        paletteWrite(),
        literal(DarkThemeColor.SURFACE_CONTAINER_HIGH), paletteWrite(),
    ),
)

internal fun lightThemeColorsFingerprint(themeColors: String, darkThemeColors: String) = Fingerprint(
    name = "<clinit>",
    superclass = themeColors,
    custom = { _, classDef -> classDef.type != darkThemeColors },
)

internal fun colorSchemeFingerprint(themeColors: String, composer: String) = Fingerprint(
    returnType = themeColors,
    filters = listOf(methodCall(definingClass = composer)),
    custom = { method, _ -> method.parameterTypes.firstOrNull() == composer },
)

internal object AndroidViewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(literal(ANDROID_VIEW_GROUP_KEY)),
    custom = { method, _ ->
        method.parameterTypes.size > ANDROID_VIEW_LEADING_PARAMETERS &&
            method.parameterTypes[ANDROID_VIEW_FACTORY_PARAMETER] == method.parameterTypes[ANDROID_VIEW_UPDATE_PARAMETER] &&
            method.parameterTypes.drop(ANDROID_VIEW_LEADING_PARAMETERS).all { it == "I" }
    },
)

internal fun modifierCompanionFingerprint(modifier: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Modifier"),
    interfaces = listOf(modifier),
)
