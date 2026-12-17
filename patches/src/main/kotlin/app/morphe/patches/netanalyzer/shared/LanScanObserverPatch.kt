/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val MENU_RUNNING = "running"
private const val MENU_SCAN_INFO = "exportScanInfo"
private const val MENU_ON_START = "onStart"
private const val MENU_ON_STOP = "onStop"
private const val BOOLEAN_TYPE = "Z"

internal val lanScanObserverPatch = patch {
    dependsOn(patchesMenuPatch)

    execute {
        val menu = LanScanMenuFingerprint.match()
        val parameters = menu.composableParameters()
        val observed = listOf(MENU_RUNNING, MENU_SCAN_INFO, MENU_ON_START, MENU_ON_STOP)
        val indices = observed.map(parameters::indexOf)
        if (indices.any { it < 0 }) {
            throw PatchException("$LAN_SCAN_MENU takes $parameters, expected $observed")
        }
        val (runningIndex, scanInfoIndex, onStartIndex, onStopIndex) = indices
        val method = menu.method
        if (method.parameterTypes.take(indices.max() + 1).any { it.toString() == "J" || it.toString() == "D" }) {
            throw PatchException("$LAN_SCAN_MENU has a wide parameter before one of $observed")
        }
        if (method.parameterTypes[runningIndex].toString() != BOOLEAN_TYPE) {
            throw PatchException("$LAN_SCAN_MENU $MENU_RUNNING is ${method.parameterTypes[runningIndex]}, expected $BOOLEAN_TYPE")
        }
        val firstParameter = method.implementation!!.registerCount - MethodUtil.getParameterRegisterCount(method)
        method.addInstructions(
            0,
            """
                invoke-static { v${firstParameter + runningIndex}, v${firstParameter + scanInfoIndex}, v${firstParameter + onStartIndex}, v${firstParameter + onStopIndex} }, $FEATURES_CLASS->observeLanScan(ZLjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )

        val networkScan = networkScanItemFingerprint(method.parameterTypes[scanInfoIndex].toString())
            .originalMethod
        registerAtLaunch(
            "$FEATURES_CLASS->registerNetworkScanItem(Ljava/lang/Class;Ljava/lang/String;)V",
            networkScan.name,
            listOf(networkScan.definingClass),
        )
    }
}
