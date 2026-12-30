/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger
import app.morphe.patches.shared.misc.extension.duolingoSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.morpheLibraryCoreExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedActivityCallbacksAdapterExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch

internal const val DUOLINGO_EXTENSION_PACKAGE = "Lapp/hxreborn/extension/duolingo/"
internal const val PATCH_SETTINGS_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}PatchSettings;"
private const val APPLIED_PATCHES_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}settings/AppliedPatches;"
private const val PATCH_CONTEXT_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}settings/PatchContext;"
private const val PATCHES_MENU_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}settings/PatchesMenu;"
private const val SETTINGS_STYLE_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}settings/SettingsStyle;"
private const val APPLICATION_CLASS = "Lcom/duolingo/core/DuoApp;"
private const val PATCHES_ROW_TAG = "hxrebornPatchesRowItem"
private const val PATCHES_SECTION_METHOD = "hxrebornPatchesSection"
private const val SECTION_TITLE = "Patches"
private const val COMPOSER_FROM_END = 2
private const val SECTION_PARAMETER_REGISTERS = 1
private const val ROW_TITLE_SLOT = 0
private const val ROW_POSITION_SLOT = 1
private const val FUNCTION_TYPE = "Lkotlin/jvm/functions/Function0;"

internal val ICON_RESOURCES = listOf(
    "premium", "after_lesson", "streak", "speaking", "progress", "puzzle", "screenshot", "keyboard", "voice", "rampup",
    "dynamic_icon", "update", "debug", "theme", "tracking",
    "navigation", "quests", "leagues", "feed", "shop", "super",
).map { "hx_duolingo_ic_$it" }

private val logger = Logger.getLogger("app.morphe.patches.duolingo.misc.settings")

internal fun markPatchApplied(
    key: String,
    patch: Patch,
) = addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch)

private fun resource(path: String) = DuolingoBundleResources::class.java.getResourceAsStream(path)
    ?: throw PatchException("Missing patch resource $path")

