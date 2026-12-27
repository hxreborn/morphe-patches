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
package app.hxreborn.extension.protonvpn.pause;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class PauseDialog {

    private static final int LABEL_SP = 16;

    private static final int BODY_SP = 14;

    private static final int BUTTON_SP = 14;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_GAP_DP = 12;

    private static final int SECTION_GAP_DP = 8;

    private static final int INPUT_WIDTH_DP = 80;

    private static final float DISABLED_ALPHA = 0.38f;

    private final Activity activity;

    private final boolean choosingDefault;

    private final DurationChoice onChoice;

    private final PauseStrings strings;

    private final PausePreferences preferences;

    private final int textNormColor;

    private final int textWeakColor;

    private final int accentColor;

    private Dialog dialog;

    private EditText customInput;

    private TextView customAction;

    private CheckBox makeDefaultBox;

    private PauseDialog(Activity activity, boolean choosingDefault, DurationChoice onChoice) {
        this.activity = activity;
        this.choosingDefault = choosingDefault;
        this.onChoice = onChoice;
        this.strings = new PauseStrings(activity);
        this.preferences = new PausePreferences(activity);
        this.textNormColor = PatchesTheme.textNorm(activity);
        this.textWeakColor = PatchesTheme.textWeak(activity);
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(PatchesTheme.backgroundSecondary(activity)));
    }

    static void showPause(Activity activity, DurationChoice onChoice) {
        show(activity, false, onChoice);
    }

    static void showChooseDefault(Activity activity, DurationChoice onChoice) {
        show(activity, true, onChoice);
    }

    private static void show(Activity activity, boolean choosingDefault, DurationChoice onChoice) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new PauseDialog(activity, choosingDefault, onChoice).open();
    }

    private void open() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity,
                (this.choosingDefault) ? this.strings.defaultTitle() : this.strings.title()));
        surface.addView(PatchesDialog.createTextView(this.activity,
                (this.choosingDefault) ? this.strings.defaultHint() : this.strings.hint(), BODY_SP, this.textWeakColor),
                topMargin(ROW_GAP_DP));

        final int defaultMinutes = this.preferences.defaultMinutes();
        final LinearLayout options = new LinearLayout(this.activity);
        options.setOrientation(LinearLayout.VERTICAL);
        for (int minutes : PauseDurations.PRESET_MINUTES) {
            options.addView(durationRow(minutes, minutes == defaultMinutes));
        }
        options.addView(customRow(defaultMinutes));
        if (!this.choosingDefault) {
            options.addView(makeDefaultRow());
        }
        final ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(options);
        final LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = PatchesTheme.dpToPx(this.activity, SECTION_GAP_DP);
        surface.addView(scroll, scrollParams);

        this.dialog = PatchesDialog.createDialog(this.activity, surface);
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, this.strings.cancel(), BUTTON_SP, this.textWeakColor),
                this.dialog::dismiss));
        surface.addView(actions, topMargin(ROW_GAP_DP));
        refreshCustomAction();
        this.dialog.show();
    }

    private View durationRow(int minutes, boolean isDefault) {
        final String label = this.strings.duration(minutes);
        final LinearLayout row = optionRow(label, isDefault);
        row.setContentDescription((isDefault) ? label + ", " + this.strings.defaultBadge() : label);
        row.setOnClickListener((ignored) -> choose(minutes));
        return row;
    }

    private View customRow(int defaultMinutes) {
        final boolean isDefault = !PauseDurations.PRESET_MINUTES.contains(defaultMinutes);
        final LinearLayout row = optionRow(this.strings.custom(), isDefault);
        row.addView(customInput((isDefault) ? defaultMinutes : this.preferences.customMinutes()),
                new LinearLayout.LayoutParams(PatchesTheme.dpToPx(this.activity, INPUT_WIDTH_DP),
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        this.customAction = PatchesDialog.createTextView(this.activity,
                (this.choosingDefault) ? this.strings.set() : this.strings.button(), BUTTON_SP, this.accentColor);
        row.addView(PatchesDialog.configureActionButton(this.activity, this.customAction, this::chooseCustom));
        row.setOnClickListener((ignored) -> this.customInput.requestFocus());
        return row;
    }

    private EditText customInput(int prefilledMinutes) {
        this.customInput = new EditText(this.activity);
        this.customInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        this.customInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        this.customInput.setHint(this.strings.customHint());
        this.customInput.setSingleLine(true);
        this.customInput.setTextColor(this.textNormColor);
        this.customInput.setHintTextColor(this.textWeakColor);
        this.customInput.setTextSize(LABEL_SP);
        this.customInput.setGravity(Gravity.END);
        if (prefilledMinutes > 0) {
            this.customInput.setText(String.valueOf(prefilledMinutes));
        }
        PatchesTheme.tintTextInput(this.customInput, this.accentColor);
        this.customInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            chooseCustom();
            return true;
        });
        this.customInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                refreshCustomAction();
            }
        });
        return this.customInput;
    }

    private View makeDefaultRow() {
        this.makeDefaultBox = new CheckBox(this.activity);
        this.makeDefaultBox.setText(this.strings.makeDefault());
        this.makeDefaultBox.setTextColor(this.textNormColor);
        this.makeDefaultBox.setTextSize(BODY_SP);
        this.makeDefaultBox.setButtonTintList(ColorStateList.valueOf(this.accentColor));
        this.makeDefaultBox.setMinimumHeight(PatchesTheme.dpToPx(this.activity, ROW_MIN_HEIGHT_DP));
        return this.makeDefaultBox;
    }

    private LinearLayout optionRow(String label, boolean isDefault) {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(PatchesTheme.dpToPx(this.activity, ROW_MIN_HEIGHT_DP));
        PatchesTheme.makeClickable(row);
        row.addView(decorativeText(label, LABEL_SP, this.textNormColor),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (isDefault) {
            row.addView(decorativeText(this.strings.defaultBadge(), BODY_SP, this.textWeakColor));
        }
        return row;
    }

    private TextView decorativeText(String text, int sizeSp, int color) {
        final TextView view = PatchesDialog.createTextView(this.activity, text, sizeSp, color);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private void chooseCustom() {
        final int minutes = PauseDurations.parseCustomMinutes(this.customInput.getText());
        if (minutes > 0) {
            this.preferences.setCustomMinutes(minutes);
            choose(minutes);
        }
    }

    private void choose(int minutes) {
        if (this.choosingDefault || this.makeDefaultBox.isChecked()) {
            this.preferences.setDefaultMinutes(minutes);
        }
        this.dialog.dismiss();
        this.onChoice.chosen(minutes);
    }

    private void refreshCustomAction() {
        final boolean enabled = PauseDurations.parseCustomMinutes(this.customInput.getText()) > 0;
        this.customAction.setEnabled(enabled);
        this.customAction.setAlpha((enabled) ? 1f : DISABLED_ALPHA);
    }

    private LinearLayout.LayoutParams topMargin(int marginDp) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = PatchesTheme.dpToPx(this.activity, marginDp);
        return params;
    }

}
