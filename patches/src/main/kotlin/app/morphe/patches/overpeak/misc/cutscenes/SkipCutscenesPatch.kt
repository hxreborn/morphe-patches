/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.cutscenes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.extension.overpeakCutsceneSkipExtensionPatch
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val SEQUENCE_TYPE = "SequenceInstance"
private const val SEQUENCE_NAMESPACE = "RUSERUtilities.Sequencing"
private const val DIRECTOR_ASSEMBLY = "UnityEngine.DirectorModule.dll"
private const val UNUSED_HOST_TYPE = "MeshPathExtractor"
private const val UNUSED_HOST_METHOD = "OnDrawGizmos"
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/overpeak/cutscenes/CutsceneSkipButton;"

private const val PUSH_FRAME = 0xa9be7bfd.toInt()
private const val SET_FRAME_POINTER = 0x910003fd.toInt()
private const val SAVE_X19_X20 = 0xa90153f3.toInt()
private const val RESTORE_X19_X20 = 0xa94153f3.toInt()
private const val POP_FRAME = 0xa8c27bfd.toInt()
private const val LOAD_SKIP_WINDOW_SECONDS = 0x1e629001
private const val COMPARE_TIME_WITH_WINDOW = 0x1e612000

private const val SEQUENCE = 19
private const val DIRECTOR = 20
private const val SCRATCH = 8
private const val SHARED_SLOT = 9
private const val WINDOW_OPEN = 0
private const val SKIP_REQUESTED = 1
private const val SHARED_SLOT_BYTES = 2
private const val SKIP_ROUTINE_SIZE = 32

private val LOAD_DIRECTOR = MaskedPattern(
    "load the sequence director",
    """
        74 ?? ?? f9
    """,
)

@Suppress("unused")
val skipCutscenesPatch = patch(
    name = "Skip cutscenes",
    description = "Shows a Skip button during the first 5 seconds of each cutscene.",
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch, overpeakCutsceneSkipExtensionPatch)

    execute {
        var sharedSlot = 0L
        editIl2Cpp {
            val sequence = topLevelType(SEQUENCE_TYPE, SEQUENCE_NAMESPACE)
            val runningField = Arm64.loadByteOffset(readInstruction(methodOffset(sequence, "get_IsRunning")))
            val directorLoad = readInstruction(patternOffsetInMethod(methodOffset(sequence, "Play"), LOAD_DIRECTOR))
            if (Arm64.baseRegister(directorLoad) != SEQUENCE) {
                throw PatchException("$SEQUENCE_TYPE.Play loads the director from x${Arm64.baseRegister(directorLoad)}, not x$SEQUENCE")
            }
            val directorField = Arm64.load64Offset(directorLoad).toInt()

            val lateUpdate = methodOffset(sequence, "LateUpdate")
            val lateUpdateBody = readInstruction(lateUpdate)
            if (!Arm64.isBranch(lateUpdateBody)) {
                throw PatchException("$SEQUENCE_TYPE.LateUpdate does not start with a branch to its update body")
            }
            val continueLateUpdate = Arm64.branchLinkTarget(lateUpdateBody, lateUpdate)

            val directorModule = inAssembly(DIRECTOR_ASSEMBLY)
            val director = directorModule.topLevelType("PlayableDirector", "UnityEngine.Playables")
            val getTime = directorModule.methodOffset(director, "get_time")
            val getDuration = directorModule.methodOffset(director, "get_duration")
            val setTime = directorModule.methodOffset(director, "set_time", 1)

            val routine = unusedMethodBody(topLevelType(UNUSED_HOST_TYPE), UNUSED_HOST_METHOD, SKIP_ROUTINE_SIZE)
            sharedSlot = zeroFilledTailAddress(SHARED_SLOT_BYTES)
            val openWindow = SKIP_ROUTINE_SIZE - 6
            val done = SKIP_ROUTINE_SIZE - 4
            fun at(index: Int) = routine + index * Arm64.INSTRUCTION_BYTES
            fun call(index: Int, target: Int) = Arm64.branchLink((target - at(index)) / Arm64.INSTRUCTION_BYTES)

            writeInstructions(
                routine,
                PUSH_FRAME,
                SET_FRAME_POINTER,
                SAVE_X19_X20,
                Arm64.moveRegister(SEQUENCE, 0),
                Arm64.loadByte(SCRATCH, SEQUENCE, runningField),
                Arm64.branchIfZeroW(SCRATCH, done - 5),
                Arm64.load64(DIRECTOR, SEQUENCE, directorField),
                Arm64.branchIfZeroX(DIRECTOR, done - 7),
                Arm64.moveRegister(0, DIRECTOR),
                Arm64.moveRegister(1, Arm64.ZERO_REGISTER),
                call(10, getTime),
                LOAD_SKIP_WINDOW_SECONDS,
                COMPARE_TIME_WITH_WINDOW,
                Arm64.branchIfGreater(done - 13),
                *loadAddress(SHARED_SLOT, at(14), sharedSlot),
                Arm64.loadByte(SCRATCH, SHARED_SLOT, SKIP_REQUESTED),
                Arm64.branchIfZeroW(SCRATCH, openWindow - 17),
                Arm64.storeByte(Arm64.ZERO_REGISTER, SHARED_SLOT, SKIP_REQUESTED),
                Arm64.moveRegister(0, DIRECTOR),
                Arm64.moveRegister(1, Arm64.ZERO_REGISTER),
                call(21, getDuration),
                Arm64.moveRegister(0, DIRECTOR),
                Arm64.moveRegister(1, Arm64.ZERO_REGISTER),
                call(24, setTime),
                Arm64.branch(done - 25),
                Arm64.moveWideZero(SCRATCH, 1),
                Arm64.storeByte(SCRATCH, SHARED_SLOT, WINDOW_OPEN),
                Arm64.moveRegister(0, SEQUENCE),
                RESTORE_X19_X20,
                POP_FRAME,
                branch(at(31), continueLateUpdate),
            )
            writeInstructions(lateUpdate, branch(lateUpdate, routine))
        }

        mutableClassDefBy(EXTENSION_CLASS).replaceStub(
            "sharedSlotOffset",
            2,
            """
                const-wide v0, 0x${sharedSlot.toString(16)}L
                return-wide v0
            """,
        )
        UnityActivityCreateFingerprint.method.apply {
            addInstruction(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                "invoke-static { p0 }, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V",
            )
        }
    }
}
