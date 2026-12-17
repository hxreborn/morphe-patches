/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.connectionpreferences

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.opcode
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.isFreeUserCall
import app.morphe.patches.protonvpn.misc.anchors.vpnUserType
import app.morphe.patches.protonvpn.misc.profiles.VpnCountryToStringFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import app.morphe.patches.protonvpn.misc.restrictions.restrictionGuardFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.freeUserCheckFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SERVER_MANAGER = "Lcom/protonvpn/android/utils/ServerManager;"
private const val OBJECT = "Ljava/lang/Object;"
private const val PROTOCOL_SELECTION = "Lcom/protonvpn/android/vpn/ProtocolSelection;"

internal object ConnectionPreferencesToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("ConnectionPreferencesState(isFeatureDiscovered="),
)

internal fun addExcludedLocationFingerprint() = freeUserCheckFingerprint(
    strings = listOf("Cannot add excluded location: free VPN user is not allowed"),
)

internal fun removeExcludedLocationFingerprint() = freeUserCheckFingerprint(
    strings = listOf("Cannot remove excluded location: free VPN user is not allowed"),
)

internal object ExcludedLocationsToStringFingerprint : ToStringFingerprint("ExcludedLocations(allLocations=")

internal fun excludedLocationsFlowFingerprint(): Fingerprint {
    val excludedLocations = ExcludedLocationsToStringFingerprint.originalClassDef.type
    return freeUserCheckFingerprint(
        name = "invokeSuspend",
        followingFilters = arrayOf(
            anyInstruction(
                fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = excludedLocations, type = excludedLocations),
                methodCall(returnType = excludedLocations),
            ),
        ),
    )
}

internal object ExcludedLocationsConstructorFingerprint : Fingerprint(
    classFingerprint = ExcludedLocationsToStringFingerprint,
    name = "<init>",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal fun serverIsExcludedFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(SERVER, ExcludedLocationsToStringFingerprint.originalClassDef.type),
    filters = listOf(methodCall(definingClass = SERVER, name = "getExitCountry")),
)

internal object VpnCountryConstructorFingerprint : Fingerprint(
    classFingerprint = VpnCountryToStringFingerprint,
    name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

internal fun randomServerFingerprint() = Fingerprint(
    definingClass = SERVER_MANAGER,
    returnType = SERVER,
    parameters = listOf(vpnUserType, PROTOCOL_SELECTION, "Ljava/util/List;"),
    filters = listOf(
        methodCall(definingClass = SERVER_MANAGER, parameters = listOf("Z"), returnType = "Ljava/util/List;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(name = "hasAccessibleOnlineServer"),
    ),
)

internal fun defaultConnectionRestrictionFingerprint() = restrictionGuardFingerprint("getDefaultProfileId")

internal fun recentsRecordingFingerprint() = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        isFreeUserCall(),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
        recentsDaoReference(),
    ),
)

internal object RecentsDaoQueryFingerprint : Fingerprint(
    strings = listOf(string("FROM `unnamedRecentsIntents` WHERE `recentId` IN (", StringComparisonType.CONTAINS)),
)

internal fun recentsDaoReference(): InstructionFilter {
    val recentsDao = RecentsDaoQueryFingerprint.originalClassDef
    val types = listOfNotNull(recentsDao.type, recentsDao.superclass).filter { it != OBJECT }
    return anyInstruction(
        *types.flatMap { listOf(checkCast(it), fieldAccess(type = it, opcodes = listOf(Opcode.IGET_OBJECT))) }.toTypedArray(),
    )
}

internal object RecentsDataToStringFingerprint : ToStringFingerprint("RecentsData(user=")

internal fun recentsListFreeUserCheckFingerprint() = freeUserCheckFingerprint(
    name = "invokeSuspend",
    followingFilters = arrayOf(newInstance(RecentsDataToStringFingerprint.originalClassDef.type)),
)

