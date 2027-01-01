/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.concepts.misc.gms

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.MICROG_REQUIREMENT
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch

private val skipEducationLicenseCheckPatch = patch {
    execute {
        EducationLicenseCheckStartFingerprint.method.returnEarly()
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.CONCEPTS,
    playServicesCredentialProviderPatch,
    skipEducationLicenseCheckPatch,
    description = "Signs in through MicroG instead of Google Play Services. " +
        "Google Drive backup works only with this patch. $MICROG_REQUIREMENT",
)
