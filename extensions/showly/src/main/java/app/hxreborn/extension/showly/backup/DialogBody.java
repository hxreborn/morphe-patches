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
package app.hxreborn.extension.showly.backup;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class DialogBody {

    private static final int SIDE_PADDING_DP = 24;

    private static final int TOP_PADDING_DP = 10;

    private static final int SECTION_GAP_DP = 16;

    private static final int CHOICE_PADDING_DP = 6;

    private static final int CHOICE_LABEL_GAP_DP = 8;

    private static final int CHOICE_MIN_HEIGHT_DP = 48;

    private static final int TEXT_SP = 16;

    private static final int NOTE_SP = 14;

    private final Context context;

    private final int accent;

    private final int secondary;

    private final LinearLayout layout;

    private TextView text;

    private RadioGroup choice;

    private ProgressBar progressBar;

    DialogBody(Context context, int accent, int secondary) {
        this.context = context;
        this.accent = accent;
        this.secondary = secondary;
        this.layout = new LinearLayout(context);
        this.layout.setOrientation(LinearLayout.VERTICAL);
        int side = Dimensions.dp(this.context, SIDE_PADDING_DP);
        this.layout.setPaddingRelative(side, Dimensions.dp(this.context, TOP_PADDING_DP), side, 0);
    }

    View scrollable() {
        ScrollView scroll = new ScrollView(this.context);
        scroll.addView(this.layout);
        return scroll;
    }

    void addText(String value) {
        this.text = new TextView(this.context);
        this.text.setTextAppearance(android.R.style.TextAppearance_Material_Subhead);
        this.text.setTextColor(themeColor(this.context, android.R.attr.textColorPrimary));
        this.text.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP);
        this.text.setText(value);
        add(this.text, 0);
    }

    void updateText(String value) {
        this.text.setText(value);
    }

    void addNote(String value) {
        TextView note = new TextView(this.context);
        note.setTextColor(this.secondary);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, NOTE_SP);
        note.setText(value);
        add(note, SECTION_GAP_DP);
    }

    void addChoice(String first, String firstSummary, String second, String secondSummary) {
        this.choice = new RadioGroup(this.context);
        RadioButton selected = option(first, firstSummary);
        this.choice.addView(selected, fullWidth());
        this.choice.addView(option(second, secondSummary), fullWidth());
        this.choice.check(selected.getId());
        add(this.choice, SECTION_GAP_DP);
    }

    private RadioButton option(String title, String summary) {
        RadioButton option = new RadioButton(this.context);
        option.setId(View.generateViewId());
        option.setGravity(Gravity.TOP | Gravity.START);
        option.setMinHeight(Dimensions.dp(this.context, CHOICE_MIN_HEIGHT_DP));
        option.setPaddingRelative(Dimensions.dp(this.context, CHOICE_LABEL_GAP_DP),
                Dimensions.dp(this.context, CHOICE_PADDING_DP), 0, Dimensions.dp(this.context, CHOICE_PADDING_DP));
        option.setTextColor(themeColor(this.context, android.R.attr.textColorPrimary));
        option.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP);
        option.setButtonTintList(new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { this.accent, this.secondary }));
        SpannableStringBuilder label = new SpannableStringBuilder(title).append('\n');
        int start = label.length();
        label.append(summary);
        label.setSpan(new RelativeSizeSpan((float) NOTE_SP / TEXT_SP), start, label.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        label.setSpan(new ForegroundColorSpan(this.secondary), start, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        option.setText(label);
        return option;
    }

    boolean isFirstChoiceSelected() {
        return this.choice != null && this.choice.getCheckedRadioButtonId() == this.choice.getChildAt(0).getId();
    }

    void addProgressBar() {
        this.progressBar = new ProgressBar(this.context, null, android.R.attr.progressBarStyleHorizontal);
        this.progressBar.setIndeterminate(true);
        ColorStateList color = ColorStateList.valueOf(this.accent);
        this.progressBar.setIndeterminateTintList(color);
        this.progressBar.setProgressTintList(color);
        add(this.progressBar, SECTION_GAP_DP);
        this.layout.setPaddingRelative(this.layout.getPaddingStart(), Dimensions.dp(this.context, SIDE_PADDING_DP),
                this.layout.getPaddingEnd(), Dimensions.dp(this.context, SECTION_GAP_DP));
    }

    void updateProgressBar(int position, int total) {
        this.progressBar.setIndeterminate(false);
        this.progressBar.setMax(total);
        this.progressBar.setProgress(position);
    }

    private void add(View view, int topGapDp) {
        LinearLayout.LayoutParams params = fullWidth();
        params.topMargin = Dimensions.dp(this.context, topGapDp);
        this.layout.addView(view, params);
    }

    private static LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static int themeColor(Context context, int attribute) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attribute, value, true);
        return (value.resourceId != 0) ? context.getColorStateList(value.resourceId).getDefaultColor() : value.data;
    }

}
