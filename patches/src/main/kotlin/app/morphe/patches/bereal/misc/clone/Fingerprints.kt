/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.clone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode

private const val RECAPTCHA_SDK_VERSION = "18.9.1"

internal const val RECAPTCHA_REQUEST_BUILDERS = 3

private val packageManagerCall = methodCall(definingClass = "Landroid/content/pm/PackageManager;")

internal object RecaptchaRequestPackageNameFingerprint : Fingerprint(
    strings = listOf(RECAPTCHA_SDK_VERSION),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "getPackageName"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.indexOfFirstInstruction(packageManagerCall) < 0 },
)
