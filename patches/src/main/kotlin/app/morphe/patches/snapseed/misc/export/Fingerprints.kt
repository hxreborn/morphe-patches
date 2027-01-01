/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object ExportRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(string("Snapseed")),
)

internal object CameraFolderFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("/Snapseed")),
)

internal object SaveLayoutFingerprint : Fingerprint(
    filters = listOf(string("Snapseed"), string("snapseed_collage_")),
)
