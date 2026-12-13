/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.chipolo.misc.gms

import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.CHIPOLO,
    playServicesCredentialProviderPatch,
    default = true,
    description = "Opens Chipolo with its map and Google sign-in on phones without Google Play Services. " +
        "Requires GmsCore to be installed.",
)
