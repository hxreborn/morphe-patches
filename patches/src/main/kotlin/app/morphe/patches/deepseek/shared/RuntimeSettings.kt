/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.patch.Patch
import app.morphe.patches.shared.misc.addAppliedPatchMetadata

internal const val DEEPSEEK_SETTINGS_CLASS = "Lapp/hxreborn/extension/deepseek/PatchSettings;"

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/deepseek/settings/AppliedPatches;"

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)
