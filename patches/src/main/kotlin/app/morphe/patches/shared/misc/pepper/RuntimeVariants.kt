/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.shared.misc.pepper.privacy.PepperApplicationOnCreateFingerprint
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

internal fun initializeAtLaunch(extensionClass: String) =
    PepperApplicationOnCreateFingerprint.method.addInstructions(
        0,
        "invoke-static { p0 }, $extensionClass->initialize(Landroid/app/Application;)V",
    )

internal fun copyResourceVariant(type: ResourceType, stock: String, variant: String) =
    resourceFile("res/${type.value}/$stock.xml")
        .copyTo(resourceFile("res/${type.value}/$variant.xml", false), overwrite = true)

internal fun registerResourceVariants(variants: Map<ResourceType, Map<String, String>>): Map<Int, Int> {
    val definedIds = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
        variants.forEach { (type, names) -> names.values.forEach { publicIds.createPublicId(type.value, it) } }
        publicIds.getDefinedIds()
    }
    return variants.flatMap { (type, names) ->
        names.map { (stock, variant) -> resourceId(type, stock).toInt() to definedIds.getValue(type.value to variant) }
    }.toMap()
}

internal fun fillVariantStub(extensionClass: String, stub: String, variants: Map<Int, Int>) {
    val cases = variants.toSortedMap().entries.withIndex()
    mutableClassDefBy(extensionClass).replaceStub(
        stub,
        1,
        """
            sparse-switch p0, :variants
            return p0
            ${cases.joinToString("\n") { (case, entry) -> ":case$case\nconst p0, ${entry.value}\nreturn p0" }}
            :variants
            .sparse-switch
                ${cases.joinToString("\n") { (case, entry) -> "${entry.key} -> :case$case" }}
            .end sparse-switch
        """,
    )
}

internal fun redirectResourceLiterals(literals: Map<ResourceType, Collection<String>>, redirect: String) {
    val names = literals.flatMap { (type, names) -> names.map { type to it } }
    val unmatched = names.associateBy { (type, name) -> resourceId(type, name) }.toMutableMap()
    val filter = anyInstruction(*names.map { (type, name) -> resourceLiteral(type, name) }.toTypedArray())
    filter.matchAllMethodIndicesForEach { index ->
        unmatched.remove(getInstruction<WideLiteralInstruction>(index).wideLiteral)
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        addInstructions(
            index + 1,
            """
                invoke-static { v$register }, $redirect
                move-result v$register
            """,
        )
    }
    if (unmatched.isNotEmpty()) {
        val missing = unmatched.values.joinToString { (type, name) -> "${type.value}/$name" }
        throw PatchException("No code loads $missing")
    }
}