private fun attachPatchContext() =
    mutableClassDefBy(APPLICATION_CLASS).methods
        .single { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        .addInstruction(0, "invoke-static { p0 }, $PATCH_CONTEXT_CLASS->attach(Landroid/app/Application;)V")

private fun MutableMethod.lastInstructionWriting(callIndex: Int, register: Int) =
    (callIndex - 1 downTo 0).map { getInstruction<Instruction>(it) }.firstOrNull {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register
    } ?: throw PatchException("No write to v$register before the call at $callIndex in $name")

private fun MutableMethod.lazyStaticField(callIndex: Int, register: Int): FieldReference {
    fun lastFieldBeforeCall(filter: Instruction.() -> Boolean) =
        getInstruction(indexOfFirstInstructionReversedOrThrow(callIndex - 1, filter)).getReference<FieldReference>()!!

    val loadedField = lastFieldBeforeCall {
        opcode == Opcode.SGET_OBJECT && (this as OneRegisterInstruction).registerA == register
    }
    val storedField = lastFieldBeforeCall { opcode == Opcode.SPUT_OBJECT }
    if (loadedField != storedField) {
        throw PatchException("v$register loads $loadedField but the last stored static is $storedField in $name")
    }
    return loadedField
}

private fun MutableMethod.argumentWrittenBefore(callIndex: Int, register: Int): String {
    val write = lastInstructionWriting(callIndex, register)
    return when {
        write is NarrowLiteralInstruction -> "const v%d, ${write.narrowLiteral}"
        write.opcode == Opcode.SGET_OBJECT ->
            "sget-object v%d, ${descriptor((write as ReferenceInstruction).reference as FieldReference)}"
        write.opcode == Opcode.MOVE_OBJECT ->
            "sget-object v%d, ${descriptor(lazyStaticField(callIndex, (write as TwoRegisterInstruction).registerB))}"
        else -> throw PatchException("Unsupported argument write ${write.opcode} to v$register in $name")
    }
}

private fun MutableMethod.replayCallSmali(callIndex: Int, replaced: Map<Int, String>): String {
    val call = getInstruction<RegisterRangeInstruction>(callIndex)
    val target = call.getReference<MethodReference>()!!
    val arguments = target.parameterTypes.indices.joinToString("\n") { slot ->
        replaced[slot] ?: argumentWrittenBefore(callIndex, call.startRegister + slot).format(slot)
    }
    return "$arguments\ninvoke-static/range { v0 .. v${target.parameterTypes.lastIndex} }, ${descriptor(target)}"
}

private fun addPatchesSettingsSection() {
    val support = SupportSectionFingerprint
    val (header, _, row) = support.instructionMatches.map { it.index }
    val rowTarget = support.method.getInstruction<RegisterRangeInstruction>(row).getReference<MethodReference>()!!
    val rowParameters = rowTarget.parameterTypes.map(CharSequence::toString)
    val composerSlot = rowParameters.lastIndex - COMPOSER_FROM_END
    val composerMoveTemplate = "move-object/from16 v%d, p0"
    val headerTarget = support.method.getInstruction<RegisterRangeInstruction>(header).getReference<MethodReference>()!!
    val headerParameters = headerTarget.parameterTypes.map(CharSequence::toString)
    val headerTitleSlot = headerParameters.indexOf(STRING_TYPE)
    val headerComposerSlot = headerParameters.indexOf(rowParameters[composerSlot])
    if (headerComposerSlot < 0) {
        throw PatchException("No ${rowParameters[composerSlot]} parameter in the settings header call $headerTarget")
    }

    val headerCall = support.method.replayCallSmali(
        header,
        mapOf(
            headerTitleSlot to "const-string v$headerTitleSlot, \"$SECTION_TITLE\"",
            headerComposerSlot to composerMoveTemplate.format(headerComposerSlot),
        ),
    )
    val onClick = rowParameters.indexOf(FUNCTION_TYPE)
    val tag = rowParameters.lastIndexOf(STRING_TYPE)
    val rowCall = support.method.replayCallSmali(
        row,
        mapOf(
            ROW_TITLE_SLOT to "sget-object v$ROW_TITLE_SLOT, $PATCHES_MENU_CLASS->SETTINGS_ROW_TITLE:$STRING_TYPE",
            ROW_POSITION_SLOT to
                "sget-object v$ROW_POSITION_SLOT, $GROUPED_LIST_ITEM_POSITION_CLASS->NONE:$GROUPED_LIST_ITEM_POSITION_CLASS",
            tag to "const-string v$tag, \"$PATCHES_ROW_TAG\"",
            onClick to """
                new-instance v$onClick, $PATCHES_MENU_CLASS
                invoke-direct { v$onClick }, $PATCHES_MENU_CLASS-><init>()V
            """.trimIndent(),
            composerSlot to composerMoveTemplate.format(composerSlot),
        ),
    )

    val section = support.classDef.addMethod(
        PATCHES_SECTION_METHOD,
        listOf(rowParameters[composerSlot]),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        rowParameters.size + SECTION_PARAMETER_REGISTERS,
        """
            $headerCall
            $rowCall
            return-void
        """,
    )

    Fingerprint(
        filters = listOf(
            methodCall(
                definingClass = support.classDef.type,
                name = support.method.name,
                parameters = support.method.parameterTypes.map(CharSequence::toString),
            ),
        ),
    ).matchAll().forEach { caller ->
        val callIndex = caller.instructionMatches.single().index
        val composerRegister = caller.method.getInstruction<FiveRegisterInstruction>(callIndex).registerE
        caller.method.addInstruction(
            callIndex + 1,
            "invoke-static { v$composerRegister }, ${descriptor(section)}",
        )
    }
}

internal val patchesSettingsPatch = patch {
    dependsOn(
        duolingoSettingsExtensionPatch,
        morpheLibraryCoreExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch,
        sharedPatchesAboutExtensionPatch,
        addResourcesPatch,
    )
    dependsOn(
        patch {
            execute {
                ICON_RESOURCES.forEach { name ->
                    resource("/duolingo/drawable/$name.xml").use { icon ->
                        resourceFile("res/drawable/$name.xml").outputStream().use(icon::copyTo)
                    }
                }
            }
        },
    )
    execute {
        attachPatchContext()
        addAppResources("duolingo")
        addAboutRow(AppCompatibilities.DUOLINGO)
        try {
            replaceSettingsStyleStubs()
            addPatchesSettingsSection()
        } catch (ex: PatchException) {
            logger.warning("Skipped the hxreborn patches section: ${ex.message}")
        }
    }
}

private fun replaceSettingsStyleStubs() {
    with(mutableClassDefBy(SETTINGS_STYLE_CLASS)) {
        replaceResourceIdStubs(
            ResourceType.COLOR,
            mapOf(
                "snowColor" to "juicySnow",
                "polarColor" to "juicyPolar",
                "swanColor" to "juicySwan",
                "eelColor" to "juicyEel",
                "wolfColor" to "juicyWolf",
                "macawColor" to "juicyMacaw",
                "whaleColor" to "juicyWhale",
            ),
        )
        replaceResourceIdStubs(
            ResourceType.FONT,
            mapOf("boldFont" to "duolingosans_bold", "regularFont" to "duolingosans_regular"),
        )
        replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("backIconDrawable" to "ic_arrow_back_black_24dp"))
    }
}

private object DuolingoBundleResources
