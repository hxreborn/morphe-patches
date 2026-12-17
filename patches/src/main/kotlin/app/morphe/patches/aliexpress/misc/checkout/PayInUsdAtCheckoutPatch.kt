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
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressPayInUsdAtCheckoutExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/aliexpress/checkout/CheckoutCurrency;"
private const val CHECKOUT_REQUEST_INTERFACE = "Lapp/hxreborn/extension/aliexpress/checkout/CheckoutRequest;"

@Suppress("unused")
val payInUsdAtCheckoutPatch: Patch = patch(
    name = "Pay in USD at checkout",
    description = "Experimental. Sends checkout and payment requests in US dollars and keeps the rest of the app " +
        "in your currency. Starts after you turn it on in the Patches menu. " +
        "Not tested through a completed payment yet.",
    default = false,
) {
    dependsOn(aliexpressPayInUsdAtCheckoutExtensionPatch, spoofSignaturePatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)

    execute {
        markPatchApplied("payInUsdAtCheckout", payInUsdAtCheckoutPatch)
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
