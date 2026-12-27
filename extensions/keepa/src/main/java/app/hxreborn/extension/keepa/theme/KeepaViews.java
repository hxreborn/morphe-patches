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
package app.hxreborn.extension.keepa.theme;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import app.hxreborn.extension.keepa.settings.SettingsStyle;
import app.hxreborn.extension.shared.nightmode.NightMode;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@SuppressLint("SetTextI18n")
public final class KeepaViews {

    public static final int RIPPLE_ALPHA = 0x40;

    public static final int GUTTER_DP = 8;

    public static final int CARD_GAP_DP = 16;

    public static final int CARD_PAD_DP = 12;

    public static final int BODY_SP = 14;

    static final int BUTTON_HEIGHT_DP = 48;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ROW_PAD_V_DP = 10;

    private static final int TITLE_SP = 16;

    private static final int CARD_RADIUS_DP = 12;

    private static final int PROGRESS_HEIGHT_DP = 6;

    private static final int DIVIDER_DP = 1;

    private static final int HEADER_HEIGHT_DP = 48;

    private static final int HEADER_TITLE_SP = 18;

    private static final int ICON_SIZE_DP = 24;

    private static final int LINE_GAP_DP = 2;

    private static final int PROGRESS_GAP_DP = 10;

    private static final int DARK_BUTTON_TEXT = 0xFF0F172A;

    private static final int DARK_DANGER = 0xFFF87171;

    private static final int LIGHT_DANGER = 0xFFDC2626;

    private static final String ICON_FONT_ASSET = "app/fonts/MaterialIcons-Regular.ttf";

    private static final String ICON_ARROW_BACK = "";

    public final int surface;

    public final int text;

    public final int muted;

    public final int accent;

    public final int danger;

    public final Typeface medium;

    final Activity activity;

    private final boolean dark;

    private final int border;

    private final int rippleColor;

