/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.boosters

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.cloneParameters
import app.morphe.patches.candycrushsaga.shared.candyCrushNativePatch
import app.morphe.patches.candycrushsaga.shared.candyCrushNativeBuild
import app.morphe.patches.candycrushsaga.shared.isCandyCrushSodaSaga
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.shared.sha256Hex
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patches.shared.misc.extension.candycrushsagaBoostersExtensionPatch

private const val HEX_CHARACTERS_PER_BYTE = 2

private val SAGA_BOOSTER_IDS = listOf(3101, 3105, 3106, 3108, 3118, 3122, 3124, 3240, 3241, 3257)
private val SODA_BOOSTER_IDS = listOf(12002, 12003, 12005, 12020, 12021, 12022, 12026, 12027, 12031, 12801, 12823)
private const val SAGA_LIVES_ITEM_ID = 3669
private const val SAGA_TIMED_LIVES_ITEM_ID = 3646
private const val SODA_LIVES_ITEM_ID = 12299
private const val LIVES_HOURS = 24
private const val MINUTES_PER_HOUR = 60
private const val SECONDS_PER_MINUTE = 60
private const val SECONDS_PER_HOUR = 3600

private const val BOOSTERS = "Lapp/hxreborn/extension/candycrushsaga/boosters/Boosters;"

private val addBoosterLibraryPatch = patch {
    dependsOn(candyCrushNativePatch)
    execute {
        val build = candyCrushNativeBuild(packageMetadata.packageName)
        val resource = inputStreamFromBundledResource(build.resourceDirectory, "libccsboosters.so")
            ?: throw PatchException("Missing Candy Crush booster library")
        resourceFile("lib/arm64-v8a/libccsboosters.so", copy = false).writeBytes(resource.use { it.readBytes() })
    }
}

internal val candyCrushRewardsPatch = patch {
    dependsOn(candycrushsagaBoostersExtensionPatch)
    dependsOn(addBoosterLibraryPatch)

    execute {
        val nativeHandleSetter = NativeHandleSetterFingerprint.method.cloneParameters()
        val runOnGameThread = RunOnGameThreadFingerprint.originalMethod
        val nativeApplicationGetter = NativeApplicationGetterFingerprint.originalMethod
        val nativeHandleGetter = NativeHandleGetterFingerprint.originalMethod
        val activityType = runOnGameThread.definingClass
        val build = candyCrushNativeBuild(packageMetadata.packageName)
        val version = build.requireVersion(resourceFile(build.libraryEntry).sha256Hex())
        val soda = isCandyCrushSodaSaga(packageMetadata.packageName)
        val boosterIds = if (soda) SODA_BOOSTER_IDS else SAGA_BOOSTER_IDS
        mutableClassDefBy(BOOSTERS).apply {
            replaceStub("boosterIds", 1, """
                const/16 v0, ${boosterIds.size}
                new-array v0, v0, [I
                fill-array-data v0, :items
                return-object v0
                :items
                .array-data 4
                    ${boosterIds.joinToString("\n")}
                .end array-data
            """)
            val hashes = mapOf(
                "gameSha256" to version.sha256Hex,
                "extraMovesGameSha256" to version.extraMovesSha256Hex,
            )
            hashes.forEach { (name, hash) ->
                replaceStub(name, 1, """
                    const/16 v0, ${hash.length / HEX_CHARACTERS_PER_BYTE}
                    new-array v0, v0, [B
                    fill-array-data v0, :hash
                    return-object v0
                    :hash
                    .array-data 1
                        ${hash.chunked(HEX_CHARACTERS_PER_BYTE).joinToString("\n") { "0x${it}t" }}
                    .end array-data
                """)
            }
            val values = mapOf(
                "livesItemId" to if (soda) SODA_LIVES_ITEM_ID else SAGA_LIVES_ITEM_ID,
                "timedLivesItemId" to if (soda) SODA_LIVES_ITEM_ID else SAGA_TIMED_LIVES_ITEM_ID,
                "livesAmount" to if (soda) LIVES_HOURS * MINUTES_PER_HOUR else LIVES_HOURS,
                "secondsPerLifeUnit" to if (soda) SECONDS_PER_MINUTE else SECONDS_PER_HOUR,
                "nativeConfirmationEnabled" to if (soda) 1 else 0,
            )
            values.forEach { (name, value) ->
                replaceStub(name, 1, """
                    const v0, $value
                    return v0
                """)
            }
            replaceStub("runOnGameThread", 2, """
                check-cast p0, $activityType
                invoke-virtual {p0, p1}, ${descriptor(runOnGameThread)}
                return-void
            """)
            replaceStub("getNativeHandle", 3, """
                check-cast p0, $activityType
                invoke-virtual {p0}, ${descriptor(nativeApplicationGetter)}
                move-result-object v0
                if-eqz v0, :missing
                invoke-virtual {v0}, ${descriptor(nativeHandleGetter)}
                move-result-wide v0
                return-wide v0
                :missing
                const-wide/16 v0, 0x0
                return-wide v0
            """)
        }
        nativeHandleSetter.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
            nativeHandleSetter.addInstructionsAtControlFlowLabel(
                index,
                "invoke-static/range { p0 .. p2 }, $BOOSTERS->onNativeHandle(Landroid/app/Activity;J)V",
            )
        }
        HttpRequestFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p8 }, " +
                "$BOOSTERS->onRequest(JILjava/lang/String;IZLjava/lang/Object;[B)V",
        )
        HttpDataFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p4 }, $BOOSTERS->onData(J[BI)V",
        )
        val response = HttpResponseFingerprint.method
        response.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
            response.addInstructionsAtControlFlowLabel(
                index,
                "invoke-static/range { p1 .. p3 }, $BOOSTERS->onResponse(JZ)V",
            )
        }
    }
}

@Suppress("unused")
val addBoostersPatch = patch(
    name = "Add boosters",
    description = "Adds 1,000 of each booster every time the game starts. " +
        "A booster is usable from its usual level, or from the first level with Unlock booster slots.",
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA, AppCompatibilities.CANDY_CRUSH_SODA_SAGA)
    availability(requireArm64StandardInstall)
    dependsOn(candyCrushRewardsPatch)

    execute {
        mutableClassDefBy(BOOSTERS).replaceStub("boostersEnabled", 1, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
