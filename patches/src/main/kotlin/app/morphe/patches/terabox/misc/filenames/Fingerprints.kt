/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.filenames

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object FileListTitleFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/files/ui/cloudfile/adapter/FileListAdapter;",
    returnType = "V",
    filters = listOf(methodCall("Landroid/widget/TextView;->setSingleLine(Z)V")),
)
