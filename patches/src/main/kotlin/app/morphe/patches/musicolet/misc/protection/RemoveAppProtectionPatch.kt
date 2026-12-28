/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.misc.protection

import app.morphe.patcher.patch.patch
import app.morphe.patches.musicolet.misc.fix.cast.castPluginAccessPatch
import app.morphe.patches.musicolet.misc.fix.integrity.forcePassedIntegrityVerdictPatch
import app.morphe.patches.musicolet.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.musicolet.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch

internal val removeAppProtectionPatch = patch {
    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreVirtualizedMethodsPatch,
        spoofSignaturePatch,
        castPluginAccessPatch,
        forcePassedIntegrityVerdictPatch,
    )
}
