/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.composableKey
import app.morphe.patches.deepseek.shared.paletteColorRead
import app.morphe.patches.deepseek.shared.paletteGroupRead
import com.android.tools.smali.dexlib2.Opcode

private const val PAGE_COLOR_TYPE = "J"

private const val BACKGROUND_CALL_WINDOW = 4

private const val PAGE_CONTENT_WINDOW = 8

private const val CHAT_PAGE_CONTENT_KEY = 0x7ac069b3

private const val DRAWER_DIM_ALPHA = 0.2f

private const val LABEL_START_BIAS = -1f

internal const val SHADOW_COLOR = -0x100000000000000L

private val backgroundModifierCall = methodCall(
    opcode = Opcode.INVOKE_STATIC,
    parameters = listOf("L", "J", "L"),
    returnType = "L",
    location = MatchAfterWithin(BACKGROUND_CALL_WINDOW),
)

internal object ChatPageBackgroundFingerprint : Fingerprint(
    filters = listOf(
        paletteGroupRead,
        paletteColorRead,
        backgroundModifierCall,
        composableKey(CHAT_PAGE_CONTENT_KEY, location = MatchAfterWithin(PAGE_CONTENT_WINDOW)),
    ),
)

internal object AppEntryBackgroundFingerprint : Fingerprint(
    filters = listOf(
        composableKey(-0x635a134b),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
        composableKey(-0x635a0a52),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = PAGE_COLOR_TYPE),
        backgroundModifierCall,
    ),
)

internal object ChatScaffoldContainerFingerprint : Fingerprint(
    filters = listOf(
        composableKey(-0x7485eb50),
        paletteGroupRead,
        paletteColorRead,
    ),
)

internal object ChatPageTopBarFingerprint : Fingerprint(
    filters = listOf(
        composableKey(0x6c60f248),
        paletteGroupRead,
        paletteColorRead,
    ),
)

internal object LandscapeDrawerBackgroundFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(-0x7bfad996),
    ),
)

internal object BottomImeSpacerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(LABEL_START_BIAS),
        composableKey(0x676f63e2),
    ),
)

internal object BottomInsetsSpacerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(-0x7c648073),
    ),
)

internal object DrawerContentDimFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("F", "F"), returnType = "F"),
        literal(DRAWER_DIM_ALPHA),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "J", "J", "J", "F", "L", "L", "I"),
            returnType = "V",
        ),
    ),
)

internal object ChatInputBackgroundFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("action_bar"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("J", "L"), returnType = "L"),
    ),
)

internal object ContentShadowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(-0x1e318b36),
        literal(SHADOW_COLOR, listOf(Opcode.CONST_WIDE_HIGH16)),
    ),
)

internal object ChatDrawerContentFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(0x8930e7d),
    ),
)

internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)
