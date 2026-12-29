/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.muvizwidgets.misc.clock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val WIDGET_SERVICE = "Lcom/sparkine/widgets/service/WidgetProviderService;"

internal const val BOOT_RECEIVER = "Lcom/sparkine/widgets/receiver/BootReceiver;"

internal object RefreshWidgetsFingerprint : Fingerprint(
    definingClass = WIDGET_SERVICE,
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("display", "android.intent.action.BATTERY_CHANGED"),
)

internal object DrawWidgetsFingerprint : Fingerprint(
    definingClass = WIDGET_SERVICE,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Landroid/os/Bundle;"),
)

internal object WidgetServiceCreateFingerprint : Fingerprint(
    definingClass = WIDGET_SERVICE,
    name = "onCreate",
    filters = listOf(
        methodCall(name = "<init>", opcode = Opcode.INVOKE_DIRECT),
        fieldAccess(
            definingClass = WIDGET_SERVICE,
            opcode = Opcode.IPUT_OBJECT,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object BootReceiverFingerprint : Fingerprint(
    definingClass = BOOT_RECEIVER,
    name = "onReceive",
)
