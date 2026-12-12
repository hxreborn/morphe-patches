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

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.TokenUsage;

final class AnswerEntry {

    private static final int THINKING_PADDING_DP = 12;

    private static final int THINKING_RADIUS_DP = 12;

    private static final int THINKING_GAP_DP = 8;

    private static final int NOTE_GAP_DP = 8;

    private static final int USAGE_GAP_DP = 4;

    private static final int CHEVRON_SIZE_DP = 20;

    private static final int CHEVRON_GAP_DP = 4;

    private static final float THINKING_LINE_SPACING = 1.2f;

    private static final long SECOND_MS = 1000;

    private static final int STREAMING_THINKING_LINES = 2;

    private static final long CLOCK_RUNNING = -1;

    private static final int CHEVRON_NONE = 0;

    private static final int CHEVRON_EXPAND = 1;

    private static final int CHEVRON_COLLAPSE = 2;

    private static final int UNSET = -1;

    final String question;

    final View bubble;

    private final PanelStyle style;

    private final SummaryStrings strings;

    private final LinearLayout view;

    private final TextView thinkingHeader;

    private final TextView thinkingBody;

    private final TextView answer;

    private final TextView status;

    private final TextView usageLine;

    private TokenUsage usage = TokenUsage.NONE;

    private final Runnable tick = this::tick;

    private final long startedAt = SystemClock.uptimeMillis();

    private final WrappingRow actions;

    private final Button copy;

    private final Button reply;

    private final Button regenerate;

    private String shownThinking = "";

    private String shownAnswer = "";

    private boolean thinkingExpanded;

    private boolean ticking;

    private long thoughtMs = CLOCK_RUNNING;

    private String shownHeader;

    private int shownChevron = UNSET;

    private int shownAnswerMargin = UNSET;

    private int shownStreaming = UNSET;

    AnswerEntry(Context context, PanelStyle style, SummaryStrings strings, String question, View bubble) {
        this.style = style;
        this.strings = strings;
        this.question = question;
        this.bubble = bubble;
        this.view = new LinearLayout(context);
        this.view.setOrientation(LinearLayout.VERTICAL);
        this.thinkingHeader = style.text(strings.thinking(), PanelStyle.SUPPORTING_SP, style.secondaryText(),
                style.medium());
        this.thinkingHeader.setGravity(Gravity.CENTER_VERTICAL);
        this.thinkingHeader.setMinHeight(style.dp(PanelStyle.TOUCH_TARGET_DP));
        this.thinkingHeader.setOnClickListener((header) -> toggleThinking());
        this.thinkingBody = style.text("", PanelStyle.SUPPORTING_SP, style.secondaryText(), null);
        this.thinkingBody.setLineSpacing(0, THINKING_LINE_SPACING);
        int padding = style.dp(THINKING_PADDING_DP);
        this.thinkingBody.setPadding(padding, padding, padding, padding);
        this.thinkingBody.setBackground(style.rounded(style.fieldSurface(), THINKING_RADIUS_DP));
        this.answer = style.body("");
        this.status = style.text("", PanelStyle.SUPPORTING_SP, style.primaryText(), null);
        this.usageLine = style.note("");
        this.actions = new WrappingRow(context);
        this.copy = style.textButton(strings.copy());
        this.reply = style.textButton(strings.useAsReply());
        this.regenerate = style.textButton(strings.regenerate());
        this.actions.addView(this.copy, PanelStyle.wrap());
        this.actions.addView(this.reply, PanelStyle.wrap());
        this.actions.addView(this.regenerate, PanelStyle.wrap());
        this.view.addView(this.thinkingHeader, PanelStyle.wrap());
        this.view.addView(this.thinkingBody, PanelStyle.matchWidth(0));
        this.view.addView(this.answer, PanelStyle.matchWidth(0));
        this.view.addView(this.usageLine, PanelStyle.matchWidth(style.dp(USAGE_GAP_DP)));
        this.view.addView(this.status, PanelStyle.matchWidth(0));
        LinearLayout.LayoutParams actionParams = PanelStyle.matchWidth(0);
        actionParams.setMarginStart(-this.copy.getPaddingStart());
        this.view.addView(this.actions, actionParams);
        this.status.setVisibility(View.GONE);
        this.usageLine.setVisibility(View.GONE);
        this.thinkingHeader.setVisibility(View.GONE);
        this.thinkingBody.setVisibility(View.GONE);
        this.answer.setVisibility(View.GONE);
        this.actions.setVisibility(View.GONE);
    }

    View view() {
        return this.view;
    }

    void show(String thinking, String answerText) {
        if (!thinking.equals(this.shownThinking)) {
            this.shownThinking = thinking;
            this.thinkingBody.setText(thinking);
        }
        if (!answerText.isEmpty() && !answerText.equals(this.shownAnswer)) {
            if (this.shownAnswer.isEmpty()) {
                this.thinkingExpanded = false;
                stopClock();
            }
            this.shownAnswer = answerText;
            this.answer.setText(MarkdownText.render(answerText));
            this.answer.setVisibility(View.VISIBLE);
        }
        updateThinking();
    }

