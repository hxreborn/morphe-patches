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

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

@SuppressLint("ViewConstructor")
public final class SearchField extends LinearLayout {

    static final int HEIGHT_DP = 48;

    private static final String SEARCH_STROKE = "M 4 10.5 C 4 6.91 6.91 4 10.5 4 C 14.09 4 17 6.91 17 10.5 C 17 14.09 "
            + "14.09 17 10.5 17 C 6.91 17 4 14.09 4 10.5 Z M 15.5 15.5 L 20 20";

    private static final String CLEAR_STROKE = "M 6 6 L 18 18 M 18 6 L 6 18";

    private static final String HINT = "Search settings";

    private static final String CLEAR = "Clear search";

    private static final float TEXT_SP = 16f;

    private static final int RADIUS_DP = 24;

    private static final int START_PADDING_DP = 16;

    private static final int ICON_GAP_DP = 16;

    private final EditText input;

    private final ImageView clear;

    public SearchField(Context context, SettingsStyle style, String hint, String query, QueryListener listener) {
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(style.dp(HEIGHT_DP));
        setBackground(style.rounded(style.cardSurface, RADIUS_DP));
        this.input = new EditText(context);
        this.input.setBackground(null);
        this.input.setPaddingRelative(style.dp(START_PADDING_DP), 0, 0, 0);
        this.input.setSingleLine(true);
        this.input.setInputType(InputType.TYPE_CLASS_TEXT);
        this.input.setImeOptions(
                EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        this.input.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP);
        this.input.setTextColor(style.primaryText);
        this.input.setHintTextColor(style.secondaryText);
        this.input.setHint(hint);
        this.input.setText(query);
        this.input.setSelection(query.length());
        addView(this.input, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        this.clear = style.iconButton(new PathIcon(style.primaryText, CLEAR_STROKE, null, false),
                MenuStrings.text(context, "hx_menu_clear_search", CLEAR), () -> this.input.setText(""));
        addView(this.clear, new LayoutParams(style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP),
                style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP)));
        showClear(query);
        this.input.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                showClear(text);
                listener.onQueryChanged(text.toString());
            }

        });
        this.input.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) {
                return false;
            }
            hideKeyboard();
            return true;
        });
    }

    static View entry(Context context, SettingsStyle style, Runnable open) {
        LinearLayout entry = new LinearLayout(context);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setMinimumHeight(style.dp(HEIGHT_DP));
        entry.setPaddingRelative(style.dp(START_PADDING_DP), 0, style.dp(START_PADDING_DP), 0);
        entry.setBackground(style.pressable(style.rounded(style.cardSurface, RADIUS_DP)));
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(icon(style));
        icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams iconParams = new LayoutParams(style.dp(SettingsStyle.ICON_DP), style.dp(SettingsStyle.ICON_DP));
        iconParams.setMarginEnd(style.dp(ICON_GAP_DP));
        entry.addView(icon, iconParams);
        TextView hint = style.text(hint(context), TEXT_SP, style.secondaryText, null);
        entry.addView(hint, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        entry.setContentDescription(hint.getText());
        entry.setOnClickListener((view) -> open.run());
        return entry;
    }

    static PathIcon icon(SettingsStyle style) {
        return new PathIcon(style.primaryText, SEARCH_STROKE, null, false);
    }

    static String hint(Context context) {
        return MenuStrings.text(context, "hx_menu_search", HINT);
    }

    String query() {
        return this.input.getText().toString();
    }

    void showKeyboard() {
        this.input.requestFocus();
        this.input.post(() -> keyboard().showSoftInput(this.input, InputMethodManager.SHOW_IMPLICIT));
    }

    void hideKeyboard() {
        keyboard().hideSoftInputFromWindow(getWindowToken(), 0);
    }

    private InputMethodManager keyboard() {
        return (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
    }

    private void showClear(CharSequence query) {
        this.clear.setVisibility((query.length() > 0) ? VISIBLE : INVISIBLE);
    }

}
