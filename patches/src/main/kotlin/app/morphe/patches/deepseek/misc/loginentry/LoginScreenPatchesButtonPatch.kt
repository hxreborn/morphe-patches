/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.loginentry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val LOGIN_ENTRY_LISTENER = "Lapp/hxreborn/extension/deepseek/settings/LoginEntryListener;"

private const val ACTIVITY_TYPE = "Landroid/app/Activity;"

private const val LISTENER_BRIDGE_METHOD = "onDestination"

private const val CONSTRUCTOR_PARAMETER_REGISTERS = 2

private const val REQUIRED_FREE_REGISTERS = 2

@Suppress("unused")
val loginScreenPatchesButtonPatch: Patch = patch(
    name = "Open patches from sign-in",
    description = "Adds a Patches button at the top left of the first sign-in screen that opens the patches menu " +
        "before you sign in. The button appears on that screen only.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("loginScreenPatchesButton", loginScreenPatchesButtonPatch)

        val constructor = NavControllerConstructorFingerprint.method
        val controller = NavControllerConstructorFingerprint.classDef

        val activityField = controller.fields.filter { it.type == ACTIVITY_TYPE }.also {
            if (it.size != 1) throw PatchException("Navigation controller has ${it.size} Activity fields, expected 1")
        }.single()

        val addListener = controller.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                classDefByOrNull(method.parameterTypes.single().toString())
                    ?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true
        }.also {
            if (it.size != 1) {
                throw PatchException("Navigation controller has ${it.size} listener add methods, expected 1")
            }
        }.single()
        val listenerType = addListener.parameterTypes.single().toString()
        val listenerInterface = classDefByOrNull(listenerType)!!
        val listenerMethod = listenerInterface.methods.singleOrNull()?.name
            ?: throw PatchException("Destination listener $listenerType does not have exactly one method")

        val stores = constructor.instructions.withIndex().filter { it.value.opcode == Opcode.IPUT_BOOLEAN }
        if (stores.size != 1) {
            throw PatchException("Navigation controller constructor has ${stores.size} boolean stores, expected 1")
        }
        val implementation = checkNotNull(constructor.implementation)
        if (implementation.registerCount - CONSTRUCTOR_PARAMETER_REGISTERS < REQUIRED_FREE_REGISTERS) {
            throw PatchException("Navigation controller constructor has no two free registers")
        }

        mutableClassDefBy(LOGIN_ENTRY_LISTENER).addPatchInterface(
            listenerType,
            listenerMethod,
            ImmutableMethodReference(LOGIN_ENTRY_LISTENER, LISTENER_BRIDGE_METHOD, listOf("Ljava/lang/Object;"), "V"),
        )

        constructor.addInstructions(
            stores.single().index + 1,
            """
                new-instance v0, $LOGIN_ENTRY_LISTENER
                iget-object v1, p0, ${descriptor(activityField)}
                invoke-direct { v0, v1 }, $LOGIN_ENTRY_LISTENER-><init>($ACTIVITY_TYPE)V
                invoke-virtual { p0, v0 }, ${descriptor(addListener)}
            """,
        )
    }
}
