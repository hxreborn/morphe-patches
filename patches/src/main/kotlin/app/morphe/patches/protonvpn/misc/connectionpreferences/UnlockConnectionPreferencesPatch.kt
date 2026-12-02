/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonvpn.misc.connectionpreferences

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patches.protonvpn.misc.anchors.VpnUserIsFreeUserFingerprint
import app.morphe.patches.protonvpn.misc.anchors.isFreeUserCall
import app.morphe.patches.protonvpn.misc.anchors.propertyGetter
import app.morphe.patches.protonvpn.misc.anchors.vpnUserType
import app.morphe.patches.protonvpn.misc.profiles.VpnCountryToStringFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import app.morphe.patches.protonvpn.misc.restrictions.clearConstructorProperty
import app.morphe.patches.protonvpn.misc.restrictions.clearFreeUserCheck
import app.morphe.patches.protonvpn.misc.restrictions.clearFreeUserCheckOrSkip
import app.morphe.patches.protonvpn.misc.restrictions.keepUserSetting
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.protonUnlockConnectionPreferencesExtensionPatch
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.protonvpn.misc.connectionpreferences")
private const val EXCLUDED_LOCATIONS_CLASS = "Lapp/hxreborn/extension/protonvpn/connectionpreferences/ExcludedLocations;"
private const val WRAPPED_VPN_USER_ARGUMENT = 2
private const val WRAPPED_EXCLUDED_LOCATIONS_ARGUMENT = 5
private const val SELECTOR_VPN_USER_ARGUMENT = 2
private const val SELECTION_EXCLUDED_LOCATIONS_ARGUMENT = 3
private const val MAX_INVOKE_REGISTER = 15

@Suppress("unused")
val unlockConnectionPreferencesPatch: Patch = patch(
    name = "Unlock connection preferences",
    description = "Unlocks the default connection, recent connections and excluded locations on free plans.",
) {
    dependsOn(protonUnlockConnectionPreferencesExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(VPN_SETTINGS_CLASS, "unlockConnectionPreferences", unlockConnectionPreferencesPatch)
        clearConstructorProperty(ConnectionPreferencesToStringFingerprint, "isFreeUser")
        keepUserSetting(defaultConnectionRestrictionFingerprint())
        clearRecentsRecordingFreeUserCheck()
        clearRecentsListFreeUserCheck()
        clearDefaultConnectionRecentsFreeUserCheck()
        clearFreeUserCheck(addExcludedLocationFingerprint())
        clearFreeUserCheck(removeExcludedLocationFingerprint())
        clearFreeUserCheck(excludedLocationsFlowFingerprint())
        excludeLocationsFromRandomServers()
        excludeLocationsFromFreeUserConnections()
        val connectionCardLabel = connectionCardLabelFingerprint()
        if (connectionCardLabel.matchOrNull() != null) {
            clearFreeUserCheck(connectionCardLabel)
        } else {
            clearLastFreeUserCheckBefore(inlinedConnectionCardFingerprint().match())
        }

        val recentIdLookup = defaultConnectionSettingFingerprint().matchOrNull()
        if (recentIdLookup != null) {
            val (_, recentIdLookupCall) = recentIdLookup.instructionMatches
            recentIdLookup.alwaysTakeLastIfEqz { it.target.location.index == recentIdLookupCall.index }
        } else {
            inlinedDefaultConnectionSettingFingerprint().match().run {
                val recentCheck = instructionMatches.first().index
                alwaysTakeLastIfEqz { it.location.index < recentCheck && it.target.location.index <= recentCheck }
            }
        }
    }
}

private fun clearRecentsListFreeUserCheck() {
    if (RecentsDataToStringFingerprint.matchOrNull() == null) {
        logger.warning("Skipped the recents free-user checks: no recents data class")
        return
    }
    clearFreeUserCheckOrSkip(recentsListFreeUserCheckFingerprint(), "the recents list free-user check")
    clearFreeUserCheckOrSkip(quickConnectIntentFingerprint(), "the quick connect free-user check")
}

