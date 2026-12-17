/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.layout.popups

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.candycrushsaga.shared.serverresponse.SERVER_RESPONSES
import app.morphe.patches.candycrushsaga.shared.serverresponse.editServerResponsesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceStub

@Suppress("unused")
val removeOfferPopupsPatch = patch(
    name = "Remove offer pop-ups",
    description = "Removes pop-ups selling bundles, passes and limited-time offers.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA, AppCompatibilities.CANDY_CRUSH_SODA_SAGA)
    dependsOn(editServerResponsesPatch)
    execute {
        mutableClassDefBy(SERVER_RESPONSES).replaceStub("removeOffers", 1, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
