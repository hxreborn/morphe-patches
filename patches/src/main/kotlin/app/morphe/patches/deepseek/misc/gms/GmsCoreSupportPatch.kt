/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekSettingsExtensionPatch
import app.morphe.patches.shared.misc.gms.MICROG_REQUIREMENT
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

private val gmsCoreSupportMarkerPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
    }
}

@Suppress("unused")
val gmsCoreSupportPatch: Patch = gmsCoreSupportPatchFor(
    AppCompatibilities.DEEPSEEK_ANY_VERSION,
    removePairipProtectionPatch,
    playServicesCredentialProviderPatch,
    gmsCoreSupportMarkerPatch,
    default = true,
    additionalCompatibilities = listOf(AppCompatibilities.DSEEK_ANY_VERSION),
    description = "Opens DeepSeek on phones without Google Play Services and signs in with Google through MicroG. " +
        MICROG_REQUIREMENT,
)
