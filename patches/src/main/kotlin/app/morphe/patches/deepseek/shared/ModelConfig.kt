/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val PRESENT_FIELDS_MASK_PARAMETERS = 1

internal object ModelConfigDescriptorFingerprint :
    SerialDescriptorFingerprint("com.deepseek.chat.settings.ModelConfig")

internal object ModelConfigDecoderFingerprint : Fingerprint(
    classFingerprint = ModelConfigDescriptorFingerprint,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(methodCall(opcode = Opcode.INVOKE_DIRECT_RANGE, name = "<init>", returnType = "V")),
)

internal fun modelConfigParameter(element: String) =
    PRESENT_FIELDS_MASK_PARAMETERS + ModelConfigDescriptorFingerprint.elementIndex(element)
