/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.compose

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.extension.protonVpnSnapshotStatesExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub

private const val SNAPSHOT_STATES = "Lapp/hxreborn/extension/protonvpn/compose/SnapshotStates;"

internal val snapshotStatesPatch = patch {
    dependsOn(protonVpnSnapshotStatesExtensionPatch)

    execute {
        val parcel = SnapshotStateParcelFingerprint.match()
        val (valueRead, policyRead) = parcel.instructionMatches
        val stateType = parcel.classDef.type
        val constructor = SnapshotStateConstructorFingerprint.method
        val setValue = SnapshotStateSetValueFingerprint.method

        mutableClassDefBy(SNAPSHOT_STATES).apply {
            replaceStub(
                "create",
                3,
                """
                    new-instance v0, $stateType
                    const/4 v1, 0x0
                    sget-object v2, ${descriptor(policyRead.fieldReference)}
                    invoke-direct { v0, v1, v2 }, ${descriptor(constructor)}
                    return-object v0
                """,
            )
            replaceStub(
                "read",
                1,
                """
                    check-cast p0, $stateType
                    invoke-virtual { p0 }, ${descriptor(valueRead.methodReference)}
                    return-void
                """,
            )
            replaceStub(
                "write",
                2,
                """
                    check-cast p0, $stateType
                    invoke-virtual { p0, p1 }, ${descriptor(setValue)}
                    return-void
                """,
            )
        }
    }
}
