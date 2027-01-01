/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal object ToolsSectionFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "photo_editor_tool_resources_title"),
        opcode(Opcode.INVOKE_STATIC_RANGE),
    ),
)

internal object SettingsScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/snapseed/core/flags/SettingsActivity;",
    name = "onCreate",
    filters = listOf(opcode(Opcode.INVOKE_SUPER)),
)
