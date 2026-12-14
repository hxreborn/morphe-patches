/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.greeting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterLast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object WelcomeGreetingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z", "L", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/CharSequence;",
            name = "length",
            parameters = emptyList(),
            returnType = "I",
        ),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/String;", location = MatchAfterLast()),
    ),
)
