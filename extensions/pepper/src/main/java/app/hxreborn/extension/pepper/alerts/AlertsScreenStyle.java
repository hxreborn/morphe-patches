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
package app.hxreborn.extension.pepper.alerts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import app.hxreborn.extension.pepper.settings.PatchesSettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AlertsScreenStyle {

    static final int CARD_GAP_DP = 8;

    static final int SECTION_GAP_DP = 16;

    static final int FIELD_GAP_DP = 8;

    private static final int ICON_BUTTON_DP = 48;

    private static final int CARD_PADDING_DP = 16;

    private static final int ROW_END_PADDING_DP = 4;

    private static final int ROW_VERTICAL_PADDING_DP = 12;

    private static final int SELECT_ROW_MIN_HEIGHT_DP = 64;

    private static final int STROKE_DP = 1;

    private static final int BUTTON_HEIGHT_DP = 40;

    private static final int BUTTON_PADDING_DP = 24;

    private static final int CHIP_HEIGHT_DP = 32;

    private static final int CHIP_TOUCH_HEIGHT_DP = 48;

    private static final int ACCOUNT_CHIP_HEIGHT_DP = 24;

    private static final int CHIP_RADIUS_DP = 8;

    private static final int CHIP_PADDING_DP = 8;

    private static final int FIELD_HEIGHT_DP = 56;

    private static final int FIELD_RADIUS_DP = 4;

    private static final int FIELD_PADDING_DP = 16;

    private static final int SCREEN_PADDING_DP = 16;

    private static final int CONTENT_MAX_WIDTH_DP = 680;

    private static final float BODY_SP = 16f;

    private static final float DETAIL_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final float CHIP_LABEL_SP = 12f;

    private static final int PRESSED_ALPHA = 0x1F;

    private static final float SELECTED_CHIP_ACCENT_TONE = 0.35f;

    private static final float DISABLED_ALPHA = 0.38f;

    private final Activity activity;

    private final SettingsStyle menu;

    AlertsScreenStyle(Activity activity) {
        this.activity = activity;
        this.menu = new PatchesSettingsStyle(activity);
    }

    void applyWindowColors(Window window) {
        window.setStatusBarColor(this.menu.screenBackground);
        window.setNavigationBarColor(this.menu.screenBackground);
        if (this.menu.dark) {
            return;
        }
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        window.getDecorView().setSystemUiVisibility(flags);
    }

    int pageColor() {
        return this.menu.screenBackground;
    }

    int contentSidePadding() {
        int screenWidthDp = this.activity.getResources().getConfiguration().screenWidthDp;
        return dp(Math.max(SCREEN_PADDING_DP, (screenWidthDp - CONTENT_MAX_WIDTH_DP) / 2));
    }

    LargeTopAppBar largeTopAppBar(String title, Runnable back) {
        return this.menu.largeTopAppBar(title, back, null);
    }

    TextView body(String value) {
        return this.menu.text(value, BODY_SP, this.menu.primaryText, null);
    }

    TextView sectionTitle(String value) {
        TextView title = this.menu.text(value, LABEL_SP, this.menu.accent, this.menu.medium);
        SettingsStyle.markHeading(title);
        return title;
    }

    TextView detail(String value) {
        return this.menu.text(value, DETAIL_SP, this.menu.secondaryText, null);
    }

    LinearLayout rowCard() {
        LinearLayout card = new LinearLayout(this.activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(CARD_PADDING_DP), dp(ROW_VERTICAL_PADDING_DP), dp(ROW_END_PADDING_DP),
                dp(ROW_VERTICAL_PADDING_DP));
        card.setBackground(this.menu.rounded(this.menu.surfaceContainer, this.menu.cardRadiusDp()));
        return card;
    }

    LinearLayout sectionCard() {
        LinearLayout card = new LinearLayout(this.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP));
        card.setBackground(this.menu.rounded(this.menu.surfaceContainer, this.menu.cardRadiusDp()));
        return card;
    }

    LinearLayout banner() {
        LinearLayout banner = new LinearLayout(this.activity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(CARD_PADDING_DP), dp(ROW_VERTICAL_PADDING_DP), dp(ROW_VERTICAL_PADDING_DP),
                dp(ROW_VERTICAL_PADDING_DP));
        banner.setBackground(
                this.menu.rounded(this.activity.getColor(warningContainerColorResourceId()), this.menu.cardRadiusDp()));
        return banner;
    }

    EditText outlinedField(String hint, int inputType) {
        EditText field = new EditText(this.activity);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setInputType(inputType);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SP);
        field.setTextColor(this.menu.primaryText);
        field.setHintTextColor(this.menu.secondaryText);
        field.setMinHeight(dp(FIELD_HEIGHT_DP));
        field.setPadding(dp(FIELD_PADDING_DP), 0, dp(FIELD_PADDING_DP), 0);
        field.setBackground(outlined(Color.TRANSPARENT, outlineColor(), FIELD_RADIUS_DP));
        return field;
    }

    RadioButton filterChip(String label) {
        RadioButton chip = new RadioButton(this.activity);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setButtonDrawable(null);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, DETAIL_SP);
        chip.setTypeface(this.menu.medium);
        chip.setTextColor(this.menu.primaryText);
        chip.setMinHeight(dp(CHIP_TOUCH_HEIGHT_DP));
        chip.setMinimumHeight(dp(CHIP_TOUCH_HEIGHT_DP));
        chip.setPadding(dp(CHIP_PADDING_DP), 0, dp(CHIP_PADDING_DP), 0);
        StateListDrawable shape = new StateListDrawable();
        shape.addState(new int[] { android.R.attr.state_checked },
                chipInset(this.menu.rounded(
                        SettingsStyle.blend(this.menu.surfaceContainer, this.menu.accent, SELECTED_CHIP_ACCENT_TONE),
                        CHIP_RADIUS_DP)));
        shape.addState(new int[0], chipInset(outlined(Color.TRANSPARENT, outlineColor(), CHIP_RADIUS_DP)));
        chip.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor()), shape, null));
        return chip;
    }

    LinearLayout selectRow(String title, TextView summary, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(SELECT_ROW_MIN_HEIGHT_DP));
        row.setPadding(dp(CARD_PADDING_DP), dp(ROW_VERTICAL_PADDING_DP), dp(CARD_PADDING_DP),
                dp(ROW_VERTICAL_PADDING_DP));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor()),
                this.menu.rounded(this.menu.surfaceContainer, this.menu.cardRadiusDp()), null));
        LinearLayout text = new LinearLayout(this.activity);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(body(title));
        text.addView(summary);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(this.activity);
        Drawable icon = this.activity.getDrawable(chevronIconResourceId()).mutate();
        icon.setTint(this.menu.secondaryText);
        chevron.setImageDrawable(icon);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chevron);
        row.setOnClickListener(listener);
        return row;
    }

    int dialogTheme() {
        return this.menu.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    void applyDialogStyle(AlertDialog dialog) {
        MaterialDialogStyle.apply(dialog, this.menu);
    }

    TextView accountChip(String label) {
        TextView chip = this.menu.text(label, CHIP_LABEL_SP, this.menu.secondaryText, this.menu.medium);
        chip.setPadding(dp(CHIP_PADDING_DP), 0, dp(CHIP_PADDING_DP), 0);
        chip.setGravity(Gravity.CENTER);
        chip.setMinHeight(dp(ACCOUNT_CHIP_HEIGHT_DP));
        chip.setBackground(outlined(Color.TRANSPARENT, outlineColor(), CHIP_RADIUS_DP));
        return chip;
    }

    Button filledButton(String label, View.OnClickListener listener) {
        Button button = button(label, contentColorOnAccent(), listener);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor()),
                this.menu.rounded(this.menu.accent, BUTTON_HEIGHT_DP / 2), null));
        return button;
    }

    Button outlinedButton(String label, View.OnClickListener listener) {
        Button button = button(label, this.menu.accent, listener);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor()),
                outlined(Color.TRANSPARENT, outlineColor(), BUTTON_HEIGHT_DP / 2), null));
        return button;
    }

    ImageButton deleteButton(String description, View.OnClickListener listener) {
        ImageButton button = new ImageButton(this.activity);
        Drawable icon = this.activity.getDrawable(deleteIconResourceId()).mutate();
        icon.setTint(this.activity.getColor(negativeColorResourceId()));
        button.setImageDrawable(icon);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(description);
        button.setBackground(this.menu.ripple(ICON_BUTTON_DP / 2));
        button.setOnClickListener(listener);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(ICON_BUTTON_DP), dp(ICON_BUTTON_DP)));
        return button;
    }

    static void setBusy(View view, boolean busy) {
        view.setEnabled(!busy);
        view.setAlpha(busy ? DISABLED_ALPHA : 1f);
    }

    int dp(int value) {
        return this.menu.dp(value);
    }

    private Button button(String label, int textColor, View.OnClickListener listener) {
        Button button = new Button(this.activity);
        button.setText(label);
        button.setAllCaps(false);
        button.setTypeface(this.menu.medium);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        button.setTextColor(textColor);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(BUTTON_HEIGHT_DP));
        button.setMinimumHeight(dp(BUTTON_HEIGHT_DP));
        button.setPadding(dp(BUTTON_PADDING_DP), 0, dp(BUTTON_PADDING_DP), 0);
        button.setStateListAnimator(null);
        button.setOnClickListener(listener);
        return button;
    }

    private Drawable chipInset(Drawable shape) {
        int inset = dp((CHIP_TOUCH_HEIGHT_DP - CHIP_HEIGHT_DP) / 2);
        return new InsetDrawable(shape, 0, inset, 0, inset);
    }

    private GradientDrawable outlined(int fill, int stroke, int radiusDp) {
        GradientDrawable shape = this.menu.rounded(fill, radiusDp);
        shape.setStroke(dp(STROKE_DP), stroke);
        return shape;
    }

    private int outlineColor() {
        return this.activity.getColor(outlineColorResourceId());
    }

    private int contentColorOnAccent() {
        return SettingsStyle.contentColorOn(this.menu.accent);
    }

    private int pressedColor() {
        return SettingsStyle.colorWithAlpha(this.menu.primaryText, PRESSED_ALPHA);
    }

    static int outlineColorResourceId() {
        return 0;
    }

    static int warningContainerColorResourceId() {
        return 0;
    }

    static int negativeColorResourceId() {
        return 0;
    }

    static int deleteIconResourceId() {
        return 0;
    }

    static int chevronIconResourceId() {
        return 0;
    }

}
