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
package app.hxreborn.extension.outlook.summarize.panel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatFailure;
import app.hxreborn.extension.outlook.summarize.chat.ChatFixtures;
import app.hxreborn.extension.outlook.summarize.chat.ChatMessage;
import app.hxreborn.extension.outlook.summarize.chat.ChatReply;
import app.hxreborn.extension.outlook.summarize.chat.LoggedRequest;
import app.hxreborn.extension.outlook.summarize.chat.QueuedBackgroundExecutor;
import app.hxreborn.extension.outlook.summarize.chat.RecordingChatCalls;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.chat.SavedSummaries;
import app.hxreborn.extension.outlook.summarize.chat.TokenUsage;
import app.hxreborn.extension.outlook.summarize.message.MessageFields;
import app.hxreborn.extension.outlook.summarize.message.MessageFixtures;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.outlook.summarize.provider.QuickPrompt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SummaryPanelTest {

    private static final String BASE_URL = "https://llm.example.com/v1";

    private static final String MODEL = "model-a";

    private static final String API_KEY = "sk-test-0123456789";

    private static final String BODY = "Please send the signed contract by Friday.";

    private static final String SUMMARY = "Ana asks for the signed contract by Friday.";

    private static final String FIRST_QUESTION = "Who is Ana?";

    private static final String SECOND_QUESTION = "When is it due?";

    private static final String RETRY = "Retry";

    private static final String OPEN_SETTINGS = "Open hxreborn patches";

    private static final String UNREACHABLE = "Could not reach the provider. Check your connection and the base URL.";

    private static final String TIMEOUT = "The provider took too long to answer.";

    private static final String NOT_CONFIGURED = "Set a base URL and a model first. Open Outlook settings, then "
            + "hxreborn patches, then AI summary.";

    private static final String KEY_UNREADABLE = "The saved API key can no longer be read on this device. Enter it "
            + "again in hxreborn patches.";

    private static final String PROTECTED = "This message is protected, so it is not sent to an AI provider.";

    private static final String UNREADABLE = "Could not read this message, so nothing was sent.";

    private static final String LOADING = "This message is still loading. Close this panel and try again in a "
            + "moment.";

    private static final String ACCURACY_NOTE = "AI can be wrong. Each answer uses your provider's tokens.";

    private static final String TRUNCATED_NOTE = "Only the first part of this long message was sent.";

    private static final String THINKING = "Weighing the dates.";

    private static final String THINKING_LABEL = "Thinking";

    private static final String SHOW_THINKING = "Show thinking";

    private static final String HIDE_THINKING = "Hide thinking";

    private static final String THOUGHT_PREFIX = "Thought for ";

    private static final String PARTIAL = "Ana asks for";

    private static final String COPY = "Copy";

    private static final String USE_AS_REPLY = "Use as reply";

    private static final String REGENERATE = "Regenerate";

    private static final String REGENERATED = "Second take.";

    private static final String ANSWER = "Ana is the account manager.";

    private static final String MESSAGE_ID = "1 2b5f-message";

    private static final String THREAD_CHIP = "Summarize thread";

    private static final String THREAD_SUMMARY = "Ana asked for the contract and Ben sent it.";

    private static final String REPLY_BODY = "Signed and sent back.";

    private static final String PROTECTED_BODY = "Protected text";

    private SharedPreferences preferences;

    private ProviderSettings settings;

    private RecordingChatCalls calls;

    private QueuedBackgroundExecutor backgroundExecutor;

    private Dialog dialog;

    @Before
    public void openSettings() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(ProviderFixtures.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.settings = ProviderFixtures.readableSettings(this.preferences);
        this.calls = new RecordingChatCalls();
        this.backgroundExecutor = new QueuedBackgroundExecutor();
        ChatFixtures.requestLog().clear();
        ChatFixtures.savedSummaries().clear();
    }

    @After
    public void clearSettings() {
        this.preferences.edit().clear().commit();
        ChatFixtures.requestLog().clear();
        ChatFixtures.savedSummaries().clear();
    }

    @Test
    public void singleMessageOffersNoThreadChip() {
        // when
        givenSummarized();

        // then
        assertEquals(0, countVisible(THREAD_CHIP));
    }

    @Test
    public void threadChipSendsEveryReadableMessageOldestFirst() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(threadMessage());
        this.calls.replyWith(ChatFixtures.success(THREAD_SUMMARY, ""));

        // when
        click(THREAD_CHIP);
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(this.calls.requests.size() - 1);
        assertEquals(2, sent.size());
        String request = ChatFixtures.content(sent.get(1));
        assertTrue(request.startsWith("Summarize this email thread."));
        assertTrue(request.indexOf(BODY) < request.indexOf(REPLY_BODY));
        assertTrue(request.contains("From: Ben <ben@example.com>"));
        assertFalse(request.contains(PROTECTED_BODY));
        assertEquals(1, countVisible(THREAD_SUMMARY));
        assertEquals(1, countVisible(THREAD_CHIP));
    }

    @Test
    public void selectionStartsWithTheThreadSummary() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(THREAD_SUMMARY, ""));

        // when
        givenPanel(selectedMessages());

        // then
        assertEquals(1, this.calls.requests.size());
        String request = ChatFixtures.content(this.calls.requests.get(0).get(1));
        assertTrue(request.startsWith("Summarize this email thread."));
        assertTrue(request.indexOf(BODY) < request.indexOf(REPLY_BODY));
        assertEquals(1, countVisible(THREAD_SUMMARY));
        assertEquals(0, countVisible(THREAD_CHIP));
    }

    @Test
    public void regeneratedSelectionSummaryResendsTheThread() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(THREAD_SUMMARY, ""));
        givenPanel(selectedMessages());
        this.calls.replyWith(ChatFixtures.success(REGENERATED, ""));

        // when
        click(REGENERATE);
        settle();

        // then
        assertEquals(2, this.calls.requests.size());
        assertTrue(ChatFixtures.content(this.calls.requests.get(1).get(1)).startsWith("Summarize this email thread."));
        assertEquals(1, countVisible(REGENERATED));
    }

    @Test
    public void selectionWithUnreadableKeySendsNothing() {
        // given
        givenProvider();
        this.settings = ProviderFixtures.unreadableSettings(this.preferences);

        // when
        givenPanel(selectedMessages());

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(KEY_UNREADABLE));
        assertFalse(texts().contains(RETRY));
    }

    @Test
    public void unreadableSelectionSendsNothing() {
        // given
        givenProvider();
        FixedMessage selection = new FixedMessage(BODY, false, false, MESSAGE_ID,
                Collections.singletonList(MessageFixtures.protectedThreadMessage("protected-id", 1_500L)));
        selection.startsWithThread = true;

        // when
        givenPanel(selection);

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(PROTECTED));
    }

    @Test
    public void followUpAfterThreadSummaryAsksAboutTheThread() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(threadMessage());
        this.calls.replyWith(ChatFixtures.success(THREAD_SUMMARY, ""));
        click(THREAD_CHIP);
        settle();
        this.calls.replyWith(ChatFixtures.success(ANSWER, ""));

        // when
        ask(FIRST_QUESTION);

        // then
        List<ChatMessage> sent = this.calls.requests.get(this.calls.requests.size() - 1);
        assertEquals(4, sent.size());
        assertTrue(ChatFixtures.content(sent.get(1)).startsWith("Summarize this email thread."));
        assertEquals(THREAD_SUMMARY, ChatFixtures.content(sent.get(2)));
        assertEquals(FIRST_QUESTION, ChatFixtures.content(sent.get(3)));
    }

    @Test
    public void reopenedThreadSummaryComesBackWithoutARequest() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(threadMessage());
        this.calls.replyWith(ChatFixtures.success(THREAD_SUMMARY, ""));
        click(THREAD_CHIP);
        settle();
        int sent = this.calls.requests.size();
        this.dialog.dismiss();
        givenPanel(threadMessage());

        // when
        click(THREAD_CHIP);
        settle();

        // then
        assertEquals(sent, this.calls.requests.size());
        assertEquals(1, countVisible(SUMMARY));
        assertEquals(1, countVisible(THREAD_SUMMARY));
    }

    @Test
    public void reopenedMessageShowsTheSavedConversationWithoutARequest() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.calls.replyWith(ChatFixtures.success(ANSWER, ""));
        ask(FIRST_QUESTION);
        int sent = this.calls.requests.size();
        this.dialog.dismiss();

        // when
        givenPanel(messageWithId(MESSAGE_ID));

        // then
        assertEquals(sent, this.calls.requests.size());
        assertEquals(1, countVisible(SUMMARY));
        assertEquals(1, countVisible(FIRST_QUESTION));
        assertEquals(1, countVisible(ANSWER));
        assertEquals(1, countVisible(REGENERATE));
        assertEquals(1, countVisible(ACCURACY_NOTE));
    }

    @Test
    public void savedSummarySurvivesAModelChange() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.dialog.dismiss();
        this.settings.setModel("model-b");

        // when
        givenPanel(messageWithId(MESSAGE_ID));

        // then
        assertEquals(1, this.calls.requests.size());
        assertEquals(1, countVisible(SUMMARY));
    }

    @Test
    public void otherMessageIsSummarizedAgain() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.dialog.dismiss();
        this.calls.replyWith(ChatFixtures.success(REGENERATED, ""));

        // when
        givenPanel(messageWithId("other-id"));

        // then
        assertEquals(2, this.calls.requests.size());
        assertEquals(1, countVisible(REGENERATED));
        assertEquals(0, countVisible(SUMMARY));
    }

    @Test
    public void followUpOnSavedConversationSendsTheSavedTurns() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.dialog.dismiss();
        givenPanel(messageWithId(MESSAGE_ID));

        // when
        ask(SECOND_QUESTION);

        // then
        List<ChatMessage> sent = this.calls.requests.get(this.calls.requests.size() - 1);
        assertEquals(4, sent.size());
        assertEquals(SUMMARY, ChatFixtures.content(sent.get(2)));
        assertEquals(SECOND_QUESTION, ChatFixtures.content(sent.get(3)));
    }

    @Test
    public void regeneratedSummaryReplacesTheSavedOne() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.dialog.dismiss();
        givenPanel(messageWithId(MESSAGE_ID));
        this.calls.replyWith(ChatFixtures.success(REGENERATED, ""));

        // when
        click(REGENERATE);
        settle();

        // then
        assertEquals(REGENERATED, ChatFixtures.savedSummaries().find(savedKey()).get(0).answer());
    }

    @Test
    public void quickPromptChipSendsItsTextAsAFollowUp() {
        // given
        this.settings.setQuickPrompts(Collections.singletonList(QuickPrompt.of("Tone", "What is the tone?")));
        givenSummarized();

        // when
        click("Tone");
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(this.calls.requests.size() - 1);
        assertEquals("What is the tone?", ChatFixtures.content(sent.get(sent.size() - 1)));
        assertEquals(1, countVisible("What is the tone?"));
    }

    @Test
    public void quickPromptChipsFollowTheBuiltInChips() {
        // given
        this.settings.setQuickPrompts(Collections.singletonList(QuickPrompt.of("Tone", "What is the tone?")));

        // when
        givenSummarized();

        // then
        List<String> shown = visibleTexts();
        assertTrue(shown.indexOf("Tone") > shown.indexOf("Translate"));
    }

    @Test
    public void answersShowTheTokensTheProviderReported() {
        // given
        givenProvider();
        this.calls.reportUsage(new TokenUsage(1200, 80, 1280));
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(message(BODY));
        this.calls.reportUsage(new TokenUsage(1300, 20, -1));

        // when
        ask(FIRST_QUESTION);

        // then
        assertEquals(1, countVisible("1280 tokens: 1200 prompt, 80 reply"));
        assertEquals(1, countVisible("1320 tokens: 1300 prompt, 20 reply"));
    }

    @Test
    public void answersWithoutReportedTokensShowNoUsageLine() {
        // when
        givenSummarized();

        // then
        for (String text : visibleTexts()) {
            assertFalse(text, text.endsWith("tokens") || text.contains("tokens:"));
        }
    }

    @Test
    public void totalOnlyUsageShowsTheTotal() {
        // given
        givenProvider();
        this.calls.reportUsage(new TokenUsage(-1, -1, 512));
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));

        // when
        givenPanel(message(BODY));

        // then
        assertEquals(1, countVisible("512 tokens"));
    }

    @Test
    public void savedConversationKeepsItsTokenUsage() {
        // given
        givenProvider();
        this.calls.reportUsage(new TokenUsage(1200, 80, 1280));
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(messageWithId(MESSAGE_ID));
        this.dialog.dismiss();

        // when
        givenPanel(messageWithId(MESSAGE_ID));

        // then
        assertEquals(1, countVisible("1280 tokens: 1200 prompt, 80 reply"));
    }

    @Test
    public void summaryQuestionAndRegenerateAreLoggedWithTheirKinds() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);

        // when
        click(REGENERATE);
        settle();

        // then
        assertEquals(Arrays.asList(RequestKind.REGENERATE_FOLLOW_UP, RequestKind.FOLLOW_UP, RequestKind.SUMMARY),
                ChatFixtures.loggedKinds());
    }

    @Test
    public void retriesAreLoggedAsTheTurnTheyRepeat() {
        // given
        givenProvider();
        this.calls.replyWith(ChatReply.failure(ChatFailure.UNREACHABLE));
        givenPanel(message(BODY));
        click(RETRY);
        settle();
        this.calls.replyWith(ChatReply.failure(ChatFailure.UNREACHABLE));
        ask(FIRST_QUESTION);

        // when
        click(RETRY);
        settle();

        // then
        assertEquals(
                Arrays.asList(RequestKind.FOLLOW_UP, RequestKind.FOLLOW_UP, RequestKind.SUMMARY, RequestKind.SUMMARY),
                ChatFixtures.loggedKinds());
    }

    @Test
    public void retryAfterAFailedSummarySendsTheSameSingleUserTurn() {
        // given
        givenProvider();
        this.calls.replyWith(ChatReply.failure(ChatFailure.UNREACHABLE));
        givenPanel(message(BODY));
        assertTrue(texts().contains(UNREACHABLE));

        // when
        click(RETRY);
        settle();

        // then
        assertEquals(2, this.calls.requests.size());
        assertSameMessages(this.calls.requests.get(0), this.calls.requests.get(1));
        assertEquals(2, this.calls.requests.get(1).size());
        assertTrue(texts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void retryAfterAFailedQuestionResendsThatQuestion() {
        // given
        givenSummarized();
        this.calls.replyWith(ChatReply.failure(ChatFailure.TIMEOUT));
        ask(FIRST_QUESTION);
        assertTrue(texts().contains(TIMEOUT));

        // when
        click(RETRY);
        settle();

        // then
        assertEquals(3, this.calls.requests.size());
        assertSameMessages(this.calls.requests.get(1), this.calls.requests.get(2));
        assertAlternating(this.calls.requests.get(2));
    }

    @Test
    public void anotherQuestionAfterAFailedOneLeavesTheFailedOneOut() {
        // given
        givenSummarized();
        this.calls.replyWith(ChatReply.failure(ChatFailure.TIMEOUT));
        ask(FIRST_QUESTION);

        // when
        ask(SECOND_QUESTION);

        // then
        List<ChatMessage> sent = this.calls.requests.get(2);
        assertAlternating(sent);
        assertEquals(4, sent.size());
        assertEquals(SECOND_QUESTION, ChatFixtures.content(sent.get(3)));
        for (ChatMessage message : sent) {
            assertFalse(ChatFixtures.content(message).contains(FIRST_QUESTION));
        }
        assertFalse(texts().contains(FIRST_QUESTION));
    }

    @Test
    public void historyAfterAnAnsweredQuestionKeepsBothTurns() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);

        // when
        ask(SECOND_QUESTION);

        // then
        List<ChatMessage> sent = this.calls.requests.get(2);
        assertAlternating(sent);
        assertEquals(6, sent.size());
        assertEquals(FIRST_QUESTION, ChatFixtures.content(sent.get(3)));
        assertEquals(SECOND_QUESTION, ChatFixtures.content(sent.get(5)));
    }

    @Test
    public void doubleTapOnRetrySendsOnce() {
        // given
        givenProvider();
        this.calls.replyWith(ChatReply.failure(ChatFailure.UNREACHABLE));
        givenPanel(message(BODY));
        View retry = find(RETRY);

        // when
        retry.performClick();
        retry.performClick();
        settle();

        // then
        assertEquals(2, this.calls.requests.size());
    }

    @Test
    public void doubleTapOnSendSendsOnce() {
        // given
        givenSummarized();
        questionField().setText(FIRST_QUESTION);
        View send = sendButton();

        // when
        send.performClick();
        send.performClick();
        settle();

        // then
        assertEquals(2, this.calls.requests.size());
    }

    @Test
    public void dismissalBeforeTheWorkerRunsSendsNothing() {
        // given
        givenProvider();
        openPanel(message(BODY));

        // when
        this.dialog.dismiss();
        settle();

        // then
        assertEquals(0, this.calls.requests.size());
        assertFalse(texts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void dismissalDuringARequestCancelsItAndUpdatesNothing() {
        // given
        givenProvider();
        this.calls.duringNextRequest(() -> this.dialog.dismiss());
        openPanel(message(BODY));

        // when
        settle();

        // then
        assertEquals(1, this.calls.cancellations());
        assertEquals(1, this.calls.requests.size());
        assertFalse(texts().contains(RecordingChatCalls.DEFAULT_ANSWER));
        assertFalse(texts().contains(ACCURACY_NOTE));
        LoggedRequest logged = ChatFixtures.requestLog().entries().get(0);
        assertTrue(logged.wasClosed());
        assertNull(logged.failure());
    }

    @Test
    public void stoppedAnswerSaysStoppedAndIsLoggedAsStopped() {
        // given
        givenSummarized();
        this.calls.duringNextRequest(() -> {
            this.calls.sendAnswer(PARTIAL);
            advance();
            pressStop();
        });

        // when
        ask(FIRST_QUESTION);
        settle();

        // then
        assertTrue(visibleTexts().contains(PARTIAL));
        List<String> shown = visibleTexts();
        assertTrue(shown.indexOf(PARTIAL) < shown.indexOf("Stopped"));
        assertTrue(shown.indexOf("Stopped") < shown.indexOf("Copy"));
        LoggedRequest logged = ChatFixtures.requestLog().entries().get(0);
        assertTrue(logged.wasStopped());
        assertNull(logged.failure());
    }

    @Test
    public void protectedMessageSendsNothing() {
        // given
        givenProvider();

        // when
        givenPanel(new FixedMessage(BODY, true, false));

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(PROTECTED));
    }

    @Test
    public void unreadableMessageSendsNothing() {
        // given
        givenProvider();

        // when
        givenPanel(new FixedMessage(BODY, false, true));

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(UNREADABLE));
    }

    @Test
    public void unreadableKeySendsNothing() {
        // given
        givenProvider();
        this.settings = ProviderFixtures.unreadableSettings(this.preferences);

        // when
        givenPanel(message(BODY));

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(KEY_UNREADABLE));
        assertTrue(texts().contains(OPEN_SETTINGS));
        assertFalse(texts().contains(RETRY));
    }

    @Test
    public void missingSettingsSendNothing() {
        // when
        givenPanel(message(BODY));

        // then
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(NOT_CONFIGURED));
        assertTrue(texts().contains(OPEN_SETTINGS));
    }

    @Test
    public void messageStillLoadingSendsNothing() {
        // given
        givenProvider();

        // when
        givenPanel(null);

        // then
        assertEquals(0, this.backgroundExecutor.pending());
        assertEquals(0, this.calls.requests.size());
        assertTrue(texts().contains(LOADING));
    }

    @Test
    public void chipSendsItsFullQuestion() {
        // given
        givenSummarized();

        // when
        click("Deadlines");
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(1);
        assertEquals("List every date and deadline in this email.", ChatFixtures.content(sent.get(sent.size() - 1)));
    }

    @Test
    public void summaryCarriesTheAccuracyNote() {
        // when
        givenSummarized();

        // then
        assertTrue(texts().contains(ACCURACY_NOTE));
        assertFalse(texts().contains(TRUNCATED_NOTE));
    }

    @Test
    public void longMessageCarriesTheTruncationNote() {
        // given
        givenProvider();
        String body = new String(new char[ChatFixtures.CONVERSATION_MAX_BODY_CHARS + 1]).replace('\0', 'a');

        // when
        givenPanel(message(body));

        // then
        assertTrue(texts().contains(TRUNCATED_NOTE));
    }

    @Test
    public void headerNamesTheModelAndTheDestinationHost() {
        // given
        givenProvider();

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(texts().contains("model-a on llm.example.com"));
    }

    @Test
    public void everyRequestUsesTheSnapshotTakenWhenThePanelOpened() {
        // given
        givenSummarized();
        this.settings.setModel("model-b");

        // when
        ask(FIRST_QUESTION);

        // then
        assertEquals(MODEL, this.calls.configs.get(1).model());
    }

    @Test
    public void customInstructionsReachTheSummaryPrompt() {
        // given
        givenProvider();
        this.settings.setCustomInstructions("Mention amounts first.");

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(ChatFixtures.content(this.calls.requests.get(0).get(0)).contains("Mention amounts first."));
    }

    @Test
    public void thinkingFillsLiveAndCollapsesWhenTheAnswerStarts() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, THINKING));
        List<String> whileThinking = new ArrayList<>();
        List<String> afterFirstAnswer = new ArrayList<>();
        int[] streamingLines = new int[1];
        this.calls.duringNextRequest(() -> {
            this.calls.sendThinking("Weighing ");
            advance();
            this.calls.sendThinking("the dates.");
            advance();
            whileThinking.addAll(visibleTexts());
            streamingLines[0] = ((TextView) find(THINKING)).getMaxLines();
            this.calls.sendAnswer("Ana asks");
            advance();
            afterFirstAnswer.addAll(visibleTexts());
        });

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(whileThinking.contains(THINKING_LABEL + ", 0 s"));
        assertTrue(whileThinking.contains(THINKING));
        assertEquals(2, streamingLines[0]);
        assertTrue(afterFirstAnswer.contains("Ana asks"));
        assertTrue(afterFirstAnswer.contains(THOUGHT_PREFIX + "0 s"));
        assertFalse(afterFirstAnswer.contains(THINKING));
        assertTrue(visibleTexts().contains(SUMMARY));
        assertFalse(visibleTexts().contains(THINKING));
    }

    @Test
    public void collapsedThinkingExpandsOnTap() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, THINKING));
        givenPanel(message(BODY));
        View header = find(thoughtHeader());
        CharSequence collapsedDescription = header.getContentDescription();

        // when
        header.performClick();

        // then
        assertEquals(SHOW_THINKING, collapsedDescription.toString());
        assertEquals(HIDE_THINKING, header.getContentDescription().toString());
        assertTrue(visibleTexts().contains(THINKING));
        assertEquals(Integer.MAX_VALUE, ((TextView) find(THINKING)).getMaxLines());
        assertTrue(visibleTexts().contains(thoughtHeader()));
    }

    @Test
    public void thinkingHeaderCountsSecondsUntilTheAnswerStarts() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, THINKING));
        List<String> afterTwoSeconds = new ArrayList<>();
        List<String> afterAnswer = new ArrayList<>();
        this.calls.duringNextRequest(() -> {
            this.calls.sendThinking(THINKING);
            advance();
            ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS);
            afterTwoSeconds.addAll(visibleTexts());
            this.calls.sendAnswer("Ana asks");
            advance();
            ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS);
            afterAnswer.addAll(visibleTexts());
        });

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(afterTwoSeconds.contains(THINKING_LABEL + ", 2 s"));
        assertTrue(afterAnswer.contains(THOUGHT_PREFIX + "2 s"));
        assertTrue(visibleTexts().contains(THOUGHT_PREFIX + "2 s"));
        for (String text : afterAnswer) {
            assertFalse(text.startsWith(THINKING_LABEL + ", "));
        }
    }

    @Test
    public void unresolvableHostIsNamedInTheError() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.hostNotFound("llm.example.invalid"));

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(texts().contains("Could not find llm.example.invalid. Check the base URL."));
    }

    @Test
    public void refusedPlainHttpSaysItWorksOnlyOnYourOwnNetwork() {
        // given
        givenProvider();
        this.calls.replyWith(ChatReply.failure(ChatFailure.CLEARTEXT_NOT_ALLOWED));

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(texts()
            .contains("The base URL must use https. Plain http works only for addresses on your own network."));
    }

    @Test
    public void replyWithoutThinkingShowsNoThinkingBlock() {
        // when
        givenSummarized();

        // then
        assertFalse(visibleTexts().contains(THINKING_LABEL));
        assertFalse(visibleTexts().contains(SHOW_THINKING));
    }

    @Test
    public void thinkingIsNeverSentBack() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, THINKING));
        givenPanel(message(BODY));

        // when
        ask(FIRST_QUESTION);

        // then
        for (ChatMessage sent : this.calls.requests.get(1)) {
            assertFalse(ChatFixtures.content(sent).contains(THINKING));
        }
        assertEquals(SUMMARY, ChatFixtures.content(this.calls.requests.get(1).get(2)));
    }

    @Test
    public void streamedTextIsCoalescedIntoOneUpdatePerInterval() {
        // given
        givenProvider();
        List<String> beforeInterval = new ArrayList<>();
        List<String> afterInterval = new ArrayList<>();
        this.calls.duringNextRequest(() -> {
            this.calls.sendAnswer("a");
            advance();
            this.calls.sendAnswer("b");
            ShadowLooper.idleMainLooper();
            for (int index = 1; index < 50; index++) {
                this.calls.sendAnswer("b");
                ShadowLooper.idleMainLooper();
            }
            beforeInterval.addAll(visibleTexts());
            advance();
            afterInterval.addAll(visibleTexts());
        });

        // when
        givenPanel(message(BODY));

        // then
        assertTrue(beforeInterval.contains("ab"));
        assertTrue(afterInterval.contains("a" + new String(new char[50]).replace('\0', 'b')));
    }

    @Test
    public void sendTurnsIntoStopWhileARequestRuns() {
        // given
        givenSummarized();
        List<View> during = new ArrayList<>();
        this.calls.duringNextRequest(() -> {
            during.add(findDescription(this.dialog.getWindow().getDecorView(), "Stop"));
            during.add(findDescription(this.dialog.getWindow().getDecorView(), "Send"));
        });

        // when
        ask(FIRST_QUESTION);

        // then
        assertNotNull(during.get(0));
        assertNull(during.get(1));
        assertNotNull(sendButton());
    }

    @Test
    public void stopKeepsTheTextSoFarAsTheCommittedAnswer() {
        // given
        givenProvider();
        this.calls.duringNextRequest(() -> {
            this.calls.sendAnswer(PARTIAL);
            advance();
            pressStop();
        });
        givenPanel(message(BODY));

        // when
        ask(FIRST_QUESTION);

        // then
        assertTrue(visibleTexts().contains(PARTIAL));
        assertTrue(visibleTexts().contains(COPY));
        List<ChatMessage> sent = this.calls.requests.get(1);
        assertAlternating(sent);
        assertEquals(PARTIAL, ChatFixtures.content(sent.get(2)));
        assertEquals(FIRST_QUESTION, ChatFixtures.content(sent.get(3)));
    }

    @Test
    public void stoppedAnswerCanBeRegenerated() {
        // given
        givenSummarized();
        this.calls.duringNextRequest(() -> {
            this.calls.sendAnswer(PARTIAL);
            advance();
            pressStop();
        });
        ask(FIRST_QUESTION);

        // when
        click(REGENERATE);
        settle();

        // then
        assertEquals(3, this.calls.requests.size());
        assertSameMessages(this.calls.requests.get(1), this.calls.requests.get(2));
        assertFalse(visibleTexts().contains(PARTIAL));
        assertTrue(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void stopBeforeAnyTextPutsTheQuestionBackInTheField() {
        // given
        givenSummarized();
        this.calls.duringNextRequest(this::pressStop);

        // when
        ask(FIRST_QUESTION);

        // then
        assertEquals(FIRST_QUESTION, questionField().getText().toString());
        assertEquals(1, countVisible(FIRST_QUESTION));
        assertEquals(1, this.calls.cancellations());
        assertNotNull(sendButton());
        assertFalse(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void followUpTooLargeBeforeAnyTextKeepsRegenerateOnTheSummary() {
        // given
        givenSummarized();
        this.calls.replyWith(ChatReply.failure(ChatFailure.TOO_LARGE));

        // when
        ask(FIRST_QUESTION);

        // then
        assertEquals(1, countVisible(REGENERATE));
        assertEquals(FIRST_QUESTION, questionField().getText().toString());
        assertEquals(1, countVisible(FIRST_QUESTION));
    }

    @Test
    public void stopBeforeTheSummaryOffersRetry() {
        // given
        givenProvider();
        this.calls.duringNextRequest(this::pressStop);

        // when
        givenPanel(message(BODY));

        // then
        TextView stopped = (TextView) find("Stopped");
        PanelStyle style = new PanelStyle(this.dialog.getContext());
        assertEquals(style.secondaryText(), stopped.getCurrentTextColor());
        assertNotEquals(style.danger(), stopped.getCurrentTextColor());
        View retry = find(RETRY);
        ViewGroup.MarginLayoutParams row = (ViewGroup.MarginLayoutParams) ((View) retry.getParent()).getLayoutParams();
        assertEquals(-retry.getPaddingStart(), row.getMarginStart());
        click(RETRY);
        settle();
        assertTrue(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void brokenStreamKeepsThePartialWithRetryThatReplacesIt() {
        // given
        givenSummarized();
        this.calls.replyWith(ChatFixtures.withPartial(ChatReply.failure(ChatFailure.UNREACHABLE), PARTIAL, ""));
        ask(FIRST_QUESTION);
        assertTrue(visibleTexts().contains(PARTIAL));
        assertTrue(visibleTexts().contains(UNREACHABLE));
        assertEquals(1, countVisible(COPY));
        this.calls.replyWith(ChatFixtures.success("Full answer.", ""));

        // when
        click(RETRY);
        settle();

        // then
        assertFalse(visibleTexts().contains(PARTIAL));
        assertTrue(visibleTexts().contains("Full answer."));
        assertSameMessages(this.calls.requests.get(1), this.calls.requests.get(2));
        assertEquals(1, countVisible(FIRST_QUESTION));
    }

    @Test
    public void regenerateIsOnlyOnTheLastAnswerAndResendsAValidHistory() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);
        assertEquals(1, countVisible(REGENERATE));
        assertEquals(2, countVisible(COPY));
        this.calls.replyWith(ChatFixtures.success("Second take.", ""));

        // when
        click(REGENERATE);
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(2);
        assertSameMessages(this.calls.requests.get(1), sent);
        assertAlternating(sent);
        assertFalse(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
        assertTrue(visibleTexts().contains("Second take."));
        ask(SECOND_QUESTION);
        List<ChatMessage> next = this.calls.requests.get(3);
        assertAlternating(next);
        assertEquals("Second take.", ChatFixtures.content(next.get(4)));
    }

    @Test
    public void regenerateFailureBeforeAnyTokenRestoresTheAnswerAndRetryRegeneratesOnce() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);
        this.calls.replyWith(ChatReply.failure(ChatFailure.UNREACHABLE));
        click(REGENERATE);
        settle();
        List<String> afterFailure = visibleTexts();
        this.calls.replyWith(ChatFixtures.success(REGENERATED, ""));

        // when
        click(RETRY);
        settle();

        // then
        assertTrue(afterFailure.contains(RecordingChatCalls.DEFAULT_ANSWER));
        assertTrue(afterFailure.contains(UNREACHABLE));
        assertEquals(1, Collections.frequency(afterFailure, REGENERATE));
        assertEquals(4, this.calls.requests.size());
        assertSameMessages(this.calls.requests.get(1), this.calls.requests.get(2));
        assertSameMessages(this.calls.requests.get(1), this.calls.requests.get(3));
        assertFalse(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
        assertEquals(1, countVisible(REGENERATED));
        assertEquals(1, countVisible(FIRST_QUESTION));
        ask(SECOND_QUESTION);
        List<ChatMessage> next = this.calls.requests.get(4);
        assertAlternating(next);
        assertEquals(REGENERATED, ChatFixtures.content(next.get(4)));
    }

    @Test
    public void regenerateKeepsTheAnswerUntilTheFirstTokenThenReplacesItOnce() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);
        List<Boolean> previousShown = new ArrayList<>();
        this.calls.duringNextRequest(() -> {
            previousShown.add(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
            this.calls.sendAnswer(REGENERATED);
            advance();
            previousShown.add(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
        });
        this.calls.replyWith(ChatFixtures.success(REGENERATED, ""));

        // when
        click(REGENERATE);
        settle();

        // then
        assertEquals(Arrays.asList(true, false), previousShown);
        assertFalse(visibleTexts().contains(RecordingChatCalls.DEFAULT_ANSWER));
        assertEquals(1, countVisible(REGENERATED));
        assertEquals(1, countVisible(FIRST_QUESTION));
        assertEquals(1, countVisible(REGENERATE));
        assertEquals(2, countVisible(COPY));
        ask(SECOND_QUESTION);
        List<ChatMessage> next = this.calls.requests.get(3);
        assertAlternating(next);
        assertEquals(REGENERATED, ChatFixtures.content(next.get(4)));
    }

    @Test
    public void stopBeforeAnyTokenKeepsTheAnswerBeingRegenerated() {
        // given
        givenSummarized();
        this.calls.duringNextRequest(this::pressStop);

        // when
        click(REGENERATE);
        settle();

        // then
        assertTrue(visibleTexts().contains(SUMMARY));
        assertEquals(1, countVisible(REGENERATE));
        assertEquals(1, countVisible(ACCURACY_NOTE));
        assertTrue(questionField().isEnabled());
    }

    @Test
    public void onePanelSendsOneSessionAndANewPanelGetsAnother() {
        // given
        givenSummarized();
        ask(FIRST_QUESTION);
        List<String> firstPanel = new ArrayList<>();
        for (ProviderConfig config : this.calls.configs) {
            firstPanel.add(config.sessionId());
        }

        // when
        givenPanel(message(SECOND_QUESTION));

        // then
        assertEquals(2, firstPanel.size());
        assertTrue(firstPanel.get(0), firstPanel.get(0).matches("ses_[0-9a-f]{32}"));
        assertEquals(firstPanel.get(0), firstPanel.get(1));
        String secondPanel = this.calls.configs.get(this.calls.configs.size() - 1).sessionId();
        assertTrue(secondPanel.matches("ses_[0-9a-f]{32}"));
        assertFalse(firstPanel.get(0).equals(secondPanel));
    }

    @Test
    public void regeneratingTheSummaryResendsTheFirstRequest() {
        // given
        givenSummarized();

        // when
        click(REGENERATE);
        settle();

        // then
        assertSameMessages(this.calls.requests.get(0), this.calls.requests.get(1));
        assertFalse(visibleTexts().contains(SUMMARY));
        assertEquals(1, countVisible(ACCURACY_NOTE));
    }

    @Test
    public void copyPutsTheShownTextWithoutMarkdownOnTheClipboard() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success("**Ana** asks.", ""));
        givenPanel(message(BODY));

        // when
        click(COPY);

        // then
        ClipboardManager clipboard = (ClipboardManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.CLIPBOARD_SERVICE);
        assertEquals("Ana asks.", clipboard.getPrimaryClip().getItemAt(0).getText().toString());
        assertEquals("Copied", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void useAsReplyOpensAReplyWithTheShownTextWithoutMarkdown() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success("**Ana** asks.", ""));
        FixedMessage source = new FixedMessage(BODY, false, false);
        givenPanel(source);

        // when
        click(USE_AS_REPLY);

        // then
        assertEquals(Collections.singletonList("Ana asks."), source.replies);
        assertNotNull(source.replyActivity);
        assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void useAsReplyOnAFollowUpAnswerSendsThatAnswer() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        FixedMessage source = new FixedMessage(BODY, false, false);
        givenPanel(source);
        this.calls.replyWith(ChatFixtures.success(ANSWER, ""));
        ask(FIRST_QUESTION);

        // when
        lastVisible(USE_AS_REPLY).performClick();

        // then
        assertEquals(Collections.singletonList(ANSWER), source.replies);
    }

    @Test
    public void useAsReplyShowsAToastWhenTheReplyCannotOpen() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        FixedMessage source = new FixedMessage(BODY, false, false);
        source.replyOpens = false;
        givenPanel(source);

        // when
        click(USE_AS_REPLY);

        // then
        assertEquals(Collections.singletonList(SUMMARY), source.replies);
        assertEquals("Couldn't open a reply", ShadowToast.getTextOfLatestToast());
    }

    @Test
    @Config(sdk = 33)
    public void copyLeavesTheConfirmationToTheSystemFromAndroid13() {
        // given
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(message(BODY));

        // when
        click(COPY);

        // then
        ClipboardManager clipboard = (ClipboardManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.CLIPBOARD_SERVICE);
        assertEquals(SUMMARY, clipboard.getPrimaryClip().getItemAt(0).getText().toString());
        assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void closingThePanelMidStreamCancelsAndUpdatesNothingLater() {
        // given
        givenProvider();
        this.calls.duringNextRequest(() -> {
            this.calls.sendAnswer(PARTIAL);
            advance();
            this.dialog.dismiss();
            this.calls.sendAnswer(" late");
            advance();
        });

        // when
        givenPanel(message(BODY));

        // then
        assertEquals(1, this.calls.cancellations());
        assertFalse(texts().contains(PARTIAL + " late"));
        assertFalse(texts().contains(RecordingChatCalls.DEFAULT_ANSWER));
    }

    @Test
    public void translateChipAsksForTheDeviceLanguage() {
        // given
        givenSummarized();

        // when
        click("Translate");
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(1);
        assertEquals("Translate this email into English.", ChatFixtures.content(sent.get(sent.size() - 1)));
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    public void fourChipsFitANarrowScreenAtTheLargestFontScale() {
        // given
        RuntimeEnvironment.setFontScale(2.0f);
        givenSummarized();
        WrappingRow chips = (WrappingRow) findType(this.dialog.getWindow().getDecorView(), WrappingRow.class);
        int width = Math.round(320 * RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density);

        // when
        chips.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        chips.layout(0, 0, width, chips.getMeasuredHeight());

        // then
        assertEquals(4, chips.getChildCount());
        for (int index = 0; index < chips.getChildCount(); index++) {
            View chip = chips.getChildAt(index);
            assertTrue(chip.getLeft() >= 0);
            assertTrue(chip.getRight() <= width);
            assertTrue(chip.getBottom() <= chips.getMeasuredHeight());
        }
    }

    @Test
    public void keyboardSendActionSendsTheQuestion() {
        // given
        givenSummarized();
        questionField().setText(FIRST_QUESTION);

        // when
        questionField().onEditorAction(EditorInfo.IME_ACTION_SEND);
        settle();

        // then
        List<ChatMessage> sent = this.calls.requests.get(1);
        assertEquals(FIRST_QUESTION, ChatFixtures.content(sent.get(sent.size() - 1)));
    }

    @Test
    public void questionFieldIsMultiLineWithASendKey() {
        // given
        givenSummarized();
        EditorInfo info = new EditorInfo();

        // when
        questionField().onCreateInputConnection(info);

        // then
        assertEquals(EditorInfo.IME_ACTION_SEND, info.imeOptions & EditorInfo.IME_MASK_ACTION);
        assertEquals(0, info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION);
        assertTrue((questionField().getInputType() & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0);
    }

    @Test
    public void retryWaitReadsInFullWords() {
        // given
        SummaryStrings strings = new SummaryStrings(RuntimeEnvironment.getApplication());

        // when
        String one = strings.failure(ChatFixtures.rateLimited(429, "", 1), MODEL);
        String many = strings.failure(ChatFixtures.rateLimited(429, "", 30), MODEL);
        String minutes = strings.failure(ChatFixtures.rateLimited(429, "", 90), MODEL);

        // then
        assertEquals("The provider is limiting requests. Retry in 1 second.", one);
        assertEquals("The provider is limiting requests. Retry in 30 seconds.", many);
        assertEquals("The provider is limiting requests. Retry in 2 minutes.", minutes);
    }

    private void givenProvider() {
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setModel(MODEL);
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
    }

    private void givenSummarized() {
        givenProvider();
        this.calls.replyWith(ChatFixtures.success(SUMMARY, ""));
        givenPanel(message(BODY));
        assertTrue(texts().contains(SUMMARY));
    }

    private void givenPanel(MessageSource source) {
        openPanel(source);
        settle();
    }

    private void openPanel(MessageSource source) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new SummaryPanel(activity, source, ChatFixtures.backend(this.settings, this.calls, this.backgroundExecutor))
            .open();
        this.dialog = ShadowDialog.getLatestDialog();
        assertNotNull(this.dialog);
    }

    private void ask(String text) {
        questionField().setText(text);
        sendButton().performClick();
        settle();
    }

    private void settle() {
        do {
            this.backgroundExecutor.runAll();
            ShadowLooper.idleMainLooper();
        } while (this.backgroundExecutor.pending() > 0);
    }

    private static void advance() {
        ShadowLooper.idleMainLooper(ChatFixtures.MIN_FLUSH_INTERVAL_MS * 4, TimeUnit.MILLISECONDS);
    }

    private void pressStop() {
        ShadowLooper.idleMainLooper(ViewConfiguration.getDoubleTapTimeout(), TimeUnit.MILLISECONDS);
        View stop = findDescription(this.dialog.getWindow().getDecorView(), "Stop");
        assertNotNull(stop);
        stop.performClick();
    }

    private List<String> visibleTexts() {
        List<String> texts = new ArrayList<>();
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && isVisible(view)) {
                texts.add(((TextView) view).getText().toString());
            }
        }
        return texts;
    }

    private int countVisible(String text) {
        int count = 0;
        for (String shown : visibleTexts()) {
            if (shown.equals(text)) {
                count++;
            }
        }
        return count;
    }

    private static boolean isVisible(View view) {
        View current = view;
        while (current != null) {
            if (current.getVisibility() != View.VISIBLE) {
                return false;
            }
            current = (current.getParent() instanceof View) ? (View) current.getParent() : null;
        }
        return true;
    }

    private String thoughtHeader() {
        for (String text : visibleTexts()) {
            if (text.startsWith(THOUGHT_PREFIX)) {
                return text;
            }
        }
        throw new AssertionError(THOUGHT_PREFIX);
    }

    private void click(String text) {
        find(text).performClick();
    }

    private View find(String text) {
        View found = findText(this.dialog.getWindow().getDecorView(), text);
        assertNotNull(text, found);
        return found;
    }

    private View lastVisible(String text) {
        View found = null;
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && text.equals(((TextView) view).getText().toString()) && isVisible(view)) {
                found = view;
            }
        }
        assertNotNull(text, found);
        return found;
    }

    private EditText questionField() {
        return (EditText) findType(this.dialog.getWindow().getDecorView(), EditText.class);
    }

    private View sendButton() {
        return findDescription(this.dialog.getWindow().getDecorView(), "Send");
    }

    private List<String> texts() {
        return ViewTexts.texts(this.dialog.getWindow().getDecorView());
    }

    private static MessageSource message(String body) {
        return new FixedMessage(body, false, false);
    }

    private static MessageSource messageWithId(String messageId) {
        return new FixedMessage(BODY, false, false, messageId);
    }

    private static MessageSource threadMessage() {
        return new FixedMessage(BODY, false, false, MESSAGE_ID,
                Arrays.asList(MessageFixtures.threadMessage("Ben <ben@example.com>", REPLY_BODY, "reply-id", 2_000L),
                        MessageFixtures.protectedThreadMessage("protected-id", 1_500L),
                        MessageFixtures.threadMessage("Ana <ana@example.com>", BODY, MESSAGE_ID, 1_000L)));
    }

    private static MessageSource selectedMessages() {
        FixedMessage selection = (FixedMessage) threadMessage();
        selection.startsWithThread = true;
        return selection;
    }

    private static String savedKey() {
        return SavedSummaries.keyFor(MessageFixtures.email("Ana <ana@example.com>", "Contract", BODY, MESSAGE_ID));
    }

    private static void assertSameMessages(List<ChatMessage> expected, List<ChatMessage> actual) {
        assertEquals(expected.size(), actual.size());
        for (int index = 0; index < expected.size(); index++) {
            assertEquals(ChatFixtures.role(expected.get(index)), ChatFixtures.role(actual.get(index)));
            assertEquals(ChatFixtures.content(expected.get(index)), ChatFixtures.content(actual.get(index)));
        }
    }

    private static void assertAlternating(List<ChatMessage> messages) {
        assertEquals(ChatFixtures.SYSTEM, ChatFixtures.role(messages.get(0)));
        for (int index = 1; index < messages.size(); index++) {
            String expected = (index % 2 == 1) ? ChatMessage.USER : ChatFixtures.ASSISTANT;
            assertEquals(expected, ChatFixtures.role(messages.get(index)));
        }
        assertEquals(ChatMessage.USER, ChatFixtures.role(messages.get(messages.size() - 1)));
    }

    private static View findText(View root, String text) {
        for (View view : allViews(root)) {
            if (view instanceof TextView && text.equals(((TextView) view).getText().toString())
                    && view.getVisibility() == View.VISIBLE) {
                return view;
            }
        }
        return null;
    }

    private static View findType(View root, Class<?> type) {
        for (View view : allViews(root)) {
            if (type.isInstance(view)) {
                return view;
            }
        }
        return null;
    }

    private static View findDescription(View root, String description) {
        for (View view : allViews(root)) {
            if (description.equals(view.getContentDescription())) {
                return view;
            }
        }
        return null;
    }

    private static List<View> allViews(View root) {
        List<View> views = new ArrayList<>();
        views.add(root);
        for (int next = 0; next < views.size(); next++) {
            View view = views.get(next);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int index = 0; index < group.getChildCount(); index++) {
                    views.add(group.getChildAt(index));
                }
            }
        }
        return views;
    }

    private static final class FixedMessage implements MessageSource, MessageFields {

        private final String body;

        private final boolean rightsProtected;

        private final boolean failing;

        private final String messageId;

        private final List<MessageFields> thread;

        private final List<String> replies = new ArrayList<>();

        private Activity replyActivity;

        private boolean replyOpens = true;

        private boolean startsWithThread;

        FixedMessage(String body, boolean rightsProtected, boolean failing) {
            this(body, rightsProtected, failing, null);
        }

        FixedMessage(String body, boolean rightsProtected, boolean failing, String messageId) {
            this(body, rightsProtected, failing, messageId, Collections.emptyList());
        }

        FixedMessage(String body, boolean rightsProtected, boolean failing, String messageId,
                List<MessageFields> thread) {
            this.body = body;
            this.rightsProtected = rightsProtected;
            this.failing = failing;
            this.messageId = messageId;
            this.thread = thread;
        }

        @Override
        public MessageRead read() {
            return MessageRead.from(this);
        }

        @Override
        public boolean openReply(Activity activity, String body) {
            this.replyActivity = activity;
            this.replies.add(body);
            return this.replyOpens;
        }

        @Override
        public boolean hasThread() {
            return !this.startsWithThread && this.thread.size() > 1;
        }

        @Override
        public boolean startsWithThread() {
            return this.startsWithThread;
        }

        @Override
        public ThreadRead readThread() {
            return ThreadRead.from("thread-1", this.thread);
        }

        @Override
        public boolean isRightsProtected() {
            return this.rightsProtected;
        }

        @Override
        public boolean isEncrypted() {
            return false;
        }

        @Override
        public boolean isSignedOrEncrypted() {
            return false;
        }

        @Override
        public boolean isSmimeUnpacked() {
            return false;
        }

        @Override
        public String sender() {
            return content("Ana <ana@example.com>");
        }

        @Override
        public String subject() {
            return content("Contract");
        }

        @Override
        public String fullBody() {
            return content(this.body);
        }

        @Override
        public String trimmedBody() {
            return content(null);
        }

        @Override
        public String snippet() {
            return content(null);
        }

        @Override
        public boolean isHtml() {
            return false;
        }

        @Override
        public String messageId() {
            return this.messageId;
        }

        @Override
        public long sentTimestamp() {
            return 0L;
        }

        private String content(String value) {
            if (this.failing) {
                throw new IllegalStateException("body unavailable");
            }
            return value;
        }

    }

}
