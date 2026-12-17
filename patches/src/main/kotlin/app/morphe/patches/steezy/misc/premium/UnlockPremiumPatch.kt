/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.steezy.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.steezyUnlockPremiumExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/steezy/premium/PremiumInterceptor;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all classes and programs. Requires a STEEZY account.",
) {
    dependsOn(steezyUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.STEEZY)
    execute {
        val (createBuilder) = CachedClientBuilderFingerprint.match().instructionMatches
        val clientBuilder = createBuilder.getMethodCalled()

        val returnIndex = clientBuilder.indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
        val builderRegister = clientBuilder.getInstruction<OneRegisterInstruction>(returnIndex).registerA

        clientBuilder.addInstructions(
            returnIndex,
            """
                invoke-static { v$builderRegister }, $EXTENSION_CLASS->install(Lokhttp3/OkHttpClient${'$'}Builder;)Lokhttp3/OkHttpClient${'$'}Builder;
                move-result-object v$builderRegister
            """,
        )
    }
}
