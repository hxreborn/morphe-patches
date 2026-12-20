/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.gms

import app.morphe.patcher.patch.Patch
import app.morphe.patches.protonmail.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.appliedPatchMarkerPatch

private val gmsCoreSupportMarkerPatch =
    appliedPatchMarkerPatch(MAIL_SETTINGS_CLASS, "gmsCoreSupport") { gmsCoreSupportPatch }

@Suppress("unused")
val gmsCoreSupportPatch: Patch = gmsCoreSupportPatchFor(
    AppCompatibilities.PROTON_MAIL,
    patchesSettingsPatch,
    spoofSignaturePatch,
    gmsCoreSupportMarkerPatch,
    description = "Receives push notifications through GmsCore. Requires GmsCore to be installed.",
)
