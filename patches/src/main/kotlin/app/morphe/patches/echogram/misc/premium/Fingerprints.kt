/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.echogram.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val STATE_FLOW_STORE_WINDOW = 1
private const val SYNC_COMBINE_CALL_WINDOW = 4
private const val SYNC_COLLECTOR_READ_WINDOW = 3
private const val PREMIUM_FLOW_UNWRAP_WINDOW = 2

internal object EntitlementSyncFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/util/Map;"),
    strings = listOf("activeStore"),
    filters = listOf(
        string("isPremium"),
        fieldAccess(type = "Z", opcode = Opcode.SPUT_BOOLEAN),
    ),
)

internal fun premiumStateInitializerFingerprint(premiumStateClass: String) = Fingerprint(
    definingClass = premiumStateClass,
    name = "<clinit>",
    filters = listOf(
        methodCall(parameters = listOf("Ljava/lang/Object;"), opcode = Opcode.INVOKE_STATIC),
        fieldAccess(
            definingClass = "this",
            opcode = Opcode.SPUT_OBJECT,
            location = MatchAfterWithin(STATE_FLOW_STORE_WINDOW),
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        fieldAccess(
            definingClass = "this",
            opcode = Opcode.SPUT_OBJECT,
            location = MatchAfterWithin(STATE_FLOW_STORE_WINDOW),
        ),
    ),
)

internal object SyncEngineAttachFingerprint : Fingerprint(
    strings = listOf("SyncEngine", "Attached for user "),
)

internal fun syncUserFlowFingerprint(premiumState: FieldReference, syncCollectorClass: String) = Fingerprint(
    filters = listOf(
        fieldAccess(premiumState, Opcode.SGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "L", "L", "L"),
            location = MatchAfterWithin(SYNC_COMBINE_CALL_WINDOW),
        ),
        fieldAccess(
            definingClass = syncCollectorClass,
            type = syncCollectorClass,
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterWithin(SYNC_COLLECTOR_READ_WINDOW),
        ),
    ),
)

internal fun premiumCacheWriterFingerprint(premiumState: FieldReference, entitlementState: FieldReference) =
    Fingerprint(
        filters = listOf(
            string("Seeded local premium status from DataStore cache: "),
            fieldAccess(premiumState, Opcode.SGET_OBJECT),
            fieldAccess(
                definingClass = premiumState.type,
                type = entitlementState.type,
                opcode = Opcode.IGET_OBJECT,
                location = MatchAfterWithin(PREMIUM_FLOW_UNWRAP_WINDOW),
            ),
        ),
    )

internal object SyncCategoryFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("SETTINGS", "CHANNELS", "COLLECTIONS", "PLAYBACK"),
)

internal fun cloudSyncScreenFingerprint(premiumState: FieldReference, syncCategoryClass: String) = Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(premiumState, Opcode.SGET_OBJECT),
        fieldAccess(definingClass = syncCategoryClass, type = syncCategoryClass, opcode = Opcode.SGET_OBJECT),
    ),
)
