/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.ai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patches.viber.misc.businessmute.CONVERSATION_ENTITY
import app.morphe.patches.viber.shared.preferenceFilters
import app.morphe.patches.viber.shared.sharedKeyPreferenceFilters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val INLINE_TRANSLATE_VIEW_NULL_CHECK_WINDOW = 1
private const val CHATGPT_SETTINGS_ROW_CREATION_WINDOW = 2
private const val DAILIES_GATE_CALL_WINDOW = 9

internal object MoreScreenDailiesGateFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/user/more/MoreFragment;",
    name = "getItemCreators",
    filters = listOf(
        fieldAccess(name = "mAiBotHubDepProvider"),
        methodCall(
            parameters = listOf(),
            returnType = "Z",
            location = MatchAfterWithin(DAILIES_GATE_CALL_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        newInstance("Lcom/viber/voip/user/more/listitems/creators/AiBotHubItemCreator;"),
    ),
)

internal object DailiesActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/feature/ai/bot/hub/presentation/AiBotHubActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(opcode = Opcode.INVOKE_SUPER, name = "onCreate")),
)

internal object ChatGptReplyBindFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/widget/TextView;",
            location = MatchAfterImmediately(),
        ),
        string(":**\n\n"),
        methodCall(opcode = Opcode.INVOKE_SUPER),
    ),
)

internal object SearchChatGptEntryPointProviderFingerprint : Fingerprint(
    filters = listOf(
        string("getEntryPointProvider()Lcom/viber/voip/feature/search/data/experiments/SearchChatGptEntryPointExperimentsProvider;"),
    ),
)

internal object SearchChatGptEntryPointAvailabilityFingerprint : Fingerprint(
    classFingerprint = SearchChatGptEntryPointProviderFingerprint,
    returnType = "Z",
    filters = listOf(methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue")),
)

internal object SettingsChatGptRowFingerprint : Fingerprint(
    filters = listOf(
        methodCall(parameters = listOf("Z"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        resourceLiteral(
            ResourceType.STRING,
            "pref_category_manage_ai_features_key",
            location = MatchAfterWithin(CHATGPT_SETTINGS_ROW_CREATION_WINDOW),
        ),
    ),
)

internal object InlineTranslateBinderFingerprint : Fingerprint(
    filters = listOf(
        string("getKeyboardLanguagesProvider()Lcom/viber/voip/feature/translate/message/domain/TranslateKeyboardLanguagesProvider;"),
    ),
)

internal object InlineTranslateVisibilityFingerprint : Fingerprint(
    classFingerprint = InlineTranslateBinderFingerprint,
    filters = listOf(
        methodCall(
            parameters = listOf("L", "L"),
            returnType = "Z",
            opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess(type = "Landroid/view/View;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "getTag",
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
            location = MatchAfterWithin(INLINE_TRANSLATE_VIEW_NULL_CHECK_WINDOW),
        ),
    ),
)

internal object ChatSummaryPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("display_chat_summary_feature_key"),
)

internal object ImageRemixPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("display_image_remix_feature_key"),
)

internal object AiInChatPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("display_ai_in_chat_feature_key"),
)

internal object AiReplyPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("ai_reply_is_display_feature_setting_enabled"),
)

internal object SmartRecapPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("smart_recap_is_enabled"),
)

internal object AiFeatureFlagFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("core_ai_chatgptintegration")),
)

internal object AiFeaturesBannerPreferenceFingerprint : Fingerprint(
    filters = sharedKeyPreferenceFilters("general_ai_features_banner_dismissed_key"),
)

internal object ImageRemixIntroductionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "L", "L"),
    filters = listOf(string("image_remix_ftue_dialog")),
)

internal object ImageRemixPresetsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("com.viber.voip.custom_cam_media_preview.show_image_remix_presets"),
        methodCall(
            definingClass = "Landroid/os/BaseBundle;",
            name = "getBoolean",
            parameters = listOf("Ljava/lang/String;", "Z"),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object NewsBriefBannerManagerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("getBannerSettingsRepository()Lcom/viber/voip/feature/ai/news/brief/domain/BannerSettingsRepository;"),
    ),
)

