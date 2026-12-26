/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.base

import app.morphe.patcher.patch.patch
import app.morphe.patches.bereal.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.bereal.misc.fix.version.spoofVersionPatch
import app.morphe.patches.bereal.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

internal val beRealBasePatch = patch {
    dependsOn(removePairipProtectionPatch, restoreVirtualizedMethodsPatch, spoofSignaturePatch, spoofVersionPatch)
}
