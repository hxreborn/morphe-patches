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
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class AlertsScreenStyle {

    static final int CARD_GAP_DP = 8;

    static final int SECTION_GAP_DP = 16;

    private static final int TOOLBAR_HEIGHT_DP = 64;

    private static final int TOOLBAR_START_DP = 4;

    private static final int ICON_BUTTON_DP = 48;

    private static final int CARD_MIN_HEIGHT_DP = 56;

    private static final int CARD_START_DP = 16;

    private static final int CARD_END_DP = 4;

    private static final int CARD_VERTICAL_DP = 8;

    private static final int CARD_RADIUS_DP = 8;

    private static final int STROKE_DP = 1;

    private static final int PILL_HEIGHT_DP = 40;

    private static final int PILL_PADDING_DP = 20;

    private static final int SCREEN_PADDING_DP = 16;

    private static final int CONTENT_MAX_WIDTH_DP = 680;

    private static final int EMPTY_IMAGE_DP = 120;

    private static final int TITLE_SP = 20;

    private static final int BODY_SP = 16;

    private static final int DETAIL_SP = 14;

    private static final int BUTTON_SP = 14;

    private static final float DISABLED_ALPHA = 0.4f;

    private static final Typeface REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);

    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private final Activity activity;

    AlertsScreenStyle(Activity activity) {
        this.activity = activity;
    }

    void applyWindowColors(Window window) {
        int page = pageColor();
        window.setStatusBarColor(page);
        window.setNavigationBarColor(page);
        if (isNight()) {
            return;
        }
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        window.getDecorView().setSystemUiVisibility(flags);
    }

    int pageColor() {
        return color(pageColorResourceId());
    }

    int contentSidePadding() {
        int screenWidthDp = this.activity.getResources().getConfiguration().screenWidthDp;
        return dp(Math.max(SCREEN_PADDING_DP, (screenWidthDp - CONTENT_MAX_WIDTH_DP) / 2));
    }

    LinearLayout toolbar(String title, View.OnClickListener navigateUp) {
        LinearLayout bar = new LinearLayout(this.activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(TOOLBAR_START_DP), 0, dp(TOOLBAR_START_DP), 0);
        bar.setMinimumHeight(dp(TOOLBAR_HEIGHT_DP));
        bar.addView(iconButton(backIconResourceId(), primaryTextColorResourceId(),
                this.activity.getString(navigateUpResourceId()), navigateUp));
        TextView label = textView(title, TITLE_SP, MEDIUM, primaryTextColorResourceId());
        label.setSingleLine(true);
        bar.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    TextView body(String value) {
        return textView(value, BODY_SP, REGULAR, primaryTextColorResourceId());
    }

    TextView emphasis(String value) {
        return textView(value, BODY_SP, MEDIUM, primaryTextColorResourceId());
    }

    TextView detail(String value) {
        return textView(value, DETAIL_SP, REGULAR, secondaryTextColorResourceId());
    }

    LinearLayout card() {
        LinearLayout card = new LinearLayout(this.activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(dp(CARD_MIN_HEIGHT_DP));
        card.setPadding(dp(CARD_START_DP), dp(CARD_VERTICAL_DP), dp(CARD_END_DP), dp(CARD_VERTICAL_DP));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color(cardColorResourceId()));
        shape.setStroke(dp(STROKE_DP), color(strokeColorResourceId()));
        shape.setCornerRadius(dp(CARD_RADIUS_DP));
        card.setBackground(shape);
        return card;
    }

    ImageButton deleteButton(String description, View.OnClickListener listener) {
        return iconButton(deleteIconResourceId(), negativeColorResourceId(), description, listener);
    }

    ImageButton addButton(String description, View.OnClickListener listener) {
        return iconButton(addIconResourceId(), iconColorResourceId(), description, listener);
    }

    Button pillButton(String label, View.OnClickListener listener) {
        Button button = new Button(this.activity);
        button.setText(label);
        button.setAllCaps(true);
        button.setTypeface(MEDIUM);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, BUTTON_SP);
        button.setTextColor(color(onAccentColorResourceId()));
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(PILL_HEIGHT_DP));
        button.setMinimumHeight(dp(PILL_HEIGHT_DP));
        button.setPadding(dp(PILL_PADDING_DP), 0, dp(PILL_PADDING_DP), 0);
        button.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color(accentColorResourceId()));
        shape.setCornerRadius(dp(PILL_HEIGHT_DP) / 2f);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(color(onAccentColorResourceId()))
            .withAlpha(Math.round(255 * DISABLED_ALPHA / 2)), shape, null));
        button.setOnClickListener(listener);
        return button;
    }

    ImageView emptyImage() {
        ImageView image = new ImageView(this.activity);
        image.setImageResource(emptyImageResourceId());
        image.setLayoutParams(new LinearLayout.LayoutParams(dp(EMPTY_IMAGE_DP), dp(EMPTY_IMAGE_DP)));
        return image;
    }

    static void setBusy(View view, boolean busy) {
        view.setEnabled(!busy);
        view.setAlpha(busy ? DISABLED_ALPHA : 1f);
    }

    int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                this.activity.getResources().getDisplayMetrics()));
    }

    private ImageButton iconButton(int iconResourceId, int tintResourceId, String description,
            View.OnClickListener listener) {
        ImageButton button = new ImageButton(this.activity);
        Drawable icon = this.activity.getDrawable(iconResourceId).mutate();
        icon.setTint(color(tintResourceId));
        button.setImageDrawable(icon);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(description);
        button.setBackground(borderlessRipple());
        button.setOnClickListener(listener);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(ICON_BUTTON_DP), dp(ICON_BUTTON_DP)));
        return button;
    }

    private TextView textView(String value, int sizeSp, Typeface typeface, int colorResourceId) {
        TextView view = new TextView(this.activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTypeface(typeface);
        view.setTextColor(color(colorResourceId));
        return view;
    }

    private Drawable borderlessRipple() {
        TypedArray attributes = this.activity
            .obtainStyledAttributes(new int[] { android.R.attr.selectableItemBackgroundBorderless });
        Drawable ripple = attributes.getDrawable(0);
        attributes.recycle();
        return ripple;
    }

    private boolean isNight() {
        int mode = this.activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private int color(int resourceId) {
        return this.activity.getColor(resourceId);
    }

    static int pageColorResourceId() {
        return 0;
    }

    static int cardColorResourceId() {
        return 0;
    }

    static int strokeColorResourceId() {
        return 0;
    }

    static int primaryTextColorResourceId() {
        return 0;
    }

    static int secondaryTextColorResourceId() {
        return 0;
    }

    static int iconColorResourceId() {
        return 0;
    }

    static int negativeColorResourceId() {
        return 0;
    }

    static int accentColorResourceId() {
        return 0;
    }

    static int onAccentColorResourceId() {
        return 0;
    }

    static int backIconResourceId() {
        return 0;
    }

    static int deleteIconResourceId() {
        return 0;
    }

    static int addIconResourceId() {
        return 0;
    }

    static int emptyImageResourceId() {
        return 0;
    }

    static int navigateUpResourceId() {
        return 0;
    }

}