internal object NewsBriefBannerEligibilityFingerprint : Fingerprint(
    classFingerprint = NewsBriefBannerManagerFingerprint,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

internal object LinkSummaryHostAllowedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        fieldAccess(definingClass = "Ljava/util/Locale;", name = "ROOT", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/String;", name = "toLowerCase", parameters = listOf("Ljava/util/Locale;")),
        methodCall(definingClass = "Ljava/util/Iterator;", name = "hasNext"),
    ),
)

internal object AiReplyBinderRegistrationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "msg_list_ai_message_incoming"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("I", "I", "L"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

internal fun aiReplyHolderFingerprint(binderType: String) = Fingerprint(
    definingClass = binderType,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;"),
    filters = listOf(
        resourceLiteral(ResourceType.ATTR, "aiMsgBalloonGradientColors"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getIntArray"),
        methodCall(parameters = listOf("Landroid/view/View;", "[I", "[F")),
        methodCall(
            parameters = listOf(
                "Landroid/view/View;",
                "Landroid/view/View;",
                "Landroid/view/View;",
                "L",
                "Landroidx/recyclerview/widget/RecyclerView;",
            ),
        ),
    ),
)

internal fun binderBindFingerprint(binderClass: String) = Fingerprint(
    definingClass = binderClass,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L"),
)

internal object AssistantReminderManagerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("getNotifierDep()Lcom/viber/voip/feature/ai/bots/base/domain/dep/AiBotNotifierDep;"),
    ),
)

internal object AssistantReminderFingerprint : Fingerprint(
    classFingerprint = AssistantReminderManagerFingerprint,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

internal object MessageNotificationDecisionFingerprint : Fingerprint(
    isStatic = false,
    returnType = "L",
    parameters = listOf(CONVERSATION_ENTITY, "Z", "Z", "Z", "I"),
    filters = listOf(
        string("messages.conversation_id=? AND messages.comment_thread_id=? AND extra_flags2 & (1 << 7) <> 0"),
    ),
)

internal object UnreadNotificationMessagesFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/String;"),
    filters = listOf(string("getUnreadNotificationMessages sqlite exception. Query: ")),
)

private val unreadMessageSumFilters = listOf(
    string("SELECT SUM([messages].[unread]) AS unread FROM messages ", StringComparisonType.STARTS_WITH),
)

internal object UnreadMessageCountFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = unreadMessageSumFilters,
)

internal object UnreadRecountFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = unreadMessageSumFilters,
)

internal object UnreadRecountConstructorFingerprint : Fingerprint(
    classFingerprint = UnreadRecountFingerprint,
    name = "<init>",
    parameters = listOf("L", "L"),
)

internal fun unreadCounterInstanceFingerprint(counterType: String) = Fingerprint(
    definingClass = counterType,
    isStatic = true,
    returnType = counterType,
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SPUT_OBJECT, type = counterType),
    ),
)

internal object MarkedUnreadChatCountFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("SELECT COUNT() FROM conversations WHERE flags & (1 << 33) != 0 ", StringComparisonType.STARTS_WITH),
    ),
)

internal fun chatStoreInstanceFingerprint(storeType: String) = Fingerprint(
    definingClass = storeType,
    isStatic = true,
    returnType = storeType,
    parameters = listOf(),
)

internal object MessagesThreadFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("TM:MESSAGES"),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun threadHandlerFingerprint(threadType: String) = Fingerprint(
    returnType = "Landroid/os/Handler;",
    parameters = listOf(threadType),
)

private val unreadChatFilters = listOf(
    string("select * from view_unread_conversation where ", StringComparisonType.STARTS_WITH),
)

internal object AllChatsTabCountFingerprint : Fingerprint(
    name = "onCreateView",
    filters = unreadChatFilters,
)

internal object UnreadChatsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    filters = unreadChatFilters,
)

internal object UnreadChatsByIdFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/Collection;"),
    filters = unreadChatFilters,
)

internal object FolderUnreadChatsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("SELECT `view_unread_conversation`.`_id` AS `_id`,", StringComparisonType.STARTS_WITH),
    ),
)
