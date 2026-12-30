/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blockit.misc.suitcases

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.blockitAllSuitcasesExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.addOverride
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceIntStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/blockit/suitcases"
private const val SUITCASE_APPS = "$EXTENSION_PACKAGE/SuitcaseApps;"
private const val BLOCKED_APP_ROW = "$EXTENSION_PACKAGE/BlockedAppRow;"
private const val ALL_SUITCASES_CARD = "$EXTENSION_PACKAGE/AllSuitcasesCard;"

private const val ACTIVITY = "Landroid/app/Activity;"
private const val VIEW = "Landroid/view/View;"

private const val CARD_LAYOUT = "hx_blockit_all_suitcases"
private const val CARD_ID = "hx_blockit_all_suitcases_card"
private const val TOGGLE_ID = "hx_blockit_all_suitcases_switch"
private const val NEXT_BUTTON_ID = "hx_blockit_next_suitcase"

@Suppress("unused")
val useAllSuitcasesPatch = patch(
    name = "Use all suitcases at once",
    description = "Keeps the apps of all three suitcases usable during a block. Turn it off in the app's settings " +
        "to use only the suitcase in hand. Suitcases two and three need Premium.",
) {
    compatibleWith(AppCompatibilities.BLOCKIT)

    dependsOn(blockitAllSuitcasesExtensionPatch, addResourcesPatch, removePairipProtectionPatch)

    execute {
        addAppResources("blockit")
        copyResources("blockit", ResourceGroup("layout", "$CARD_LAYOUT.xml"))
        addNextButton()
        fillResourceIds()

        AllowedAppFingerprint.match().passSuitcaseApps("$SUITCASE_APPS->addOtherSuitcases")
        BlockedAppRowFingerprint.match().apply {
            updateNextButton()
            passSuitcaseApps("$BLOCKED_APP_ROW->selectApps")
            fillRedraw()
        }
        addSettingsCard()
        countSettingsCardHeight()
    }
}

private fun addNextButton() = document("res/layout/_activity_home.xml").use { layout ->
    val lastSlot = layout.getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/valigiaCell5")
    val button = lastSlot.cloneNode(true) as Element
    button.setAttribute("android:id", "@+id/$NEXT_BUTTON_ID")
    button.setAttribute("android:layout_width", "40.0dp")
    button.setAttribute("android:contentDescription", "@string/hx_blockit_next_suitcase")
    val icon = button.getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/valigiaIcon5")
    icon.removeAttribute("android:id")
    icon.setAttribute("android:layout_width", "24.0dp")
    icon.setAttribute("android:layout_height", "24.0dp")
    icon.setAttribute("android:src", "@drawable/ic_chevron_right")
    icon.setAttribute("app:tint", "@color/colorSurfaceBright")
    lastSlot.parentNode.appendChild(button)
}

private fun fillResourceIds() {
    val ids = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        publicIds.createPublicId("layout", CARD_LAYOUT)
        listOf(CARD_ID, TOGGLE_ID, NEXT_BUTTON_ID).forEach { publicIds.createPublicId("id", it) }
        publicIds.getDefinedIds()
    }
    mutableClassDefBy(BLOCKED_APP_ROW).replaceIntStub("nextButtonId", ids.getValue("id" to NEXT_BUTTON_ID))
    mutableClassDefBy(ALL_SUITCASES_CARD).apply {
        replaceIntStub("cardLayoutId", ids.getValue("layout" to CARD_LAYOUT))
        replaceIntStub("cardId", ids.getValue("id" to CARD_ID))
        replaceIntStub("toggleId", ids.getValue("id" to TOGGLE_ID))
        replaceResourceIdStubs(ResourceType.ID, mapOf("routineCardId" to "routineBagCard"))
    }
}

private fun Match.passSuitcaseApps(extensionMethod: String) {
    val (storeRead, activeAppsCall, preferencesRead) = instructionMatches
    val appsCopy = instructionMatches[activeSuitcaseApps.lastIndex]
    val owner = storeRead.getInstruction<TwoRegisterInstruction>().registerB
    val apps = appsCopy.getInstruction<FiveRegisterInstruction>().registerC
    method.addInstructions(
        appsCopy.index + 1,
        """
            iget-object t0, v$owner, ${descriptor(storeRead.fieldReference)}
            check-cast t0, ${activeAppsCall.methodReference.definingClass}
            iget-object t0, t0, ${descriptor(preferencesRead.fieldReference)}
            check-cast t0, $SHARED_PREFERENCES
            invoke-static { v$apps, t0 }, $extensionMethod(Ljava/util/List;$SHARED_PREFERENCES)V
        """,
    )
}

