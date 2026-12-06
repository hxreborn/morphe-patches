/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.wonderweeks.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val ENTITLEMENT = "Lorg/twisevictory/apps/shared/domain/core/account/model/Entitlement;"

internal object HasAppAccessFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = ENTITLEMENT, name = "AppAccess", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = ENTITLEMENT, name = "getId"),
        methodCall(definingClass = "Ljava/util/List;", name = "contains"),
        methodCall(definingClass = ENTITLEMENT, name = "getId"),
        methodCall(definingClass = "Ljava/util/List;", name = "contains"),
    ),
)
