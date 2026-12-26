/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal object ConnectionFeedbackViewStateToStringFingerprint : ToStringFingerprint("ConnectionFeedbackViewState(showFeedback=")

internal object WhatsNewLaunchFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        opcode(Opcode.IF_EQZ),
        fieldAccess(
            definingClass = "Lcom/protonvpn/android/ui/onboarding/WhatsNewActivity;",
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object StaleVersionPromptEnabledFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    strings = listOf("InAppUpdateForStaleVersionsEnabled"),
)

internal object ReviewDueFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    strings = listOf("Connections in queue: ", "Long session reached: "),
)

internal object AppUpdateInfoToStringFingerprint : ToStringFingerprint("AppUpdateInfo(stalenessDays=")

internal val appUpdateInfoType
    get() = AppUpdateInfoToStringFingerprint.originalClassDef.type

private fun availableUpdateFingerprint(definingClass: String?, parameters: List<String>) = Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        checkCast(appUpdateInfoType),
        methodCall(
            definingClass = definingClass,
            name = "<init>",
            parameters = parameters,
            location = MatchAfterWithin(8),
        ),
    ),
)

internal fun updateBannerFingerprint() = availableUpdateFingerprint(null, listOf("Z", appUpdateInfoType))

internal fun updateDotFingerprint() = availableUpdateFingerprint("Ljava/lang/Integer;", listOf("I"))
