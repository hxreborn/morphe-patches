/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.vpnsuper.layout.checklist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object HomeStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string(", checklistBannerArm="), string(", checklistBannerClosed=")),
)

internal fun checklistBannerArmReaderFingerprint(homeStateType: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(homeStateType),
    filters = listOf(
        fieldAccess(definingClass = homeStateType, type = "Ljava/lang/Boolean;", opcode = Opcode.IGET_OBJECT),
    ),
)
