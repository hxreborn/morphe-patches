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
package app.hxreborn.extension.pepper;

import java.util.List;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class LocalAlertsActivity extends Activity {

    static final String SAVED_KEYWORD_EXTRA = "app.hxreborn.extension.pepper.SAVED_KEYWORD";

    static final String LIST_FULL_EXTRA = "app.hxreborn.extension.pepper.LIST_FULL";

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private static final int PADDING_DP = 20;

    private static final int SECTION_GAP_DP = 12;

    private static final int ROW_PADDING_DP = 8;

    private static final int TITLE_SP = 24;

    private static final int NOTICE_SP = 14;

    private static final int KEYWORD_SP = 17;

    private static final int FILTER_SP = 13;

    private static final String TITLE = "Local keyword alerts";

    private static final String NOTE_PREFIX = "These alerts are stored on this device. "
            + "The app checks for new deals about every ";

    private static final String NOTE_SUFFIX = " minutes and posts a notification for each match.";

    private static final String EMPTY = "No local alerts yet. Create one from the Alerts tab or from a search.";

    private static final String DELETE = "Delete";

    private static final String SAVED_PREFIX = "Saved: ";

    private static final String FULL_NOTICE = "The list is full. Delete an alert before adding another.";

    private static final String MIN_TEMPERATURE_PREFIX = "Minimum temperature ";

    private static final String PRICE_RANGE_PREFIX = "Price ";

    private static final String PRICE_RANGE_SEPARATOR = " to ";

    private LocalAlertStore store;

    private LinearLayout rows;

    private TextView emptyView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        this.store = new LocalAlertStore(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(text(TITLE, TITLE_SP, Typeface.BOLD));
        content.addView(secondaryText(NOTE_PREFIX + AlertScheduler.PERIOD_MS / MILLIS_PER_MINUTE + NOTE_SUFFIX,
                NOTICE_SP, Typeface.NORMAL, SECTION_GAP_DP));
        String saved = getIntent().getStringExtra(SAVED_KEYWORD_EXTRA);
        if (saved != null) {
            content.addView(text(SAVED_PREFIX + saved, NOTICE_SP, Typeface.BOLD, SECTION_GAP_DP));
        }
        if (getIntent().getBooleanExtra(LIST_FULL_EXTRA, false)) {
            content.addView(text(FULL_NOTICE, NOTICE_SP, Typeface.BOLD, SECTION_GAP_DP));
        }
        this.rows = new LinearLayout(this);
        this.rows.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.rows, matchWidth(SECTION_GAP_DP));
        this.emptyView = secondaryText(EMPTY, NOTICE_SP, Typeface.NORMAL, SECTION_GAP_DP);
        content.addView(this.emptyView);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        final int padding = dp(PADDING_DP);
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(padding + insets.getSystemWindowInsetLeft(), padding + insets.getSystemWindowInsetTop(),
                        padding + insets.getSystemWindowInsetRight(), padding + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(scroll);
        scroll.requestApplyInsets();
        showAlerts();
    }

    private void showAlerts() {
        this.rows.removeAllViews();
        List<LocalAlert> alerts = this.store.alerts();
        for (LocalAlert alert : alerts) {
            this.rows.addView(row(alert), matchWidth(0));
        }
        this.emptyView.setVisibility(alerts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private View row(final LocalAlert alert) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(ROW_PADDING_DP), 0, dp(ROW_PADDING_DP));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(alert.getKeyword(), KEYWORD_SP, Typeface.BOLD));
        String filters = describeFilters(alert);
        if (!filters.isEmpty()) {
            labels.addView(secondaryText(filters, FILTER_SP, Typeface.NORMAL, 0));
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button delete = new Button(this, null, android.R.attr.borderlessButtonStyle);
        delete.setText(DELETE);
        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LocalAlertsActivity.this.store.remove(alert.getId());
                AlertScheduler.ensureScheduled(LocalAlertsActivity.this);
                showAlerts();
            }
        });
        row.addView(delete);
        return row;
    }

    private String describeFilters(LocalAlert alert) {
        StringBuilder filters = new StringBuilder();
        if (alert.getMinTemperature() > 0) {
            filters.append(MIN_TEMPERATURE_PREFIX).append(alert.getMinTemperature());
        }
        if (alert.getMinPrice() != null || alert.getMaxPrice() != null) {
            if (filters.length() > 0) {
                filters.append(", ");
            }
            filters.append(PRICE_RANGE_PREFIX)
                .append(priceText(alert.getMinPrice()))
                .append(PRICE_RANGE_SEPARATOR)
                .append(priceText(alert.getMaxPrice()));
        }
        return filters.toString();
    }

    private static String priceText(Integer price) {
        return (price != null) ? price.toString() : "";
    }

    private TextView text(String value, int sizeSp, int style) {
        return text(value, sizeSp, style, 0);
    }

    private TextView text(String value, int sizeSp, int style, int topMarginDp) {
        return styledText(value, sizeSp, style, topMarginDp, android.R.attr.textColorPrimary);
    }

    private TextView secondaryText(String value, int sizeSp, int style, int topMarginDp) {
        return styledText(value, sizeSp, style, topMarginDp, android.R.attr.textColorSecondary);
    }

    private TextView styledText(String value, int sizeSp, int style, int topMarginDp, int colorAttribute) {
        TextView view = new TextView(this);
        TypedArray colors = obtainStyledAttributes(new int[] { colorAttribute });
        ColorStateList color = colors.getColorStateList(0);
        colors.recycle();
        if (color != null) {
            view.setTextColor(color);
        }
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setLayoutParams(matchWidth(topMarginDp));
        return view;
    }

    private LinearLayout.LayoutParams matchWidth(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMarginDp);
        return params;
    }

    private int dp(int value) {
        return Math
            .round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

}
