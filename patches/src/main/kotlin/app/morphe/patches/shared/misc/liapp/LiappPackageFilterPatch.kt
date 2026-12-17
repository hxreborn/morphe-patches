/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.liapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.extension.sharedProxyHandlerExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedLiappPackageFilterExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/shared/liapp/LiappPackageFilter;"

val liappPackageFilterPatch = patch {
    dependsOn(sharedProxyHandlerExtensionPatch, sharedLiappPackageFilterExtensionPatch)
    execute {
        LiappInitFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS_DESCRIPTOR->install(Landroid/content/Context;)V",
        )
    }
}
