/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.updates

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object UpdateCheckerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("check_update"),
)

internal object AutomaticUpdateCheckFingerprint : Fingerprint(
    classFingerprint = UpdateCheckerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "J", "L"),
)
