/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.pepperDealLinksExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/pepper/DealLinkResolver;"
private const val FIRST_PARTY_DOMAINS = "pepperdeals.com,chollometro.com"

@Suppress("unused")
val openDealLinksDirectlyPatch = patch(
    name = "Open deal links directly",
    description = "Opens the store page without the deal redirect and drops affiliate tags.",
) {
    compatibleWith(AppCompatibilities.CHOLLOMETRO, AppCompatibilities.PEPPER)
    dependsOn(removeDealLinkIdentifiersPatch, pepperDealLinksExtensionPatch)

    execute {
        BrowserLaunchFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    const-string v0, "$FIRST_PARTY_DOMAINS"
                    invoke-static { p0, p1, v0 }, $EXTENSION_CLASS->openDirectly(Landroid/content/Context;Landroid/net/Uri;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :open_natively
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("open_natively", getInstruction(0)),
            )
        }
    }
}
