/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.medicneet.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.morphe.patches.shared.misc.extension.medicneetUnlockPremiumExtensionPatch

private const val OPEN_TIER_RETRY_CLASS = "Lapp/hxreborn/extension/medicneet/premium/OpenTierRetry;"

private const val TIER_FIELD = "tier"

internal val openQuestionTiersPatch = patch {
    dependsOn(medicneetUnlockPremiumExtensionPatch)
    execute {
        retryDeniedQuestionQueries()
        answerDeniedSegmentReads()
    }
}

private fun retryDeniedQuestionQueries() {
    val run = FirestoreQueryGetRunFingerprint.match()
    val (pathRead, _, paramsRead, handler) = run.instructionMatches
    val method = run.method

    val parser = FirestoreQueryParserFingerprint.match().instructionMatches
    val whereField = descriptor(parser.first().fieldReference)
    val fieldPathType = parser.last().instruction.getReference<TypeReference>()!!.type
    val fieldPathFactory = descriptor(fieldPathFactoryFingerprint(fieldPathType).method)

    val failure = handler.getInstruction<OneRegisterInstruction>().registerA
    val resumeIndex = handler.index + 1

    method.addInstructions(
        resumeIndex,
        """
            iget-object t0, p0, ${descriptor(pathRead.fieldReference)}
            iget-object t1, p0, ${descriptor(paramsRead.fieldReference)}
            if-eqz t1, :resume
            iget-object t1, t1, $whereField
            const-string t2, "$TIER_FIELD"
            invoke-static { t2 }, $fieldPathFactory
            move-result-object t2
            invoke-static { v$failure, t0, t1, t2 }, $OPEN_TIER_RETRY_CLASS->shouldRetry(Ljava/lang/Throwable;Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;)Z
            move-result t0
            if-eqz t0, :resume
            invoke-virtual { p0 }, ${run.classDef.type}->run()V
            return-void
        """,
        ExternalLabel("resume", method.getInstruction(resumeIndex)),
    )
}

private fun answerDeniedSegmentReads() {
    val run = FirestoreDocumentGetRunFingerprint.match()
    val matches = run.instructionMatches
    val method = run.method

    val holderRead = matches[0]
    val requestType = matches[1].instruction.getReference<TypeReference>()!!.type
    val requestPath = matches[6].fieldReference
    val snapshotCall = matches[11]
    val resultList = matches[12].fieldReference
    val resultReply = matches[14].fieldReference
    val send = matches[15].methodReference
    val handler = matches[16]
    val report = matches[17].getInstruction<FiveRegisterInstruction>()

    val snapshotMessage = FirestoreSnapshotMessageFingerprint.match(snapshotCall.getMethodCalled())
    val (metadataCall, snapshotPath, _, snapshotMetadata) = snapshotMessage.instructionMatches
    val metadataFlags = FirestoreSnapshotMetadataFingerprint.match(metadataCall.getMethodCalled()).instructionMatches
    val snapshotType = snapshotMessage.originalMethod.returnType
    val metadataType = snapshotMetadata.fieldReference.type

    val thisRegister = holderRead.getInstruction<TwoRegisterInstruction>().registerB
    val failure = handler.getInstruction<OneRegisterInstruction>().registerA
    val resultRegister = report.registerC
    val resumeIndex = handler.index + 1

    method.addInstructions(
        resumeIndex,
        """
            iget-object t0, v$thisRegister, ${descriptor(holderRead.fieldReference)}
            check-cast t0, $requestType
            iget-object t0, t0, ${descriptor(requestPath)}
            invoke-static { v$failure, t0 }, $OPEN_TIER_RETRY_CLASS->isOpenSegmentRead(Ljava/lang/Throwable;Ljava/lang/String;)Z
            move-result t1
            if-eqz t1, :resume
            new-instance t1, $snapshotType
            invoke-direct { t1 }, $snapshotType-><init>()V
            iput-object t0, t1, ${descriptor(snapshotPath.fieldReference)}
            new-instance t2, $metadataType
            invoke-direct { t2 }, $metadataType-><init>()V
            sget-object t3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            iput-object t3, t2, ${descriptor(metadataFlags[0].fieldReference)}
            iput-object t3, t2, ${descriptor(metadataFlags[1].fieldReference)}
            iput-object t2, t1, ${descriptor(snapshotMetadata.fieldReference)}
            iget-object t2, v$resultRegister, ${descriptor(resultList)}
            const/4 t3, 0x0
            invoke-virtual { t2, t3, t1 }, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
            iget-object t4, v$resultRegister, ${descriptor(resultReply)}
            invoke-virtual { t4, t2 }, ${descriptor(send)}
            return-void
        """,
        ExternalLabel("resume", method.getInstruction(resumeIndex)),
    )
}
