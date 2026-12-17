/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.uptcl.misc.systembars

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.uptcl.misc.fix.signature.trustInstalledCertificatePatch
import app.morphe.patches.shared.misc.extension.uptclMatchSystemBarColorExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/uptcl/systembars/WindowBackground;"

@Suppress("unused")
val matchSystemBarColorPatch = patch(
    name = "Match system bar color",
    description = "Colors the status bar and navigation bar white to match the app's screens.",
) {
    dependsOn(uptclMatchSystemBarColorExtensionPatch)
    compatibleWith(AppCompatibilities.UPTCL)
    dependsOn(trustInstalledCertificatePatch)

    execute {
        BaseActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->paintWhite(Landroid/app/Activity;)V",
        )
    }
}
