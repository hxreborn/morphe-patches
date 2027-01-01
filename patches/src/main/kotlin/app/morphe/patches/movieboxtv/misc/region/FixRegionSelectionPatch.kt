/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.region

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.movieboxtv.misc.response.CountryHeaderFingerprint
import app.morphe.patches.movieboxtv.misc.response.RequestToStringFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val JSON_OBJECT = "Lorg/json/JSONObject;"
private const val SEARCH_CACHE = "Lcom/transsion/tvui/viewmodel/SearchWarmMemoryCache;"
private const val SEARCH_CACHE_STALE_FIELDS = 2
private const val LIST = "Ljava/util/List;"
private val PLAYBACK_PATHS = listOf("/subject/play-info", "/subject/resource")

@Suppress("unused")
val fixRegionSelectionPatch = patch(
    name = "Fix region selection",
    description = "Makes a new Region setting show its titles without a restart, also on devices with a SIM card.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)

    execute {
        val (store, storeGetter, _, readString) = SelectedRegionReadFingerprint.instructionMatches
        val playbackPathChecks = PLAYBACK_PATHS.joinToString("\n") {
            """
                const-string v1, "$it"
                invoke-virtual { v0, v1 }, $STRING->contains(Ljava/lang/CharSequence;)Z
                move-result v1
                if-nez v1, :unchanged
            """
        }

        val rewriteClientInfo = CountryHeaderFingerprint.method
        val interceptorClass = CountryHeaderFingerprint.classDef
        val withholdCarrier = interceptorClass.addStaticMethod(
            "withholdCarrierForSelectedRegion",
            listOf(OBJECT, STRING),
            STRING,
            5,
            """
                if-eqz p1, :unchanged
                sget-object v0, ${descriptor(store.fieldReference)}
                invoke-virtual { v0 }, ${descriptor(storeGetter.methodReference)}
                move-result-object v0
                const-string v1, "$SELECTED_REGION_KEY"
                const/4 v2, 0x0
                invoke-virtual { v0, v1, v2 }, ${descriptor(readString.methodReference)}
                move-result-object v0
                invoke-static { v0 }, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-nez v0, :unchanged
                invoke-virtual { p0 }, $OBJECT->toString()$STRING
                move-result-object v0
                $playbackPathChecks
                new-instance v0, $JSON_OBJECT
                invoke-direct { v0, p1 }, $JSON_OBJECT-><init>($STRING)V
                const-string v1, "sp_code"
                const-string v2, ""
                invoke-virtual { v0, v1, v2 }, $JSON_OBJECT->put($STRING$OBJECT)$JSON_OBJECT
                invoke-virtual { v0 }, $JSON_OBJECT->toString()$STRING
                move-result-object v0
                return-object v0
                :unchanged
                return-object p1
            """,
        )

        val requestType = RequestToStringFingerprint.originalClassDef.type
        interceptorClass.methods.single { it.name == "intercept" }.apply {
            val requestRead = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.definingClass == requestType
            }
            val request = getInstruction<FiveRegisterInstruction>(requestRead).registerC
            val rewriteCall = indexOfFirstInstructionOrThrow {
                getReference<MethodReference>()?.let(::descriptor) == descriptor(rewriteClientInfo)
            }
            val clientInfo = getInstruction<OneRegisterInstruction>(rewriteCall + 1).registerA
            addInstructions(
                rewriteCall + 2,
                """
                    invoke-static { v$request, v$clientInfo }, $withholdCarrier
                    move-result-object v$clientInfo
                """,
            )
        }

        val reloadRequest = MainReloadRequestFingerprint.method
        val reloadFlags = MainReloadRequestFingerprint.classDef
        val reloadFlagsInstance = reloadFlags.fields.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == reloadFlags.type
        }
        val searchCacheFields = classDefBy(SEARCH_CACHE).staticFields.filter {
            !AccessFlags.FINAL.isSet(it.accessFlags) && it.type != LIST
        }
        if (searchCacheFields.size != SEARCH_CACHE_STALE_FIELDS) {
            throw PatchException(
                "Search cache has ${searchCacheFields.size} mutable non-list fields, expected $SEARCH_CACHE_STALE_FIELDS",
            )
        }
        val forgetSearchCache = searchCacheFields.joinToString("\n") { "sput-object v0, ${descriptor(it)}" }
        val refreshForRegion = SelectedRegionSaveFingerprint.classDef.addStaticMethod(
            "refreshForRegion",
            emptyList(),
            "V",
            1,
            """
                const/4 v0, 0x0
                $forgetSearchCache
                sget-object v0, ${descriptor(reloadFlagsInstance)}
                invoke-virtual { v0 }, ${descriptor(reloadRequest)}
                return-void
            """,
        )

        val (_, saveRegion) = SelectedRegionSaveFingerprint.instructionMatches
        SelectedRegionSaveFingerprint.method.addInstruction(
            saveRegion.index + 1,
            "invoke-static { }, $refreshForRegion",
        )
    }
}
