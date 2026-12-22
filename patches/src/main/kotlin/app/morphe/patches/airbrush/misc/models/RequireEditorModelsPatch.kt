/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.airbrush.misc.models

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val EDITOR_MODELS_DIRECTORY = "assets/MTAiModel/"
private const val EDITOR_MODELS_SPLIT = "install_time_asset_pack"

internal val requireEditorModelsPatch = patch {
    compatibleWith(AppCompatibilities.AIRBRUSH)

    execute {
        if (listApkEntries(EDITOR_MODELS_DIRECTORY).isEmpty()) {
            throw PatchException(
                "Airbrush file is incomplete: the photo editor models in $EDITOR_MODELS_DIRECTORY are missing. " +
                    "Use a file that includes the $EDITOR_MODELS_SPLIT split",
            )
        }
    }
}
