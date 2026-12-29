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

private const val CLOUD_FILE_ADAPTERS = "Lcom/dubox/drive/files/ui/cloudfile/adapter/"
private const val INFLATE_ROW = "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;"

internal object FileListTitleFingerprint : Fingerprint(
    definingClass = "${CLOUD_FILE_ADAPTERS}FileListAdapter;",
    returnType = "V",
    filters = listOf(methodCall("Landroid/widget/TextView;->setSingleLine(Z)V")),
)

internal fun rowInflateFingerprint(adapter: String) = Fingerprint(
    definingClass = "$CLOUD_FILE_ADAPTERS$adapter;",
    returnType = "Landroid/view/View;",
    filters = listOf(methodCall(INFLATE_ROW)),
)

internal object ListItemInflateFingerprint : Fingerprint(
    returnType = "Lcom/dubox/drive/business/widget/gridmedia/view/",
    parameters = listOf("Landroid/view/ViewGroup;"),
    filters = listOf(methodCall(INFLATE_ROW)),
)
