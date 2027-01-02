/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cloneapp.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.util.asSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val VIP_EXPIRY_MILLIS = 4102358400000L

private fun MutableMethod.overwriteFieldAfter(index: Int, literal: String) {
    val write = getInstruction<TwoRegisterInstruction>(index)
    val field = getInstruction<ReferenceInstruction>(index).getReference<FieldReference>()!!
    val (constant, store) = if (field.type == "J") "const-wide" to "iput-wide" else "const/4" to "iput-boolean"

    addInstructions(
        index + 1,
        """
            $constant v${write.registerA}, $literal
            $store v${write.registerA}, v${write.registerB}, $field
        """,
    )
}

private fun Document.elementWithId(id: String) =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")

private val removeVipOfferEntriesPatch = patch {
    execute {
        document("res/layout/dialog_accessibility.xml").use { document ->
            val freeVipTool = document.elementWithId("ll_free_vip")
            (freeVipTool.parentNode.parentNode as Element).setAttribute("android:visibility", "gone")
        }

        document("res/layout/activity_main.xml").use { document ->
            val activityCenterButton = document.elementWithId("iv_btn_active")
            (activityCenterButton.parentNode as Element).setAttribute("android:visibility", "gone")

            val freeVipTip = document.elementWithId("fl_action_tip")
            freeVipTip.childNodes.asSequence().filterIsInstance<Element>().toList().forEach {
                freeVipTip.removeChild(it)
            }
        }

        document("res/layout/activity_user.xml").use { document ->
            document.elementWithId("tv_btn_buy").setAttribute("android:visibility", "gone")
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks VIP: multiple copies of each app, batch cloning, bubble mode, custom themes " +
        "and no ads. Removes the 50% off offer and the Free VIP, Renew VIP and Get F-Code entries.",
) {
    compatibleWith(AppCompatibilities.CLONE_APP)

    dependsOn(removeVipOfferEntriesPatch, spoofCertificateHeaderPatch)

    execute {
        val expiry = "0x${VIP_EXPIRY_MILLIS.toString(16)}L"

        UserStateParseFingerprint.match().apply {
            val (vipWrite, _, expiryWrite) = instructionMatches.map { it.index }
            method.overwriteFieldAfter(expiryWrite, expiry)
            method.overwriteFieldAfter(vipWrite, "0x1")
        }

        val engineVipSetter = UserStateRestoreFingerprint.match().run {
            val (_, _, _, vipWrite, setterCall) = instructionMatches
            val expiryWrite = instructionMatches.single { it.filter === expiryPreferenceWrite }
            val setter = setterCall.methodReference

            method.overwriteFieldAfter(expiryWrite.index, expiry)
            method.overwriteFieldAfter(vipWrite.index, "0x1")
            setter
        }

        engineVipStateSetterFingerprint(engineVipSetter).match().apply {
            val (_, vipStore) = instructionMatches
            val vipField = vipStore.fieldReference
            val parameterRegister = method.parameterRegisterNumber(0)
            if (vipStore.getInstruction<OneRegisterInstruction>().registerA != parameterRegister) {
                throw PatchException("$vipField is not set from the VIP parameter of ${method.name}")
            }

            method.addInstruction(0, "const/4 p1, 0x1")

            staticInitializerFingerprint(vipField.definingClass).method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    sput-boolean v0, $vipField
                """,
            )
        }

        FCodeOfferFlagFingerprint.match().apply {
            val (_, offerFlagWrite) = instructionMatches
            method.overwriteFieldAfter(offerFlagWrite.index, "0x0")
        }

        DiscountOfferPopupFingerprint.match().apply {
            val (_, _, _, offerCheck) = instructionMatches
            val register = offerCheck.getInstruction<OneRegisterInstruction>().registerA

            method.addInstruction(offerCheck.index + 1, "const/4 v$register, 0x0")
        }
    }
}
