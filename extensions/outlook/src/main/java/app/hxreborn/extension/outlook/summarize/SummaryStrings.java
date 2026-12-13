/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.summarize;

import android.content.Context;

import app.hxreborn.extension.outlook.summarize.chat.ChatReply;
import app.hxreborn.extension.outlook.summarize.chat.TokenUsage;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public final class SummaryStrings {

    private static final int SECONDS_PER_MINUTE = 60;

    private final Context context;

    public SummaryStrings(Context context) {
        this.context = context;
    }

    public String action() {
        return text("hx_outlook_summarize_action", "Summarize with AI");
    }

    public String close() {
        return text("hx_outlook_summarize_close", "Close");
    }

    public String send() {
        return text("hx_outlook_summarize_send", "Send");
    }

    public String questionHint() {
        return text("hx_outlook_summarize_question_hint", "Ask a follow-up question");
    }

    public String summarizing() {
        return text("hx_outlook_summarize_summarizing", "Summarizing");
    }

    public String answering() {
        return text("hx_outlook_summarize_answering", "Writing an answer");
    }

    public String retry() {
        return text("hx_outlook_summarize_retry", "Retry");
    }

    public String openSettings() {
        return text("hx_outlook_summarize_open_settings", "Open hxreborn patches");
    }

    public String destination(String model, String host) {
        return text("hx_outlook_summarize_destination", "%1$s on %2$s", model, host);
    }

    public String summaryReady() {
        return text("hx_outlook_summarize_summary_ready", "Summary ready");
    }

    public String answerReady() {
        return text("hx_outlook_summarize_answer_ready", "Answer ready");
    }

    public String accuracyNote() {
        return text("hx_outlook_summarize_accuracy_note", "AI can be wrong. Each answer uses your provider's tokens.");
    }

    public String truncatedNote() {
        return text("hx_outlook_summarize_truncated_note", "Only the first part of this long message was sent.");
    }

    public String tokenUsage(TokenUsage usage) {
        if (usage.promptTokens() < 0 || usage.completionTokens() < 0) {
            return text("hx_outlook_summarize_tokens_total", "%1$d tokens", usage.total());
        }
        return text("hx_outlook_summarize_tokens", "%1$d tokens: %2$d prompt, %3$d reply", usage.total(),
                usage.promptTokens(), usage.completionTokens());
    }

    public String threadTruncatedNote() {
        return text("hx_outlook_summarize_thread_truncated_note", "Only part of this long thread was sent.");
    }

    public String threadChip() {
        return text("hx_outlook_summarize_chip_thread", "Summarize thread");
    }

    public String actionItemsChip() {
        return text("hx_outlook_summarize_chip_action_items", "Action items");
    }

    public String actionItemsQuestion() {
        return text("hx_outlook_summarize_question_action_items", "What do I need to do, and by when?");
    }

    public String deadlinesChip() {
        return text("hx_outlook_summarize_chip_deadlines", "Deadlines");
    }

    public String deadlinesQuestion() {
        return text("hx_outlook_summarize_question_deadlines", "List every date and deadline in this email.");
    }

    public String draftReplyChip() {
        return text("hx_outlook_summarize_chip_draft_reply", "Draft a reply");
    }

    public String draftReplyQuestion() {
        return text("hx_outlook_summarize_question_draft_reply", "Draft a short reply to this email.");
    }

    public String translateChip() {
        return text("hx_outlook_summarize_chip_translate", "Translate");
    }

    public String translateQuestion(String language) {
        return text("hx_outlook_summarize_question_translate", "Translate this email into %1$s.", language);
    }

    public String stop() {
        return text("hx_outlook_summarize_stop", "Stop");
    }

    public String stopped() {
        return text("hx_outlook_summarize_stopped", "Stopped");
    }

    public String thinking() {
        return text("hx_outlook_summarize_thinking", "Thinking");
    }

    public String thoughtFor(long seconds) {
        return text("hx_outlook_summarize_thought_for", "Thought for %1$d s", seconds);
    }

    public String thinkingFor(long seconds) {
        return text("hx_outlook_summarize_thinking_elapsed", "Thinking, %1$d s", seconds);
    }

    public String showThinking() {
        return text("hx_outlook_summarize_thinking_show", "Show thinking");
    }

    public String hideThinking() {
        return text("hx_outlook_summarize_thinking_hide", "Hide thinking");
    }

    public String copy() {
        return text("hx_outlook_summarize_copy", "Copy");
    }

    public String copied() {
        return text("hx_menu_copied", "Copied");
    }

    public String useAsReply() {
        return text("hx_outlook_summarize_use_as_reply", "Use as reply");
    }

    public String replyFailed() {
        return text("hx_outlook_summarize_reply_failed", "Couldn't open a reply");
    }

    public String regenerate() {
        return text("hx_outlook_summarize_regenerate", "Regenerate");
    }

    public String messageLoading() {
        return text("hx_outlook_summarize_loading",
                "This message is still loading. Close this panel and try again in a moment.");
    }

    public String rightsProtected() {
        return text("hx_outlook_summarize_protected",
                "This message is protected, so it is not sent to an AI provider.");
    }

    public String emptyMessage() {
        return text("hx_outlook_summarize_empty", "This message has no text to summarize.");
    }

    public String unreadableMessage() {
        return text("hx_outlook_summarize_unreadable", "Could not read this message, so nothing was sent.");
    }

    String notConfigured() {
        return text("hx_outlook_summarize_not_configured",
                "Set a base URL and a model first. Open Outlook settings, then hxreborn patches, then AI summary.");
    }

    public String failure(ChatReply reply, String model) {
        switch (reply.failure()) {
            case NOT_CONFIGURED:
                return notConfigured();
            case INVALID_URL:
                return text("hx_outlook_summarize_invalid_url",
                        "The base URL is not a valid web address. Check it in hxreborn patches.");
            case CLEARTEXT_NOT_ALLOWED:
                return baseUrlCleartext();
            case REDIRECT:
                return text("hx_outlook_summarize_redirect",
                        "The base URL redirects to another address. Enter the final address in hxreborn patches.");
            case KEY_UNREADABLE:
                return text("hx_outlook_summarize_key_unreadable",
                        "The saved API key can no longer be read on this device. Enter it again in hxreborn patches.");
            case INVALID_KEY:
                return text("hx_outlook_summarize_invalid_key",
                        "The saved API key has characters that a key cannot contain. Enter it again in hxreborn "
                                + "patches.");
            case KEY_REQUIRED:
                return text("hx_outlook_summarize_key_required",
                        "This provider needs an API key. Enter one for this address.");
            case UNAUTHORIZED:
                return text("hx_outlook_summarize_unauthorized",
                        "The provider rejected the API key. Check it in hxreborn patches.");
            case FORBIDDEN:
                return text("hx_outlook_summarize_forbidden", "The API key has no access to this model or endpoint.");
            case NO_CREDIT:
                return text("hx_outlook_summarize_no_credit",
                        "The provider reports no credit left. Check billing with the provider.");
            case RATE_LIMITED:
                return rateLimited(reply.retryAfterSeconds());
            case NOT_FOUND:
                return text("hx_outlook_summarize_not_found",
                        "The provider has no model named %1$s, or the base URL is wrong.", model);
            case TIMEOUT:
                return text("hx_outlook_summarize_timeout", "The provider took too long to answer.");
            case UNREACHABLE:
                return text("hx_outlook_summarize_unreachable",
                        "Could not reach the provider. Check your connection and the base URL.");
            case HOST_NOT_FOUND:
                return text("hx_outlook_summarize_host_not_found", "Could not find %1$s. Check the base URL.",
                        reply.unresolvedHost());
            case TOO_LARGE:
                return text("hx_outlook_summarize_too_large", "The answer was too large to show.");
            case MALFORMED_REPLY:
                return text("hx_outlook_summarize_malformed",
                        "The base URL did not answer like an OpenAI-compatible API.");
            case OUT_OF_TOKENS:
                return text("hx_outlook_summarize_out_of_tokens",
                        "The model used its whole output budget before answering.");
            case EMPTY_REPLY:
                return text("hx_outlook_summarize_empty_reply", "The provider sent an empty answer.");
            case PROVIDER_ERROR:
                return providerError(reply);
            default:
                return null;
        }
    }

    String providerTitle() {
        return text("hx_outlook_ai_provider_title", "Provider");
    }

    String onThisDeviceHint() {
        return text("hx_outlook_ai_provider_local_hint",
                "localhost means this phone. For a server on a computer, use its network address.");
    }

    public String custom() {
        return text("hx_outlook_ai_custom", "Custom");
    }

    String baseUrlTitle() {
        return text("hx_outlook_ai_base_url_title", "Base URL");
    }

    String baseUrlSummary() {
        return text("hx_outlook_ai_base_url_summary",
                "Messages are sent to this address. Use the address of your provider's OpenAI-compatible API.");
    }

    public String baseUrlInvalid() {
        return text("hx_outlook_ai_base_url_invalid", "This address is not valid. Check it for typos.");
    }

    String baseUrlHint() {
        return text("hx_outlook_ai_base_url_hint", "https://api.example.com/v1");
    }

    String baseUrlFailed() {
        return text("hx_outlook_ai_base_url_failed", "Could not save the base URL.");
    }

    public String modelTitle() {
        return text("hx_outlook_ai_model_title", "Model");
    }

    String modelSummary() {
        return text("hx_outlook_ai_model_summary",
                "The AI model that writes the summary. Enter its name exactly as your provider lists it, or pick it "
                        + "from the provider's list.");
    }

    String modelFailed() {
        return text("hx_outlook_ai_model_failed", "Could not save the model.");
    }

    public String apiKeyTitle() {
        return text("hx_outlook_ai_api_key_title", "API key");
    }

    String apiKeySummary() {
        return text("hx_outlook_ai_api_key_summary",
                "Your secret key from the provider. It is stored encrypted on this device and sent only to the base "
                        + "URL.");
    }

    String apiKeyMessage() {
        return text("hx_outlook_ai_api_key_message", "Leave it empty to keep the saved key.");
    }

    String apiKeyFailed() {
        return text("hx_outlook_ai_api_key_failed", "Could not store the API key on this device.");
    }

    String apiKeyInvalid() {
        return text("hx_outlook_ai_api_key_invalid",
                "The key has characters that an API key cannot contain. Nothing was saved.");
    }

    String apiKeyUnreadableFor(String host) {
        return text("hx_outlook_ai_api_key_unreadable_for",
                "The key saved for %1$s can no longer be read on this device. Enter it again.", host);
    }

    public String baseUrlFirst() {
        return text("hx_outlook_ai_base_url_first", "A key belongs to one base URL. Set the base URL first.");
    }

    String baseUrlHasKey(String host) {
        return text("hx_outlook_ai_base_url_has_key", "A key is already saved for %1$s.", host);
    }

    String baseUrlNoKey(String host) {
        return text("hx_outlook_ai_base_url_no_key", "No key is saved for %1$s yet.", host);
    }

    String baseUrlKeyUnreadable(String host) {
        return text("hx_outlook_ai_base_url_key_unreadable",
                "The key saved for %1$s can no longer be read. Enter it again.", host);
    }

    public String pickModelTitle() {
        return text("hx_outlook_ai_model_pick_title", "Pick a model");
    }

    public String modelFilterHint() {
        return text("hx_outlook_ai_model_filter_hint", "Filter models");
    }

    public String noModels() {
        return text("hx_outlook_ai_model_none", "The provider listed no models.");
    }

    public String modelsNotListed() {
        return text("hx_outlook_ai_model_not_listed",
                "The provider does not list its models here. Type the model name instead.");
    }

    String systemPromptTitle() {
        return text("hx_outlook_ai_system_prompt_title", "System prompt");
    }

    String systemPromptMessage() {
        return text("hx_outlook_ai_system_prompt_message",
                "Tells the AI how to write summaries. Your custom instructions and the email safety rules are "
                        + "always added after it.");
    }

    String systemPromptDefault() {
        return text("hx_outlook_ai_system_prompt_default", "Default");
    }

    String systemPromptFailed() {
        return text("hx_outlook_ai_system_prompt_failed", "Could not save the system prompt.");
    }

    public String resetToDefault() {
        return text("hx_outlook_ai_reset_to_default", "Reset to default");
    }

    String instructionsTitle() {
        return text("hx_outlook_ai_instructions_title", "Custom instructions");
    }

    String instructionsSummary() {
        return text("hx_outlook_ai_instructions_summary",
                "Extra directions for the AI, such as the language or length of the answer. They apply to every "
                        + "summary and follow-up.");
    }

    String instructionsMessage() {
        return text("hx_outlook_ai_instructions_message", "Leave it empty to turn them off.");
    }

    String instructionsFailed() {
        return text("hx_outlook_ai_instructions_failed", "Could not save the custom instructions.");
    }

    public String testTitle() {
        return text("hx_outlook_ai_test_title", "Test connection");
    }

    String testSummary() {
        return text("hx_outlook_ai_test_summary",
                "Checks the base URL, API key and model without using tokens. A real test message is optional.");
    }

    public String testCheckTitle() {
        return text("hx_outlook_ai_test_check_title", "Free check");
    }

    public String testMessageTitle() {
        return text("hx_outlook_ai_test_message_title", "Test message");
    }

    public String testMessageSend() {
        return text("hx_outlook_ai_test_message_send", "Send test message");
    }

    public String testAddressLabel() {
        return text("hx_outlook_ai_test_label_address", "Server");
    }

    public String testModelsLabel() {
        return text("hx_outlook_ai_test_label_models", "Models");
    }

    public String testReplyLabel() {
        return text("hx_outlook_ai_test_label_reply", "Reply");
    }

    public String testAnswered(int status, String duration) {
        return text("hx_outlook_ai_test_answered", "HTTP %1$d in %2$s", status, duration);
    }

    public String testNoResponse() {
        return text("hx_outlook_ai_test_no_response", "No response");
    }

    public String testNotChecked() {
        return text("hx_outlook_ai_test_key_not_proven", "Not checked");
    }

    public String testKeyAccepted() {
        return text("hx_outlook_ai_test_key_accepted", "Accepted");
    }

    public String testModelsAvailable(int count) {
        return text("hx_outlook_ai_test_models_available", "%1$d available", count);
    }

    public String testKeyRejected(int status) {
        return text("hx_outlook_ai_test_key_rejected", "Rejected (%1$d)", status);
    }

    public String testModelListed() {
        return text("hx_outlook_ai_test_model_listed", "Available");
    }

    public String testModelMissing() {
        return text("hx_outlook_ai_test_model_missing", "Not offered by this provider");
    }

    public String testModelMissingHint() {
        return text("hx_outlook_ai_test_model_missing_hint", "Check the model name.");
    }

    public String testModelBeyondList(int limit) {
        return text("hx_outlook_ai_test_model_beyond_list", "Not in the first %1$d", limit);
    }

    public String testModelNotSetHint() {
        return text("hx_outlook_ai_test_model_not_set_hint", "Pick a model or type its name.");
    }

    public String testNoModelList() {
        return text("hx_outlook_ai_test_no_model_list", "No list at this address");
    }

    public String testSeconds(String seconds) {
        return text("hx_outlook_ai_test_seconds", "%1$s s", seconds);
    }

    public String testTokens(int tokens) {
        return text("hx_outlook_ai_test_tokens", "%1$d tokens", tokens);
    }

    public String testTokensWithThinking(int tokens, int thinkingTokens) {
        return text("hx_outlook_ai_test_reply_tokens_thinking", "%1$d tokens, %2$d for thinking", tokens,
                thinkingTokens);
    }

    public String testMessageCost() {
        return text("hx_outlook_ai_test_message_cost", "Uses a few tokens from your provider.");
    }

    public String testSendAgain() {
        return text("hx_outlook_ai_test_send_again", "Send again");
    }

    public String testReplyIn(String reply, String duration) {
        return text("hx_outlook_ai_test_reply_in", "%1$s in %2$s", reply, duration);
    }

    public String testShowDetails() {
        return text("hx_outlook_ai_test_show_details", "Request and response");
    }

    public String testTruncated(int shownChars, int totalChars) {
        return text("hx_outlook_ai_test_truncated", "Truncated. Showing the first %1$d of %2$d characters.", shownChars,
                totalChars);
    }

    String privacyNote() {
        return text("hx_outlook_ai_privacy_note",
                "The sender, subject and text of the message, your follow-up questions, your quick prompts and "
                        + "your custom instructions are sent only to the base URL you set. The API key is stored "
                        + "encrypted on this device. Summaries and answers for your last 50 messages are saved on "
                        + "this device.");
    }

    public String notSet() {
        return text("hx_outlook_ai_not_set", "Not set");
    }

    String pageTitle() {
        return text("hx_outlook_summarize_section", "AI summary");
    }

    String pageOff() {
        return text("hx_menu_off", "Off");
    }

    String pageNotSetUp() {
        return text("hx_outlook_ai_page_not_set_up", "On. Choose a provider and a model to start.");
    }

    String pageOn(String model, String provider) {
        return text("hx_outlook_ai_page_on", "On. Uses %1$s on %2$s.", model, provider);
    }

    String switchSummary() {
        return text("hx_outlook_ai_switch_summary", "Adds Summarize with AI to the three-dot menu of each email.");
    }

    public String apiKeyRemove() {
        return text("hx_outlook_ai_api_key_remove", "Remove");
    }

    String none() {
        return text("hx_outlook_ai_none", "None");
    }

    public String baseUrlAddsPath() {
        return text("hx_outlook_ai_base_url_adds_path",
                "Enter the address without /chat/completions. The app adds it to each request.");
    }

    public String instructionsHint() {
        return text("hx_outlook_ai_instructions_hint",
                "For example: Answer in Japanese. Keep it under five bullet points.");
    }

    public String baseUrlCleartext() {
        return text("hx_outlook_summarize_cleartext",
                "The base URL must use https. Plain http works only for addresses on your own network.");
    }

    public String baseUrlUsePreset(String baseUrl) {
        return text("hx_outlook_ai_base_url_use_preset", "Use %1$s", baseUrl);
    }

    public String baseUrlNeedsScheme() {
        return text("hx_outlook_ai_base_url_needs_scheme", "Must start with https://.");
    }

    public String baseUrlRemovePath() {
        return text("hx_outlook_ai_base_url_remove_path", "Remove /chat/completions.");
    }

    public String customProviderHint() {
        return text("hx_outlook_ai_custom_provider_hint", "Enter any OpenAI-compatible address.");
    }

    public String enterModelName() {
        return text("hx_outlook_ai_model_enter_name", "Enter a model name");
    }

    public String refreshModels() {
        return text("hx_outlook_ai_model_refresh", "Refresh");
    }

    public String modelFree() {
        return text("hx_outlook_ai_model_free", "Free");
    }

    public String modelSelected() {
        return text("hx_outlook_ai_model_selected", "Selected");
    }

    public String loadingModelsFree() {
        return text("hx_outlook_ai_model_loading_free", "Loading models. Listing them uses no tokens.");
    }

    public String logTitle() {
        return text("hx_outlook_ai_log_title", "Request log");
    }

    public String logEmpty() {
        return text("hx_outlook_ai_log_empty", "No requests logged");
    }

    public String logOne() {
        return text("hx_outlook_ai_log_one", "1 request logged");
    }

    public String logCount(int count) {
        return text("hx_outlook_ai_log_count", "%1$d requests logged", count);
    }

    public String logNote() {
        return text("hx_outlook_ai_log_note",
                "The newest 50 requests and answers, including message text, are kept on this device until you "
                        + "clear the log. Your API key is never kept.");
    }

    public String logNoneYet() {
        return text("hx_outlook_ai_log_none_yet", "No requests yet.");
    }

    public String logFilterAll(int count) {
        return text("hx_outlook_ai_log_filter_all", "All %1$d", count);
    }

    public String logFilterSummaries(int count) {
        return text("hx_outlook_ai_log_filter_summaries", "Summaries %1$d", count);
    }

    public String logFilterFollowUps(int count) {
        return text("hx_outlook_ai_log_filter_follow_ups", "Follow-ups %1$d", count);
    }

    public String logFilterChecks(int count) {
        return text("hx_outlook_ai_log_filter_checks", "Checks %1$d", count);
    }

    public String logClear() {
        return text("hx_outlook_ai_log_clear", "Clear log");
    }

    String savedTitle() {
        return text("hx_outlook_ai_saved_title", "Saved summaries");
    }

    String savedCount(int count) {
        if (count == 0) {
            return text("hx_outlook_ai_saved_none", "None saved");
        }
        return (count == 1) ? text("hx_outlook_ai_saved_one", "1 message")
                : text("hx_outlook_ai_saved_count", "%1$d messages", count);
    }

    String savedDelete() {
        return text("hx_outlook_ai_saved_delete", "Delete");
    }

    String savedDeleteConfirm() {
        return text("hx_outlook_ai_saved_delete_confirm",
                "Delete saved summaries? Messages are summarized again when you open them.");
    }

    String savedDeleteFailed() {
        return text("hx_outlook_ai_saved_delete_failed", "Could not delete saved summaries.");
    }

    public String quickPromptsTitle() {
        return text("hx_outlook_ai_quick_prompts_title", "Quick prompts");
    }

    public String quickPromptsSummary() {
        return text("hx_outlook_ai_quick_prompts_summary", "Shown as chips in the summary panel.");
    }

    public String quickPromptsNone() {
        return text("hx_outlook_ai_quick_prompts_none", "None");
    }

    public String quickPromptsOne() {
        return text("hx_outlook_ai_quick_prompts_one", "1 prompt");
    }

    public String quickPromptsCount(int count) {
        return text("hx_outlook_ai_quick_prompts_count", "%1$d prompts", count);
    }

    public String quickPromptAdd() {
        return text("hx_outlook_ai_quick_prompt_add", "Add prompt");
    }

    public String quickPromptEdit() {
        return text("hx_outlook_ai_quick_prompt_edit", "Edit prompt");
    }

    public String quickPromptLabel() {
        return text("hx_outlook_ai_quick_prompt_label", "Chip label");
    }

    public String quickPromptText() {
        return text("hx_outlook_ai_quick_prompt_text", "Prompt");
    }

    public String quickPromptDelete() {
        return text("hx_outlook_ai_quick_prompt_delete", "Delete");
    }

    public String quickPromptsFailed() {
        return text("hx_outlook_ai_quick_prompts_failed", "Could not save quick prompts.");
    }

    public String logClearConfirm() {
        return text("hx_outlook_ai_log_clear_confirm", "Clear the request log? This removes every entry.");
    }

    public String logSummary() {
        return text("hx_outlook_ai_log_kind_summary", "Summary");
    }

    public String logFollowUp() {
        return text("hx_outlook_ai_log_kind_follow_up", "Follow-up");
    }

    public String logTestMessage() {
        return text("hx_outlook_ai_log_kind_test_message", "Test");
    }

    public String logConnectionCheck() {
        return text("hx_outlook_ai_log_kind_connection_check", "Check");
    }

    public String logNoTokens() {
        return text("hx_outlook_ai_log_no_tokens", "No tokens");
    }

    public String logTokensNotReported() {
        return text("hx_outlook_ai_log_tokens_not_reported", "Tokens not reported");
    }

    public String logClosed() {
        return text("hx_outlook_ai_log_closed", "Closed");
    }

    public String logFailed() {
        return text("hx_outlook_ai_log_failed", "Failed");
    }

    public String logClearFailed() {
        return text("hx_outlook_ai_log_clear_failed", "Could not clear the request log.");
    }

    public String logDuration(long durationMs) {
        return text("hx_outlook_ai_log_duration", "%1$d ms", durationMs);
    }

    public String save() {
        return text("hx_menu_save", "Save");
    }

    public String cancel() {
        return text("hx_menu_cancel", "Cancel");
    }

    private String rateLimited(int retryAfterSeconds) {
        if (retryAfterSeconds <= 0) {
            return text("hx_outlook_summarize_rate_limited", "The provider is limiting requests. Retry later.");
        }
        if (retryAfterSeconds == 1) {
            return text("hx_outlook_summarize_rate_limited_second",
                    "The provider is limiting requests. Retry in 1 second.");
        }
        if (retryAfterSeconds < SECONDS_PER_MINUTE) {
            return text("hx_outlook_summarize_rate_limited_seconds",
                    "The provider is limiting requests. Retry in %1$d seconds.", retryAfterSeconds);
        }
        int minutes = (retryAfterSeconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE;
        if (minutes == 1) {
            return text("hx_outlook_summarize_rate_limited_minute",
                    "The provider is limiting requests. Retry in 1 minute.");
        }
        return text("hx_outlook_summarize_rate_limited_minutes",
                "The provider is limiting requests. Retry in %1$d minutes.", minutes);
    }

    private String providerError(ChatReply reply) {
        if (reply.providerMessage() == null || reply.providerMessage().isEmpty()) {
            return text("hx_outlook_summarize_provider_error", "The provider returned error %1$d.", reply.httpStatus());
        }
        return text("hx_outlook_summarize_provider_error_message", "The provider returned error %1$d: %2$s",
                reply.httpStatus(), reply.providerMessage());
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.context, name, english, arguments);
    }

}
