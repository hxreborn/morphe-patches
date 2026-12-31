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
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public abstract class SettingsStyle {

    public static final float BAR_TITLE_SP = 24f;

    public static final float SECTION_SP = 14f;

    public static final float ROW_TITLE_SP = 17f;

    public static final float BODY_SP = 14f;

    public static final int SCREEN_INSET_DP = 16;

    public static final int CARD_RADIUS_DP = 16;

    public static final int ICON_DP = 24;

    public static final int GROUP_OUTER_RADIUS_DP = 20;

    public static final int GROUP_INNER_RADIUS_DP = 4;

    public static final int ROW_GAP_DP = 2;

    public static final int PRESSED_ALPHA = 0x1F;

    public static final int APP_BAR_HEIGHT_DP = 64;

    public static final int SCROLL_FADE_EDGE_DP = 24;

    public static final int BACK_TOUCH_TARGET_DP = 48;

    public static final int DOT_DP = 8;

    static final int APP_BAR_EDGE_PADDING_DP = 12;

    private static final int SCROLLBAR_WIDTH_DP = 4;

    private static final int SCROLLBAR_END_INSET_DP = 2;

    private static final int SCROLLBAR_THUMB_ALPHA = 0x99;

    private static final int SCROLLBAR_FADE_DELAY_MS = 1000;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int ACTION_CIRCLE_INSET_DP = 4;

    private static final float ACTION_CIRCLE_TONE = 0.06f;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int DARK_RIPPLE = 0x1FFFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    private static final int LIGHT_CARD_SURFACE = 0xFFF3F3F3;

    private static final int DARK_CARD_SURFACE = 0xFF1C1C1E;

    private static final float TONAL_CONTAINER_TONE = 0.14f;

    private static final float DARK_TONAL_CONTAINER_TONE = 0.24f;

    private static final float SURFACE_CONTAINER_TONE = 0.5f;

    private static final double RED_WEIGHT = 0.2126;

    private static final double GREEN_WEIGHT = 0.7152;

    private static final double BLUE_WEIGHT = 0.0722;

    private static final double CHANNEL_MAX = 255.0;

    private static final double LINEAR_CHANNEL_LIMIT = 0.04045;

    private static final double LINEAR_CHANNEL_DIVISOR = 12.92;

    private static final double GAMMA_OFFSET = 0.055;

    private static final double GAMMA_DIVISOR = 1.055;

    private static final double GAMMA_EXPONENT = 2.4;

    private static final double CONTRAST_FLARE = 0.05;

    private static final double READABLE_CONTRAST = 4.5;

    private static final double WHITE_TEXT_CONTRAST = 4.4;

    private static final float READABLE_STEP = 0.05f;

    private static final int OPAQUE_ALPHA = 0xFF;

    public final boolean dark;

    public final int screenBackground;

    public final int cardSurface;

    public final int divider;

    public final int primaryText;

    public final int secondaryText;

    public final int accent;

    public final int accentText;

    public final int tonalContainer;

    public final int secondaryOnTonal;

    public final int surfaceContainer;

    public final Typeface medium;

    private final int rippleColor;

    private final Context context;

    protected SettingsStyle(Context context, boolean dark, int backgroundId, int dividerId, int titleId, int labelId,
            int accentId) {
        this.context = context;
        this.medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        this.rippleColor = dark ? DARK_RIPPLE : LIGHT_RIPPLE;
        this.dark = dark;
        this.screenBackground = this.dark ? color(backgroundId) : Color.WHITE;
        this.cardSurface = this.dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE;
        this.divider = color(dividerId);
        this.primaryText = color(titleId);
        this.secondaryText = readable(color(labelId));
        this.accent = color(accentId);
        this.accentText = readable(this.accent);
        this.tonalContainer = tonalContainer(this.dark, this.screenBackground, this.cardSurface, this.accent);
        this.secondaryOnTonal = readable(this.secondaryText, this.tonalContainer);
        this.surfaceContainer = blend(this.screenBackground, this.cardSurface, SURFACE_CONTAINER_TONE);
    }

    protected SettingsStyle(Context context, boolean dark, int screenBackground, int cardSurface, int divider,
            int primaryText, int secondaryText, int accent) {
        this(context, dark, screenBackground, cardSurface, divider, primaryText, secondaryText, accent,
                dark ? DARK_RIPPLE : LIGHT_RIPPLE, Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    protected SettingsStyle(Context context, boolean dark, int screenBackground, int cardSurface, int divider,
            int primaryText, int secondaryText, int accent, int rippleColor, Typeface medium) {
        this.context = context;
        this.dark = dark;
        this.screenBackground = screenBackground;
        this.cardSurface = cardSurface;
        this.divider = divider;
        this.primaryText = primaryText;
        this.secondaryText = readable(secondaryText);
        this.accent = accent;
        this.accentText = readable(accent);
        this.rippleColor = rippleColor;
        this.medium = medium;
        this.tonalContainer = tonalContainer(dark, screenBackground, cardSurface, accent);
        this.secondaryOnTonal = readable(this.secondaryText, this.tonalContainer);
        this.surfaceContainer = blend(screenBackground, cardSurface, SURFACE_CONTAINER_TONE);
    }

    public int dialogTheme() {
        return this.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    public void styleDialog(AlertDialog dialog) {
        MaterialDialogStyle.apply(dialog, this);
    }

    public boolean usesHostDialogs() {
        return false;
    }

    public final Drawable dot() {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(this.accent);
        dot.setSize(dp(DOT_DP), dp(DOT_DP));
        return dot;
    }

    public int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                this.context.getResources().getDisplayMetrics()));
    }

    public void fadeScrollEdges(ScrollView scroll) {
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(SCROLL_FADE_EDGE_DP));
    }

    public void showScrollbar(ScrollView scroll) {
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setScrollBarDefaultDelayBeforeFade(SCROLLBAR_FADE_DELAY_MS);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        GradientDrawable thumb = new GradientDrawable();
        thumb.setColor(colorWithAlpha(this.secondaryText, SCROLLBAR_THUMB_ALPHA));
        thumb.setCornerRadius(dp(SCROLLBAR_WIDTH_DP));
        scroll.setScrollBarSize(dp(SCROLLBAR_WIDTH_DP + SCROLLBAR_END_INSET_DP));
        scroll.setVerticalScrollbarThumbDrawable(new InsetDrawable(thumb, 0, 0, dp(SCROLLBAR_END_INSET_DP), 0));
    }

    public int groupRadius(boolean atGroupEnd) {
        return dp(atGroupEnd ? GROUP_OUTER_RADIUS_DP : GROUP_INNER_RADIUS_DP);
    }

    public TextView text(String value, float sizeSp, int color, Typeface typeface) {
        TextView view = new TextView(this.context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface((typeface != null) ? typeface : regularTypeface());
        return view;
    }

    public LinearLayout appBar(String title, Runnable back) {
        return appBar(title, back, null);
    }

    public LinearLayout appBar(String title, Runnable back, View action) {
        LinearLayout bar = new LinearLayout(this.context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(APP_BAR_EDGE_PADDING_DP), 0,
                dp((action != null) ? APP_BAR_EDGE_PADDING_DP : SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(dp(APP_BAR_HEIGHT_DP));
        bar.addView(appBarAction(backIcon(this.primaryText), backLabel(), back),
                new LinearLayout.LayoutParams(dp(BACK_TOUCH_TARGET_DP), dp(BACK_TOUCH_TARGET_DP)));
        TextView heading = text(title, BAR_TITLE_SP, this.primaryText, this.medium);
        heading.setPadding(dp(TITLE_START_PADDING_DP), 0, 0, 0);
        markHeading(heading);
        if (action == null) {
            bar.addView(heading);
        } else {
            bar.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bar.addView(action, actionParams(action));
        }
        return bar;
    }

    ViewGroup.LayoutParams actionParams(View action) {
        ViewGroup.LayoutParams own = action.getLayoutParams();
        return (own != null) ? own : new LinearLayout.LayoutParams(dp(BACK_TOUCH_TARGET_DP), dp(BACK_TOUCH_TARGET_DP));
    }

    private String backLabel() {
        return MenuStrings.text(this.context, "hx_menu_back", "Back");
    }

    public LargeTopAppBar largeTopAppBar(String title, Runnable back, View action) {
        return new LargeTopAppBar(this.context, this, title,
                appBarAction(backIcon(this.primaryText), backLabel(), back), action);
    }

    public ImageView appBarAction(Drawable icon, String description, Runnable action) {
        ImageView button = iconButton(icon, description, action);
        setActionCircle(button, false);
        return button;
    }

    public void setActionCircle(ImageView button, boolean accented) {
        GradientDrawable circle = rounded(
                accented ? this.accent
                        : actionCircleColor(this.dark, this.screenBackground, this.cardSurface, this.primaryText),
                BACK_TOUCH_TARGET_DP / 2);
        setIconButtonBackground(button,
                new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(this.rippleColor), circle, null),
                        dp(ACTION_CIRCLE_INSET_DP)));
    }

    public ImageView iconButton(Drawable icon, String description, Runnable action) {
        ImageView button = new ImageView(this.context);
        button.setImageDrawable(icon);
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setContentDescription(description);
        setIconButtonBackground(button, ripple(BACK_TOUCH_TARGET_DP / 2));
        button.setOnClickListener((view) -> action.run());
        return button;
    }

    private void setIconButtonBackground(ImageView button, Drawable background) {
        button.setBackground(background);
        int inset = dp(BACK_ICON_INSET_DP);
        button.setPadding(inset, inset, inset, inset);
    }

    Drawable pressable(Drawable surface) {
        return new RippleDrawable(ColorStateList.valueOf(colorWithAlpha(this.primaryText, PRESSED_ALPHA)), surface,
                null);
    }

    public GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    public Drawable ripple(int radiusDp) {
        return new RippleDrawable(ColorStateList.valueOf(this.rippleColor), null, rounded(rippleMaskColor(), radiusDp));
    }

    @SuppressWarnings("DataFlowIssue")
    public Drawable hostIcon(int identifier, int tint) {
        if (identifier == 0) {
            return null;
        }
        Drawable icon = this.context.getDrawable(identifier);
        if (icon == null) {
            return null;
        }
        icon = icon.mutate();
        icon.setTint(tint);
        return icon;
    }

    @SuppressLint("DiscouragedApi")
    public int iconResource(String name) {
        return this.context.getResources().getIdentifier(name, "drawable", this.context.getPackageName());
    }

    public Drawable hostIcon(String name, int tint) {
        return hostIcon(iconResource(name), tint);
    }

    public Drawable backIcon(int tint) {
        return hostIcon(backIconResource(), tint);
    }

    @SuppressWarnings({ "deprecation", "DataFlowIssue" })
    @SuppressLint("InlinedApi")
    public void styleSystemBars(Window window) {
        window.setStatusBarColor(this.screenBackground);
        window.setNavigationBarColor(
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.O && !this.dark) ? Color.BLACK : this.screenBackground);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            window.getDecorView()
                .getWindowInsetsController()
                .setSystemBarsAppearance(this.dark ? 0 : lightBars, lightBars);
            return;
        }
        window.getDecorView()
            .setSystemUiVisibility(
                    this.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    public static void markHeading(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setAccessibilityHeading(true);
        }
    }

    private int readable(int color) {
        return readable(color, this.cardSurface, this.screenBackground);
    }

    private int readable(int color, int... surfaces) {
        int text = blend(surfaces[0], color, Color.alpha(color) / (float) OPAQUE_ALPHA);
        for (float amount = READABLE_STEP; amount <= 1f && !isReadable(text, surfaces); amount += READABLE_STEP) {
            text = blend(text, this.primaryText, amount);
        }
        return text;
    }

    private static boolean isReadable(int text, int... surfaces) {
        for (int surface : surfaces) {
            if (contrastRatio(text, surface) < READABLE_CONTRAST) {
                return false;
            }
        }
        return true;
    }

    private int color(int identifier) {
        return this.context.getColor(identifier);
    }

    public int cardRadiusDp() {
        return CARD_RADIUS_DP;
    }

    protected Typeface regularTypeface() {
        return null;
    }

    protected int rippleMaskColor() {
        return Color.WHITE;
    }

    protected abstract int backIconResource();

    private static int tonalContainer(boolean dark, int screenBackground, int cardSurface, int accent) {
        return dark ? blend(cardSurface, accent, DARK_TONAL_CONTAINER_TONE)
                : blend(screenBackground, accent, TONAL_CONTAINER_TONE);
    }

    public static int blend(int from, int to, float amount) {
        return Color.rgb(mix(Color.red(from), Color.red(to), amount), mix(Color.green(from), Color.green(to), amount),
                mix(Color.blue(from), Color.blue(to), amount));
    }

    private static int mix(int from, int to, float amount) {
        return Math.round(from + (to - from) * amount);
    }

    public static int colorWithAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int contentColorOn(int background) {
        double whiteContrast = contrastRatio(Color.WHITE, background);
        return (whiteContrast >= WHITE_TEXT_CONTRAST || whiteContrast >= contrastRatio(Color.BLACK, background))
                ? Color.WHITE : Color.BLACK;
    }

    public static double contrastRatio(int first, int second) {
        double firstLuminance = relativeLuminance(first);
        double secondLuminance = relativeLuminance(second);
        return (Math.max(firstLuminance, secondLuminance) + CONTRAST_FLARE)
                / (Math.min(firstLuminance, secondLuminance) + CONTRAST_FLARE);
    }

    static int actionCircleColor(boolean dark, int screenBackground, int cardSurface, int primaryText) {
        boolean raisedCard = isLighter(cardSurface, screenBackground);
        return blend((dark && raisedCard) ? cardSurface : screenBackground, primaryText, ACTION_CIRCLE_TONE);
    }

    static boolean isLighter(int color, int other) {
        return relativeLuminance(color) > relativeLuminance(other);
    }

    public static boolean isDarkColor(int color) {
        return contrastRatio(color, Color.WHITE) > contrastRatio(color, Color.BLACK);
    }

    private static double relativeLuminance(int color) {
        return RED_WEIGHT * linearChannel(Color.red(color)) + GREEN_WEIGHT * linearChannel(Color.green(color))
                + BLUE_WEIGHT * linearChannel(Color.blue(color));
    }

    private static double linearChannel(int channel) {
        double value = channel / CHANNEL_MAX;
        return (value <= LINEAR_CHANNEL_LIMIT) ? value / LINEAR_CHANNEL_DIVISOR
                : Math.pow((value + GAMMA_OFFSET) / GAMMA_DIVISOR, GAMMA_EXPONENT);
    }

}
