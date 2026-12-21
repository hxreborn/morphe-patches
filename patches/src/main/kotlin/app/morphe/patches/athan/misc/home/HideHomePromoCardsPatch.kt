/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.misc.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.athan.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val HIDDEN_CATEGORIES = listOf(
    "SponsoredHomeCard",
    "RemoveAdsBanner",
    "CalendarSyncCard",
    "ManageNotificationsCard",
)

private fun MutableMethod.categoryFields(): Map<String, String> {
    var name: String? = null
    val fields = mutableMapOf<String, String>()
    instructions.forEach { instruction ->
        when (instruction.opcode) {
            Opcode.CONST_STRING -> name = instruction.getReference<StringReference>()!!.string
            Opcode.SPUT_OBJECT -> instruction.getReference<FieldReference>()!!.takeIf { it.type == HOME_ITEMS_CATEGORY }
                ?.let { field -> name?.let { fields[it] = field.name } }
            else -> Unit
        }
    }
    return fields
}

private fun MutableMethod.ordinalsOfCategories(fieldNames: Set<String>): List<Int> {
    val registerFields = mutableMapOf<Int, String>()
    var ordinal = 0
    val ordinals = mutableListOf<Int>()
    instructions.forEach { instruction ->
        if (instruction.opcode == Opcode.SGET_OBJECT) {
            val field = instruction.getReference<FieldReference>()!!
            if (field.definingClass == HOME_ITEMS_CATEGORY) {
                registerFields[(instruction as OneRegisterInstruction).registerA] = field.name
            }
        }
        if (instruction.opcode != Opcode.INVOKE_DIRECT) return@forEach
        val constructor = instruction.getReference<MethodReference>()!!
        if (constructor.definingClass == HOME_ITEMS_ORDER && constructor.name == "<init>") {
            if (registerFields[(instruction as FiveRegisterInstruction).registerG] in fieldNames) {
                ordinals += ordinal
            }
            ordinal++
        }
    }
    return ordinals
}

@Suppress("unused")
val hideHomePromoCardsPatch = patch(
    name = "Hide home promo cards",
    description = "Hides the sponsored card, the Remove ads banner, and the Google Calendar and notification " +
        "settings prompts on the home screen.",
) {
    compatibleWith(AppCompatibilities.ATHAN)

    dependsOn(spoofSignaturePatch)

    execute {
        val match = HomeItemsOrderEntriesFingerprint.match()
        val method = match.method
        val (_, createEntries) = match.instructionMatches
        val values = method.getInstruction<FiveRegisterInstruction>(createEntries.index).registerC
        val categoryFields = HomeItemsCategoryInitFingerprint.method.categoryFields()
        val hiddenFields = HIDDEN_CATEGORIES.map {
            categoryFields[it] ?: throw PatchException("Home category $it not found in $HOME_ITEMS_CATEGORY")
        }.toSet()
        val hiddenOrdinals = method.ordinalsOfCategories(hiddenFields)
        if (hiddenOrdinals.size < hiddenFields.size) {
            throw PatchException(
                "Expected at least ${hiddenFields.size} home entries to hide, found ${hiddenOrdinals.size}",
            )
        }
        val removals = hiddenOrdinals.joinToString("\n") { ordinal ->
            """
                const/16 t1, $ordinal
                aget-object t1, v$values, t1
                invoke-virtual { t0, t1 }, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z
            """.trimIndent()
        }
        method.addInstructions(
            createEntries.index,
            """
                new-instance t0, Ljava/util/ArrayList;
                invoke-static { v$values }, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
                move-result-object t1
                invoke-direct { t0, t1 }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                $removals
                const/4 t1, 0x0
                new-array t1, t1, [$HOME_ITEMS_ORDER
                invoke-virtual { t0, t1 }, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
                move-result-object v$values
                check-cast v$values, [$HOME_ITEMS_ORDER
            """.trimIndent(),
        )
    }
}
