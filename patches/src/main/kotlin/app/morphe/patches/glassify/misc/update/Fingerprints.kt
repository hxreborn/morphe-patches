/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AppUpdateInfoListenerFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/play/core/appupdate/AppUpdateInfo;", name = "updateAvailability"),
        methodCall(
            definingClass = "Lcom/google/android/play/core/appupdate/AppUpdateManager;",
            name = "startUpdateFlowForResult",
        ),
    ),
)

internal object LaunchBatteryCheckFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("com.mahmoudzadah.premium.mode"),
        methodCall(definingClass = "Landroid/os/PowerManager;", name = "isIgnoringBatteryOptimizations"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)
