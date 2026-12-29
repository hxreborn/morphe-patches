/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STOCK_BACKGROUND = 0xFF303030L
private const val STOCK_BACKGROUND_BELOW_CARDS = 0xFF242424L

internal const val TITLE_DEFAULT_MASK = 0x1FFBEL
internal const val DESCRIPTION_DEFAULT_MASK = 0x1FBFEL
internal const val CLOSE_ICON_DEFAULT_MASK = 0xCL

private fun composable(name: String, file: String) =
    string("com.despdev.quitzilla.$name ($file:", StringComparisonType.STARTS_WITH)

internal object QuitzillaThemeFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composable("core.QuitzillaTheme", "QuitzillaTheme.kt"),
        literal(STOCK_BACKGROUND),
        literal(0xFF424242L),
        literal(STOCK_BACKGROUND_BELOW_CARDS),
        literal(0xFF353535L),
        literal(0xFF3B3B3BL),
        literal(0x1FFFFFFFL),
    ),
)

internal object WidgetThemeFingerprint : Fingerprint(
    definingClass = "/WidgetThemeKt;",
    name = "<clinit>",
    filters = listOf(
        literal(STOCK_BACKGROUND_BELOW_CARDS),
        literal(STOCK_BACKGROUND),
        literal(0xB3FFFFFFL),
    ),
)

internal object ColorSchemeFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("ColorScheme(primary="),
        string("surface="),
        fieldAccess(definingClass = "this", type = "J", opcode = Opcode.IGET_WIDE, location = MatchAfterWithin(3)),
        string("onSurface="),
        fieldAccess(definingClass = "this", type = "J", opcode = Opcode.IGET_WIDE, location = MatchAfterWithin(3)),
        string("surfaceContainer="),
        fieldAccess(definingClass = "this", type = "J", opcode = Opcode.IGET_WIDE, location = MatchAfterWithin(3)),
    ),
)

internal fun colorGetterFingerprint(color: FieldReference) = Fingerprint(
    returnType = "J",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "this", name = color.name, type = "J", opcode = Opcode.IGET_WIDE),
    ),
)

internal fun backupDialogFingerprint(name: String, surfaceGetter: MethodReference) = Fingerprint(
    returnType = "V",
    filters = listOf(
        composable("backup.$name", "BackupScreen.kt"),
        methodCall(surfaceGetter),
    ),
)

internal fun premiumPlaceholderFingerprint(colorScheme: String) = Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        composable("premium.StatePlaceholder", "ActivityPremium.kt"),
        methodCall(returnType = colorScheme, parameters = listOf("L", "I")),
        literal(TITLE_DEFAULT_MASK),
        opcode(Opcode.CONST_WIDE_16),
        literal(DESCRIPTION_DEFAULT_MASK),
    ),
)

internal object PremiumCloseIconFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    filters = listOf(
        string("ComposableSingletons\$ActivityPremiumKt.lambda-1.<anonymous>", StringComparisonType.CONTAINS),
        literal(CLOSE_ICON_DEFAULT_MASK),
        opcode(Opcode.CONST_WIDE_16),
    ),
)
