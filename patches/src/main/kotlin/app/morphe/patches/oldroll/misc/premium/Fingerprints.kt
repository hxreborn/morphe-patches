/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.oldroll.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val VIP_RECORD_CLASS = "Lcom/lightcone/analogcam/dao/BlindBoxRecordSpm;"

internal object PurchaseManagerFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf(
        "com.accordion.analogcam.vipweekly",
        "com.accordion.analogcam.vipmonthly",
    ),
)

internal object VipStatusFingerprint : Fingerprint(
    classFingerprint = PurchaseManagerFingerprint,
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = VIP_RECORD_CLASS,
            parameters = emptyList(),
            returnType = VIP_RECORD_CLASS,
        ),
        methodCall(
            definingClass = VIP_RECORD_CLASS,
            parameters = emptyList(),
            returnType = "Z",
        ),
        fieldAccess(definingClass = "this", type = "Z", opcode = Opcode.SPUT_BOOLEAN),
    ),
)
