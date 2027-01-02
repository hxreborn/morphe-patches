/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.widgetpro.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object ProPlanFromProductsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("coins_100"),
        string("coins_100_summer"),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        string("pro_yearly1"),
        string("pro_monthly"),
    ),
)

internal fun proStateInitFingerprint(entitlementClass: String, planClass: String) = Fingerprint(
    definingClass = entitlementClass,
    name = "<clinit>",
    filters = listOf(
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "FALSE", opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        methodCall(name = "<init>", opcode = Opcode.INVOKE_DIRECT, location = MatchAfterWithin(3)),
        fieldAccess(definingClass = planClass, type = planClass, opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(1)),
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        methodCall(name = "<init>", opcode = Opcode.INVOKE_DIRECT, location = MatchAfterWithin(3)),
    ),
)

internal object CachedProKeyFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("is_premium_cached"),
        methodCall(
            definingClass = "Landroidx/datastore/preferences/core/PreferencesKeys;",
            name = "booleanKey",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun cachedProReadFingerprint(cachedProKey: FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(reference = cachedProKey, opcode = Opcode.SGET_OBJECT),
        methodCall(
            definingClass = "Landroidx/datastore/preferences/core/Preferences;",
            name = "get",
            location = MatchAfterImmediately(),
        ),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
