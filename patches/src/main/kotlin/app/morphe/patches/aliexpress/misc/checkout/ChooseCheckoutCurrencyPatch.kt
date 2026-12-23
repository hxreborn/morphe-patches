/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.checkout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressChooseCheckoutCurrencyExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/checkout/CheckoutCurrency;"
private const val CHECKOUT_REQUEST_INTERFACE = "Lapp/hxreborn/extension/aliexpress/checkout/CheckoutRequest;"

@Suppress("unused")
val chooseCheckoutCurrencyPatch: Patch = patch(
    name = "Choose checkout currency",
    description = "Sends checkout and payment requests in the currency you pick and keeps the rest " +
        "of the app in yours. Starts after you pick one in the Patches menu.",
    default = false,
) {
    dependsOn(aliexpressChooseCheckoutCurrencyExtensionPatch, spoofSignaturePatch, addResourcesPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)

    execute {
        addAppResources("aliexpress")
        markPatchApplied("chooseCheckoutCurrency", chooseCheckoutCurrencyPatch)
        MtopRequestGetApiNameFingerprint.classDef.addPatchInterface(
            CHECKOUT_REQUEST_INTERFACE,
            "patch_getApiName",
            MtopRequestGetApiNameFingerprint.method,
        )
        MtopRequestSetDataFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->rewriteRequestData(${CHECKOUT_REQUEST_INTERFACE}Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )
    }
}
