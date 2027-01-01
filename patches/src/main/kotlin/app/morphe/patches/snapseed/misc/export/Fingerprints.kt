/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val ARRAY_LOAD_WINDOW = 1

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

internal object ExportSizeListFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ARRAY, "photo_editor_export_settings_size_names"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterWithin(ARRAY_LOAD_WINDOW)),
        resourceLiteral(ResourceType.ARRAY, "photo_editor_export_settings_size_values"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterWithin(ARRAY_LOAD_WINDOW)),
    ),
)
