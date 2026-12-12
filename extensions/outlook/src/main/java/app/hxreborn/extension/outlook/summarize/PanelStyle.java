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
package app.hxreborn.extension.outlook.summarize;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class PanelStyle {

    public static final float TITLE_SP = 18f;

    public static final float BODY_SP = 16f;

    public static final float SUPPORTING_SP = 14f;

    public static final float LABEL_LARGE_SP = 14f;

    public static final float LABEL_SMALL_SP = 11f;

    public static final float CODE_SP = 12f;

    public static final int CONTENT_INSET_DP = 16;

    public static final int TOUCH_TARGET_DP = 48;

    public static final float DISABLED_ALPHA = 0.38f;

    public static final int FIELD_TEXT_INSET_DP = 16;

    private static final int DANGER_FALLBACK = 0xFFC50F1F;

    private static final int SUCCESS_FALLBACK = 0xFF107C10;

    private static final int FIELD_OVERLAY_ALPHA = 0x14;

    private static final int PRESSED_OVERLAY_ALPHA = 0x1F;

    private static final int OPAQUE_ALPHA = 0xFF;

    private static final int ICON_PADDING_DP = 12;

    private static final int BUTTON_RADIUS_DP = 20;

    private static final int BUTTON_HORIZONTAL_PADDING_DP = 16;

    private static final int CHIP_RADIUS_DP = 8;

    private static final int CHIP_HEIGHT_DP = 32;

    private static final int CHIP_HORIZONTAL_PADDING_DP = 16;

    private static final int CHIP_STROKE_DP = 1;

    private static final int CHIP_STROKE_ALPHA = 0x61;

    private static final float BODY_LINE_SPACING = 1.2f;

    private static final float HELPER_SP = 12f;

    private static final float FIELD_TEXT_SP = 16f;

    private static final float ACTION_LETTER_SPACING = 0.00714f;

    private static final float FIELD_OUTLINE_TONE = 0.55f;

    private static final int DIALOG_PADDING_FALLBACK_DP = 24;

    private static final int ACTION_HEIGHT_DP = 40;

    private static final int ACTION_GAP_DP = 8;

    private static final int FILLED_HORIZONTAL_PADDING_DP = 24;

    private static final int TEXT_ACTION_HORIZONTAL_PADDING_DP = 12;

    private static final int PILL_RADIUS_DP = 20;

    private static final int ACTION_ROW_TOP_PADDING_DP = 8;

    private static final int ACTION_ROW_BOTTOM_PADDING_DP = 24;

    private static final int FIELD_RADIUS_DP = 4;

    private static final int FIELD_STROKE_DP = 1;

    private static final int FIELD_FOCUSED_STROKE_DP = 2;

    private static final int FIELD_LABEL_INSET_DP = 12;

    private static final int FIELD_LABEL_PADDING_DP = 4;

    private static final int FIELD_LABEL_OVERHANG_DP = 8;

    private static final int DISABLED_CONTAINER_ALPHA = 0x1F;

    final int background;

    final int primaryText;

    final int secondaryText;

    final int accent;

    final int danger;

    final int success;

    final int fieldSurface;

    final float topCornerRadius;

    final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private final Context context;

    public PanelStyle(Context context) {
        this.context = context;
        this.background = themeColor(context, android.R.attr.colorBackground, Color.WHITE);
        this.primaryText = themeColor(context, android.R.attr.textColorPrimary, Color.BLACK);
        this.secondaryText = themeColor(context, android.R.attr.textColorSecondary, this.primaryText);
        this.accent = themeColor(context, android.R.attr.colorAccent, this.primaryText);
        this.danger = themeColor(context, dangerAttr(), DANGER_FALLBACK);
        this.success = themeColor(context, successAttr(), SUCCESS_FALLBACK);
        this.fieldSurface = SettingsStyle.blend(this.background, this.primaryText,
                FIELD_OVERLAY_ALPHA / (float) OPAQUE_ALPHA);
        this.topCornerRadius = dimension(context, cornerRadius());
    }

    public static void applyHostTheme(Context context) {
    }

    public int dp(float value) {
        return Dimensions.dp(this.context, value);
    }

    public TextView text(CharSequence value, float sizeSp, int color, Typeface typeface) {
        TextView view = new TextView(this.context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        if (typeface != null) {
            view.setTypeface(typeface);
        }
        return view;
    }

    public TextView body(CharSequence value) {
        TextView view = text(value, BODY_SP, this.primaryText, null);
        view.setLineSpacing(0, BODY_LINE_SPACING);
        view.setTextIsSelectable(true);
        return view;
    }

    public ImageButton iconButton(int iconId, int tint, String description) {
        ImageButton button = new ImageButton(this.context);
        button.setImageDrawable(icon(iconId, tint));
        button.setContentDescription(description);
        button.setScaleType(ImageButton.ScaleType.CENTER);
        int padding = dp(ICON_PADDING_DP);
        button.setPadding(padding, padding, padding, padding);
        button.setBackground(borderlessRipple());
        return button;
    }

    public TextView note(CharSequence value) {
        return text(value, SUPPORTING_SP, this.secondaryText, null);
    }

    public Button textButton(String label) {
        Button button = baseButton(label, this.accent, BUTTON_HORIZONTAL_PADDING_DP);
        button.setBackground(ripple(BUTTON_RADIUS_DP));
        return button;
    }

    public Button chip(String label) {
        Button chip = baseButton(label, this.primaryText, CHIP_HORIZONTAL_PADDING_DP);
        int inset = (dp(TOUCH_TARGET_DP) - dp(CHIP_HEIGHT_DP)) / 2;
        GradientDrawable outline = rounded(Color.TRANSPARENT, CHIP_RADIUS_DP);
        outline.setStroke(dp(CHIP_STROKE_DP), SettingsStyle.colorWithAlpha(this.secondaryText, CHIP_STROKE_ALPHA));
        GradientDrawable mask = rounded(Color.WHITE, CHIP_RADIUS_DP);
        chip.setBackground(new RippleDrawable(ColorStateList.valueOf(pressedColor()),
                new InsetDrawable(outline, 0, inset, 0, inset), new InsetDrawable(mask, 0, inset, 0, inset)));
        return chip;
    }

    public Drawable handle() {
        return drawable(handleDrawable());
    }

    public GradientDrawable sheetBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(this.background);
        float radius = this.topCornerRadius;
        shape.setCornerRadii(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
        return shape;
    }

    public GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    Drawable ripple(int radiusDp) {
        return new RippleDrawable(ColorStateList.valueOf(pressedColor()), null, rounded(Color.WHITE, radiusDp));
    }

    private Button baseButton(String label, int textColor, int horizontalPaddingDp) {
        Button button = new Button(this.context);
        button.setText(label);
        button.setTextColor(textColor);
        configureAction(button, horizontalPaddingDp);
        return button;
    }

    private void configureAction(Button button, int horizontalPaddingDp) {
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, SUPPORTING_SP);
        button.setTypeface(this.medium);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(TOUCH_TARGET_DP));
        button.setMinimumHeight(dp(TOUCH_TARGET_DP));
        button.setMinWidth(dp(TOUCH_TARGET_DP));
        button.setMinimumWidth(dp(TOUCH_TARGET_DP));
        button.setPaddingRelative(dp(horizontalPaddingDp), 0, dp(horizontalPaddingDp), 0);
        button.setStateListAnimator(null);
        button.setElevation(0);
    }

    public Button filledButton(SettingsStyle style, String label) {
        Button button = new Button(this.context);
        button.setText(label);
        styleFilled(button, style);
        return button;
    }

    public Button textAction(String label, int color) {
        Button button = new Button(this.context);
        button.setText(label);
        styleText(button, color);
        return button;
    }

    private void styleFilled(Button button, SettingsStyle style) {
        configureAction(button, FILLED_HORIZONTAL_PADDING_DP);
        int content = SettingsStyle.contentColorOn(style.primaryContainer);
        button.setTextColor(enabledColors(content, SettingsStyle.colorWithAlpha(style.primaryText, disabledAlpha())));
        StateListDrawable container = new StateListDrawable();
        container.addState(new int[] { -android.R.attr.state_enabled },
                rounded(SettingsStyle.colorWithAlpha(style.primaryText, DISABLED_CONTAINER_ALPHA), PILL_RADIUS_DP));
        container.addState(new int[0], rounded(style.primaryContainer, PILL_RADIUS_DP));
        button.setBackground(actionRipple(container, content));
        button.setLetterSpacing(ACTION_LETTER_SPACING);
    }

    private void styleText(Button button, int color) {
        configureAction(button, TEXT_ACTION_HORIZONTAL_PADDING_DP);
        button.setTextColor(enabledColors(color, SettingsStyle.colorWithAlpha(color, disabledAlpha())));
        button.setBackground(actionRipple(rounded(Color.TRANSPARENT, PILL_RADIUS_DP), color));
        button.setLetterSpacing(ACTION_LETTER_SPACING);
    }

    private Drawable actionRipple(Drawable container, int rippleBase) {
        int inset = (dp(TOUCH_TARGET_DP) - dp(ACTION_HEIGHT_DP)) / 2;
        return new RippleDrawable(
                ColorStateList.valueOf(SettingsStyle.colorWithAlpha(rippleBase, PRESSED_OVERLAY_ALPHA)),
                new InsetDrawable(container, 0, inset, 0, inset),
                new InsetDrawable(rounded(Color.WHITE, PILL_RADIUS_DP), 0, inset, 0, inset));
    }

    public static int dialogPadding(Context context) {
        TypedValue padding = new TypedValue();
        if (!context.getTheme().resolveAttribute(android.R.attr.dialogPreferredPadding, padding, true)) {
            return Dimensions.dp(context, DIALOG_PADDING_FALLBACK_DP);
        }
        return TypedValue.complexToDimensionPixelSize(padding.data, context.getResources().getDisplayMetrics());
    }

    private static ColorStateList enabledColors(int enabled, int disabled) {
        return new ColorStateList(new int[][] { { -android.R.attr.state_enabled }, {} },
                new int[] { disabled, enabled });
    }

    private static int disabledAlpha() {
        return Math.round(DISABLED_ALPHA * OPAQUE_ALPHA);
    }

    public void styleDialog(AlertDialog dialog, SettingsStyle style) {
        MaterialDialogStyle.apply(dialog, style);
        Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        Button neutral = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        styleFilled(positive, style);
        styleText(negative, style.accent);
        styleText(neutral, this.danger);
        ViewGroup bar = null;
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        for (Button action : new Button[] { neutral, negative, positive }) {
            if (action.getVisibility() != View.VISIBLE || !(action.getParent() instanceof ViewGroup)) {
                continue;
            }
            bar = (ViewGroup) action.getParent();
            bar.removeView(action);
            LinearLayout.LayoutParams params = wrap();
            if (row.getChildCount() > 0) {
                params.setMarginStart(dp(ACTION_GAP_DP));
            }
            row.addView(action, params);
        }
        if (bar == null || !(bar.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup panel = (ViewGroup) bar.getParent();
        int index = panel.indexOfChild(bar);
        panel.removeView(bar);
        int inset = dialogPadding(this.context);
        panel.setPaddingRelative(inset, dp(ACTION_ROW_TOP_PADDING_DP), inset, dp(ACTION_ROW_BOTTOM_PADDING_DP));
        panel.addView(row, index,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public FrameLayout outlinedField(SettingsStyle style, String label, EditText editor) {
        int outline = SettingsStyle.blend(style.cardSurface, style.primaryText, FIELD_OUTLINE_TONE);
        editor.setBackground(null);
        editor.setTextSize(TypedValue.COMPLEX_UNIT_SP, FIELD_TEXT_SP);
        editor.setTextColor(style.primaryText);
        editor.setHintTextColor(style.secondaryText);
        int horizontal = dp(FIELD_TEXT_INSET_DP);
        editor.setPaddingRelative(horizontal, horizontal, horizontal, horizontal);
        FrameLayout box = new FrameLayout(this.context);
        box.setDuplicateParentStateEnabled(true);
        StateListDrawable outlineStates = new StateListDrawable();
        outlineStates.addState(new int[] { android.R.attr.state_activated },
                outlineShape(this.danger, FIELD_FOCUSED_STROKE_DP));
        outlineStates.addState(new int[] { android.R.attr.state_selected },
                outlineShape(style.accent, FIELD_FOCUSED_STROKE_DP));
        outlineStates.addState(new int[0], outlineShape(outline, FIELD_STROKE_DP));
        box.setBackground(outlineStates);
        box.addView(editor,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView caption = text(label, LABEL_SMALL_SP, outline, null);
        caption.setBackgroundColor(style.cardSurface);
        int padding = dp(FIELD_LABEL_PADDING_DP);
        caption.setPaddingRelative(padding, 0, padding, 0);
        FrameLayout field = new FrameLayout(this.context) {
            @Override
            protected void drawableStateChanged() {
                super.drawableStateChanged();
                caption.setTextColor(isActivated() ? PanelStyle.this.danger : isSelected() ? style.accent : outline);
            }
        };
        FrameLayout.LayoutParams boxParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        boxParams.topMargin = dp(FIELD_LABEL_OVERHANG_DP);
        field.addView(box, boxParams);
        FrameLayout.LayoutParams captionParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        captionParams.setMarginStart(dp(FIELD_LABEL_INSET_DP));
        field.addView(caption, captionParams);
        editor.setOnFocusChangeListener((focused, hasFocus) -> field.setSelected(hasFocus));
        return field;
    }

    public TextView helperText(SettingsStyle style, CharSequence value, boolean invalid) {
        TextView helper = text(value, HELPER_SP, invalid ? this.danger : style.secondaryText, null);
        helper.setPaddingRelative(dp(FIELD_TEXT_INSET_DP), 0, dp(FIELD_TEXT_INSET_DP), 0);
        return helper;
    }

    private GradientDrawable outlineShape(int color, int strokeDp) {
        GradientDrawable shape = rounded(Color.TRANSPARENT, FIELD_RADIUS_DP);
        shape.setStroke(dp(strokeDp), color);
        return shape;
    }

    private Drawable borderlessRipple() {
        return new RippleDrawable(ColorStateList.valueOf(pressedColor()), null, null);
    }

    private int pressedColor() {
        return SettingsStyle.colorWithAlpha(this.primaryText, PRESSED_OVERLAY_ALPHA);
    }

    public Drawable icon(int iconId, int tint) {
        Drawable drawable = drawable(iconId);
        if (drawable != null) {
            drawable = drawable.mutate();
            drawable.setTint(tint);
        }
        return drawable;
    }

    private Drawable drawable(int id) {
        try {
            return this.context.getDrawable(id);
        } catch (Resources.NotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Summary panel drawable is missing");
            return null;
        }
    }

    private static float dimension(Context context, int id) {
        try {
            return context.getResources().getDimension(id);
        } catch (Resources.NotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Summary panel corner radius is missing");
            return 0;
        }
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        TypedArray values = context.obtainStyledAttributes(new int[] { attribute });
        try {
            return values.getColor(0, fallback);
        } finally {
            values.recycle();
        }
    }

    public static int sheetTheme() {
        return 0;
    }

    private static int cornerRadius() {
        return 0;
    }

    private static int dangerAttr() {
        return 0;
    }

    private static int successAttr() {
        return 0;
    }

    private static int handleDrawable() {
        return 0;
    }

    public static int sendIcon() {
        return 0;
    }

    public static int closeIcon() {
        return 0;
    }

    public static int stopIcon() {
        return 0;
    }

    public static int expandIcon() {
        return 0;
    }

    public static int collapseIcon() {
        return 0;
    }

    public static int clearIcon() {
        return 0;
    }

    public static int checkIcon() {
        return 0;
    }

    public static int passIcon() {
        return 0;
    }

    public static int failIcon() {
        return 0;
    }

    public static int uncheckedIcon() {
        return 0;
    }

    public int primaryText() {
        return this.primaryText;
    }

    public int secondaryText() {
        return this.secondaryText;
    }

    public int accent() {
        return this.accent;
    }

    public static void copy(Context context, String label, String text, String copiedToast) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show();
        }
    }

    public static LinearLayout.LayoutParams matchWidth(int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        return params;
    }

    public static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public int danger() {
        return this.danger;
    }

    public int success() {
        return this.success;
    }

    public int fieldSurface() {
        return this.fieldSurface;
    }

    public Typeface medium() {
        return this.medium;
    }

}
