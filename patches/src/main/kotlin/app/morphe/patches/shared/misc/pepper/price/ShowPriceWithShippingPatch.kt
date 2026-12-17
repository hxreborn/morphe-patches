/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.price

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.addStaticMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val SHIPPING_TOTAL = "Lapp/hxreborn/extension/pepper/price/ShippingTotal;"
private const val STRING = "Ljava/lang/String;"
private const val DOUBLE = "Ljava/lang/Double;"
private const val BOOLEAN = "Ljava/lang/Boolean;"

private val threadRepresentations = listOf("ThreadApiRepresentation", "ThreadFullApiRepresentation")

private val showPriceWithShippingExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/pepper-shipping-total.mpe")
}

@Suppress("unused")
val showPriceWithShippingPatch: Patch = patch(
    name = "Show price with shipping",
    description = "Adds the total with shipping next to a deal's shipping cost.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, showPriceWithShippingExtensionPatch)

    execute {
        threadRepresentations.forEach { name ->
            val representation = "$API_PACKAGE/$name;"
            val mapper = ThreadMapperFingerprint(name)
            val shippingWithTotal = mutableClassDefBy(mapper.method.definingClass).addStaticMethod(
                name = "hxShippingWithTotal",
                parameters = listOf(representation),
                returnType = STRING,
                registers = 6,
                smali = """
                    invoke-virtual { p0 }, $representation->$SHIPPING_COSTS_DISPLAY()$STRING
                    move-result-object v0
                    invoke-virtual { p0 }, $representation->getPrice()$DOUBLE
                    move-result-object v1
                    invoke-virtual { p0 }, $representation->getShippingCosts()$DOUBLE
                    move-result-object v2
                    invoke-virtual { p0 }, $representation->getAreShippingCostsFree()$BOOLEAN
                    move-result-object v3
                    invoke-virtual { p0 }, $representation->getPriceDisplay()$STRING
                    move-result-object v4
                    invoke-static/range { v0 .. v4 }, $SHIPPING_TOTAL->withTotal($STRING$DOUBLE$DOUBLE$BOOLEAN$STRING)$STRING
                    move-result-object v0
                    return-object v0
                """,
            )
            mapper.instructionMatches.forEach { match ->
                val register = when (val call = mapper.method.getInstruction(match.index)) {
                    is RegisterRangeInstruction -> call.startRegister
                    is FiveRegisterInstruction -> call.registerC
                    else -> error("Unexpected shipping getter call in ${mapper.method}")
                }
                mapper.method.replaceInstruction(
                    match.index,
                    "invoke-static/range { v$register .. v$register }, $shippingWithTotal",
                )
            }
        }

        markPatchApplied("showPriceWithShipping", showPriceWithShippingPatch)
    }
}