internal fun defaultConnectionRecentsFingerprint() = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        isFreeUserCall(),
        anyInstruction(
            methodCall(
                parameters = listOf("L", "L", vpnUserType, "L", "L", "L", "L"),
                returnType = "Ljava/io/Serializable;",
                opcodes = listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE),
            ),
            methodCall(
                parameters = listOf("L", vpnUserType, "L", "L", "L", "L"),
                returnType = "Ljava/io/Serializable;",
                opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE),
            ),
        ),
    ),
)

internal fun quickConnectIntentFingerprint(): Fingerprint {
    val recentsLambda = recentsListFreeUserCheckFingerprint().originalClassDef.type
    return Fingerprint(
        returnType = "Ljava/lang/Object;",
        parameters = listOf("L"),
        filters = listOf(
            isFreeUserCall(),
            opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
            newInstance(recentsLambda),
        ),
        custom = { _, classDef -> classDef.type != recentsLambda },
    )
}

internal fun bestServerForConnectIntentCallFingerprint(): Fingerprint {
    val excludedLocations = ExcludedLocationsToStringFingerprint.originalClassDef.type
    return Fingerprint(
        parameters = listOf("L", vpnUserType, PROTOCOL_SELECTION, excludedLocations, "L"),
        filters = listOf(
            methodCall(
                definingClass = SERVER_MANAGER,
                parameters = listOf("L", vpnUserType, PROTOCOL_SELECTION, "Ljava/util/List;", excludedLocations),
                returnType = SERVER,
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        ),
    )
}

internal fun bestServerSelectionFingerprint(): Fingerprint {
    val excludedLocations = ExcludedLocationsToStringFingerprint.originalClassDef.type
    return Fingerprint(
        parameters = listOf("L", vpnUserType, PROTOCOL_SELECTION, excludedLocations, "L"),
        filters = listOf(
            anyInstruction(
                methodCall(
                    name = "<init>",
                    parameters = listOf(OBJECT, OBJECT, OBJECT, OBJECT, "B"),
                    opcodes = listOf(Opcode.INVOKE_DIRECT_RANGE),
                ),
                methodCall(
                    name = "<init>",
                    parameters = listOf(OBJECT, OBJECT, OBJECT, OBJECT, "I"),
                    opcodes = listOf(Opcode.INVOKE_DIRECT_RANGE),
                ),
            ),
            methodCall(
                definingClass = SERVER_MANAGER,
                parameters = listOf("L", OBJECT, excludedLocations, "L"),
                returnType = OBJECT,
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        ),
    )
}

internal object DefaultConnectionSettingStateToStringFingerprint :
    ToStringFingerprint("DefaultConnectionSettingState(iconRes=")

internal fun defaultConnectionSettingFingerprint() = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        isFreeUserCall(),
        methodCall(
            parameters = listOf("L"),
            returnType = "Ljava/lang/Long;",
            opcodes = listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE),
        ),
        newInstance(DefaultConnectionSettingStateToStringFingerprint.originalClassDef.type),
    ),
)

internal object ConnectionCardViewStateToStringFingerprint :
    ToStringFingerprint("VpnConnectionCardViewState(cardLabel=")

internal fun connectionCardLabelFingerprint() = freeUserCheckFingerprint(
    name = "invokeSuspend",
    followingFilters = arrayOf(
        methodCall(
            returnType = ConnectionCardViewStateToStringFingerprint.originalClassDef.type,
            location = MatchAfterWithin(3),
        ),
    ),
)

internal fun inlinedConnectionCardFingerprint() = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(newInstance(ConnectionCardViewStateToStringFingerprint.originalClassDef.type)),
)

internal object RecentDefaultConnectionToStringFingerprint : ToStringFingerprint("Recent(recentId=")

internal fun inlinedDefaultConnectionSettingFingerprint() = Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        instanceOf(RecentDefaultConnectionToStringFingerprint.originalClassDef.type),
        newInstance(DefaultConnectionSettingStateToStringFingerprint.originalClassDef.type),
    ),
)
