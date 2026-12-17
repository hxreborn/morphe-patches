/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.picker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val CONTENT_RESOLVER = "Landroid/content/ContentResolver;"

internal object PickResultFingerprint : Fingerprint(
    definingClass = "Lorg/localsend/localsend_app/MainActivity;",
    name = "onActivityResult",
    filters = listOf(
        methodCall(definingClass = CONTENT_RESOLVER, name = "takePersistableUriPermission"),
        methodCall(definingClass = CONTENT_RESOLVER, name = "query"),
        methodCall(definingClass = CONTENT_RESOLVER, name = "takePersistableUriPermission"),
        methodCall(definingClass = CONTENT_RESOLVER, name = "takePersistableUriPermission"),
    ),
)

internal object PickerLaunchFingerprint : Fingerprint(
    definingClass = "Lorg/localsend/localsend_app/MainActivity;",
    strings = listOf("pickFiles", "pickDirectoryPath", "multi-pick"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivityForResult"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivityForResult"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivityForResult"),
    ),
)
