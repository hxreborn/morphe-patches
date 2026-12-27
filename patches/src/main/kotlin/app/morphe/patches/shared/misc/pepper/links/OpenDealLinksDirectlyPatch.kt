/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.pepperDealLinksExtensionPatch
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/pepper/links/DealLinkResolver;"

private val firstPartyDomains = listOf(
    "chollometro.com",
    "dealabs.com",
    "hotukdeals.com",
    "mydealz.de",
    "pepper.com",
    "pepper.pl",
    "pepperdeals.com",
    "pepperdeals.se",
    "preisjaeger.at",
    "promodescuentos.com",
).joinToString(",")

@Suppress("unused")
val openDealLinksDirectlyPatch: Patch = patch(
    name = "Open deal links directly",
    description = "Opens the store page without the deal redirect and drops affiliate tags.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, removeDealLinkIdentifiersPatch, pepperDealLinksExtensionPatch)

    execute {
        BrowserLaunchFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const-string v0, "$firstPartyDomains"
                    invoke-static { p0, p1, v0 }, $EXTENSION_CLASS->openDirectly(Landroid/content/Context;Landroid/net/Uri;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :open_natively
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("open_natively", getInstruction(0)),
            )
        }
        markPatchApplied("openDealLinksDirectly", openDealLinksDirectlyPatch)
    }
}
