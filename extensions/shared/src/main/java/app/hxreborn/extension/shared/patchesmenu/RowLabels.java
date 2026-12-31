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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

@SuppressWarnings("ViewConstructor")
public final class RowLabels extends LinearLayout {

    private final SettingsStyle style;

    private final String key;

    private final String title;

    private final TextView titleView;

    private final TextView supportingView;

    private final List<Runnable> switchListeners = new ArrayList<>();

    private String description;

    private String summary;

    private String requirement;

    private String requiredTitle;

    private TextView value;

    private Runnable page;

    private String pageIcon;

    RowLabels(Context context, SettingsStyle style, String key, String title, float titleSp, String text,
            float textSp) {
        super(context);
        setOrientation(VERTICAL);
        this.style = style;
        this.key = key;
        this.title = title;
        this.titleView = style.text(title, titleSp, style.primaryText, null);
        this.supportingView = style.text("", textSp, style.secondaryText, null);
        addView(this.titleView);
        addView(this.supportingView);
        describe(text, text);
    }

    public static RowLabels of(View row) {
        if (row instanceof RowLabels labels) {
            return labels;
        }
        if (row instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                RowLabels labels = of(group.getChildAt(index));
                if (labels != null) {
                    return labels;
                }
            }
        }
        return null;
    }

    public void describe(String description, String summary) {
        this.description = (description != null) ? description : "";
        this.summary = (summary != null) ? summary : "";
        showDescription(this.summary);
    }

    public String key() {
        return this.key;
    }

    String title() {
        return this.title;
    }

    String description() {
        return this.description;
    }

    void require(String requiredTitle, String requirement) {
        this.requiredTitle = requiredTitle;
        this.requirement = requirement;
    }

    String requirement() {
        return this.requirement;
    }

    String requiredTitle() {
        return this.requiredTitle;
    }

    void addSwitchListener(Runnable listener) {
        this.switchListeners.add(listener);
    }

    void notifySwitched() {
        for (Runnable listener : this.switchListeners) {
            listener.run();
        }
    }

    void opensPage(Runnable page, String icon) {
        this.page = page;
        this.pageIcon = icon;
    }

    String pageIcon() {
        return this.pageIcon;
    }

    Runnable page() {
        return this.page;
    }

    void setValue(TextView value) {
        this.value = value;
    }

    TextView value() {
        return this.value;
    }

    void showMatch(List<TextRange> titleRanges, List<TextRange> descriptionRanges) {
        this.titleView.setText(marked(this.title, titleRanges));
        if (this.requirement != null) {
            showDescription(this.requirement);
            return;
        }
        String shown = this.summary;
        for (TextRange range : descriptionRanges) {
            if (!this.description.startsWith(this.summary) || range.end > this.summary.length()) {
                shown = RowSummary.withoutPeriod(this.description);
            }
        }
        showDescription(marked(shown, descriptionRanges));
    }

    void clearMatch() {
        this.titleView.setText(this.title);
        showDescription(this.summary);
    }

    private void showDescription(CharSequence text) {
        this.supportingView.setText(text);
        this.supportingView.setVisibility((text.length() > 0) ? VISIBLE : GONE);
    }

    private CharSequence marked(String text, List<TextRange> ranges) {
        SpannableString marked = new SpannableString(text);
        for (TextRange range : ranges) {
            int end = Math.min(range.end, text.length());
            if (range.start < end) {
                marked.setSpan(new ForegroundColorSpan(this.style.accentText), range.start, end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                marked.setSpan(new StyleSpan(Typeface.BOLD), range.start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return marked;
    }

}
