/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.quality

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.addOverride
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val VIEW = "Landroid/view/View;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val KEY_EVENT = "Landroid/view/KeyEvent;"
private const val CLICK_LISTENER = "Landroid/view/View\$OnClickListener;"
private const val KEYCODE_DPAD_DOWN = 0x14
private const val KEYCODE_DPAD_CENTER = 0x17

private val tappableButtons = mapOf(
    "getTvQuality" to "QUALITY",
    "getTvSpeed" to "SPEED",
    "getTvAspectRatio" to "ASPECT_RATIO",
)

internal fun enableTouchSelection() {
    val buildOptionRow = OptionRowFingerprint.method
    val panel = OptionRowFingerprint.classDef
    val getSettingType = panel.method("getCurrentSettingType")
    val settingType = getSettingType.returnType
    val currentSettingType = getSettingType.firstFieldRead(Opcode.IGET_OBJECT)
    val switchSettingType = panel.method("switchSettingType")
    val handleKey = panel.method("handleKey")
    val focusLevel = panel.fields.single { it.type.endsWith("\$FocusLevel;") }
    val optionIndex = ConfirmOptionFingerprint.method.firstFieldRead(Opcode.IGET)
    val controlBar = panel.fields.single { it.type.endsWith("/TvPlayerControlBar;") }
    val controlBarClass = classDefBy(controlBar.type)

    panel.interfaces.add(CLICK_LISTENER)
    panel.addOverride(
        "onClick",
        listOf(VIEW),
        "V",
        AccessFlags.PUBLIC,
        6,
        """
            invoke-virtual { p0 }, $VIEW->getParent()Landroid/view/ViewParent;
            move-result-object v0
            check-cast v0, $VIEW
            invoke-virtual { v0 }, $VIEW->requestFocus()Z
            invoke-virtual { p1 }, $VIEW->getTag()Ljava/lang/Object;
            move-result-object v1
            instance-of v2, v1, $settingType
            if-eqz v2, :option
            check-cast v1, $settingType
            new-instance v2, $KEY_EVENT
            const/4 v3, 0x0
            const/16 p1, $KEYCODE_DPAD_DOWN
            invoke-direct { v2, v3, p1 }, $KEY_EVENT-><init>(II)V
            invoke-virtual { v0, v2 }, $VIEW->dispatchKeyEvent($KEY_EVENT)Z
            const/4 v2, 0x0
            iput-object v2, p0, ${descriptor(currentSettingType)}
            invoke-virtual { p0, v1 }, ${descriptor(switchSettingType)}
            return-void
            :option
            invoke-virtual { p1 }, $VIEW->getParent()Landroid/view/ViewParent;
            move-result-object v0
            check-cast v0, $VIEW_GROUP
            invoke-virtual { v0, p1 }, $VIEW_GROUP->indexOfChild($VIEW)I
            move-result v1
            iput v1, p0, ${descriptor(optionIndex)}
            sget-object v0, ${focusLevel.type}->OPTIONS:${focusLevel.type}
            iput-object v0, p0, ${descriptor(focusLevel)}
            const/16 v0, $KEYCODE_DPAD_CENTER
            const/4 v1, 0x0
            invoke-virtual { p0, v0, v1 }, ${descriptor(handleKey)}
            return-void
        """,
    )

    val listenToOption = panel.addMethod(
        "hxListenToOption",
        listOf(VIEW),
        "V",
        AccessFlags.PUBLIC.value,
        3,
        """
            invoke-virtual { p1, p0 }, $VIEW->setOnClickListener($CLICK_LISTENER)V
            const/4 v0, 0x0
            invoke-virtual { p1, v0 }, $VIEW->setFocusableInTouchMode(Z)V
            return-void
        """,
    )
    val listenToButtons = panel.addMethod(
        "hxListenToButtons",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        4,
        tappableButtons.entries.joinToString("", postfix = "return-void") { (getter, type) ->
            """
                iget-object v0, p0, ${descriptor(controlBar)}
                invoke-virtual { v0 }, ${descriptor(controlBarClass.methods.single { it.name == getter })}
                move-result-object v1
                sget-object v2, $settingType->$type:$settingType
                invoke-virtual { v1, v2 }, $VIEW->setTag(Ljava/lang/Object;)V
                invoke-virtual { p0, v1 }, ${descriptor(listenToOption)}
            """
        },
    )

    panel.methods.single { it.name == "setAvailableSettingTypes" }
        .addInstruction(0, "invoke-virtual { p0 }, ${descriptor(listenToButtons)}")

    val addRow = OptionRowFingerprint.instructionMatches.last().index
    val row = buildOptionRow.getInstruction(addRow).argumentRegister(1)
    val panelRegister = buildOptionRow.getInstruction<TwoRegisterInstruction>(addRow - 1).registerB
    buildOptionRow.addInstruction(addRow, "invoke-virtual { v$panelRegister, v$row }, ${descriptor(listenToOption)}")
}

private fun ClassDef.method(name: String): Method = methods.single { it.name == name }

private fun Method.firstFieldRead(opcode: Opcode): FieldReference = implementation!!.instructions
    .first { it.opcode == opcode && it.getReference<FieldReference>()?.definingClass == definingClass }
    .getReference<FieldReference>()!!
