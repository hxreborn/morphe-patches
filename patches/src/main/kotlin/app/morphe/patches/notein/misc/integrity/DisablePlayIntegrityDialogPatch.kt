/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

internal val disablePlayIntegrityDialogPatch = patch {
    execute {
        ShowRemediationDialogFingerprint.method.returnEarly()
    }
}
