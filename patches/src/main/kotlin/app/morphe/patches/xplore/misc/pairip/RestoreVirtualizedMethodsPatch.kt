/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.pairip

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.replaceVirtualizedMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val restoreVirtualizedMethodsPatch = patch {
    compatibleWith(AppCompatibilities.XPLORE)
    dependsOn(removePairipVirtualizationPatch)

    execute {
        NamedTaskFingerprint.match().classDef.apply {
            val nameField = fields.single()
            val resultMethod = methods.single { it.name == "onPostExecute" }.instructions
                .mapNotNull { it.getReference<MethodReference>() }
                .single { it.definingClass == type }
            val workMethod = methods.single {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" &&
                    it.parameterTypes.isEmpty() && it.name != resultMethod.name
            }

            replaceVirtualizedMethod(
                "doInBackground",
                4,
                """
                    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;
                    move-result-object v0
                    iget-object v1, p0, $type->${nameField.name}:Ljava/lang/String;
                    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V
                    invoke-virtual {p0}, $type->${workMethod.name}()V
                    const-string v1, "---"
                    invoke-virtual {v0, v1}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }
    }
}
