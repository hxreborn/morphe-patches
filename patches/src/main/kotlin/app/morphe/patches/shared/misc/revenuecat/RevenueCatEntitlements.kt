/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.revenuecat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/shared/revenuecat/RevenueCatUnlock;"
private const val GRANT = "$EXTENSION_CLASS->grantEntitlement(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)V"
private const val GRANT_LIFETIME =
    "$EXTENSION_CLASS->grantLifetimeEntitlement(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)V"

internal fun grantRevenueCatEntitlements(
    vararg entitlements: Pair<String, String>,
    enabledMethod: String? = null,
) = injectGrants(GRANT, entitlements, enabledMethod)

internal fun grantRevenueCatLifetimeEntitlement(entitlement: String, product: String) =
    injectGrants(GRANT_LIFETIME, arrayOf(entitlement to product))

private fun injectGrants(
    grant: String,
    entitlements: Array<out Pair<String, String>>,
    enabledMethod: String? = null,
) {
    BuildCustomerInfoFingerprint.method.apply {
        val grants = entitlements.joinToString("\n") { (entitlement, product) ->
            """
                const-string t1, "$entitlement"
                const-string t2, "$product"
                invoke-static { t0, t1, t2 }, $grant
            """
        }

        val injection = "move-object/from16 t0, ${customerInfoJsonParameter()}\n$grants"
        addInstructions(
            0,
            if (enabledMethod == null) injection else """
                invoke-static {}, $enabledMethod
                move-result t0
                if-eqz t0, :skip_grants
                $injection
                :skip_grants
                nop
            """,
        )
    }
}

private fun MutableMethod.customerInfoJsonParameter() =
    if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