    public KeepaViews(Activity activity) {
        this.activity = activity;
        this.dark = NightMode.isActive(activity);
        KeepaColors colors = new KeepaColors(this.dark);
        this.surface = colors.card;
        this.text = colors.text;
        this.muted = colors.muted;
        this.accent = colors.accent;
        this.danger = (this.dark) ? DARK_DANGER : LIGHT_DANGER;
        this.border = colors.border;
        this.rippleColor = SettingsStyle.colorWithAlpha(this.accent, RIPPLE_ALPHA);
        this.medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    public View header(String title, String backLabel, Runnable back) {
        final LinearLayout bar = new LinearLayout(this.activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(CARD_PAD_DP), 0, dp(CARD_PAD_DP), 0);
        bar.setMinimumHeight(dp(HEADER_HEIGHT_DP));
        bar.setBackground(roundedRipple(this.surface));
        bar.setClickable(true);
        bar.setFocusable(true);
        bar.setContentDescription(backLabel);
        bar.setOnClickListener((ignored) -> back.run());

        final TextView arrow = new TextView(this.activity);
        arrow.setTextColor(this.accent);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, ICON_SIZE_DP);
        arrow.setGravity(Gravity.CENTER);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        try {
            arrow.setTypeface(Typeface.createFromAsset(this.activity.getAssets(), ICON_FONT_ASSET));
            arrow.setText(ICON_ARROW_BACK);
        } catch (RuntimeException missingFont) {
            arrow.setText("←");
        }
        bar.addView(arrow, new LinearLayout.LayoutParams(dp(ICON_SIZE_DP), dp(ICON_SIZE_DP)));

        final TextView heading = text(title, this.text, HEADER_TITLE_SP);
        heading.setTypeface(this.medium);
        heading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        final LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.setMarginStart(dp(CARD_PAD_DP));
        bar.addView(heading, titleParams);

        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(GUTTER_DP), dp(GUTTER_DP), dp(GUTTER_DP), 0);
        bar.setLayoutParams(params);
        return bar;
    }

    public LinearLayout card() {
        final LinearLayout card = MenuLayout.createColumn(this.activity);
        card.setBackground(roundedFill(this.surface, CARD_RADIUS_DP));
        return card;
    }

    public View sectionHeader(String title) {
        final TextView header = new SettingsRows(this.activity, new SettingsStyle(this.activity)).sectionHeader(title);
        header.setPaddingRelative(dp(CARD_PAD_DP), header.getPaddingTop(), 0, header.getPaddingBottom());
        return header;
    }

    public TextView text(CharSequence content, int color, int sizeSp) {
        final TextView view = new TextView(this.activity);
        view.setText(content);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        return view;
    }

    public TextView title(CharSequence content) {
        final TextView view = text(content, this.text, TITLE_SP);
        view.setTypeface(this.medium);
        return view;
    }

    public TextView secondaryLine(CharSequence content) {
        final TextView view = text(content, this.muted, BODY_SP);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(LINE_GAP_DP);
        view.setLayoutParams(params);
        return view;
    }

    public View row(String title, TextView summary, View trailing, Drawable background, Runnable action) {
        LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        row.setPadding(dp(CARD_PAD_DP), dp(ROW_PAD_V_DP), dp(CARD_PAD_DP), dp(ROW_PAD_V_DP));
        LinearLayout texts = MenuLayout.createColumn(this.activity);
        texts.addView(title(title));
        texts.addView(summary);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (trailing != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(dp(CARD_PAD_DP));
            row.addView(trailing, params);
        }
        if (action != null) {
            row.setBackground(background);
            row.setFocusable(true);
            row.setOnClickListener((ignored) -> action.run());
        }
        return row;
    }

    public View divider() {
        final View line = new View(this.activity);
        line.setBackgroundColor(this.border);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(DIVIDER_DP));
        params.setMarginStart(dp(CARD_PAD_DP));
        params.setMarginEnd(dp(CARD_PAD_DP));
        line.setLayoutParams(params);
        return line;
    }

    public Button button(String label, int color, View.OnClickListener onClick) {
        final Button button = new Button(this.activity);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor((this.dark) ? DARK_BUTTON_TEXT : this.surface);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setStateListAnimator(null);
        button.setBackground(roundedRipple(color));
        button
            .setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BUTTON_HEIGHT_DP)));
        button.setOnClickListener(onClick);
        return button;
    }

    public View progress(int value, int max) {
        final ProgressBar bar = new ProgressBar(this.activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressDrawable(roundedProgress((value >= max) ? this.danger : this.accent));
        bar.setMax(Math.max(max, 1));
        bar.setProgress(Math.max(0, Math.min(value, max)));
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                dp(PROGRESS_HEIGHT_DP));
        params.topMargin = dp(PROGRESS_GAP_DP);
        bar.setLayoutParams(params);
        return bar;
    }

    private Drawable roundedProgress(int fillColor) {
        final float radius = dp(PROGRESS_HEIGHT_DP) / 2f;
        final GradientDrawable track = new GradientDrawable();
        track.setColor(this.border);
        track.setCornerRadius(radius);
        final GradientDrawable fill = new GradientDrawable();
        fill.setColor(fillColor);
        fill.setCornerRadius(radius);
        final ClipDrawable clip = new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL);
        final LayerDrawable layers = new LayerDrawable(new Drawable[] { track, clip });
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        return layers;
    }

    public GradientDrawable roundedFill(int color, int radiusDp) {
        final GradientDrawable fill = new GradientDrawable();
        fill.setColor(color);
        fill.setCornerRadius(dp(radiusDp));
        return fill;
    }

    public Drawable roundedRipple(int color) {
        return new RippleDrawable(ColorStateList.valueOf(this.rippleColor), roundedFill(color, CARD_RADIUS_DP),
                roundedFill(Color.WHITE, CARD_RADIUS_DP));
    }

    public Drawable topRoundedRipple() {
        final float radius = dp(CARD_RADIUS_DP);
        return maskedRipple(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
    }

    public Drawable rectangularRipple() {
        final GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(this.rippleColor), null, mask);
    }

    public Drawable bottomRoundedRipple() {
        final float radius = dp(CARD_RADIUS_DP);
        return maskedRipple(new float[] { 0, 0, 0, 0, radius, radius, radius, radius });
    }

    private Drawable maskedRipple(float[] radii) {
        final GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadii(radii);
        return new RippleDrawable(ColorStateList.valueOf(this.rippleColor), null, mask);
    }

    public int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                this.activity.getResources().getDisplayMetrics());
    }

}
