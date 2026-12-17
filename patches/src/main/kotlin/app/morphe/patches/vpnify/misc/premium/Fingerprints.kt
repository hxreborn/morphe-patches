/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vpnify.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object SubscriptionActiveFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("subscription_active"),
)

internal object AutoRenewingSubscriptionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("is_auto_renewing_subscription"),
)

internal object PremiumActivatedTitleFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        resourceLiteral(
            ResourceType.STRING,
            "premium_activated_title",
            location = InstructionLocation.MatchAfterWithin(2),
        ),
    ),
)

internal fun premiumActivatedCallbackFingerprint(premiumActivatedType: String) = Fingerprint(
    filters = listOf(
        fieldAccess(type = premiumActivatedType, opcode = Opcode.SGET_OBJECT),
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
            opcodes = listOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL),
            location = InstructionLocation.MatchAfterImmediately(),
        ),
    ),
)
