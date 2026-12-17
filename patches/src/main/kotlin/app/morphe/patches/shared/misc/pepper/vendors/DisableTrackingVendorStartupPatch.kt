/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.vendors

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val JOB_PARAMETERS = "Landroid/app/job/JobParameters;"
private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val UPLOAD_SCHEDULER_PACKAGE = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/"

private class StartupEntryPoint(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
)

private val startupEntryPoints = listOf(
    StartupEntryPoint("Lcom/vungle/ads/VungleProvider;", "onCreate", emptyList(), "Z"),
    StartupEntryPoint("Lcom/adjust/sdk/SystemLifecycleContentProvider;", "onCreate", emptyList(), "Z"),
    StartupEntryPoint("Lcom/facebook/ads/AudienceNetworkContentProvider;", "onCreate", emptyList(), "Z"),
    StartupEntryPoint(UPLOAD_SCHEDULER_PACKAGE + "JobInfoSchedulerService;", "onStartJob", listOf(JOB_PARAMETERS), "Z"),
    StartupEntryPoint(UPLOAD_SCHEDULER_PACKAGE + "JobInfoSchedulerService;", "onStopJob", listOf(JOB_PARAMETERS), "Z"),
    StartupEntryPoint(
        UPLOAD_SCHEDULER_PACKAGE + "AlarmManagerSchedulerBroadcastReceiver;",
        "onReceive",
        listOf(CONTEXT, INTENT),
        "V",
    ),
)

@Suppress("unused")
val disableTrackingVendorStartupPatch: Patch = patch(
    name = "Disable tracking vendor startup",
    description = "Stops the Vungle, Adjust and Facebook Audience Network startup providers and " +
        "Google's background event upload jobs from running.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val presentEntryPoints = startupEntryPoints.mapNotNull { entryPoint ->
            mutableClassDefByOrNull(entryPoint.type)?.let { entryPoint to it }
        }
        if (presentEntryPoints.isEmpty()) {
            throw PatchException("None of the tracking vendor startup classes are in this app")
        }
        presentEntryPoints.forEach { (entryPoint, classDef) ->
            val method = classDef.methods.singleOrNull {
                it.name == entryPoint.name &&
                    it.parameterTypes.map(CharSequence::toString) == entryPoint.parameters &&
                    it.returnType == entryPoint.returnType
            } ?: throw PatchException(
                "${entryPoint.type} has no ${entryPoint.name}(${entryPoint.parameters.joinToString("")})" +
                    entryPoint.returnType,
            )
            if (entryPoint.returnType == "Z") method.returnEarly(false) else method.returnEarly()
        }
        markPatchApplied("disableTrackingVendorStartup", disableTrackingVendorStartupPatch)
    }
}
