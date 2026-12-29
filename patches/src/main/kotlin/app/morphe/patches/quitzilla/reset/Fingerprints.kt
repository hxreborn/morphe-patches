/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.reset

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val SNACKBAR = "Lcom/google/android/material/snackbar/Snackbar;"
internal const val SNACKBAR_BASE = "Lcom/google/android/material/snackbar/BaseTransientBottomBar"
private const val ACTIVITIES = "Lcom/despdev/quitzilla/activities/"

internal object ResetTimerClickFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Landroid/view/View;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Calendar;", name = "getInstance"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "J"),
        methodCall(
            definingClass = "${ACTIVITIES}ActivityDiaryEntry",
            parameters = listOf("Landroid/content/Context;", "L", "L"),
            returnType = "V",
        ),
    ),
)

internal object ResetTimerButtonFingerprint : Fingerprint(
    classFingerprint = ResetTimerClickFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Lcom/google/android/material/button/MaterialButton;"),
        methodCall(name = "setOnClickListener"),
    ),
)

internal object ShowDiaryEntriesFingerprint : Fingerprint(
    classFingerprint = ResetTimerClickFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Iterator;", name = "next"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "J",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object OpenDiaryFormFingerprint : Fingerprint(
    definingClass = ACTIVITIES,
    returnType = "V",
    parameters = listOf("L", "L", ACTIVITIES),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/TimeUnit;", name = "toMinutes"),
    ),
)

internal object SaveDiaryFormFingerprint : Fingerprint(
    classFingerprint = OpenDiaryFormFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/TimeUnit;", name = "toMillis"),
    ),
)

internal object DeleteDiaryEntryFingerprint : Fingerprint(
    superclass = { OpenDiaryFormFingerprint.originalClassDef.superclass!! },
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            name = "<init>",
            parameters = { listOf(ACTIVITIES, OpenDiaryFormFingerprint.originalMethod.parameterTypes.first(), "L") },
        ),
    ),
)

internal object NotificationSnackbarFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "notification_msg_snakbar_label"),
        methodCall(definingClass = SNACKBAR, parameters = listOf("Landroid/view/View;", "I", "I")),
        methodCall(definingClass = SNACKBAR, parameters = emptyList(), returnType = "V"),
    ),
)

internal object SnackbarActionFingerprint : Fingerprint(
    definingClass = SNACKBAR,
    returnType = SNACKBAR,
    parameters = listOf("Ljava/lang/CharSequence;", "Landroid/view/View\$OnClickListener;"),
)
