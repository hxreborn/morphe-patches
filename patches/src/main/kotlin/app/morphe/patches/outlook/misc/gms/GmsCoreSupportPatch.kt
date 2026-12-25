/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.gms.MICROG_REQUIREMENT
import app.morphe.patches.shared.misc.gms.gmsCoreManifestPatch
import app.morphe.patches.shared.misc.gms.gmsCoreSpoofedSignaturePatch
import app.morphe.patches.shared.misc.gms.microGVersionOption
import app.morphe.patches.shared.misc.gms.renameGmsReferencesToGmsCore
import app.morphe.patches.shared.misc.gms.requireGmsCoreForMaps
import app.morphe.patches.shared.misc.requireStandardInstall

@Suppress("unused")
val gmsCoreSupportPatch: Patch = patch(
    name = "GmsCore support",
    description = "Signs in to Google accounts through MicroG instead of Google Play Services. $MICROG_REQUIREMENT",
) {
    dependsOn(outlookAppliedPatchesExtensionPatch)
    compatibleWith(AppCompatibilities.OUTLOOK)

    availability(requireStandardInstall)
    microGVersionOption()

    dependsOn(fixSignInPatch, gmsCoreSpoofedSignaturePatch, gmsCoreManifestPatch)

    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
        renameGmsReferencesToGmsCore()
        requireGmsCoreForMaps()
    }
}
