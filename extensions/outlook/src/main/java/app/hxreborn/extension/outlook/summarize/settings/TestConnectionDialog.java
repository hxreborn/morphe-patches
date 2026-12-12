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
package app.hxreborn.extension.outlook.summarize.settings;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatBackend;
import app.hxreborn.extension.outlook.summarize.chat.ChatCall;
import app.hxreborn.extension.outlook.summarize.chat.ChatFailure;
import app.hxreborn.extension.outlook.summarize.chat.ChatMessage;
import app.hxreborn.extension.outlook.summarize.chat.ChatReply;
import app.hxreborn.extension.outlook.summarize.chat.ChatRequest;
import app.hxreborn.extension.outlook.summarize.chat.Exchange;
import app.hxreborn.extension.outlook.summarize.chat.ModelList;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.message.PlainText;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class TestConnectionDialog {

    static final String TEST_REQUEST = "Reply OK";

    static final int MAX_REPLY_CHARS = 40;

    private static final int PASS = 0;

    private static final int FAIL = 1;

    private static final int UNCHECKED = 2;

    private static final int RUNNING = 3;

    private static final int ITEM_MIN_HEIGHT_DP = 56;

    private static final int ITEM_HORIZONTAL_PADDING_DP = 16;

    private static final int ITEM_VERTICAL_PADDING_DP = 12;

    private static final int ICON_SIZE_DP = 24;

    private static final int ICON_GAP_DP = 16;

    private static final int GROUP_RADIUS_DP = 12;

    private static final int GROUP_VERTICAL_PADDING_DP = 4;

    private static final int SECTION_TOP_DP = 24;

    private static final int SECTION_LABEL_GAP_DP = 8;

    private static final int CODE_PADDING_DP = 12;

    private static final int CODE_RADIUS_DP = 8;

    private static final int NOTE_GAP_DP = 4;

    private static final long MS_PER_SECOND = 1000;

    private final Activity activity;

    private final SettingsStyle style;

    private final PanelStyle icons;

    private final SummaryStrings strings;

    private final ChatBackend backend;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final ChatRequest check;

    private final ChatRequest message;

    private final LinearLayout checkGroup;

    private final LinearLayout messageGroup;

    private final LinearLayout sendArea;

    private final Button sendAgain;

    private ProviderConfig checkedConfig;

    private ModelList checkedModels;

    private Exchange checkedExchange;

    private boolean keyAccepted;

    private String keyRejection;

    private boolean sending;

    public TestConnectionDialog(Activity activity, SettingsStyle style, SummaryStrings strings, ChatBackend backend) {
        this.activity = activity;
        this.style = style;
        this.icons = new PanelStyle(activity);
        this.strings = strings;
        this.backend = backend;
        this.check = new ChatRequest(this.mainThread, null, backend.requestLog(), RequestKind.CONNECTION_CHECK);
        this.message = new ChatRequest(this.mainThread, null, backend.requestLog(), RequestKind.TEST_MESSAGE);
        this.checkGroup = group();
        this.messageGroup = group();
        this.sendArea = MenuLayout.createColumn(this.activity);
        this.sendAgain = textButton(strings.testSendAgain(), this::sendTestMessage);
    }

    public void show() {
        LinearLayout content = MenuLayout.createColumn(this.activity);
        int horizontal = PanelStyle.dialogPadding(this.activity);
        content.setPadding(horizontal, 0, horizontal, 0);
        content.addView(sectionLabel(this.strings.testCheckTitle()), PanelStyle.matchWidth(0));
        content.addView(this.checkGroup, PanelStyle.matchWidth(this.style.dp(SECTION_LABEL_GAP_DP)));
        content.addView(sectionLabel(this.strings.testMessageTitle()),
                PanelStyle.matchWidth(this.style.dp(SECTION_TOP_DP)));
        this.sendArea.addView(filledButton(this.strings.testMessageSend(), this::sendTestMessage), PanelStyle.wrap());
        TextView cost = this.style.text(this.strings.testMessageCost(), PanelStyle.LABEL_SMALL_SP,
                this.style.secondaryText, null);
        this.sendArea.addView(cost, PanelStyle.matchWidth(this.style.dp(NOTE_GAP_DP)));
        content.addView(this.sendArea, PanelStyle.matchWidth(this.style.dp(SECTION_LABEL_GAP_DP)));
        this.messageGroup.setVisibility(View.GONE);
        content.addView(this.messageGroup, PanelStyle.matchWidth(this.style.dp(SECTION_LABEL_GAP_DP)));
        this.sendAgain.setVisibility(View.GONE);
        content.addView(this.sendAgain, PanelStyle.wrap());
        ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(content);
        AlertDialog dialog = new AlertDialog(this.activity) {
            @Override
            public void dismiss() {
                close();
                super.dismiss();
            }
        };
        dialog.setTitle(this.strings.testTitle());
        dialog.setView(scroll);
        dialog.setButton(DialogInterface.BUTTON_NEGATIVE, this.strings.close(), (DialogInterface.OnClickListener) null);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        this.icons.styleDialog(dialog, this.style);
        addItem(this.checkGroup, RUNNING, this.strings.testAddressLabel(), "");
        this.backend.runInBackground(this::checkModels);
    }

    private void close() {
        this.check.close();
        this.message.close();
    }

    private void checkModels() {
        if (this.check.isClosed()) {
            return;
        }
        ProviderConfig config = this.backend.settings().readConfig();
        ChatCall call = this.backend.newCall(config);
        ModelList models = this.check.listModels(call);
        Exchange exchange = this.check.lastExchange();
        this.mainThread.post(() -> {
            if (!this.check.isClosed()) {
                showCheck(config, models, exchange);
            }
        });
    }

    private void sendTestMessage() {
        if (this.message.isClosed() || this.sending) {
            return;
        }
        this.sending = true;
        this.sendArea.setVisibility(View.GONE);
        this.sendAgain.setVisibility(View.GONE);
        this.messageGroup.removeAllViews();
        this.messageGroup.setVisibility(View.VISIBLE);
        addItem(this.messageGroup, RUNNING, this.strings.testReplyLabel(), "");
        this.backend.runInBackground(() -> {
            if (this.message.isClosed()) {
                return;
            }
            ProviderConfig config = this.backend.settings().readConfig().withSession(ProviderConfig.newSessionId());
            ChatCall call = this.backend.newCall(config);
            ChatReply reply = this.message.complete(call,
                    Collections.singletonList(new ChatMessage(ChatMessage.USER, TEST_REQUEST)));
            Exchange exchange = this.message.lastExchange();
            this.mainThread.post(() -> {
                if (!this.message.isClosed()) {
                    showMessage(config, reply, exchange);
                }
            });
        });
    }

    private void showCheck(ProviderConfig config, ModelList models, Exchange exchange) {
        this.checkedConfig = config;
        this.checkedModels = models;
        this.checkedExchange = exchange;
        this.checkGroup.removeAllViews();
        if (models.isSuccess()) {
            addItem(this.checkGroup, PASS, this.strings.testAddressLabel(), answered(exchange));
            addKeyItem();
            int count = models.ids().size();
            String available = this.strings.testModelsAvailable(count);
            addItem(this.checkGroup, (count > 0) ? PASS : FAIL, this.strings.testModelsLabel(),
                    (count > 0) ? available : advice(available, this.strings.noModels()));
            addModelItem(config.model(), models);
        } else {
            ChatReply reply = models.failure();
            String hint = this.strings.failure(reply, config.model());
            switch (reply.failure()) {
                case KEY_REQUIRED:
                case UNAUTHORIZED:
                case FORBIDDEN:
                    addItem(this.checkGroup, PASS, this.strings.testAddressLabel(), answered(exchange));
                    String rejected = this.strings.testKeyRejected(exchange.status());
                    if (reply.failure() == ChatFailure.FORBIDDEN) {
                        addKeyItem();
                        addItem(this.checkGroup, FAIL, this.strings.testModelsLabel(), advice(rejected, hint));
                    } else if (this.keyAccepted || this.keyRejection != null) {
                        addKeyItem();
                        addItem(this.checkGroup, FAIL, this.strings.testModelsLabel(), rejected);
                    } else {
                        addItem(this.checkGroup, FAIL, this.strings.apiKeyTitle(), advice(rejected, hint));
                    }
                    break;
                case NOT_FOUND:
                    addItem(this.checkGroup, PASS, this.strings.testAddressLabel(), answered(exchange));
                    if (this.keyAccepted || this.keyRejection != null) {
                        addKeyItem();
                    }
                    addItem(this.checkGroup, UNCHECKED, this.strings.testModelsLabel(), this.strings.testNoModelList());
                    break;
                default:
                    addItem(this.checkGroup, FAIL, this.strings.testAddressLabel(), advice(answered(exchange), hint));
            }
        }
        addDetails(this.checkGroup, exchange);
    }

    private void addKeyItem() {
        if (this.keyAccepted) {
            addItem(this.checkGroup, PASS, this.strings.apiKeyTitle(), this.strings.testKeyAccepted());
        } else if (this.keyRejection != null) {
            addItem(this.checkGroup, FAIL, this.strings.apiKeyTitle(), this.keyRejection);
        } else {
            addItem(this.checkGroup, UNCHECKED, this.strings.apiKeyTitle(), this.strings.testNotChecked());
        }
    }

    private void addModelItem(String model, ModelList models) {
        List<String> ids = models.ids();
        if (model.isEmpty()) {
            addItem(this.checkGroup, FAIL, this.strings.modelTitle(),
                    advice(this.strings.notSet(), this.strings.testModelNotSetHint()));
        } else if (ids.contains(model)) {
            addItem(this.checkGroup, PASS, model, this.strings.testModelListed());
        } else if (!models.isComplete()) {
            addItem(this.checkGroup, UNCHECKED, model, this.strings.testModelBeyondList(ids.size()));
        } else {
            addItem(this.checkGroup, FAIL, model,
                    advice(this.strings.testModelMissing(), this.strings.testModelMissingHint()));
        }
    }

    private void showMessage(ProviderConfig config, ChatReply reply, Exchange exchange) {
        this.sending = false;
        this.messageGroup.removeAllViews();
        if (reply.isSuccess()) {
            String replyText = exchange.redactSecrets(reply.text(), config.apiKey()).replaceAll("\\s+", " ").trim();
            String shown = PlainText.prefix(replyText, MAX_REPLY_CHARS);
            String value = (exchange.durationMs() >= 0)
                    ? this.strings.testReplyIn(shown, duration(exchange.durationMs())) : shown;
            String tokens = tokens(exchange);
            addItem(this.messageGroup, PASS, this.strings.testReplyLabel(),
                    (tokens != null) ? value + "\n" + tokens : value);
            if (!config.apiKey().isEmpty() && !this.keyAccepted) {
                this.keyAccepted = true;
                this.keyRejection = null;
                showCheckAgain();
            }
        } else {
            addItem(this.messageGroup, FAIL, this.strings.testReplyLabel(),
                    advice(answered(exchange), this.strings.failure(reply, config.model())));
            if (!config.apiKey().isEmpty()
                    && (reply.failure() == ChatFailure.UNAUTHORIZED || reply.failure() == ChatFailure.FORBIDDEN)) {
                this.keyAccepted = false;
                this.keyRejection = this.strings.testKeyRejected(exchange.status());
                showCheckAgain();
            }
        }
        addDetails(this.messageGroup, exchange);
        this.sendAgain.setVisibility(View.VISIBLE);
    }

    private void showCheckAgain() {
        if (this.checkedModels != null) {
            showCheck(this.checkedConfig, this.checkedModels, this.checkedExchange);
        }
    }

    private String tokens(Exchange exchange) {
        int total = exchange.tokenTotal();
        if (total < 0) {
            return null;
        }
        return (exchange.reasoningTokens() >= 0)
                ? this.strings.testTokensWithThinking(total, exchange.reasoningTokens())
                : this.strings.testTokens(total);
    }

    private String answered(Exchange exchange) {
        return exchange.hasResponse() ? this.strings.testAnswered(exchange.status(), duration(exchange.durationMs()))
                : this.strings.testNoResponse();
    }

    private String duration(long durationMs) {
        if (durationMs < MS_PER_SECOND) {
            return this.strings.logDuration(Math.max(durationMs, 0));
        }
        return this.strings
            .testSeconds(String.format(Locale.getDefault(), "%.1f", durationMs / (double) MS_PER_SECOND));
    }

    private static String advice(String value, String hint) {
        return (hint != null) ? value + "\n" + hint : value;
    }

    private void addItem(LinearLayout group, int state, String headline, String supporting) {
        LinearLayout item = listItem();
        int iconSize = this.style.dp(ICON_SIZE_DP);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconParams.setMarginEnd(this.style.dp(ICON_GAP_DP));
        item.addView(statusIcon(state), iconParams);
        LinearLayout texts = MenuLayout.createColumn(this.activity);
        TextView title = this.style.text(headline, PanelStyle.BODY_SP, this.style.primaryText, null);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        texts.addView(title, PanelStyle.matchWidth(0));
        TextView detail = this.style.text(supporting, PanelStyle.SUPPORTING_SP, this.style.secondaryText, null);
        detail.setTextIsSelectable(true);
        detail.setVisibility(supporting.isEmpty() ? View.GONE : View.VISIBLE);
        texts.addView(detail, PanelStyle.matchWidth(0));
        item.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        group.addView(item, PanelStyle.matchWidth(0));
    }

    private View statusIcon(int state) {
        if (state == RUNNING) {
            ProgressBar spinner = new ProgressBar(this.activity, null, android.R.attr.progressBarStyleSmall);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(this.style.accent));
            return spinner;
        }
        ImageView icon = new ImageView(this.activity);
        if (state == PASS) {
            icon.setImageDrawable(this.icons.icon(PanelStyle.passIcon(), this.style.accent));
        } else if (state == FAIL) {
            icon.setImageDrawable(this.icons.icon(PanelStyle.failIcon(), this.icons.danger()));
        } else {
            icon.setImageDrawable(this.icons.icon(PanelStyle.uncheckedIcon(), this.style.secondaryText));
        }
        return icon;
    }

    private void addDetails(LinearLayout group, Exchange exchange) {
        if (!exchange.wasSent()) {
            return;
        }
        String machineText = exchange.hasResponse() ? exchange.requestText() + "\n\n" + responseText(exchange)
                : exchange.requestText();
        LinearLayout item = listItem();
        TextView title = this.style.text(this.strings.testShowDetails(), PanelStyle.BODY_SP, this.style.primaryText,
                null);
        item.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(this.activity);
        chevron.setImageDrawable(this.icons.icon(PanelStyle.expandIcon(), this.style.secondaryText));
        int iconSize = this.style.dp(ICON_SIZE_DP);
        item.addView(chevron, new LinearLayout.LayoutParams(iconSize, iconSize));
        item.setBackground(this.style.ripple(GROUP_RADIUS_DP));
        LinearLayout block = MenuLayout.createColumn(this.activity);
        int inset = this.style.dp(ITEM_HORIZONTAL_PADDING_DP);
        block.setPadding(inset, 0, inset, this.style.dp(ITEM_VERTICAL_PADDING_DP));
        TextView code = this.style.text(machineText, PanelStyle.CODE_SP, this.style.primaryText, Typeface.MONOSPACE);
        code.setTextIsSelectable(true);
        int padding = this.style.dp(CODE_PADDING_DP);
        code.setPadding(padding, padding, padding, padding);
        code.setBackground(this.style.rounded(this.style.cardSurface, CODE_RADIUS_DP));
        block.addView(code, PanelStyle.matchWidth(0));
        block.addView(textButton(this.strings.copy(),
                () -> PanelStyle.copy(this.activity, this.strings.testTitle(), machineText, this.strings.copied())),
                PanelStyle.wrap());
        block.setVisibility(View.GONE);
        item.setOnClickListener((view) -> {
            boolean opening = block.getVisibility() != View.VISIBLE;
            block.setVisibility(opening ? View.VISIBLE : View.GONE);
            chevron.setImageDrawable(this.icons.icon(opening ? PanelStyle.collapseIcon() : PanelStyle.expandIcon(),
                    this.style.secondaryText));
        });
        group.addView(item, PanelStyle.matchWidth(0));
        group.addView(block, PanelStyle.matchWidth(0));
    }

    private LinearLayout listItem() {
        LinearLayout item = new LinearLayout(this.activity);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setMinimumHeight(this.style.dp(ITEM_MIN_HEIGHT_DP));
        int horizontal = this.style.dp(ITEM_HORIZONTAL_PADDING_DP);
        int vertical = this.style.dp(ITEM_VERTICAL_PADDING_DP);
        item.setPaddingRelative(horizontal, vertical, horizontal, vertical);
        return item;
    }

    private LinearLayout group() {
        LinearLayout group = MenuLayout.createColumn(this.activity);
        group.setBackground(this.style.rounded(this.style.screenBackground, GROUP_RADIUS_DP));
        int vertical = this.style.dp(GROUP_VERTICAL_PADDING_DP);
        group.setPadding(0, vertical, 0, vertical);
        return group;
    }

    private TextView sectionLabel(String text) {
        TextView label = this.style.text(text, PanelStyle.LABEL_LARGE_SP, this.style.secondaryText, this.style.medium);
        SettingsStyle.markHeading(label);
        return label;
    }

    private Button filledButton(String label, Runnable action) {
        Button button = this.icons.filledButton(this.style, label);
        button.setOnClickListener((view) -> action.run());
        return button;
    }

    private Button textButton(String label, Runnable action) {
        Button button = this.icons.textAction(label, this.style.accent);
        button.setOnClickListener((view) -> action.run());
        return button;
    }

    private String responseText(Exchange exchange) {
        StringBuilder text = new StringBuilder(exchange.responseText());
        if (exchange.isResponseTruncated()) {
            text.append("\n\n")
                .append(this.strings.testTruncated(exchange.responseBody().length(), exchange.responseChars()));
        }
        return text.toString();
    }

}
