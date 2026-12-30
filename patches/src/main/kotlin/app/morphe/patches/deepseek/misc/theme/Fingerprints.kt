/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.deepseek.shared.composableKey
import app.morphe.patches.deepseek.shared.paletteColorRead
import app.morphe.patches.deepseek.shared.paletteGroupRead
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ForceDarkPaletteFingerprint : Fingerprint(
    filters = listOf(
        composableKey(0x7b211bf1),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "L"),
    ),
)

internal object ScaffoldFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(composableKey(-0x4835c278)),
)

internal object AccountPageFingerprint : Fingerprint(
    filters = listOf(composableKey(0x20db8c79)),
)

internal object SettingsBackdropFingerprint : Fingerprint(
    filters = listOf(composableKey(-0x635a134b)),
)

internal object SettingsTopBarFingerprint : Fingerprint(
    filters = listOf(composableKey(-0x1453a53)),
)

internal object FontSizePageFingerprint : Fingerprint(
    filters = listOf(composableKey(-0x340e1a69)),
)

internal object SettingItemFingerprint : Fingerprint(
    filters = listOf(composableKey(-0x5af1f551)),
)

internal object SettingItemGapFingerprint : Fingerprint(
    filters = listOf(composableKey(-0x390b5452)),
)

internal object DeviceItemFingerprint : Fingerprint(
    filters = listOf(composableKey(0x2a5cbec1)),
)

internal object ShareLinkItemFingerprint : Fingerprint(
    filters = listOf(composableKey(0x3fe3f153)),
)

internal object SwipeableCardFingerprint : Fingerprint(
    filters = listOf(composableKey(0x17fa7d10)),
)

internal object CardSurfaceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "L"),
    returnType = "L",
    filters = listOf(
        paletteGroupRead,
        paletteColorRead,
        paletteGroupRead,
        opcode(Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_WIDE, type = "J", location = MatchAfterImmediately()),
    ),
)
