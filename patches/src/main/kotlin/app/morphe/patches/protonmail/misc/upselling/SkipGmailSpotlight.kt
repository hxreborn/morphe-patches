/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.upselling

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.proton.UPSELLING_VISIBILITY_CLASS
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal fun skipGmailSpotlight() {
    val spotlightType = GmailSpotlightFingerprint.originalClassDef.type
    val loadedType = AnnouncementLoadedFingerprint.originalClassDef.type
    val shown = AnnouncementShownFingerprint.originalClassDef
    val shownConstructor = shown.methods.single { it.name == "<init>" }
    val announcementType = shownConstructor.parameterTypes.single().toString()

    val match = updateAnnouncementStateFingerprint(loadedType, announcementType).match()
    val submit = match.originalClassDef.methods.single { it.parameterTypes == shown.interfaces }
    val (announcementRead, createNavigationEvent, _, stateUpdateRetry) = match.instructionMatches
    val updatedIndex = stateUpdateRetry.index + 1

    match.method.addInstructions(
        updatedIndex,
        """
            instance-of t0, p1, $loadedType
            if-eqz t0, :updated
            check-cast p1, $loadedType
            iget-object t0, p1, ${descriptor(announcementRead.fieldReference)}
            ${skipUnlessHiddenSpotlight(spotlightType, "updated")}
            new-instance t1, ${shown.type}
            invoke-direct { t1, t0 }, ${descriptor(shownConstructor)}
            invoke-virtual { p0, t1 }, ${descriptor(submit)}
        """,
        ExternalLabel("updated", updatedIndex),
    )

    val constructorCall = createNavigationEvent.getInstruction<FiveRegisterInstruction>()
    match.method.removeInstruction(createNavigationEvent.index)
    match.method.addInstructions(
        createNavigationEvent.index,
        """
            move-object t0, v${constructorCall.registerD}
            ${skipUnlessHiddenSpotlight(spotlightType, "navigate")}
            const/4 t0, 0x0
            :navigate
            invoke-direct { v${constructorCall.registerC}, t0 }, ${descriptor(createNavigationEvent.methodReference)}
        """,
    )
}

private fun skipUnlessHiddenSpotlight(spotlightType: String, label: String) = """
    instance-of t1, t0, $spotlightType
    if-eqz t1, :$label
    invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
    move-result t1
    if-eqz t1, :$label
"""