private fun clearDefaultConnectionRecentsFreeUserCheck() {
    val anchor = defaultConnectionRecentsFingerprint().matchOrNull()
    if (anchor == null) {
        logger.warning("Skipped the default connection recents free-user check: no call site")
        return
    }
    clearLastFreeUserCheckBefore(anchor)
}

private fun excludeLocationsFromRandomServers() {
    ExcludedLocationsConstructorFingerprint.match().run {
        val (returnVoid) = instructionMatches
        requireThisInP0()
        method.addInstruction(
            returnVoid.index,
            "invoke-static { p0 }, $EXCLUDED_LOCATIONS_CLASS->onExcludedLocationsCreated(Ljava/lang/Object;)V",
        )
    }

    randomServerFingerprint().match().run {
        val (_, countriesResult) = instructionMatches
        val countries = countriesResult.getInstruction<OneRegisterInstruction>().registerA
        method.addInstructions(
            countriesResult.index + 1,
            """
                invoke-static { v$countries }, $EXCLUDED_LOCATIONS_CLASS->countriesWithoutExcludedServers(Ljava/util/List;)Ljava/util/List;
                move-result-object v$countries
            """,
        )
    }

    val country = VpnCountryToStringFingerprint.originalClassDef.type
    val countryConstructor = VpnCountryConstructorFingerprint.originalMethod
    val excludedLocations = ExcludedLocationsToStringFingerprint.originalClassDef.type
    mutableClassDefBy(EXCLUDED_LOCATIONS_CLASS).apply {
        replaceStub(
            "serverList",
            2,
            """
                check-cast p0, $country
                invoke-virtual { p0 }, ${descriptor(propertyGetter(VpnCountryToStringFingerprint, "serverList"))}
                move-result-object v0
                return-object v0
            """,
        )
        replaceStub(
            "isExcluded",
            3,
            """
                check-cast p0, $SERVER
                check-cast p1, $excludedLocations
                invoke-static { p0, p1 }, ${descriptor(serverIsExcludedFingerprint().originalMethod)}
                move-result v0
                return v0
            """,
        )
        replaceStub(
            "copyWithServers",
            4,
            """
                check-cast p0, $country
                invoke-virtual { p0 }, ${descriptor(propertyGetter(VpnCountryToStringFingerprint, "flag"))}
                move-result-object v1
                new-instance v0, $country
                invoke-direct { v0, v1, p1 }, ${descriptor(countryConstructor)}
                return-object v0
            """,
        )
    }
}

private data class BestServerCall(
    val match: Match,
    val resultIndex: Int,
    val server: Int,
    val vpnUser: Int,
    val excludedLocations: Int,
)

private fun Instruction.argumentRegister(index: Int) = when (this) {
    is RegisterRangeInstruction -> startRegister + index
    is FiveRegisterInstruction -> when (index) {
        0 -> registerC
        1 -> registerD
        2 -> registerE
        3 -> registerF
        4 -> registerG
        else -> null
    }
    else -> null
}

private fun bestServerCall(): BestServerCall? {
    val wrapped = bestServerForConnectIntentCallFingerprint().matchOrNull()
    if (wrapped != null) {
        val (call, result) = wrapped.instructionMatches
        return BestServerCall(
            wrapped,
            result.index,
            result.getInstruction<OneRegisterInstruction>().registerA,
            call.instruction.argumentRegister(WRAPPED_VPN_USER_ARGUMENT) ?: return null,
            call.instruction.argumentRegister(WRAPPED_EXCLUDED_LOCATIONS_ARGUMENT) ?: return null,
        )
    }
    val selection = bestServerSelectionFingerprint().matchOrNull() ?: return null
    val (selector, call, result) = selection.instructionMatches
    return BestServerCall(
        selection,
        result.index,
        result.getInstruction<OneRegisterInstruction>().registerA,
        selector.instruction.argumentRegister(SELECTOR_VPN_USER_ARGUMENT) ?: return null,
        call.instruction.argumentRegister(SELECTION_EXCLUDED_LOCATIONS_ARGUMENT) ?: return null,
    )
}

