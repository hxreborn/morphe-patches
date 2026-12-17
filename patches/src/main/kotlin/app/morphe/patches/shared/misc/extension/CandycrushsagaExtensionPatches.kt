/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val candycrushsagaBoostersExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/candycrushsaga-boosters.mpe")
}

internal val candycrushsagaGameModifiersExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/candycrushsaga-game-modifiers.mpe")
}

internal val candycrushsagaServerResponsesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/candycrushsaga-server-responses.mpe")
}
