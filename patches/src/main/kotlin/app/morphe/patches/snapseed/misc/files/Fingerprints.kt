/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object PhotoPickerActivityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/pm/ResolveInfo;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("androidx.activity.result.contract.action.PICK_IMAGES")),
)

internal object HasSystemPhotoPickerFingerprint : Fingerprint(
    classFingerprint = PhotoPickerActivityFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(fieldAccess(definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"), literal(33)),
)
