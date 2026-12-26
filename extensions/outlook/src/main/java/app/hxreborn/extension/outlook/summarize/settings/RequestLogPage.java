/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.outlook.summarize.settings;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.outlook.summarize.PanelStyle;
import app.hxreborn.extension.outlook.summarize.ProviderRows;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatFailure;
import app.hxreborn.extension.outlook.summarize.chat.LoggedRequest;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.chat.RequestLog;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class RequestLogPage {

    static final int FILTER_ALL = 0;

    static final int FILTER_SUMMARIES = 1;

    static final int FILTER_FOLLOW_UPS = 2;

    static final int FILTER_CHECKS = 3;

    private static final int HTTP_ERROR_STATUS = 400;

    private static final int HTTP_SUCCESS_STATUS = 200;

    private static final int HTTP_REDIRECT_STATUS = 300;

    private static final int TONAL_ALPHA = 0x33;

    private static final float TITLE_SMALL_SP = 14f;

    private static final float PILL_SP = 12f;

    private static final float MODEL_SP = 13f;

    private static final int CHIP_HEIGHT_DP = 32;

    private static final int CHIP_RADIUS_DP = 8;

    private static final int CHIP_HORIZONTAL_PADDING_DP = 12;

    private static final int CHIP_ICON_DP = 18;

    private static final int CHIP_GAP_DP = 8;

    private static final int CHIP_STROKE_DP = 1;

    private static final int CARD_RADIUS_DP = 12;

    private static final int CARD_GAP_DP = 4;

    private static final int CARD_HORIZONTAL_PADDING_DP = 16;

    private static final int CARD_VERTICAL_PADDING_DP = 12;

    private static final int PILL_RADIUS_DP = 6;

    private static final int PILL_HORIZONTAL_PADDING_DP = 6;

    private static final int PILL_VERTICAL_PADDING_DP = 2;

    private static final int ITEM_GAP_DP = 8;

    private static final int DETAIL_GAP_DP = 16;

    private static final int LINE_GAP_DP = 6;

    private static final int SECTION_TOP_DP = 16;

    private static final int SECTION_BOTTOM_DP = 8;

    private static final int EMPTY_PADDING_DP = 48;

    private static final int CODE_PADDING_DP = 12;

    private static final int CODE_RADIUS_DP = 8;

    private static final String USAGE_FORMAT = "usage prompt_tokens=%1$d completion_tokens=%2$d total_tokens=%3$d";

    private static final int DATE_FLAGS = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
            | DateUtils.FORMAT_ABBREV_MONTH;

    private static final String TIME_PATTERN = "HH:mm:ss";

    private static final int DAYS_PER_YEAR_KEY = 1000;

    private final PatchesMenuScreen screen;

    private final Activity activity;

    private final SettingsStyle style;

    private final PanelStyle colors;

    private final SummaryStrings strings;

    private final RequestLog log;

    private final String currentHost;

    private final Runnable onChanged;

    private final LinearLayout chips;

    private final LinearLayout list;

    private View clear;

    private final SharedPreferences.OnSharedPreferenceChangeListener logWatcher = (changed, key) -> show();

    private int filter = FILTER_ALL;

    public RequestLogPage(PatchesMenuScreen screen, SummaryStrings strings, RequestLog log, String currentHost,
            Runnable onChanged) {
        this.screen = screen;
        this.activity = screen.activity();
        this.style = screen.style();
        this.colors = new PanelStyle(this.activity);
        this.strings = strings;
        this.log = log;
        this.currentHost = (currentHost != null) ? currentHost : "";
        this.onChanged = onChanged;
        this.chips = row();
        this.list = MenuLayout.createColumn(this.activity);
    }

    public static String summary(SummaryStrings strings, int count) {
        if (count == 0) {
            return strings.logEmpty();
        }
        return (count == 1) ? strings.logOne() : strings.logCount(count);
    }

    public View create() {
        LinearLayout body = MenuLayout.createColumn(this.activity);
        HorizontalScrollView chipScroll = new HorizontalScrollView(this.activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.addView(this.chips);
        body.addView(chipScroll, PanelStyle.matchWidth(0));
        body.addView(this.list, PanelStyle.matchWidth(0));
        this.clear = this.style.appBarAction(this.colors.icon(PanelStyle.clearIcon(), this.style.primaryText),
                this.strings.logClear(), this::confirmClear);
        show();
        body.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                RequestLogPage.this.log.watch(RequestLogPage.this.logWatcher);
                show();
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {
                RequestLogPage.this.log.unwatch(RequestLogPage.this.logWatcher);
            }
        });
        return ProviderRows.page(this.screen, this.strings.logTitle(), this.clear, body);
    }

    private void show() {
        List<LoggedRequest> entries = this.log.entries();
        showChips(entries);
        this.list.removeAllViews();
        this.clear.setEnabled(!entries.isEmpty());
        this.clear.setAlpha(entries.isEmpty() ? PanelStyle.DISABLED_ALPHA : 1f);
        if (entries.isEmpty()) {
            TextView empty = this.style.text(this.strings.logNoneYet(), PanelStyle.SUPPORTING_SP,
                    this.style.secondaryText, null);
            empty.setGravity(Gravity.CENTER);
            int padding = this.style.dp(EMPTY_PADDING_DP);
            empty.setPadding(0, padding, 0, padding);
            this.list.addView(empty, PanelStyle.matchWidth(0));
            return;
        }
        SimpleDateFormat timeFormat = new SimpleDateFormat(TIME_PATTERN, Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        int shownDay = -1;
        for (LoggedRequest entry : entries) {
            if (!matches(entry, this.filter)) {
                continue;
            }
            calendar.setTimeInMillis(entry.timeMs());
            int dayKey = calendar.get(Calendar.YEAR) * DAYS_PER_YEAR_KEY + calendar.get(Calendar.DAY_OF_YEAR);
            if (dayKey != shownDay) {
                shownDay = dayKey;
                String day = DateUtils.formatDateTime(this.activity, entry.timeMs(), DATE_FLAGS);
                TextView header = this.style.text(day, TITLE_SMALL_SP, this.style.secondaryText, this.style.medium);
                SettingsStyle.markHeading(header);
                LinearLayout.LayoutParams headerParams = PanelStyle.matchWidth(this.style.dp(SECTION_TOP_DP));
                headerParams.bottomMargin = this.style.dp(SECTION_BOTTOM_DP);
                this.list.addView(header, headerParams);
            }
            this.list.addView(card(entry, timeFormat), PanelStyle.matchWidth(this.style.dp(CARD_GAP_DP)));
        }
        TextView note = this.style.text(this.strings.logNote(), PanelStyle.LABEL_SMALL_SP, this.style.secondaryText,
                null);
        this.list.addView(note, PanelStyle.matchWidth(this.style.dp(SECTION_TOP_DP)));
    }

    private void showChips(List<LoggedRequest> entries) {
        this.chips.removeAllViews();
        int[] counts = new int[4];
        for (LoggedRequest entry : entries) {
            counts[FILTER_ALL]++;
            counts[filterOf(entry.kind())]++;
        }
        if (counts[this.filter] == 0) {
            this.filter = FILTER_ALL;
        }
        addChip(FILTER_ALL, this.strings.logFilterAll(counts[FILTER_ALL]), true);
        addChip(FILTER_SUMMARIES, this.strings.logFilterSummaries(counts[FILTER_SUMMARIES]),
                counts[FILTER_SUMMARIES] > 0);
        addChip(FILTER_FOLLOW_UPS, this.strings.logFilterFollowUps(counts[FILTER_FOLLOW_UPS]),
                counts[FILTER_FOLLOW_UPS] > 0);
        addChip(FILTER_CHECKS, this.strings.logFilterChecks(counts[FILTER_CHECKS]), counts[FILTER_CHECKS] > 0);
    }

    private void addChip(int chipFilter, String label, boolean visible) {
        if (!visible) {
            return;
        }
        boolean selected = chipFilter == this.filter;
        TextView chip = this.style.text(label, PanelStyle.LABEL_LARGE_SP,
                selected ? SettingsStyle.contentColorOn(this.style.tonalContainer) : this.style.secondaryText,
                this.style.medium);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        GradientDrawable shape = this.style.rounded(selected ? this.style.tonalContainer : 0, CHIP_RADIUS_DP);
        if (!selected) {
            shape.setStroke(this.style.dp(CHIP_STROKE_DP), this.style.divider);
        }
        int inset = (this.style.dp(PanelStyle.TOUCH_TARGET_DP) - this.style.dp(CHIP_HEIGHT_DP)) / 2;
        chip.setBackground(new InsetDrawable(shape, 0, inset, 0, inset));
        int horizontal = this.style.dp(CHIP_HORIZONTAL_PADDING_DP);
        chip.setPaddingRelative(horizontal, 0, horizontal, 0);
        if (selected) {
            Drawable check = this.colors.icon(PanelStyle.checkIcon(),
                    SettingsStyle.contentColorOn(this.style.tonalContainer));
            if (check != null) {
                int size = this.style.dp(CHIP_ICON_DP);
                check.setBounds(0, 0, size, size);
            }
            chip.setCompoundDrawablesRelative(check, null, null, null);
            chip.setCompoundDrawablePadding(this.style.dp(ITEM_GAP_DP));
        }
        chip.setSelected(selected);
        chip.setOnClickListener((view) -> {
            this.filter = chipFilter;
            show();
        });
        LinearLayout.LayoutParams params = PanelStyle.wrap();
        params.setMarginEnd(this.style.dp(CHIP_GAP_DP));
        this.chips.addView(chip, params);
    }

    private View card(LoggedRequest entry, SimpleDateFormat timeFormat) {
        LinearLayout card = MenuLayout.createColumn(this.activity);
        int horizontal = this.style.dp(CARD_HORIZONTAL_PADDING_DP);
        int vertical = this.style.dp(CARD_VERTICAL_PADDING_DP);
        card.setPadding(horizontal, vertical, horizontal, vertical);
        card.setBackground(this.style.rounded(this.style.cardSurface, CARD_RADIUS_DP));
        LinearLayout first = row();
        first.setGravity(Gravity.CENTER_VERTICAL);
        first.addView(statusPill(entry), gapAfter());
        first.addView(pill(kindLabel(entry.kind()), this.style.secondaryText, this.style.surfaceContainer, false),
                gapAfter());
        TextView model = this.style.text(entry.model(), MODEL_SP, this.style.primaryText, Typeface.MONOSPACE);
        model.setSingleLine(true);
        model.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        first.addView(model, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView time = this.style.text(timeFormat.format(new Date(entry.timeMs())), PILL_SP, this.style.secondaryText,
                null);
        LinearLayout.LayoutParams timeParams = PanelStyle.wrap();
        timeParams.setMarginStart(this.style.dp(ITEM_GAP_DP));
        first.addView(time, timeParams);
        card.addView(first, PanelStyle.matchWidth(0));
        LinearLayout second = row();
        if (entry.durationMs() >= 0) {
            second.addView(detail(this.strings.logDuration(entry.durationMs())), detailParams(second));
        }
        second.addView(detail(tokens(entry)), detailParams(second));
        if (!entry.host().isEmpty() && !entry.host().equals(this.currentHost)) {
            TextView host = detail(entry.host());
            host.setSingleLine(true);
            host.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            second.addView(host, detailParams(second));
        }
        card.addView(second, PanelStyle.matchWidth(this.style.dp(LINE_GAP_DP)));
        card.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        card.setFocusable(true);
        if (!entry.details().isEmpty()) {
            View details = details(entry);
            details.setVisibility(View.GONE);
            card.addView(details, PanelStyle.matchWidth(this.style.dp(CARD_VERTICAL_PADDING_DP)));
            card.setOnClickListener((view) -> details
                .setVisibility((details.getVisibility() == View.VISIBLE) ? View.GONE : View.VISIBLE));
        }
        return card;
    }

    private View details(LoggedRequest entry) {
        String machineText = entry.details();
        if (entry.hasUsage()) {
            machineText = machineText + "\n\n" + String.format(Locale.ROOT, USAGE_FORMAT, entry.promptTokens(),
                    entry.completionTokens(), entry.tokenTotal());
        }
        String copied = machineText;
        LinearLayout block = MenuLayout.createColumn(this.activity);
        TextView code = this.style.text(machineText, PanelStyle.CODE_SP, this.style.primaryText, Typeface.MONOSPACE);
        code.setTextIsSelectable(true);
        int padding = this.style.dp(CODE_PADDING_DP);
        code.setPadding(padding, padding, padding, padding);
        code.setBackground(this.style.rounded(this.style.screenBackground, CODE_RADIUS_DP));
        block.addView(code, PanelStyle.matchWidth(0));
        TextView copy = this.style.text(this.strings.copy(), PanelStyle.LABEL_LARGE_SP, this.style.accentText,
                this.style.medium);
        copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setMinHeight(this.style.dp(PanelStyle.TOUCH_TARGET_DP));
        copy.setOnClickListener(
                (view) -> PanelStyle.copy(this.activity, this.strings.logTitle(), copied, this.strings.copied()));
        block.addView(copy, PanelStyle.wrap());
        return block;
    }

    private TextView statusPill(LoggedRequest entry) {
        if (entry.wasStopped() || entry.wasClosed()) {
            String label = entry.wasStopped() ? this.strings.stopped() : this.strings.logClosed();
            return pill(label, this.style.secondaryText, this.style.surfaceContainer, true);
        }
        if (entry.failure() != null && entry.status() <= 0) {
            return tonalPill(this.strings.logFailed(), this.colors.danger());
        }
        String status = String.valueOf(entry.status());
        if (entry.failure() != null || entry.status() >= HTTP_ERROR_STATUS) {
            return tonalPill(status, this.colors.danger());
        }
        if (entry.status() >= HTTP_SUCCESS_STATUS && entry.status() < HTTP_REDIRECT_STATUS) {
            return tonalPill(status, this.colors.success());
        }
        return pill(status, this.style.secondaryText, this.style.surfaceContainer, true);
    }

    private TextView tonalPill(String label, int color) {
        return pill(label, color, SettingsStyle.colorWithAlpha(color, TONAL_ALPHA), true);
    }

    private TextView pill(String label, int textColor, int fill, boolean monospace) {
        TextView pill = this.style.text(label, PILL_SP, textColor, monospace ? Typeface.MONOSPACE : this.style.medium);
        int horizontal = this.style.dp(PILL_HORIZONTAL_PADDING_DP);
        int vertical = this.style.dp(PILL_VERTICAL_PADDING_DP);
        pill.setPadding(horizontal, vertical, horizontal, vertical);
        pill.setBackground(this.style.rounded(fill, PILL_RADIUS_DP));
        return pill;
    }

    private TextView detail(String text) {
        return this.style.text(text, PanelStyle.SUPPORTING_SP, this.style.secondaryText, null);
    }

    private LinearLayout.LayoutParams detailParams(LinearLayout line) {
        LinearLayout.LayoutParams params = PanelStyle.wrap();
        if (line.getChildCount() > 0) {
            params.setMarginStart(this.style.dp(DETAIL_GAP_DP));
        }
        return params;
    }

    private LinearLayout.LayoutParams gapAfter() {
        LinearLayout.LayoutParams params = PanelStyle.wrap();
        params.setMarginEnd(this.style.dp(ITEM_GAP_DP));
        return params;
    }

    private String tokens(LoggedRequest entry) {
        if (entry.hasUsage()) {
            return this.strings.testTokens(entry.tokenTotal());
        }
        if (!entry.usedTokens() || failedWithoutAnswer(entry)) {
            return this.strings.logNoTokens();
        }
        return this.strings.logTokensNotReported();
    }

    private static boolean failedWithoutAnswer(LoggedRequest entry) {
        ChatFailure failure = entry.failure();
        if (failure == null) {
            return false;
        }
        if (entry.status() >= HTTP_ERROR_STATUS) {
            return true;
        }
        return entry.status() <= 0
                && (failure == ChatFailure.HOST_NOT_FOUND || failure == ChatFailure.CLEARTEXT_NOT_ALLOWED);
    }

    private void confirmClear() {
        AlertDialog confirmation = new AlertDialog.Builder(this.activity).setMessage(this.strings.logClearConfirm())
            .setPositiveButton(this.strings.logClear(), (shown, which) -> {
                if (!this.log.clear()) {
                    Toast.makeText(this.activity, this.strings.logClearFailed(), Toast.LENGTH_SHORT).show();
                }
                this.filter = FILTER_ALL;
                show();
                this.onChanged.run();
            })
            .setNegativeButton(this.strings.cancel(), null)
            .show();
        this.colors.styleDialog(confirmation, this.style);
    }

    static boolean matches(LoggedRequest entry, int filter) {
        return filter == FILTER_ALL || filterOf(entry.kind()) == filter;
    }

    private static int filterOf(RequestKind kind) {
        switch (kind) {
            case SUMMARY:
            case REGENERATE:
                return FILTER_SUMMARIES;
            case FOLLOW_UP:
            case REGENERATE_FOLLOW_UP:
                return FILTER_FOLLOW_UPS;
            default:
                return FILTER_CHECKS;
        }
    }

    private String kindLabel(RequestKind kind) {
        switch (kind) {
            case FOLLOW_UP:
                return this.strings.logFollowUp();
            case REGENERATE:
            case REGENERATE_FOLLOW_UP:
                return this.strings.regenerate();
            case TEST_MESSAGE:
                return this.strings.logTestMessage();
            case MODEL_LIST:
                return this.strings.testModelsLabel();
            case CONNECTION_CHECK:
                return this.strings.logConnectionCheck();
            default:
                return this.strings.logSummary();
        }
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

}
