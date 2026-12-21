/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.alerts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.CONTEXT
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PATCH_SETTINGS = "Lapp/hxreborn/extension/pepper/PatchSettings;"
private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val MARKED_FIELD = "hxMarkedReadOnOpen"
private const val MARK_METHOD_REGISTERS = 4
private const val PREPARE_MENU_REGISTERS = 2

@Suppress("unused")
val markAlertsReadOnOpenPatch: Patch = patch(
    name = "Mark alerts read on open",
    description = "Marks the Alerts list as read each time you open it, as its Mark all as read button does.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val prepareMenu = AlertsListPrepareMenuFingerprint.match()
        val fragment = prepareMenu.classDef
        val markedField = ImmutableField(fragment.type, MARKED_FIELD, "Z", AccessFlags.PRIVATE.value, null, null, null)
            .toMutable()
        fragment.fields.add(markedField)
        val marked = descriptor(markedField)

        val stockPrepareMenu = prepareMenu.originalMethod
        val stockCopy = ImmutableMethod(
            fragment.type,
            "hxPrepareMenuStock",
            stockPrepareMenu.parameters,
            stockPrepareMenu.returnType,
            AccessFlags.PRIVATE.value,
            null,
            null,
            MutableMethodImplementation(stockPrepareMenu.implementation!!),
        ).toMutable()
        fragment.methods.add(stockCopy)

        val markOnOpen = fragment.addMethod(
            "hxMarkAllReadOnOpen",
            listOf(MENU),
            "V",
            AccessFlags.PRIVATE.value,
            MARK_METHOD_REGISTERS,
            """
                iget-boolean v0, p0, $marked
                if-nez v0, :done
                const v0, ${resourceId(ResourceType.ID, MARK_ALL_READ_ITEM)}
                invoke-interface { p1, v0 }, $MENU->findItem(I)$MENU_ITEM
                move-result-object v0
                if-eqz v0, :done
                invoke-interface { v0 }, $MENU_ITEM->isVisible()Z
                move-result v1
                if-eqz v1, :done
                invoke-virtual { p0 }, $FRAGMENT->requireContext()$CONTEXT
                move-result-object v1
                invoke-static { v1 }, $PATCH_SETTINGS->markAlertsReadOnOpen($CONTEXT)Z
                move-result v1
                if-eqz v1, :done
                const/4 v1, 0x1
                iput-boolean v1, p0, $marked
                invoke-virtual { p0, v0 }, ${descriptor(AlertsListMenuSelectionFingerprint.method)}
                :done
                return-void
            """,
        )

        fragment.replaceMethod(
            prepareMenu.method,
            PREPARE_MENU_REGISTERS,
            """
                invoke-direct { p0, p1 }, ${descriptor(stockCopy)}
                invoke-direct { p0, p1 }, ${descriptor(markOnOpen)}
                return-void
            """,
        )
        AlertsListResumeFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x0
                iput-boolean t0, p0, $marked
            """,
        )

        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_done_all.xml"))
        markPatchApplied("markAlertsReadOnOpen", markAlertsReadOnOpenPatch, withDescription = true)
    }
}
