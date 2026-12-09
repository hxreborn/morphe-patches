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
package app.hxreborn.extension.protonvpn.pause;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class PauseDialog {

    private static final int CUSTOM_ROW = -1;

    private static final int LABEL_SP = 16;

    private static final int BODY_SP = 14;

    private static final int BUTTON_SP = 14;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_GAP_DP = 12;

    private static final int SECTION_GAP_DP = 8;

    private static final int INPUT_WIDTH_DP = 96;

    private final Activity activity;

    private final PauseAction onPause;

    private final PauseStrings strings;

    private final int textNormColor;

    private final int textWeakColor;

    private final int accentColor;

    private final List<RadioButton> radios = new ArrayList<>();

    private EditText customInput;

    private TextView pauseButton;

    private int selected = PauseDurations.DEFAULT_MINUTES;

    PauseDialog(Activity activity, PauseAction onPause) {
        this.activity = activity;
        this.onPause = onPause;
        this.strings = new PauseStrings(activity);
        this.textNormColor = PatchesTheme.textNorm(activity);
        this.textWeakColor = PatchesTheme.textWeak(activity);
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(PatchesTheme.backgroundSecondary(activity)));
    }

    static void show(Activity activity, PauseAction onPause) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new PauseDialog(activity, onPause).open();
    }

    private void open() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, this.strings.title()));
        surface.addView(PatchesDialog.createTextView(this.activity, this.strings.hint(), BODY_SP, this.textWeakColor),
                topMargin(ROW_GAP_DP));

        final LinearLayout options = new LinearLayout(this.activity);
        options.setOrientation(LinearLayout.VERTICAL);
        for (int minutes : PauseDurations.PRESET_MINUTES) {
            options.addView(optionRow(minutes, this.strings.duration(minutes), null));
        }
        options.addView(optionRow(CUSTOM_ROW, this.strings.custom(), customInput()));
        surface.addView(options, topMargin(SECTION_GAP_DP));

        final Dialog dialog = PatchesDialog.createDialog(this.activity, surface);
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, this.strings.cancel(), BUTTON_SP, this.textWeakColor),
                dialog::dismiss));
        this.pauseButton = PatchesDialog.createTextView(this.activity, this.strings.button(), BUTTON_SP,
                this.accentColor);
        actions.addView(PatchesDialog.configureActionButton(this.activity, this.pauseButton, () -> {
            final int minutes = chosenMinutes();
            if (minutes > 0) {
                dialog.dismiss();
                this.onPause.pause(minutes);
            }
        }));
        surface.addView(actions, topMargin(ROW_GAP_DP));
        refreshPauseButton();
        dialog.show();
    }

    private int chosenMinutes() {
        return (this.selected == CUSTOM_ROW) ? PauseDurations.parseCustomMinutes(this.customInput.getText())
                : this.selected;
    }

    private void refreshPauseButton() {
        final boolean enabled = chosenMinutes() > 0;
        this.pauseButton.setEnabled(enabled);
        this.pauseButton.setAlpha((enabled) ? 1f : 0.38f);
    }

    private EditText customInput() {
        this.customInput = new EditText(this.activity);
        this.customInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        this.customInput.setHint(this.strings.customHint());
        this.customInput.setSingleLine(true);
        this.customInput.setTextColor(this.textNormColor);
        this.customInput.setHintTextColor(this.textWeakColor);
        this.customInput.setTextSize(LABEL_SP);
        this.customInput.setGravity(Gravity.END);
        PatchesTheme.tintTextInput(this.customInput, this.accentColor);
        this.customInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                select(CUSTOM_ROW);
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });
        return this.customInput;
    }

    private View optionRow(int minutes, String label, EditText trailing) {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(PatchesTheme.dpToPx(this.activity, ROW_MIN_HEIGHT_DP));

        final RadioButton radio = new RadioButton(this.activity);
        radio.setTag(minutes);
        radio.setChecked(minutes == this.selected);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        radio.setButtonTintList(ColorStateList.valueOf(this.accentColor));
        this.radios.add(radio);
        row.addView(radio);

        final TextView text = PatchesDialog.createTextView(this.activity, label, LABEL_SP, this.textNormColor);
        text.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        final LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginStart(PatchesTheme.dpToPx(this.activity, ROW_GAP_DP));
        row.addView(text, labelParams);

        if (trailing != null) {
            row.addView(trailing, new LinearLayout.LayoutParams(PatchesTheme.dpToPx(this.activity, INPUT_WIDTH_DP),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        row.setContentDescription(label);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings({ "deprecation", "NullableProblems" })
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(RadioButton.class.getName());
                info.setCheckable(true);
                info.setChecked(radio.isChecked());
            }
        });
        PatchesTheme.makeClickable(row);
        row.setOnClickListener((ignored) -> {
            select(minutes);
            if (minutes == CUSTOM_ROW) {
                this.customInput.requestFocus();
            }
        });
        return row;
    }

    private void select(int minutes) {
        this.selected = minutes;
        for (RadioButton radio : this.radios) {
            radio.setChecked((int) radio.getTag() == minutes);
        }
        refreshPauseButton();
    }

    private LinearLayout.LayoutParams topMargin(int marginDp) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = PatchesTheme.dpToPx(this.activity, marginDp);
        return params;
    }

}
