/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.whale

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekWhaleExtensionPatch
import app.morphe.patches.shared.misc.proton.literalWrittenTo
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val WHALE_MOTION_CLASS = "Lapp/hxreborn/extension/deepseek/whale/WhaleMotion;"

private const val WHALE_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/whale/WhaleRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val SPIN_METHOD = "hxWhaleSpin"

private const val SPIN_TRANSITION_LABEL = "hxWhaleSpin"

private const val SPIN_DEGREES_LABEL = "hxWhaleSpinDegrees"

private const val SPIN_GROUP_KEY = "0x68776c31"

private const val STILL_GROUP_KEY = "0x68776c32"

private const val FULL_TURN_DEGREES = "0x43b40000"

private const val SPIN_REGISTERS = 12

private const val LOGO_COMPOSER_PARAMETER = 2

private const val LOGO_MODIFIER_PARAMETER = 3

private const val ICON_MODIFIER_ARGUMENT = 2

private const val ICON_COMPOSER_ARGUMENT = 5

private const val ANIMATE_COMPOSER_ARGUMENT = 5

private const val ANIMATE_CHANGED_ARGUMENT = 6

private const val ANIMATE_DEFAULT_ARGUMENT = 7

private const val REMEMBER_CHANGED_ARGUMENT = 2

private const val TWEEN_DELAY_ARGUMENT = 1

private const val TWEEN_MASK_ARGUMENT = 3

private const val REPEAT_MODE_ARGUMENT = 1

private const val REPEAT_OFFSET_ARGUMENT = 2

private const val REPEAT_MASK_ARGUMENT = 4

private const val LOGO_HOOK_REGISTER_LIMIT = 15

private fun FiveRegisterInstruction.argument(index: Int) = when (index) {
    0 -> registerC
    1 -> registerD
    2 -> registerE
    3 -> registerF
    4 -> registerG
    else -> throw PatchException("A call has no argument register $index")
}

private fun invokeKind(opcode: Opcode) = opcode.name.lowercase().replace('_', '-')

