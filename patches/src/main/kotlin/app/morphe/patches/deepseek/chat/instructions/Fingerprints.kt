/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.instructions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object CompletionRequestDescriptorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("com.deepseek.chat.network.chat.model.chat.ChatFullCompletionRequest")),
)

internal object CompletionRequestSerializerFingerprint : Fingerprint(
    classFingerprint = CompletionRequestDescriptorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Object;"),
    filters = listOf(opcode(Opcode.CHECK_CAST)),
)
