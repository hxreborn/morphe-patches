/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.protonauthenticator.shared.resourceIdRead
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val BUTTON_SHADOW_COLOR = 0x40995EFF
private const val MATERIAL_SWITCH_GROUP_KEY = -0xfb23c9f

internal object EmptyStateImageFingerprint : Fingerprint(
    filters = listOf(
        resourceIdRead(ResourceType.DRAWABLE, "ic_placeholder_saturn"),
        methodCall(
            returnType = "V",
            parameters = listOf("L", "Ljava/lang/String;", "L", "L", "L", "F", "L", "L", "I", "I"),
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
)

internal object BlendModeColorFilterFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("BlendModeColorFilter(color="),
)

internal object ButtonShadowColorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        literal(BUTTON_SHADOW_COLOR.toLong()),
        methodCall(
            parameters = listOf("I"),
            returnType = "J",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object MaterialSwitchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(literal(MATERIAL_SWITCH_GROUP_KEY)),
    custom = { method, _ -> method.parameterTypes.firstOrNull() == "Z" },
)
