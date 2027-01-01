/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.compose

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val UNKNOWN_STATE_POLICY = "Only known types of MutableState's SnapshotMutationPolicy are supported"

internal object SnapshotStateParcelFingerprint : Fingerprint(
    name = "writeToParcel",
    returnType = "V",
    parameters = listOf("Landroid/os/Parcel;", "I"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
        ),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        string(UNKNOWN_STATE_POLICY),
    ),
)

internal object SnapshotStateConstructorFingerprint : Fingerprint(
    classFingerprint = SnapshotStateParcelFingerprint,
    name = "<init>",
    parameters = listOf("Ljava/lang/Object;", "L"),
)

internal object SnapshotStateSetValueFingerprint : Fingerprint(
    classFingerprint = SnapshotStateParcelFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
)
