/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.all.misc.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.extension.sharedVersionCodeExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/shared/versioncode/OriginalVersionCode;"

private var originalVersionCode: Int = 0

private val disablePlayStoreUpdatesResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            originalVersionCode = manifest.root.attribute("android:versionCode")!!.toInt()
        }
    }

    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

@Suppress("unused")
val disablePlayStoreUpdatesPatch = patch(
    name = "Disable Play Store updates",
    description = "Stops the Play Store from updating the app. Ported from Morphe Patches.",
    default = false
) {
    dependsOn(disablePlayStoreUpdatesResourcePatch, sharedVersionCodeExtensionPatch)

    finalize {
        Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = "originalVersionCode"
        ).method.returnEarly(originalVersionCode)

        val extensionClassPrefix = EXTENSION_CLASS.removeSuffix(";")

        Fingerprint(
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.IGET,
                    smali = "Landroid/content/pm/PackageInfo;->versionCode:I"
                )
            ),
            custom = { _, classDef ->
                !classDef.type.startsWith(extensionClassPrefix)
            }
        ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val instruction = this.getInstruction<TwoRegisterInstruction>(index)
            val moveResultRegister = instruction.registerA
            val packageInfoRegister = instruction.registerB

            addInstruction(index + 1, "move-result v$moveResultRegister")
            replaceInstruction(
                index,
                "invoke-static { v$packageInfoRegister }, " +
                    "$EXTENSION_CLASS->getVersionCode(Landroid/content/pm/PackageInfo;)I"
            )
        }

        Fingerprint(
            filters = listOf(
                methodCall(
                    opcode = Opcode.INVOKE_VIRTUAL,
                    smali = "Landroid/content/pm/PackageInfo;->getLongVersionCode()J"
                )
            ),
            custom = { _, classDef ->
                !classDef.type.startsWith(extensionClassPrefix)
            }
        ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            if (getInstruction(index + 1).opcode != Opcode.MOVE_RESULT_WIDE) {
                return@matchAllMethodIndicesForEach
            }
            val register = getInstruction<FiveRegisterInstruction>(index).registerC

            replaceInstruction(
                index,
                "invoke-static { v$register }, " +
                    "$EXTENSION_CLASS->getVersionCodeLong(Landroid/content/pm/PackageInfo;)J"
            )
        }
    }
}
