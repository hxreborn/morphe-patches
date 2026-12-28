/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val HOST_TABS_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}navigation/HostTabs;"
private const val NAVIGATION_TABS_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}navigation/NavigationTabs;"
private const val NEW_STATE_REGISTERS = 1
private const val STUB_PARAMETER_REGISTERS = 2

private val TAB_BY_STUB = mapOf(
    "questsTab" to "GOALS",
    "leaguesTab" to "LEAGUES",
    "feedTab" to "FEED",
    "shopTab" to "SHOP",
    "superTab" to "SUBSCRIPTION",
)

@Suppress("unused")
val hideNavigationButtonsPatch: Patch = patch(
    name = "Hide navigation buttons",
    description = "Removes Quests, Leagues, Feed, Shop or Super from the bottom bar. Choose them in the patches menu.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("hideNavigationButtons", hideNavigationButtonsPatch)

        val (_, tabListRead) = TabBarConverterFingerprint.instructionMatches
        replaceHostTabsStubs(tabListRead.fieldReference)

        val tabsState = tabListRead.getInstruction<TwoRegisterInstruction>().registerB
        TabBarConverterFingerprint.method.addInstructions(
            tabListRead.index,
            """
                invoke-static { v$tabsState }, $NAVIGATION_TABS_CLASS->arrange(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$tabsState
                check-cast v$tabsState, ${TabsStateToStringFingerprint.originalClassDef.type}
            """,
        )
    }
}

private fun replaceHostTabsStubs(tabList: FieldReference) {
    val (visibleItemCreation, hiddenItemCreation, stateCreation) = TabsStateBuilderFingerprint.instructionMatches
        .map { it.methodReference }
    val tabsStateClass = classDefBy(stateCreation.definingClass)
    val stateFields = tabsStateClass.methods.single { it.name == "<init>" }.fieldsStoringParameters()
    val backStack = stateFields.first()
    val selectedTab = classDefBy(backStack.type).instanceFields.single { it.type == TAB_ID_CLASS }
    val tabItem = tabItemClass(visibleItemCreation.definingClass, hiddenItemCreation.definingClass)
    val itemTab = tabItem.methods.single { AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == TAB_ID_CLASS }
    val tabIdFields = classDefBy(TAB_ID_CLASS).staticFields

    mutableClassDefBy(HOST_TABS_CLASS).apply {
        TAB_BY_STUB.forEach { (stub, tab) ->
            val tabField = tabIdFields.singleOrNull { it.name == tab } ?: throw PatchException("No $tab in $TAB_ID_CLASS")
            replaceStub(
                stub,
                1,
                """
                    sget-object v0, ${descriptor(tabField)}
                    return-object v0
                """,
            )
        }
        replaceStub(
            "tabItems",
            1,
            """
                check-cast p0, ${tabsStateClass.type}
                iget-object p0, p0, ${descriptor(tabList)}
                return-object p0
            """,
        )
        replaceStub(
            "selectedTab",
            1,
            """
                check-cast p0, ${tabsStateClass.type}
                iget-object p0, p0, ${descriptor(backStack)}
                iget-object p0, p0, ${descriptor(selectedTab)}
                return-object p0
            """,
        )
        replaceStub(
            "isVisible",
            1,
            """
                instance-of p0, p0, ${visibleItemCreation.definingClass}
                return p0
            """,
        )
        replaceStub(
            "tabOf",
            1,
            """
                check-cast p0, ${tabItem.type}
                invoke-virtual { p0 }, ${descriptor(itemTab)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "visibleItem",
            3,
            """
                check-cast p0, $TAB_ID_CLASS
                new-instance v0, ${visibleItemCreation.definingClass}
                invoke-direct { v0, p0, p1 }, ${descriptor(visibleItemCreation)}
                return-object v0
            """,
        )
        replaceStub(
            "hiddenItem",
            2,
            """
                check-cast p0, $TAB_ID_CLASS
                new-instance v0, ${hiddenItemCreation.definingClass}
                invoke-direct { v0, p0 }, ${descriptor(hiddenItemCreation)}
                return-object v0
            """,
        )
        replaceStub(
            "withTabItems",
            NEW_STATE_REGISTERS + stateFields.size + STUB_PARAMETER_REGISTERS,
            """
                check-cast p0, ${tabsStateClass.type}
                new-instance v0, ${tabsStateClass.type}
                ${copiedStateArguments(stateFields, tabList)}
                invoke-direct/range { v0 .. v${stateFields.size} }, ${descriptor(stateCreation)}
                return-object v0
            """,
        )
    }
}

private fun copiedStateArguments(stateFields: List<FieldReference>, tabList: FieldReference): String {
    if (stateFields.count { it.name == tabList.name } != 1) {
        throw PatchException("${descriptor(tabList)} is not set from one constructor parameter")
    }
    return stateFields.mapIndexed { index, field ->
        val argument = "v${NEW_STATE_REGISTERS + index}"
        when {
            field.name == tabList.name -> "move-object $argument, p1"
            field.type == "Z" -> "iget-boolean $argument, p0, ${descriptor(field)}"
            else -> "iget-object $argument, p0, ${descriptor(field)}"
        }
    }.joinToString("\n")
}

private fun tabItemClass(visibleItem: String, hiddenItem: String): ClassDef {
    val (visibleParent, hiddenParent) = listOf(visibleItem, hiddenItem).map { classDefBy(it).superclass }
    if (visibleParent == null || visibleParent != hiddenParent) {
        throw PatchException("$visibleItem extends $visibleParent but $hiddenItem extends $hiddenParent")
    }
    return classDefBy(visibleParent)
}

private fun Method.fieldsStoringParameters(): List<FieldReference> {
    val stores = implementation!!.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_BOOLEAN }
    return parameterTypes.mapIndexed { index, type ->
        val register = parameterRegisterNumber(index)
        val field = stores.firstOrNull { (it as TwoRegisterInstruction).registerA == register }
            ?.getReference<FieldReference>()
        if (field == null || field.definingClass != definingClass || field.type != type.toString()) {
            throw PatchException("Parameter $index of type $type is stored in $field in $definingClass")
        }
        field
    }
}
