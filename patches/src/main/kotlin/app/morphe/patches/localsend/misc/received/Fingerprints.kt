/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.localsend.misc.received

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ScanFileFingerprint : Fingerprint(
    strings = listOf("Expected an absolute filesystem path"),
    filters = listOf(
        methodCall(definingClass = "Landroid/media/MediaScannerConnection;", name = "scanFile"),
    ),
)

internal object GallerySaveFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z"),
    strings = listOf("Extension not found."),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)
