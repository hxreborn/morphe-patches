/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iiec.misc.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object FileListViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        string("mode"),
        methodCall(definingClass = "Landroid/widget/ListView;", name = "setAdapter"),
        methodCall(definingClass = "Landroid/widget/AdapterView;", name = "setOnItemClickListener"),
        methodCall(definingClass = "Landroid/widget/AdapterView;", name = "setOnItemLongClickListener"),
    ),
)

internal object FileItemClickFingerprint : Fingerprint(
    classFingerprint = FileListViewFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/widget/AdapterView;", "Landroid/view/View;", "I", "J"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/io/File;"),
        string("Error accessing file"),
    ),
)

internal object FilePickerCreateFingerprint : Fingerprint(
    name = "onCreate",
    strings = listOf("mode_pick_directory", "mode_open_file", "extra_default_file_name"),
)

internal object FilePickerMenuFingerprint : Fingerprint(
    classFingerprint = FilePickerCreateFingerprint,
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

internal object FilePickerBackFingerprint : Fingerprint(
    classFingerprint = FilePickerCreateFingerprint,
    name = "onBackPressed",
    returnType = "V",
    parameters = listOf(),
)

internal object EditorActivityResultFingerprint : Fingerprint(
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
    strings = listOf("extra_file_dir", "extra_file_name", "extra_text_to_save"),
)
