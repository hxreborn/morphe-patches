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
import java.util.List;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.outlook.settings.PatchesMenu;
import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatBackend;
import app.hxreborn.extension.outlook.summarize.chat.ChatFailure;
import app.hxreborn.extension.outlook.summarize.chat.ChatMessage;
import app.hxreborn.extension.outlook.summarize.chat.ChatReply;
import app.hxreborn.extension.outlook.summarize.chat.ChatRequest;
import app.hxreborn.extension.outlook.summarize.chat.Conversation;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.chat.SavedSummaries;
import app.hxreborn.extension.outlook.summarize.chat.SavedTurn;
import app.hxreborn.extension.outlook.summarize.chat.TokenUsage;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.message.MessageStatus;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;
import app.hxreborn.extension.outlook.summarize.provider.QuickPrompt;
import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class SummaryPanel {

    private static final float MAX_HEIGHT_FRACTION = 0.85f;

    private static final int HANDLE_VERTICAL_PADDING_DP = 8;

    private static final int HEADER_END_PADDING_DP = 4;

    private static final int TRANSCRIPT_BOTTOM_PADDING_DP = 16;

    private static final int ENTRY_GAP_DP = 16;

    private static final int NOTE_GAP_DP = 8;

    private static final int QUESTION_RADIUS_DP = 16;

    private static final int QUESTION_HORIZONTAL_PADDING_DP = 12;

    private static final int QUESTION_VERTICAL_PADDING_DP = 8;

    private static final int QUESTION_START_MARGIN_DP = 48;

    private static final int PROGRESS_SIZE_DP = 20;

    private static final int PROGRESS_GAP_DP = 12;

    private static final int FIELD_RADIUS_DP = 24;

    private static final int FIELD_HORIZONTAL_PADDING_DP = 16;

    private static final int FIELD_VERTICAL_PADDING_DP = 12;

    private static final int FIELD_MAX_LINES = 4;

    private static final int INPUT_VERTICAL_PADDING_DP = 8;

    private static final int INPUT_END_PADDING_DP = 4;

    private static final int BOTTOM_SLOP_DP = 24;

    private final Activity activity;

    private final MessageSource message;

    private final ChatBackend backend;

    private final Dialog dialog;

    private final Context context;

    private final PanelStyle style;

    private final SummaryStrings strings;

    private final String replyLanguage;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Application.ActivityLifecycleCallbacks ownerLifecycle;

    private final List<AnswerEntry> answers = new ArrayList<>();

    private final String sessionId = ProviderConfig.newSessionId();

    private final LinearLayout root;

    private final LinearLayout sheet;

    private final ScrollView scroll;

    private final LinearLayout entries;

    private final WrappingRow suggestions;

    private final LinearLayout status;

    private final TextView destination;

    private final EditText question;

    private final ImageButton send;

    private final Drawable sendIcon;

    private final Drawable stopIcon;

    private ProviderConfig config;

    private Conversation conversation;

    private String savedKey;

    private Button threadChip;

    private boolean threadMode;

    private AnswerEntry pending;

    private AnswerEntry regenerating;

    private ChatRequest activeRequest;

    private int generation;

    private long requestStartedAt;

    private boolean running;

    private boolean followStream = true;

    private volatile boolean dismissed;

    private int insetLeft;

    private int insetTop;

    private int insetRight;

    private int insetBottom;

    SummaryPanel(Activity activity, MessageSource message, ChatBackend backend) {
        this.activity = activity;
        this.message = message;
        this.backend = backend;
        this.dialog = new Dialog(activity, PanelStyle.sheetTheme()) {
            @Override
            public void dismiss() {
                release();
                super.dismiss();
            }
        };
        PanelStyle.applyHostTheme(this.dialog.getContext());
        this.context = this.dialog.getContext();
        this.style = new PanelStyle(this.context);
        this.strings = new SummaryStrings(activity);
        this.replyLanguage = Conversation.replyLanguage();
        this.ownerLifecycle = new ActivityCallbacksAdapter() {
            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed == SummaryPanel.this.activity) {
                    SummaryPanel.this.dialog.dismiss();
                }
            }
        };
        this.sheet = new LinearLayout(this.context);
        this.scroll = new ScrollView(this.context);
        this.entries = new LinearLayout(this.context);
        this.suggestions = new WrappingRow(this.context);
        this.status = new LinearLayout(this.context);
        this.destination = this.style.note("");
        this.question = new EditText(this.context) {
            @Override
            public InputConnection onCreateInputConnection(EditorInfo info) {
                InputConnection connection = super.onCreateInputConnection(info);
                info.imeOptions &= ~EditorInfo.IME_FLAG_NO_ENTER_ACTION;
                return connection;
            }
        };
        this.send = this.style.iconButton(PanelStyle.sendIcon(), this.style.accent(), this.strings.send());
        this.sendIcon = this.send.getDrawable();
        this.stopIcon = this.style.icon(PanelStyle.stopIcon(), this.style.accent());
        this.root = buildRoot();
    }

    public static void show(Activity activity, MessageSource message) {
        new SummaryPanel(activity, message, ChatBackend.forContext(activity)).open();
    }

    void open() {
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.dialog.setTitle(this.strings.action());
        this.dialog.setContentView(this.root);
        configureWindow(this.dialog.getWindow());
        this.dialog.show();
        this.activity.getApplication().registerActivityLifecycleCallbacks(this.ownerLifecycle);
        startSummary();
    }

    private void startSummary() {
        if (this.message == null) {
            showError(this.strings.messageLoading(), null, false);
            return;
        }
        AnswerEntry entry = beginTurn(null, null, RequestKind.SUMMARY);
        int requestGeneration = this.generation;
        ChatRequest chatRequest = this.activeRequest;
        boolean startsWithThread = this.message.startsWithThread();
        this.backend.runInBackground(() -> {
            if (chatRequest.isClosed()) {
                return;
            }
            ProviderConfig snapshot = this.backend.settings().readConfig().withSession(this.sessionId);
            String systemPrompt = this.backend.settings().systemPrompt();
            post(requestGeneration, () -> showDestination(snapshot));
            ChatFailure blocked = ChatBackend.failureBeforeSending(snapshot);
            if (startsWithThread) {
                runThreadSummary(requestGeneration, entry, chatRequest, snapshot, systemPrompt, blocked, null, null);
                return;
            }
            if (blocked != null) {
                MessageRead read = this.message.read();
                if (read.status() != MessageStatus.READABLE || !restoreSaved(requestGeneration, entry,
                        SavedSummaries.keyFor(read.email()), newConversation(read, systemPrompt, snapshot))) {
                    post(requestGeneration, () -> showReply(entry, ChatReply.failure(blocked), TokenUsage.NONE));
                }
                return;
            }
            if (chatRequest.isClosed()) {
                return;
            }
            MessageRead read = this.message.read();
            if (read.status() != MessageStatus.READABLE) {
                post(requestGeneration, () -> showMessageError(read.status()));
                return;
            }
            String key = SavedSummaries.keyFor(read.email());
            Conversation started = newConversation(read, systemPrompt, snapshot);
            if (restoreSaved(requestGeneration, entry, key, started)) {
                return;
            }
            post(requestGeneration, () -> useConversation(started, key));
            ChatReply reply = streamReply(snapshot, started.messages(), chatRequest);
            TokenUsage usage = TokenUsage.of(chatRequest.lastExchange());
            post(requestGeneration, () -> showReply(entry, reply, usage));
        });
    }

    private Conversation newConversation(MessageRead read, String systemPrompt, ProviderConfig snapshot) {
        return new Conversation(read.email(), this.replyLanguage, systemPrompt, snapshot.customInstructions());
    }

    private void summarizeThread() {
        if (this.running || this.dismissed || !isReady()) {
            return;
        }
        discardPending();
        appendQuestion(this.strings.threadChip());
        Conversation previous = this.conversation;
        String previousKey = this.savedKey;
        this.threadMode = true;
        this.threadChip.setVisibility(View.GONE);
        this.conversation = null;
        this.savedKey = null;
        startThreadSummary(previous, previousKey);
    }

    private void startThreadSummary(Conversation previous, String previousKey) {
        AnswerEntry entry = beginTurn(null, null, RequestKind.SUMMARY);
        int requestGeneration = this.generation;
        ChatRequest chatRequest = this.activeRequest;
        ProviderConfig snapshot = this.config;
        this.backend.runInBackground(() -> {
            if (chatRequest.isClosed()) {
                return;
            }
            runThreadSummary(requestGeneration, entry, chatRequest, snapshot, this.backend.settings().systemPrompt(),
                    null, previous, previousKey);
        });
    }

    private void runThreadSummary(int requestGeneration, AnswerEntry entry, ChatRequest chatRequest,
            ProviderConfig snapshot, String systemPrompt, ChatFailure blocked, Conversation previous,
            String previousKey) {
        ThreadRead thread = this.message.readThread();
        boolean readable = thread.status() == MessageStatus.READABLE;
        String key = readable ? SavedSummaries.keyFor(thread) : null;
        Conversation started = readable ? Conversation.forThread(thread, this.replyLanguage, systemPrompt,
                snapshot.customInstructions()) : null;
        if (readable && restoreSaved(requestGeneration, entry, key, started)) {
            return;
        }
        if (blocked != null) {
            post(requestGeneration, () -> showReply(entry, ChatReply.failure(blocked), TokenUsage.NONE));
            return;
        }
        if (!readable) {
            post(requestGeneration, () -> {
                if (previous != null) {
                    leaveThread(previous, previousKey);
                }
                showMessageError(thread.status());
            });
            return;
        }
        post(requestGeneration, () -> useConversation(started, key));
        ChatReply reply = streamReply(snapshot, started.messages(), chatRequest);
        TokenUsage usage = TokenUsage.of(chatRequest.lastExchange());
        post(requestGeneration, () -> showReply(entry, reply, usage));
    }

    private void leaveThread(Conversation previous, String previousKey) {
        this.threadMode = false;
        this.threadChip.setVisibility(View.VISIBLE);
        this.conversation = previous;
        this.savedKey = previousKey;
    }

    private boolean restoreSaved(int requestGeneration, AnswerEntry entry, String key, Conversation fresh) {
        List<SavedTurn> saved = this.backend.savedSummaries().find(key);
        if (saved.isEmpty()) {
            return false;
        }
        fresh.restore(saved);
        post(requestGeneration, () -> showSaved(entry, fresh, saved, key));
        return true;
    }

    private void useConversation(Conversation started, String key) {
        this.conversation = started;
        this.savedKey = key;
        for (AnswerEntry answer : this.answers) {
            answer.setRegenerateVisible(false);
        }
        this.answers.clear();
    }

    private void showSaved(AnswerEntry entry, Conversation restored, List<SavedTurn> saved, String key) {
        finishRequest();
        entry.finish();
        this.entries.removeView(entry.view());
        this.pending = null;
        useConversation(restored, key);
        for (SavedTurn turn : saved) {
            View bubble = (turn.question() != null) ? appendQuestion(turn.question()) : null;
            AnswerEntry shown = new AnswerEntry(this.context, this.style, this.strings, turn.question(), bubble);
            addEntry(shown);
            showCommitted(shown, turn.answer(), "", false, turn.usage());
        }
        scrollToBottom();
    }

    private void restartSummary() {
        if (this.running || this.dismissed) {
            return;
        }
        if (this.conversation != null) {
            requestTurn(null, null, RequestKind.SUMMARY);
        } else if (this.threadMode) {
            startThreadSummary(null, null);
        } else {
            startSummary();
        }
    }

    private void ask(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty() || this.running || this.dismissed || !isReady()) {
            return;
        }
        discardPending();
        requestTurn(trimmed, appendQuestion(trimmed), RequestKind.FOLLOW_UP);
    }

    private void sendTypedQuestion() {
        String text = this.question.getText().toString();
        if (text.trim().isEmpty() || this.running || !isReady()) {
            return;
        }
        this.question.setText("");
        ask(text);
    }

    private void retry(AnswerEntry entry) {
        if (this.running || this.dismissed || entry != this.pending) {
            return;
        }
        this.entries.removeView(entry.view());
        this.pending = null;
        requestTurn(entry.question, entry.bubble,
                (entry.question != null) ? RequestKind.FOLLOW_UP : RequestKind.SUMMARY);
    }

    private void regenerate(AnswerEntry entry) {
        if (this.running || this.dismissed || this.pending != null || lastAnswer() != entry) {
            return;
        }
        this.regenerating = entry;
        startTurn(this.conversation.messagesBeforeLastAnswer(), entry.question, entry.bubble,
                (entry.question != null) ? RequestKind.REGENERATE_FOLLOW_UP : RequestKind.REGENERATE);
    }

    private void replaceRegenerated() {
        if (this.regenerating == null) {
            return;
        }
        this.conversation.retractLastAnswer();
        this.answers.remove(this.regenerating);
        this.entries.removeView(this.regenerating.view());
        this.regenerating = null;
    }

    private AnswerEntry restoreRegenerated(AnswerEntry entry) {
        AnswerEntry previous = this.regenerating;
        this.regenerating = null;
        this.entries.removeView(entry.view());
        this.pending = null;
        return previous;
    }

    private void stop() {
        if (!this.running
                || SystemClock.uptimeMillis() - this.requestStartedAt < ViewConfiguration.getDoubleTapTimeout()) {
            return;
        }
        AnswerEntry entry = this.pending;
        ChatRequest chatRequest = this.activeRequest;
        this.generation++;
        this.running = false;
        chatRequest.stop();
        entry.finish();
        this.status.removeAllViews();
        String text = chatRequest.answer().trim();
        if (!text.isEmpty() && this.conversation != null) {
            replaceRegenerated();
            commit(entry, text, chatRequest.thinking(), true, TokenUsage.of(chatRequest.lastExchange()));
            return;
        }
        if (this.regenerating != null) {
            AnswerEntry previous = restoreRegenerated(entry);
            showStatus(this.strings.stopped(), this.style.secondaryText(), () -> regenerate(previous), false);
            return;
        }
        discardPending();
        if (entry.bubble == null) {
            showStatus(this.strings.stopped(), this.style.secondaryText(), this::restartSummary, false);
            return;
        }
        restoreQuestion(entry);
        updateInput();
    }

    private void restoreQuestion(AnswerEntry entry) {
        if (this.question.getText().toString().trim().isEmpty()) {
            this.question.setText(entry.question);
            this.question.setSelection(this.question.length());
        }
    }

    private void requestTurn(String asked, View bubble, RequestKind kind) {
        if (this.running || this.dismissed || this.conversation == null) {
            return;
        }
        List<ChatMessage> messages = (asked != null) ? this.conversation.messagesWith(asked)
                : this.conversation.messages();
        startTurn(messages, asked, bubble, kind);
    }

    private void startTurn(List<ChatMessage> messages, String asked, View bubble, RequestKind kind) {
        AnswerEntry entry = beginTurn(asked, bubble, kind);
        int requestGeneration = this.generation;
        ChatRequest chatRequest = this.activeRequest;
        ProviderConfig snapshot = this.config;
        this.backend.runInBackground(() -> {
            ChatReply reply = streamReply(snapshot, messages, chatRequest);
            TokenUsage usage = TokenUsage.of(chatRequest.lastExchange());
            post(requestGeneration, () -> showReply(entry, reply, usage));
        });
    }

    private ChatReply streamReply(ProviderConfig snapshot, List<ChatMessage> messages, ChatRequest chatRequest) {
        if (chatRequest.isClosed()) {
            return ChatReply.failure(ChatFailure.CANCELLED);
        }
        return chatRequest.stream(this.backend.newCall(snapshot), messages);
    }

    private AnswerEntry beginTurn(String asked, View bubble, RequestKind kind) {
        this.generation++;
        this.running = true;
        this.requestStartedAt = SystemClock.uptimeMillis();
        int requestGeneration = this.generation;
        AnswerEntry entry = new AnswerEntry(this.context, this.style, this.strings, asked, bubble);
        addEntry(entry);
        this.pending = entry;
        this.activeRequest = new ChatRequest(this.mainThread, () -> render(requestGeneration, entry),
                this.backend.requestLog(), kind);
        this.status.removeAllViews();
        this.status.addView(progressRow((asked != null) ? this.strings.answering() : this.strings.summarizing()),
                PanelStyle.matchWidth(0));
        this.followStream = true;
        updateInput();
        scrollToBottom();
        return entry;
    }

    private void addEntry(AnswerEntry entry) {
        LinearLayout.LayoutParams params = PanelStyle.matchWidth(0);
        if (this.entries.getChildCount() > 0) {
            params.topMargin = this.style.dp(ENTRY_GAP_DP);
        }
        this.entries.addView(entry.view(), params);
    }

    private void render(int requestGeneration, AnswerEntry entry) {
        if (this.dismissed || requestGeneration != this.generation) {
            return;
        }
        this.followStream = isAtBottom();
        String thinking = this.activeRequest.thinking();
        String answerText = this.activeRequest.answer();
        entry.show(thinking, answerText);
        if (!answerText.isEmpty()) {
            replaceRegenerated();
        }
        if (!thinking.isEmpty() || !answerText.isEmpty()) {
            this.status.removeAllViews();
        }
    }

    private void showDestination(ProviderConfig snapshot) {
        this.config = snapshot;
        String host = ProviderEndpoint.host(snapshot.baseUrl());
        if (snapshot.model().isEmpty() || host == null) {
            this.destination.setVisibility(View.GONE);
            return;
        }
        this.destination.setText(this.strings.destination(snapshot.model(), host));
        this.destination.setVisibility(View.VISIBLE);
    }

    private void showReply(AnswerEntry entry, ChatReply reply, TokenUsage usage) {
        finishRequest();
        entry.finish();
        if (reply.isSuccess()) {
            replaceRegenerated();
            commit(entry, reply.text(), reply.thinking(), false, usage);
            announce((entry.question == null) ? this.strings.summaryReady() : this.strings.answerReady());
            return;
        }
        if (this.regenerating != null && reply.partialText().isEmpty()) {
            AnswerEntry previous = restoreRegenerated(entry);
            showFailure(reply, () -> regenerate(previous));
            return;
        }
        replaceRegenerated();
        entry.show(reply.thinking(), reply.partialText());
        if (!entry.hasAnswer() && reply.thinking().isEmpty()) {
            this.entries.removeView(entry.view());
            if (!isRetryable(reply) && entry.bubble != null) {
                discardPending();
                restoreQuestion(entry);
            }
        }
        showFailure(reply, () -> retry(entry));
    }

    private void commit(AnswerEntry entry, String text, String thinking, boolean stopped, TokenUsage usage) {
        if (entry.question == null) {
            this.conversation.commitSummary(text);
        } else {
            this.conversation.commitAnswer(entry.question, text);
        }
        showCommitted(entry, text, thinking, stopped, usage);
        save();
    }

    private void save() {
        if (this.savedKey == null) {
            return;
        }
        List<SavedTurn> turns = this.conversation.turns();
        if (turns.size() != this.answers.size()) {
            return;
        }
        List<SavedTurn> saved = new ArrayList<>();
        for (int index = 0; index < turns.size(); index++) {
            SavedTurn turn = turns.get(index);
            saved.add(new SavedTurn(turn.question(), turn.answer(), this.answers.get(index).usage()));
        }
        this.backend.savedSummaries().save(this.savedKey, saved);
    }

    private void showCommitted(AnswerEntry entry, String text, String thinking, boolean stopped, TokenUsage usage) {
        entry.show(thinking, text);
        entry.showUsage(usage, usage.isReported() ? this.strings.tokenUsage(usage) : "");
        this.pending = null;
        this.answers.add(entry);
        if (stopped) {
            entry.showStatus(this.strings.stopped());
        }
        entry.showActions(() -> copy(entry), () -> openReply(entry), () -> regenerate(entry));
        if (entry.question == null) {
            entry.addNote(this.strings.accuracyNote());
            if (this.conversation.isEmailTruncated()) {
                entry.addNote(this.conversation.isThread() ? this.strings.threadTruncatedNote()
                        : this.strings.truncatedNote());
            }
        }
        updateInput();
        if (this.followStream) {
            scrollToBottom();
        }
    }

    private void showMessageError(MessageStatus messageStatus) {
        finishRequest();
        discardPending();
        showError(messageError(messageStatus), null, false);
    }

    private void showFailure(ChatReply reply, Runnable retry) {
        String model = (this.config != null) ? this.config.model() : "";
        String text = this.strings.failure(reply, model);
        if (text == null) {
            updateInput();
            return;
        }
        showError(text, isRetryable(reply) ? retry : null, isConfigurationFailure(reply.failure()));
    }

    private String messageError(MessageStatus messageStatus) {
        switch (messageStatus) {
            case PROTECTED:
                return this.strings.rightsProtected();
            case UNREADABLE:
                return this.strings.unreadableMessage();
            default:
                return this.strings.emptyMessage();
        }
    }

    private void copy(AnswerEntry entry) {
        PanelStyle.copy(this.activity, this.strings.action(), entry.shownText(), this.strings.copied());
    }

    private void openReply(AnswerEntry entry) {
        if (!this.message.openReply(this.activity, entry.shownText())) {
            Toast.makeText(this.activity, this.strings.replyFailed(), Toast.LENGTH_SHORT).show();
        }
    }

    private void discardPending() {
        if (this.pending == null) {
            return;
        }
        this.entries.removeView(this.pending.view());
        if (this.pending.bubble != null) {
            this.entries.removeView(this.pending.bubble);
        }
        this.pending = null;
    }

    private void finishRequest() {
        this.running = false;
        if (this.activeRequest != null) {
            this.activeRequest.close();
        }
        this.status.removeAllViews();
        updateInput();
    }

    private void post(int requestGeneration, Runnable action) {
        this.mainThread.post(() -> {
            if (!this.dismissed && requestGeneration == this.generation) {
                action.run();
            }
        });
    }

    private void release() {
        if (this.dismissed) {
            return;
        }
        this.dismissed = true;
        this.generation++;
        if (this.activeRequest != null) {
            this.activeRequest.close();
        }
        this.mainThread.removeCallbacksAndMessages(null);
        this.sheet.animate().cancel();
        this.activity.getApplication().unregisterActivityLifecycleCallbacks(this.ownerLifecycle);
    }

    private boolean isReady() {
        return this.conversation != null && this.conversation.hasSummary();
    }

    private AnswerEntry lastAnswer() {
        return this.answers.isEmpty() ? null : this.answers.get(this.answers.size() - 1);
    }

    private boolean isAtBottom() {
        View content = this.scroll.getChildAt(0);
        return this.scroll.getScrollY() + this.scroll.getHeight() >= content.getHeight()
                - this.style.dp(BOTTOM_SLOP_DP);
    }

    private View appendQuestion(String text) {
        TextView bubble = this.style.text(text, PanelStyle.BODY_SP, this.style.primaryText(), null);
        bubble.setBackground(this.style.rounded(this.style.fieldSurface(), QUESTION_RADIUS_DP));
        bubble.setPaddingRelative(this.style.dp(QUESTION_HORIZONTAL_PADDING_DP),
                this.style.dp(QUESTION_VERTICAL_PADDING_DP), this.style.dp(QUESTION_HORIZONTAL_PADDING_DP),
                this.style.dp(QUESTION_VERTICAL_PADDING_DP));
        bubble.setTextIsSelectable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.END;
        params.topMargin = this.style.dp(ENTRY_GAP_DP);
        params.setMarginStart(this.style.dp(QUESTION_START_MARGIN_DP));
        this.entries.addView(bubble, params);
        return bubble;
    }

    private void showError(String text, Runnable retry, boolean settingsAction) {
        showStatus(text, this.style.danger(), retry, settingsAction);
    }

    private void showStatus(String text, int color, Runnable retry, boolean settingsAction) {
        this.running = false;
        this.status.removeAllViews();
        TextView error = this.style.text(text, PanelStyle.SUPPORTING_SP, color, null);
        error.setTextIsSelectable(true);
        LinearLayout.LayoutParams errorParams = PanelStyle.matchWidth(0);
        errorParams.topMargin = this.style.dp(ENTRY_GAP_DP);
        this.status.addView(error, errorParams);
        if (retry != null || settingsAction) {
            WrappingRow actions = new WrappingRow(this.context);
            if (retry != null) {
                Button retryButton = this.style.textButton(this.strings.retry());
                retryButton.setOnClickListener((view) -> retry.run());
                actions.addView(retryButton, PanelStyle.wrap());
            }
            if (settingsAction) {
                Button settingsButton = this.style.textButton(this.strings.openSettings());
                settingsButton.setOnClickListener((view) -> openSettings());
                actions.addView(settingsButton, PanelStyle.wrap());
            }
            LinearLayout.LayoutParams actionParams = PanelStyle.matchWidth(0);
            actionParams.setMarginStart(-actions.getChildAt(0).getPaddingStart());
            this.status.addView(actions, actionParams);
        }
        updateInput();
        scrollToBottom();
    }

    private void openSettings() {
        this.dialog.dismiss();
        PatchesMenu.open(this.activity);
    }

    private void updateInput() {
        boolean ready = isReady();
        this.question.setEnabled(ready);
        if (this.running) {
            this.send.setImageDrawable(this.stopIcon);
            this.send.setContentDescription(this.strings.stop());
            this.send.setEnabled(true);
            this.send.setAlpha(1f);
        } else {
            boolean canSend = ready && this.question.getText().toString().trim().length() > 0;
            this.send.setImageDrawable(this.sendIcon);
            this.send.setContentDescription(this.strings.send());
            this.send.setEnabled(canSend);
            this.send.setAlpha(canSend ? 1f : PanelStyle.DISABLED_ALPHA);
        }
        this.suggestions.setVisibility((ready && !this.running) ? View.VISIBLE : View.GONE);
        AnswerEntry last = lastAnswer();
        for (AnswerEntry answer : this.answers) {
            answer.setRegenerateVisible(answer == last && !this.running && this.pending == null);
        }
    }

    @SuppressWarnings("deprecation")
    private void announce(String text) {
        this.status.announceForAccessibility(text);
    }

    private void scrollToBottom() {
        this.scroll.post(() -> this.scroll.smoothScrollTo(0, this.scroll.getChildAt(0).getHeight()));
    }

    private LinearLayout buildRoot() {
        LinearLayout panelRoot = new LinearLayout(this.context);
        panelRoot.setOrientation(LinearLayout.VERTICAL);
        panelRoot.setGravity(Gravity.BOTTOM);
        panelRoot.setOnClickListener((view) -> this.dialog.cancel());
        panelRoot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        this.sheet.setOrientation(LinearLayout.VERTICAL);
        this.sheet.setBackground(this.style.sheetBackground());
        this.sheet.setClickable(true);
        this.sheet.addView(dragArea(), PanelStyle.matchWidth(0));
        this.sheet.addView(transcriptScroll(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        this.sheet.addView(inputRow(), PanelStyle.matchWidth(0));
        panelRoot.addView(this.sheet, PanelStyle.matchWidth(0));

        panelRoot.setOnApplyWindowInsetsListener(this::applyInsets);
        panelRoot.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom - top != oldBottom - oldTop) {
                view.post(this::applyHeightLimit);
            }
        });
        return panelRoot;
    }

    @SuppressLint("ClickableViewAccessibility")
    private View dragArea() {
        LinearLayout area = new LinearLayout(this.context);
        area.setOrientation(LinearLayout.VERTICAL);
        area.addView(handle(), PanelStyle.matchWidth(0));
        area.addView(header(), PanelStyle.matchWidth(0));
        area.setOnTouchListener(new SheetDrag(this.sheet, this.dialog::dismiss));
        return area;
    }

    private View handle() {
        ImageView handle = new ImageView(this.context);
        handle.setImageDrawable(this.style.handle());
        handle.setScaleType(ImageView.ScaleType.CENTER);
        int padding = this.style.dp(HANDLE_VERTICAL_PADDING_DP);
        handle.setPadding(0, padding, 0, padding);
        handle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return handle;
    }

    private View header() {
        LinearLayout header = new LinearLayout(this.context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        header.setPaddingRelative(this.style.dp(PanelStyle.CONTENT_INSET_DP), 0, this.style.dp(HEADER_END_PADDING_DP),
                0);

        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = this.style.text(this.strings.action(), PanelStyle.TITLE_SP, this.style.primaryText(),
                this.style.medium());
        SettingsStyle.markHeading(title);
        labels.addView(title);
        this.destination.setVisibility(View.GONE);
        labels.addView(this.destination);
        header.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton close = this.style.iconButton(PanelStyle.closeIcon(), this.style.secondaryText(),
                this.strings.close());
        close.setOnClickListener((view) -> this.dialog.dismiss());
        int target = this.style.dp(PanelStyle.TOUCH_TARGET_DP);
        header.addView(close, new LinearLayout.LayoutParams(target, target));
        return header;
    }

    private View transcriptScroll() {
        LinearLayout transcript = new LinearLayout(this.context);
        transcript.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(PanelStyle.CONTENT_INSET_DP);
        transcript.setPaddingRelative(inset, 0, inset, this.style.dp(TRANSCRIPT_BOTTOM_PADDING_DP));
        this.entries.setOrientation(LinearLayout.VERTICAL);
        transcript.addView(this.entries, PanelStyle.matchWidth(0));
        addSuggestion(this.strings.actionItemsChip(), this.strings.actionItemsQuestion());
        addSuggestion(this.strings.deadlinesChip(), this.strings.deadlinesQuestion());
        addSuggestion(this.strings.draftReplyChip(), this.strings.draftReplyQuestion());
        addSuggestion(this.strings.translateChip(), this.strings.translateQuestion(this.replyLanguage));
        for (QuickPrompt prompt : this.backend.settings().quickPrompts()) {
            addSuggestion(prompt.label(), prompt.text());
        }
        if (this.message != null && this.message.hasThread()) {
            this.threadChip = this.style.chip(this.strings.threadChip());
            this.threadChip.setOnClickListener((view) -> summarizeThread());
            this.suggestions.addView(this.threadChip, PanelStyle.wrap());
        }
        this.suggestions.setVisibility(View.GONE);
        LinearLayout.LayoutParams suggestionParams = PanelStyle.matchWidth(0);
        suggestionParams.topMargin = this.style.dp(NOTE_GAP_DP);
        transcript.addView(this.suggestions, suggestionParams);
        this.status.setOrientation(LinearLayout.VERTICAL);
        this.status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        transcript.addView(this.status, PanelStyle.matchWidth(0));
        transcript.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (this.running && this.followStream && bottom - top != oldBottom - oldTop) {
                this.scroll.scrollTo(0, bottom - top);
            }
        });
        this.scroll.setFillViewport(false);
        this.scroll.addView(transcript,
                new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return this.scroll;
    }

    private void addSuggestion(String label, String fullQuestion) {
        Button chip = this.style.chip(label);
        chip.setOnClickListener((view) -> ask(fullQuestion));
        this.suggestions.addView(chip, PanelStyle.wrap());
    }

    private View inputRow() {
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int vertical = this.style.dp(INPUT_VERTICAL_PADDING_DP);
        row.setPaddingRelative(this.style.dp(PanelStyle.CONTENT_INSET_DP), vertical,
                this.style.dp(INPUT_END_PADDING_DP), vertical);

        this.question.setBackground(this.style.rounded(this.style.fieldSurface(), FIELD_RADIUS_DP));
        this.question.setPaddingRelative(this.style.dp(FIELD_HORIZONTAL_PADDING_DP),
                this.style.dp(FIELD_VERTICAL_PADDING_DP), this.style.dp(FIELD_HORIZONTAL_PADDING_DP),
                this.style.dp(FIELD_VERTICAL_PADDING_DP));
        this.question.setTextSize(TypedValue.COMPLEX_UNIT_SP, PanelStyle.BODY_SP);
        this.question.setTextColor(this.style.primaryText());
        this.question.setHintTextColor(this.style.secondaryText());
        this.question.setHint(this.strings.questionHint());
        this.question.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        this.question.setMaxLines(FIELD_MAX_LINES);
        this.question.setImeOptions(EditorInfo.IME_ACTION_SEND);
        this.question.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEND) {
                return false;
            }
            sendTypedQuestion();
            return true;
        });
        this.question.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                updateInput();
            }
        });
        row.addView(this.question, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        this.send.setOnClickListener((view) -> {
            if (this.running) {
                stop();
            } else {
                sendTypedQuestion();
            }
        });
        int target = this.style.dp(PanelStyle.TOUCH_TARGET_DP);
        row.addView(this.send, new LinearLayout.LayoutParams(target, target));
        updateInput();
        return row;
    }

    private View progressRow(String label) {
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        ProgressBar progress = new ProgressBar(this.context, null, android.R.attr.progressBarStyleSmall);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(ColorStateList.valueOf(this.style.accent()));
        int size = this.style.dp(PROGRESS_SIZE_DP);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(size, size);
        progressParams.setMarginEnd(this.style.dp(PROGRESS_GAP_DP));
        row.addView(progress, progressParams);
        row.addView(this.style.note(label));
        return row;
    }

    @SuppressWarnings("deprecation")
    private WindowInsets applyInsets(View panelRoot, WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Insets keyboard = insets.getInsets(WindowInsets.Type.ime());
            this.insetLeft = bars.left;
            this.insetTop = bars.top;
            this.insetRight = bars.right;
            this.insetBottom = Math.max(bars.bottom, keyboard.bottom);
        } else {
            this.insetLeft = insets.getSystemWindowInsetLeft();
            this.insetTop = insets.getSystemWindowInsetTop();
            this.insetRight = insets.getSystemWindowInsetRight();
            this.insetBottom = insets.getSystemWindowInsetBottom();
        }
        this.sheet.setPadding(0, 0, 0, this.insetBottom);
        applyHeightLimit();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return WindowInsets.CONSUMED;
        }
        return insets.consumeSystemWindowInsets();
    }

    private void applyHeightLimit() {
        int available = Math.max(0, this.root.getHeight() - this.insetTop - this.insetBottom);
        int gap = available - Math.round(available * MAX_HEIGHT_FRACTION);
        int top = this.insetTop + gap;
        if (this.root.getPaddingTop() != top || this.root.getPaddingLeft() != this.insetLeft
                || this.root.getPaddingRight() != this.insetRight) {
            this.root.setPadding(this.insetLeft, top, this.insetRight, 0);
        }
    }

    @SuppressWarnings("deprecation")
    private void configureWindow(Window window) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setStatusBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            return;
        }
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    private static boolean isRetryable(ChatReply reply) {
        switch (reply.failure()) {
            case RATE_LIMITED:
            case TIMEOUT:
            case UNREACHABLE:
            case HOST_NOT_FOUND:
            case PROVIDER_ERROR:
            case NO_CREDIT:
            case OUT_OF_TOKENS:
            case EMPTY_REPLY:
                return true;
            default:
                return false;
        }
    }

    private static boolean isConfigurationFailure(ChatFailure failure) {
        switch (failure) {
            case NOT_CONFIGURED:
            case INVALID_URL:
            case CLEARTEXT_NOT_ALLOWED:
            case REDIRECT:
            case KEY_UNREADABLE:
            case INVALID_KEY:
            case KEY_REQUIRED:
            case UNAUTHORIZED:
            case FORBIDDEN:
            case NOT_FOUND:
            case MALFORMED_REPLY:
                return true;
            default:
                return false;
        }
    }

}
