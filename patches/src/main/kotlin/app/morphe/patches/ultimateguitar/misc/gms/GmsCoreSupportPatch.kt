/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.gms

import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.ultimateguitar.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.ultimateguitar.misc.pairip.restoreVirtualizedMethodsPatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.ULTIMATE_GUITAR,
    restoreVirtualizedMethodsPatch,
    removePairipProtectionPatch,
    spoofSignaturePatch,
    default = true,
)