private fun Match.updateNextButton() {
    val activity = instructionMatches.first().getInstruction<TwoRegisterInstruction>().registerB
    method.addInstructionsAtControlFlowLabel(
        instructionMatches[activeSuitcaseApps.size].index,
        "invoke-static { v$activity }, $BLOCKED_APP_ROW->updateNextButton($ACTIVITY)V",
    )
}

private fun Match.fillRedraw() {
    val (hasHiddenApps, expanded, resize) = instructionMatches.takeLast(3)
    mutableClassDefBy(BLOCKED_APP_ROW).replaceStub(
        "redraw",
        3,
        """
            check-cast p0, $HOME_ACTIVITY
            invoke-virtual { p0 }, ${descriptor(method)}
            iget-boolean v0, p0, ${descriptor(hasHiddenApps.fieldReference)}
            if-eqz v0, :redrawn
            const/4 v1, 0x1
            iput-boolean v1, p0, ${descriptor(expanded.fieldReference)}
            const/4 v1, 0x0
            invoke-virtual { p0, v1 }, ${descriptor(resize.methodReference)}
            :redrawn
            return-void
        """,
    )
}

private fun addSettingsCard() {
    val routineCard = RoutineSuitcaseCardFingerprint.match()
    val (storeRead, _, preferences, routineKey, setOn) = routineCard.instructionMatches
    val (setListener, addPressEffect) = routineCard.instructionMatches.takeLast(2)
    val cardGroup = SettingsCardGroupFingerprint.match()
    val cardGroupConstructor = cardGroup.instructionMatches.single()
    val activityRegister = storeRead.getInstruction<TwoRegisterInstruction>().registerB
    val preferencesRegister = preferences.getInstruction<OneRegisterInstruction>().registerA
    val groupedCards = cardGroupConstructor.getInstruction<FiveRegisterInstruction>().registerD
    cardGroup.method.addInstructions(
        cardGroupConstructor.index,
        """
            invoke-static { v$groupedCards }, $ALL_SUITCASES_CARD->addToGroup([$VIEW)[$VIEW
            move-result-object v$groupedCards
        """,
    )
    routineCard.method.addInstructions(
        routineKey.index,
        "invoke-static { v$activityRegister, v$preferencesRegister }, " +
            "$ALL_SUITCASES_CARD->add($ACTIVITY$SHARED_PREFERENCES)V",
    )

    val listenerType = setListener.methodReference.parameterTypes.single().toString()
    val playToggleSound = RoutineSuitcaseToggleFingerprint.match().instructionMatches.last().methodReference
    mutableClassDefBy(ALL_SUITCASES_CARD).apply {
        interfaces.add(listenerType)
        addOverride(
            classDefBy(listenerType).methods.single().name,
            listOf("Z"),
            "Z",
            AccessFlags.PUBLIC,
            2,
            """
                invoke-virtual { p0, p1 }, $ALL_SUITCASES_CARD->onToggled(Z)Z
                move-result p1
                return p1
            """,
        )
        replaceStub(
            "bindToggle",
            3,
            """
                check-cast p0, $TOGGLE
                invoke-virtual { p0, p1 }, ${descriptor(setOn.methodReference)}
                invoke-virtual { p0, p2 }, ${descriptor(setListener.methodReference)}
                return-void
            """,
        )
        replaceStub(
            "addPressEffect",
            1,
            """
                invoke-static { p0 }, ${descriptor(addPressEffect.methodReference)}
                return-void
            """,
        )
        replaceStub(
            "playToggleSound",
            2,
            """
                check-cast p0, $SETTINGS_ACTIVITY
                invoke-virtual { p0, p1 }, ${descriptor(playToggleSound)}
                return-void
            """,
        )
    }
}

private fun countSettingsCardHeight() {
    val spacing = SettingsSpacingFingerprint.match()
    val returnedHeight = spacing.instructionMatches.last()
    val height = returnedHeight.getInstruction<OneRegisterInstruction>().registerA
    spacing.method.addInstructionsAtControlFlowLabel(
        returnedHeight.index,
        """
            invoke-static { p0, v$height }, $ALL_SUITCASES_CARD->addCardHeight(${VIEW}I)I
            move-result v$height
        """,
    )
}
