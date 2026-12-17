/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.profiles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.anchors.findPropertyField
import app.morphe.patches.protonvpn.misc.anchors.setExtensionMember
import app.morphe.patches.protonvpn.misc.restrictions.clearFreeUserCheck
import app.morphe.patches.protonvpn.misc.restrictions.filterConstructorProperty
import app.morphe.patches.protonvpn.misc.restrictions.filterReturnValue
import app.morphe.patches.protonvpn.misc.restrictions.freeAccountStatePatch
import app.morphe.patches.protonvpn.misc.restrictions.freeServerMethod
import app.morphe.patches.protonvpn.misc.restrictions.invertFreeServerCheckForFreeAccount
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.protonFreeServerLocationsExtensionPatch

private const val FREE_SERVER_LOCATIONS = "Lapp/hxreborn/extension/protonvpn/freeservers/FreeServerLocations;"

@Suppress("unused")
val unlockProfilesPatch: Patch = patch(
    name = "Unlock profiles",
    description = "Unlocks profiles on free plans and limits them to free locations. " +
        "Profiles for other locations are hidden.",
) {
    dependsOn(protonFreeServerLocationsExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, freeAccountStatePatch)

    execute {
        markPatchApplied(VPN_SETTINGS_CLASS, "unlockProfiles", unlockProfilesPatch)
        setExtensionMember(
            "profileAvailability",
            findPropertyField(ProfileViewItemToStringFingerprint, "availability").name,
        )
        setExtensionMember("serverIsFree", freeServerMethod.name)
        setExtensionMember("countryServers", findPropertyField(VpnCountryToStringFingerprint, "serverList").name)
        clearFreeUserCheck(profileAvailabilityFingerprint())
        vpnCountriesFingerprint().method.filterReturnValue(
            "$FREE_SERVER_LOCATIONS->countriesForAccount(Ljava/util/List;)Ljava/util/List;",
        )
        invertFreeServerCheckForFreeAccount(profileServerFilterFingerprint())
        profileCitiesOrStatesFingerprint().match().run {
            val serverList = instructionMatches.last()
            val register = serverList.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                serverList.index + 1,
                """
                    invoke-static { v$register }, $FREE_SERVER_LOCATIONS->serversForAccount(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$register
                """,
            )
        }
        filterConstructorProperty(
            ProfilesListToStringFingerprint,
            "profiles",
            "$FREE_SERVER_LOCATIONS->profilesForAccount(Ljava/util/List;)Ljava/util/List;",
        )
        profileTypesToStringFingerprints.forEach {
            filterConstructorProperty(
                it,
                "availableTypes",
                "$FREE_SERVER_LOCATIONS->profileTypesForAccount(Ljava/util/List;)Ljava/util/List;",
            )
        }
    }
}
