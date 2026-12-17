/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.quota

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object MessageVersionCountFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("L", "L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/LinkedHashMap;", name = "get"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/ArrayList;", name = "isEmpty"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/ArrayList;", name = "iterator"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, definingClass = "Ljava/util/Iterator;", name = "hasNext"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/lang/Number;", name = "intValue"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Ljava/util/LinkedHashMap;", name = "get"),
    ),
)
