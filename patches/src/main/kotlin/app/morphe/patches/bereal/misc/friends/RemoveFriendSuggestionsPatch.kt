/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.bereal.misc.settings.BEREAL_EXTENSION_PACKAGE
import app.morphe.patches.bereal.misc.settings.filterRegisterAfter
import app.morphe.patches.bereal.misc.settings.markFeaturePatched
import app.morphe.patches.bereal.misc.settings.returnEarlyWhen
import app.morphe.patches.bereal.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "${BEREAL_EXTENSION_PACKAGE}feed/FriendSuggestions;"
private const val IS_REMOVED = "invoke-static { }, $EXTENSION_CLASS->removed()Z"

@Suppress("unused")
val removeFriendSuggestionsPatch: Patch = patch(
    name = "Remove friend suggestions",
    description = "Removes suggested friends, Contacts on BeReal and popular accounts from the Friends screen and the feed.",
) {
    compatibleWith(AppCompatibilities.BEREAL)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched(EXTENSION_CLASS, removeFriendSuggestionsPatch)

        val recommendationType = FriendRecommendationToStringFingerprint.match().classDef.type
        friendRecommendationMapperFingerprint(recommendationType).method
            .returnEarlyWhen("$EXTENSION_CLASS->removed()Z", returnsNull = true)

        val sectionsType = RelationshipSectionsToStringFingerprint.match().classDef.type
        relationshipSectionsConstructorFingerprint(sectionsType).method.addInstructions(
            0,
            """
                invoke-static { p7 }, $EXTENSION_CLASS->suggestions(Ljava/util/List;)Ljava/util/List;
                move-result-object p7
            """,
        )

        val carouselType = FeedCarouselToStringFingerprint.match().classDef.type
        feedCarouselConstructionFingerprint(carouselType).matchAll(2..2).forEach { match ->
            val index = match.instructionMatches.single().index
            match.method.filterRegisterAfter(index) { register ->
                """
                    $IS_REMOVED
                    move-result t0
                    if-eqz t0, :keep
                    const/4 v$register, 0x0
                """
            }
        }

        val widgetType = FeedWidgetToStringFingerprint.match().classDef.type
        feedWidgetConstructorFingerprint(widgetType).method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->shouldDisplay(Z)Z
                move-result p1
            """,
        )

        val placeholderType = ContactsPlaceholderToStringFingerprint.match().classDef.type
        contactsPlaceholderFingerprint(placeholderType).method.returnEarlyWhen("$EXTENSION_CLASS->removed()Z")
        SuggestionSectionFingerprint.method.returnEarlyWhen("$EXTENSION_CLASS->removed()Z")
        ContactsOnBeRealSectionFingerprint.method.returnEarlyWhen("$EXTENSION_CLASS->removed()Z")

        PopularAccountsToStringFingerprint.matchAll(2..2).forEach { visible ->
            val visibleType = visible.classDef
            val stateInterface = visibleType.interfaces.single()
            val popularAccounts = popularAccountsConstructionFingerprint(visibleType.type).match()
            val constructionIndex = popularAccounts.instructionMatches.single().index
            val removedState = (0 until constructionIndex)
                .map { popularAccounts.method.getInstruction(it) }
                .filter { it.opcode == Opcode.SGET_OBJECT }
                .map { (it as ReferenceInstruction).getReference<FieldReference>()!! }
                .single {
                    it.type != visibleType.type &&
                        classDefByOrNull(it.type)?.interfaces?.contains(stateInterface) == true
                }
            popularAccounts.method.filterRegisterAfter(constructionIndex) { register ->
                """
                    $IS_REMOVED
                    move-result t0
                    if-eqz t0, :keep
                    sget-object v$register, ${removedState.definingClass}->${removedState.name}:${removedState.type}
                """
            }
        }
    }
}