private fun excludeLocationsFromFreeUserConnections() {
    val bestServer = bestServerCall()
    if (bestServer == null) {
        logger.warning("Skipped excluding locations from free-user connections: no best server call")
        return
    }
    val (match, resultIndex, server, vpnUser, excludedLocations) = bestServer
    if (maxOf(server, vpnUser, excludedLocations) > MAX_INVOKE_REGISTER) {
        logger.warning("Skipped excluding locations from free-user connections: registers do not fit an invoke")
        return
    }
    match.method.addInstructions(
        resultIndex + 1,
        """
            invoke-static { v$server, v$vpnUser, v$excludedLocations }, $EXCLUDED_LOCATIONS_CLASS->serverUnlessExcludedForFreeUser(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$server
            check-cast v$server, $SERVER
        """,
    )

    mutableClassDefBy(EXCLUDED_LOCATIONS_CLASS).replaceStub(
        "isFreeUser",
        2,
        """
            instance-of v0, p0, $vpnUserType
            if-eqz v0, :not_a_user
            check-cast p0, $vpnUserType
            invoke-virtual { p0 }, ${descriptor(VpnUserIsFreeUserFingerprint.originalMethod)}
            move-result v0
            return v0
            :not_a_user
            const/4 v0, 0x0
            return v0
        """,
    )
}

private fun clearRecentsRecordingFreeUserCheck() {
    val method = recentsRecordingFingerprint().method
    val instructions = method.instructions.toList()
    val isFreeUser = isFreeUserCall()
    val recentsDao = recentsDaoReference()
    val sites = instructions.indices.filter { index ->
        val freeUserResult = instructions.getOrNull(index + 1)
        val freeUserBranch = instructions.getOrNull(index + 2)
        isFreeUser.matches(method, instructions[index]) &&
            freeUserResult?.opcode == Opcode.MOVE_RESULT &&
            freeUserBranch?.opcode == Opcode.IF_NEZ &&
            (freeUserResult as OneRegisterInstruction).registerA == (freeUserBranch as OneRegisterInstruction).registerA &&
            instructions.subList(index + 3, maxOf(index + 3, (freeUserBranch as BuilderOffsetInstruction).target.location.index))
                .takeWhile { it.opcode.canContinue() }
                .any { recentsDao.matches(method, it) }
    }
    val site = sites.singleOrNull()
        ?: throw PatchException("Expected one Recents recording branch in $method, found ${sites.size}")
    val register = (instructions[site + 1] as OneRegisterInstruction).registerA
    method.addInstruction(site + 2, "const/16 v$register, 0x0")
}

private fun Match.requireThisInP0() {
    val thisRegister = method.p0Register
    val thisOverwrite = method.instructions.indexOfFirst { instruction ->
        instruction.opcode.setsRegister() && (instruction as OneRegisterInstruction).registerA.let { target ->
            target == thisRegister || instruction.opcode.setsWideRegister() && target + 1 == thisRegister
        }
    }
    if (thisOverwrite >= 0) {
        throw PatchException("p0 is overwritten at $thisOverwrite in constructor $method")
    }
}

private fun Match.alwaysTakeLastIfEqz(isTarget: (BuilderOffsetInstruction) -> Boolean) {
    val branch = method.instructions.filterIsInstance<BuilderOffsetInstruction>().last {
        it.opcode == Opcode.IF_EQZ && isTarget(it)
    }
    method.replaceInstruction(branch.location.index, BuilderInstruction20t(Opcode.GOTO_16, branch.target))
}

private fun clearLastFreeUserCheckBefore(anchor: Match) {
    val isFreeUser = VpnUserIsFreeUserFingerprint.originalMethod
    val instructions = anchor.method.instructions
    val callIndex = instructions.take(anchor.instructionMatches.last().index).indexOfLast {
        it.getReference<MethodReference>()?.let { reference ->
            reference.definingClass == isFreeUser.definingClass && reference.name == isFreeUser.name &&
                reference.parameterTypes == isFreeUser.parameterTypes
        } == true
    }
    if (callIndex < 0) throw PatchException("No free-user check before the anchor in ${anchor.method}")
    val register = (instructions[callIndex + 1] as OneRegisterInstruction).registerA
    anchor.method.addInstruction(callIndex + 2, "const/16 v$register, 0x0")
}