    boolean hasAnswer() {
        return !this.shownAnswer.isEmpty();
    }

    String shownText() {
        return this.answer.getText().toString();
    }

    void showActions(Runnable copyAction, Runnable replyAction, Runnable regenerateAction) {
        this.copy.setOnClickListener((button) -> copyAction.run());
        this.reply.setOnClickListener((button) -> replyAction.run());
        this.regenerate.setOnClickListener((button) -> regenerateAction.run());
        this.actions.setVisibility(View.VISIBLE);
    }

    void showUsage(TokenUsage reported, String text) {
        this.usage = reported;
        this.usageLine.setText(text);
        this.usageLine.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    TokenUsage usage() {
        return this.usage;
    }

    void showStatus(String text) {
        this.status.setText(text);
        this.status.setVisibility(View.VISIBLE);
    }

    void finish() {
        stopClock();
        updateThinking();
    }

    void setRegenerateVisible(boolean visible) {
        this.regenerate.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    void addNote(String text) {
        this.view.addView(this.style.note(text), PanelStyle.matchWidth(this.style.dp(NOTE_GAP_DP)));
    }

    private void toggleThinking() {
        if (!hasAnswer()) {
            return;
        }
        this.thinkingExpanded = !this.thinkingExpanded;
        updateThinking();
    }

    private void updateThinking() {
        boolean hasThinking = !this.shownThinking.isEmpty();
        boolean streaming = this.thoughtMs == CLOCK_RUNNING;
        this.thinkingHeader.setVisibility(hasThinking ? View.VISIBLE : View.GONE);
        boolean bodyShown = hasThinking && (!hasAnswer() || this.thinkingExpanded);
        this.thinkingBody.setVisibility(bodyShown ? View.VISIBLE : View.GONE);
        int streamingState = streaming ? 1 : 0;
        if (streamingState != this.shownStreaming) {
            this.shownStreaming = streamingState;
            this.thinkingBody.setMaxLines(streaming ? STREAMING_THINKING_LINES : Integer.MAX_VALUE);
            this.thinkingBody.setGravity((streaming ? Gravity.BOTTOM : Gravity.TOP) | Gravity.START);
        }
        this.thinkingHeader.setClickable(hasAnswer());
        String header;
        if (streaming) {
            header = this.strings.thinkingFor(elapsedSeconds());
            if (hasThinking && !this.ticking) {
                this.ticking = true;
                this.view.postDelayed(this.tick, SECOND_MS - (SystemClock.uptimeMillis() - this.startedAt) % SECOND_MS);
            }
        } else {
            header = this.strings.thoughtFor(this.thoughtMs / SECOND_MS);
        }
        if (!header.equals(this.shownHeader)) {
            this.shownHeader = header;
            this.thinkingHeader.setText(header);
        }
        int chevron = !hasAnswer() ? CHEVRON_NONE : (this.thinkingExpanded ? CHEVRON_COLLAPSE : CHEVRON_EXPAND);
        if (chevron != this.shownChevron) {
            this.shownChevron = chevron;
            if (chevron == CHEVRON_NONE) {
                this.thinkingHeader.setContentDescription(null);
                this.thinkingHeader.setCompoundDrawablesRelative(null, null, null, null);
            } else {
                this.thinkingHeader.setContentDescription(
                        (chevron == CHEVRON_COLLAPSE) ? this.strings.hideThinking() : this.strings.showThinking());
                showChevron((chevron == CHEVRON_COLLAPSE) ? PanelStyle.collapseIcon() : PanelStyle.expandIcon());
            }
        }
        int answerMargin = bodyShown ? this.style.dp(THINKING_GAP_DP) : 0;
        if (answerMargin != this.shownAnswerMargin) {
            this.shownAnswerMargin = answerMargin;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) this.answer.getLayoutParams();
            params.topMargin = answerMargin;
            this.answer.setLayoutParams(params);
        }
    }

    private void tick() {
        this.ticking = false;
        if (this.thoughtMs != CLOCK_RUNNING || !this.view.isAttachedToWindow()) {
            return;
        }
        updateThinking();
    }

    private void stopClock() {
        if (this.thoughtMs == CLOCK_RUNNING) {
            this.thoughtMs = SystemClock.uptimeMillis() - this.startedAt;
        }
        this.view.removeCallbacks(this.tick);
        this.ticking = false;
    }

    private long elapsedSeconds() {
        return (SystemClock.uptimeMillis() - this.startedAt) / SECOND_MS;
    }

    private void showChevron(int iconId) {
        Drawable chevron = this.style.icon(iconId, this.style.secondaryText());
        if (chevron != null) {
            int size = this.style.dp(CHEVRON_SIZE_DP);
            chevron.setBounds(0, 0, size, size);
        }
        this.thinkingHeader.setCompoundDrawablesRelative(null, null, chevron, null);
        this.thinkingHeader.setCompoundDrawablePadding(this.style.dp(CHEVRON_GAP_DP));
    }

}
