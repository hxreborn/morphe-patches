/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.typingbanner

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.toInstructions
import app.morphe.patches.fixtureDex
import app.morphe.patches.runFixture
import app.morphe.patches.viber.misc.premium.TypingPrivacyExperimentFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals

private const val CONTROLLER_CLASS = "Lfixture/TypingPrivacy;"
private const val PREFERENCE_CLASS = "Lfixture/Preference;"

internal class RemoveTypingPrivacyBannerPatchTest {
    @Test
    fun `marks the banner dismissed without changing the typing check`() {
        var checkBefore = emptyList<String>()
        var checkAfter = emptyList<String>()
        var bannerCalls = emptyList<String>()
        val removeFixtureBanner = patch(name = "Remove fixture banner") {
            execute {
                val typingCheck = TypingPrivacyExperimentFingerprint.method
                checkBefore = typingCheck.instructions.map(::describe)

                dismissTypingPrivacyBanner()

                checkAfter = typingCheck.instructions.map(::describe)
                bannerCalls = typingPrivacyBannerFingerprint(typingCheck).method.instructions
                    .mapNotNull { it.getReference<MethodReference>()?.name }
            }
        }

        runFixture(removeFixtureBanner, fixtureDex(CONTROLLER_CLASS, listOf(constructor, typingCheck, onTextChanged), fields))

        assertEquals(checkBefore, checkAfter)
        assertEquals(
            listOf("typingAvailable", "get", "booleanValue", "typingPrivacyBannerDismissed", "typingAvailable", "showBanner"),
            bannerCalls,
        )
    }

    private fun describe(instruction: Instruction) =
        "${instruction.opcode} ${instruction.getReference<MethodReference>()?.name.orEmpty()}"

    private val fields = listOf("dismissed", "enabled").map {
        ImmutableField(CONTROLLER_CLASS, it, PREFERENCE_CLASS, AccessFlags.PUBLIC.value, null, null, null)
    }

    private val constructor = method(
        "<init>", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
        """
            invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
            const-string v0, "viber_plus_hide_is_typing_ftue_dismissed"
            return-void
        """,
    )

    private val typingCheck = method(
        "typingAvailable", emptyList(), "Z", AccessFlags.PUBLIC.value,
        """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
            return v0
        """,
    )

    private val onTextChanged = method(
        "onTextChanged", listOf("Ljava/lang/CharSequence;", "I", "I", "I"), "V", AccessFlags.PUBLIC.value,
        """
            invoke-virtual { p0 }, $CONTROLLER_CLASS->typingAvailable()Z
            move-result v0
            if-nez v0, :read_dismissed
            goto :hidden
            :read_dismissed
            iget-object v0, p0, $CONTROLLER_CLASS->dismissed:$PREFERENCE_CLASS
            invoke-virtual { v0 }, $PREFERENCE_CLASS->get()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Ljava/lang/Boolean;
            invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
            if-nez v0, :hidden
            invoke-virtual { p0 }, $CONTROLLER_CLASS->typingAvailable()Z
            move-result v0
            invoke-static { v0 }, $CONTROLLER_CLASS->showBanner(Z)V
            :hidden
            return-void
        """,
    )

    private fun method(name: String, parameters: List<String>, returnType: String, flags: Int, smali: String): ImmutableMethod {
        val registers = parameters.size + 2
        val body = smali.trimIndent().replace(Regex("\\bp0\\b"), "v1")
        return ImmutableMethod(
            CONTROLLER_CLASS, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType, flags, null, null,
            ImmutableMethodImplementation(registers, body.toInstructions(), null, null),
        )
    }
}
