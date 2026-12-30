/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.anytracker.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val PLAN_CLASS = "Lcom/shervinkoushan/anyTracker/core/profile/Plan;"
internal const val CACHE_FETCH_POLICY_CLASS = "Lcom/revenuecat/purchases/CacheFetchPolicy;"

private val planConstantRead = fieldAccess(definingClass = PLAN_CLASS, type = PLAN_CLASS, opcode = Opcode.SGET_OBJECT)

private val fetchCurrentPolicy = fieldAccess(
    definingClass = CACHE_FETCH_POLICY_CLASS,
    name = "FETCH_CURRENT",
    opcode = Opcode.SGET_OBJECT,
)

private object CachedPlanToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("CachedPlan(plan="),
)

internal object VerifiedPlanConstructorFingerprint : Fingerprint(
    classFingerprint = CachedPlanToStringFingerprint,
    name = "<init>",
    parameters = listOf(PLAN_CLASS, "L", "L"),
)

internal object FetchPlanFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lcom/revenuecat/purchases/Purchases;", name = "invalidateCustomerInfoCache"),
        fetchCurrentPolicy,
        methodCall(definingClass = "Lcom/revenuecat/purchases/CoroutinesExtensionsKt;", name = "awaitCustomerInfo"),
        planConstantRead,
    ),
)

internal object RequestCustomerInfoFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fetchCurrentPolicy,
        methodCall(
            definingClass = "Lcom/revenuecat/purchases/ListenerConversionsKt;",
            name = "getCustomerInfoWith",
        ),
    ),
)

internal object StoredPlanDefaultFingerprint : Fingerprint(
    strings = listOf("ll-plan"),
    filters = listOf(string("BASIC")),
)

internal fun planStateConstructorFingerprint(viewModelClass: String) = Fingerprint(
    definingClass = viewModelClass,
    name = "<init>",
    filters = listOf(planConstantRead),
)
