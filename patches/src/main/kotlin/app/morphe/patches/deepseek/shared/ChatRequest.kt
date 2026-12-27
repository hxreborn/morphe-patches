/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patches.shared.misc.smali.parameterRegister
import com.android.tools.smali.dexlib2.iface.Method

internal object ChatRequestDescriptorFingerprint :
    SerialDescriptorFingerprint("com.deepseek.chat.network.chat.model.chat.ChatFullCompletionRequest")

internal object ChatRequestSerializerFingerprint : SerializerFingerprint(ChatRequestDescriptorFingerprint)

internal fun Method.chatRequestRegister(element: String): String =
    parameterRegister(ChatRequestDescriptorFingerprint.elementIndex(element))
