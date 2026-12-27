/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.chipolo.misc.gms

import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.MICROG_REQUIREMENT
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.CHIPOLO,
    playServicesCredentialProviderPatch,
    default = true,
    description = "Opens Chipolo with its map and Google sign-in on phones without Google Play Services. " +
        "$MICROG_REQUIREMENT The position dot also needs MicroG to have precise location access all the time.",
)