@Suppress("unused")
val spinHomeWhaleLogoPatch: Patch = patch(
    name = "Spinning home whale logo",
    description = "Rotates the whale logo on the empty chat home at the speed you choose. " +
        "Leaves the lying whale and model icons still.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DEEPSEEK)
    dependsOn(deepseekWhaleExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("spinHomeWhale", spinHomeWhaleLogoPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addWhaleRows", WHALE_ROWS_CLASS)

        val spinner = LoadingSpinnerFingerprint.match()
        val spinnerMatches = spinner.instructionMatches
        val (_, remember, easing, tween, repeat) = spinnerMatches
        val (_, animate, stateField, getValue, _) = spinnerMatches.drop(5)
        val rotate = spinnerMatches.last()
        val spinnerMethod = spinner.method

        val logo = ChatWelcomeLogoFingerprint.match()
        val logoMatches = logo.instructionMatches
        val (_, pointerInput, laydownGuard, startGroup, endGroup) = logoMatches
        val iconCall = logoMatches.last()
        val logoMethod = logo.method

        val composerType = logoMethod.parameterTypes[LOGO_COMPOSER_PARAMETER].toString()
        val modifierType = logoMethod.parameterTypes[LOGO_MODIFIER_PARAMETER].toString()
        val animateReference = animate.methodReference
        val stateAccess = stateField.fieldReference
        val getValueReference = getValue.methodReference
        val rotateReference = rotate.methodReference
        val rememberReference = remember.methodReference
        val startReference = startGroup.methodReference
        val endReference = endGroup.methodReference
        val stateHolderType = animateReference.returnType
        val spinnerTypesMatch = animateReference.parameterTypes[ANIMATE_COMPOSER_ARGUMENT] == composerType &&
            rememberReference.parameterTypes[1] == composerType &&
            startReference.definingClass == composerType &&
            endReference.definingClass == composerType &&
            rotateReference.parameterTypes[0] == modifierType &&
            rotateReference.returnType == modifierType &&
            stateAccess.definingClass == stateHolderType
        if (!spinnerTypesMatch) {
            throw PatchException(
                "The loading spinner helpers do not share the composer $composerType and modifier $modifierType types of the home logo",
            )
        }

        val remembered = remember.getInstruction<FiveRegisterInstruction>()
        val tweened = tween.getInstruction<FiveRegisterInstruction>()
        val repeated = repeat.getInstruction<FiveRegisterInstruction>()
        val animated = animate.getInstruction<RegisterRangeInstruction>()
        val rememberChanged = spinnerMethod.literalWrittenTo(remembered.argument(REMEMBER_CHANGED_ARGUMENT), remember.index)
        val tweenDelay = spinnerMethod.literalWrittenTo(tweened.argument(TWEEN_DELAY_ARGUMENT), tween.index)
        val tweenMask = spinnerMethod.literalWrittenTo(tweened.argument(TWEEN_MASK_ARGUMENT), tween.index)
        val repeatMode = spinnerMethod.literalWrittenTo(repeated.argument(REPEAT_MODE_ARGUMENT), repeat.index)
        val repeatOffset = spinnerMethod.literalWrittenTo(repeated.argument(REPEAT_OFFSET_ARGUMENT), repeat.index)
        val repeatMask = spinnerMethod.literalWrittenTo(repeated.argument(REPEAT_MASK_ARGUMENT), repeat.index)
        val animateChanged = spinnerMethod.literalWrittenTo(animated.startRegister + ANIMATE_CHANGED_ARGUMENT, animate.index)
        val animateDefault = spinnerMethod.literalWrittenTo(animated.startRegister + ANIMATE_DEFAULT_ARGUMENT, animate.index)

        val iconArguments = iconCall.getInstruction<RegisterRangeInstruction>()
        val modifierRegister = iconArguments.startRegister + ICON_MODIFIER_ARGUMENT
        val composerRegister = iconArguments.startRegister + ICON_COMPOSER_ARGUMENT
        val laydownRegister = laydownGuard.getInstruction<OneRegisterInstruction>().registerA

        val pointerResult = logoMethod.getInstruction(pointerInput.index + 1)
        val composerCopy = logoMethod.getInstruction(0)
        val composerParameter = logoMethod.implementation!!.registerCount - logoMethod.parameterTypes.size + LOGO_COMPOSER_PARAMETER
        val logoShapeMatches = pointerResult.opcode == Opcode.MOVE_RESULT_OBJECT &&
            (pointerResult as OneRegisterInstruction).registerA == modifierRegister &&
            composerCopy.opcode == Opcode.MOVE_OBJECT &&
            (composerCopy as TwoRegisterInstruction).registerA == composerRegister &&
            composerCopy.registerB == composerParameter &&
            maxOf(modifierRegister, composerRegister, laydownRegister) <= LOGO_HOOK_REGISTER_LIMIT
        if (!logoShapeMatches) {
            throw PatchException(
                "The home logo does not keep its modifier in v$modifierRegister and its composer in v$composerRegister",
            )
        }

        val spin = logo.classDef.addMethod(
            SPIN_METHOD,
            listOf(modifierType, composerType, "Z"),
            modifierType,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            SPIN_REGISTERS,
            """
                invoke-static {}, $WHALE_MOTION_CLASS->periodMillis()I
                move-result v0
                if-eqz v0, :still
                if-nez p2, :still
                const v1, $SPIN_GROUP_KEY
                ${invokeKind(startGroup.instruction.opcode)} { p1, v1 }, ${descriptor(startReference)}
                const-string v1, "$SPIN_TRANSITION_LABEL"
                const v2, 0x${rememberChanged.toString(16)}
                invoke-static { v1, p1, v2 }, ${descriptor(rememberReference)}
                move-result-object v1
                sget-object v4, ${descriptor(easing.fieldReference)}
                const v2, 0x${tweenDelay.toString(16)}
                const v5, 0x${tweenMask.toString(16)}
                invoke-static { v0, v2, v4, v5 }, ${descriptor(tween.methodReference)}
                move-result-object v4
                const v5, 0x${repeatMode.toString(16)}
                const-wide v6, 0x${repeatOffset.toString(16)}L
                const v8, 0x${repeatMask.toString(16)}
                invoke-static { v4, v5, v6, v7, v8 }, ${descriptor(repeat.methodReference)}
                move-result-object v4
                const/4 v2, 0x0
                const/high16 v3, $FULL_TURN_DEGREES
                const-string v5, "$SPIN_DEGREES_LABEL"
                move-object v6, p1
                const v7, 0x${animateChanged.toString(16)}
                const v8, 0x${animateDefault.toString(16)}
                invoke-static/range { v1 .. v8 }, ${descriptor(animateReference)}
                move-result-object v1
                iget-object v1, v1, ${descriptor(stateAccess)}
                ${invokeKind(getValue.instruction.opcode)} { v1 }, ${descriptor(getValueReference)}
                move-result-object v1
                check-cast v1, Ljava/lang/Number;
                invoke-virtual { v1 }, Ljava/lang/Number;->floatValue()F
                move-result v1
                invoke-static { p0, v1 }, ${descriptor(rotateReference)}
                move-result-object p0
                goto :done
                :still
                const v1, $STILL_GROUP_KEY
                ${invokeKind(startGroup.instruction.opcode)} { p1, v1 }, ${descriptor(startReference)}
                :done
                const/4 v1, 0x0
                ${invokeKind(endGroup.instruction.opcode)} { p1, v1 }, ${descriptor(endReference)}
                return-object p0
            """,
        )

        logoMethod.addInstructionsAtControlFlowLabel(
            iconCall.index,
            """
                invoke-static { v$modifierRegister, v$composerRegister, v$laydownRegister }, ${descriptor(spin)}
                move-result-object v$modifierRegister
            """,
        )
    }
}
