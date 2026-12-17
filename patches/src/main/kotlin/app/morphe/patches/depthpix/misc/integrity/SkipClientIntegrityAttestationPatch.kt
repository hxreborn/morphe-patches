/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.depthpix.misc.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.kotlin.returnUnitEarly

internal val skipClientIntegrityAttestationPatch = patch {
    execute {
        returnUnitEarly(ClientIntegrityAttestationFingerprint.method)
    }
}
