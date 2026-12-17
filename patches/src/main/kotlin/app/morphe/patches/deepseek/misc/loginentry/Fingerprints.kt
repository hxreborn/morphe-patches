/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.loginentry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object NavControllerPopFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    strings = listOf("Ignoring popBackStack to route "),
)

internal object NavControllerConstructorFingerprint : Fingerprint(
    classFingerprint = NavControllerPopFingerprint,
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
)
