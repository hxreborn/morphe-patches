/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.gms

import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.gms.playServicesCredentialProviderPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.DEEPSEEK,
    removePairipProtectionPatch,
    playServicesCredentialProviderPatch,
    default = true,
    description = "Opens DeepSeek on phones without Google Play Services and signs in with Google through GmsCore. " +
        "Requires GmsCore to be installed.",
)
