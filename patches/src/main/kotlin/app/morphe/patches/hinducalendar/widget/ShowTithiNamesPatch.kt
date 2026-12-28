/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hinducalendar.widget

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.hinducalendar.misc.pairip.restoreReminderReceiversPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.hinduCalendarTithiNamesExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.util.cloneMutable
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TITHI_NAMES_CLASS = "Lapp/hxreborn/extension/hinducalendar/widget/TithiNames;"
private const val REMOTE_VIEWS = "Landroid/widget/RemoteViews;"

@Suppress("unused")
val showTithiNamesPatch = patch(
    name = "Show tithi names in month widget",
    description = "Shows the name of each tithi in the month widget instead of its number. " +
        "Keeps the number when the widget is too narrow for the names.",
    default = false,
) {
    compatibleWith(AppCompatibilities.HINDU_CALENDAR)

    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreReminderReceiversPatch,
        hinduCalendarTithiNamesExtensionPatch,
    )

    execute {
        val cells = FillMonthFingerprint.classDef
        val namesField = cells.addPublicField("tithiNames", TITHI_NAMES_CLASS)

        createNames(cells, namesField)
        collectNames(cells, namesField)
        showNames(cells, namesField)
        removeTextMargin()
    }
}

private fun createNames(cells: MutableClass, namesField: String) =
    MonthWidgetServiceFingerprint.classDef.wrapMethod(MonthWidgetServiceFingerprint.method.name, 5) { stockMethod ->
        """
            invoke-virtual { p0, p1 }, $stockMethod
            move-result-object v0
            move-object v1, v0
            check-cast v1, ${cells.type}
            new-instance v2, $TITHI_NAMES_CLASS
            invoke-direct { v2, p0, p1 }, $TITHI_NAMES_CLASS-><init>(Landroid/content/Context;Landroid/content/Intent;)V
            iput-object v2, v1, $namesField
            return-object v0
        """
    }

private fun collectNames(cells: MutableClass, namesField: String) {
    val (tithi, lunarDate, spansNextTithi) = TithiNumberFingerprint.instructionMatches
    val tithiName = descriptor(TithiNameFingerprint.method)
    val language = TithiNameFingerprint.method.parameterTypes.last()
    val panchang = tithi.fieldReference.definingClass

    val addDay = cells.addStaticMethod(
        "hxAddDay",
        listOf(cells.type, panchang, language.toString(), STRING),
        "V",
        7,
        """
            iget v0, p1, ${tithi.fieldReference}
            invoke-static { v0, p2 }, $tithiName
            move-result-object v1
            invoke-virtual { p1 }, ${lunarDate.methodReference}
            move-result-object v2
            iget-boolean v2, v2, ${spansNextTithi.fieldReference}
            if-eqz v2, :one_tithi
            rem-int/lit8 v0, v0, $HIGHEST_TITHI
            add-int/lit8 v0, v0, 0x1
            invoke-static { v0, p2 }, $tithiName
            move-result-object v2
            goto :add
            :one_tithi
            const/4 v2, 0x0
            :add
            iget-object v0, p0, $namesField
            invoke-virtual { v0, v1, v2, p3 }, $TITHI_NAMES_CLASS->add($STRING$STRING$STRING)V
            return-void
        """,
    )

    FillMonthFingerprint.match().apply {
        val (fewestCells, _, monthName, monthNameResult) = instructionMatches
        val (panchangRegister, _, languageRegister) = monthName.instruction.argumentRegisters()
        val monthRegister = monthNameResult.getInstruction<OneRegisterInstruction>().registerA

        method.addInstructions(
            monthNameResult.index + 1,
            """
                move-object/from16 t0, p0
                move-object/from16 t1, v$monthRegister
                invoke-static { t0, v$panchangRegister, v$languageRegister, t1 }, $addDay
            """,
        )
        method.addInstructions(
            fewestCells.index,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, $namesField
                invoke-virtual { t0 }, $TITHI_NAMES_CLASS->clear()V
            """,
        )
    }
}

private fun showNames(cells: MutableClass, namesField: String) = cells.wrapMethod("getViewAt", 6) { stockMethod ->
    """
        invoke-virtual { p0, p1 }, $stockMethod
        move-result-object v0
        if-eqz v0, :no_cell
        iget-object v1, p0, $namesField
        const v2, ${resourceId(ResourceType.ID, "tithi_text")}
        const v3, ${resourceId(ResourceType.ID, "moon")}
        invoke-virtual { v1, v0, p1, v2, v3 }, $TITHI_NAMES_CLASS->show(${REMOTE_VIEWS}III)V
        :no_cell
        return-object v0
    """
}

private fun MutableClass.wrapMethod(name: String, registers: Int, smali: (stockMethod: String) -> String) {
    val original = methods.single { it.name == name }
    val stockMethod = original.cloneMutable(name = "hxStock${name.replaceFirstChar(Char::uppercaseChar)}")
    methods.add(stockMethod)
    replaceMethod(original, registers, smali(descriptor(stockMethod)))
}

private fun removeTextMargin() = document("res/layout/month_cell_widget.xml").use { layout ->
    layout.getElementsByTagName("TextView")
        .findElementByAttributeValueOrThrow("android:id", "@id/tithi_text")
        .setAttribute("android:layout_marginStart", "0dp")
}
