/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.filenames

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val CLOUD_FILE_ADAPTERS = "Lcom/dubox/drive/files/ui/cloudfile/adapter/"
private const val GRID_MEDIA_VIEWS = "Lcom/dubox/drive/business/widget/gridmedia/view/"
private const val FILE_ITEM_STYLE_CLASS = "${GRID_MEDIA_VIEWS}FileItemStyle;"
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
    returnType = GRID_MEDIA_VIEWS,
    filters = listOf(methodCall(INFLATE_ROW)),
    custom = { method, _ ->
        method.parameterTypes.firstOrNull() == "Landroid/view/ViewGroup;" &&
            method.parameterTypes.drop(1).all { it == FILE_ITEM_STYLE_CLASS }
    },
)

internal object FilesRowHeightFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", FILE_ITEM_STYLE_CLASS),
    filters = listOf(
        fieldAccess(definingClass = FILE_ITEM_STYLE_CLASS, name = "FILES", opcode = Opcode.SGET_OBJECT),
        methodCall("Landroid/content/res/Resources;->getDimensionPixelSize(I)I"),
        fieldAccess(
            definingClass = "Landroid/view/ViewGroup\$MarginLayoutParams;",
            name = "height",
            opcode = Opcode.IPUT,
        ),
    ),
)
