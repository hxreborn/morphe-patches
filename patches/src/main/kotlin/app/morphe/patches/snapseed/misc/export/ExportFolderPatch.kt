/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.export

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.replaceStringConstants

private const val FOLDER_NAME = """[^\\/:*?"<>|.][^\\/:*?"<>|]*"""
private val FOLDER_PATH = Regex("$FOLDER_NAME(/$FOLDER_NAME)*")

@Suppress("unused")
val exportFolderPatch = patch(
    name = "Export folder",
    description = "Saves edited photos, camera shots and layouts to a folder of your choice under Pictures.",
    default = false,
) {
    compatibleWith(AppCompatibilities.SNAPSEED)

    val folder by stringOption(
        key = "folder",
        default = "Snapseed",
        title = "Folder",
        description = "Folder under Pictures, such as Edited or Edited/Snapseed.",
        required = true,
        validator = { it != null && FOLDER_PATH.matches(it) },
    )

    execute {
        ExportRequestFingerprint.method.replaceStringConstants("Snapseed", folder!!)
        SaveLayoutFingerprint.method.replaceStringConstants("Snapseed", folder!!)
        CameraFolderFingerprint.method.replaceStringConstants("/Snapseed", "/$folder")
    }
}
