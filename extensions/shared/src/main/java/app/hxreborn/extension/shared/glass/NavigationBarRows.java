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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MaterialSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class NavigationBarRows {

    private static final float TITLE_SP = 16f;

    private static final float SUPPORTING_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final int ROW_PADDING_DP = 16;

    private static final int ROW_GAP_DP = 2;

    private static final int GROUP_OUTER_RADIUS_DP = 20;

    private static final int GROUP_INNER_RADIUS_DP = 4;

    private static final int ICON_TEXT_GAP_DP = 16;

    private static final int TRAILING_START_MARGIN_DP = 16;

    private static final int SLIDER_TOP_MARGIN_DP = 12;

    private static final int SLIDER_HEIGHT_DP = 44;

    private static final int HANDLE_WIDTH_DP = 4;

    private static final int HANDLE_RADIUS_DP = 2;

    private static final int ICON_BUTTON_DP = 48;

    private static final int ICON_BUTTON_PADDING_DP = 12;

    private static final int HEADER_START_PADDING_DP = 16;

    private static final int HEADER_TOP_PADDING_DP = 20;

    private static final int HEADER_BOTTOM_PADDING_DP = 8;

    private static final int NOTE_RADIUS_DP = 16;

    private static final int NOTE_HORIZONTAL_PADDING_DP = 16;

    private static final int NOTE_VERTICAL_PADDING_DP = 14;

    private static final int NOTE_ICON_DP = 20;

    private static final int NOTE_ICON_GAP_DP = 12;

    private static final int BUTTON_MIN_HEIGHT_DP = 48;

    private static final int BUTTON_RADIUS_DP = 24;

    private static final int BUTTON_HORIZONTAL_PADDING_DP = 24;

    private static final int BUTTON_VERTICAL_PADDING_DP = 8;

    private static final int BUTTON_ICON_DP = 18;

    private static final int BUTTON_ICON_GAP_DP = 8;

    private static final float PRIMARY_CONTAINER_TONE = 0.24f;

    private static final float SECONDARY_CONTAINER_TONE = 0.14f;

    private static final float SURFACE_CONTAINER_TONE = 0.5f;

    private static final int PRESSED_ALPHA = 0x1F;

    private static final int DISABLED_ICON_ALPHA = 97;

    private static final int ENABLED_ICON_ALPHA = 255;

    private static final float UNSUPPORTED_ROW_ALPHA = 0.5f;

    private static final String RESET_ICON_SUFFIX = "reset";

    private static final String RESET_PREFIX = "Reset ";

    private final Context context;

    private final SettingsStyle style;

    private final int primaryContainer;

    private final int secondaryContainer;

    private final int surfaceContainer;

    private final int pressed;

    NavigationBarRows(Context context, SettingsStyle style) {
        this.context = context;
        this.style = style;
        this.primaryContainer = blend(style.cardSurface, style.accent, PRIMARY_CONTAINER_TONE);
        this.secondaryContainer = blend(style.screenBackground, style.accent, SECONDARY_CONTAINER_TONE);
        this.surfaceContainer = blend(style.screenBackground, style.cardSurface, SURFACE_CONTAINER_TONE);
        this.pressed = (style.primaryText & 0x00FFFFFF) | (PRESSED_ALPHA << 24);
    }

    int surfaceContainer() {
        return this.surfaceContainer;
    }

    TextView header(String title) {
        TextView header = this.style.text(title, LABEL_SP, this.style.accent, this.style.medium);
        header.setPadding(this.style.dp(HEADER_START_PADDING_DP), this.style.dp(HEADER_TOP_PADDING_DP), 0,
                this.style.dp(HEADER_BOTTOM_PADDING_DP));
        SettingsStyle.markHeading(header);
        return header;
    }

    View note(String text) {
        LinearLayout note = new LinearLayout(this.context);
        note.setBackground(this.style.rounded(this.secondaryContainer, NOTE_RADIUS_DP));
        note.setPadding(this.style.dp(NOTE_HORIZONTAL_PADDING_DP), this.style.dp(NOTE_VERTICAL_PADDING_DP),
                this.style.dp(NOTE_HORIZONTAL_PADDING_DP), this.style.dp(NOTE_VERTICAL_PADDING_DP));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(NOTE_ICON_DP),
                this.style.dp(NOTE_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(NOTE_ICON_GAP_DP));
        note.addView(icon(resetIcon(this.style.primaryText)), iconParams);
        note.addView(this.style.text(text, SUPPORTING_SP, this.style.primaryText, null),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return note;
    }

    View button(String label, Runnable action) {
        LinearLayout button = new LinearLayout(this.context);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(BUTTON_MIN_HEIGHT_DP));
        button.setPadding(this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP),
                this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed),
                this.style.rounded(this.secondaryContainer, BUTTON_RADIUS_DP), null));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(BUTTON_ICON_DP),
                this.style.dp(BUTTON_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(BUTTON_ICON_GAP_DP));
        button.addView(icon(resetIcon(this.style.primaryText)), iconParams);
        button.addView(this.style.text(label, LABEL_SP, this.style.primaryText, this.style.medium));
        button.setOnClickListener((view) -> action.run());
        return button;
    }

    LinearLayout group() {
        LinearLayout group = new LinearLayout(this.context);
        group.setOrientation(LinearLayout.VERTICAL);
        return group;
    }

    void switchRow(LinearLayout group, String iconName, String title, String description, boolean checked,
            SwitchChangeListener listener) {
        LinearLayout row = heading(iconName, title, description);
        row.setPadding(this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP),
                this.style.dp(ROW_PADDING_DP));
        MaterialSwitch toggle = new MaterialSwitch(this.context, this.style);
        toggle.setChecked(checked);
        toggle.setListener(listener);
        toggle.setContentDescription(title);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
        addRow(group, row);
    }

    void sliderRow(LinearLayout group, SliderSetting slider, RestartSetting setting, Runnable onChange) {
        LinearLayout row = new LinearLayout(this.context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP),
                this.style.dp(ROW_PADDING_DP));
        LinearLayout heading = heading(slider.iconName(), slider.title(), slider.description());
        TextView value = this.style.text("", LABEL_SP, this.style.accent, this.style.medium);
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        valueParams.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        heading.addView(value, valueParams);
        row.addView(heading);

        LinearLayout controls = new LinearLayout(this.context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        SeekBar bar = seekBar(slider);
        controls.addView(bar, new LinearLayout.LayoutParams(0, this.style.dp(SLIDER_HEIGHT_DP), 1f));
        ImageView reset = icon(resetIcon(this.style.secondaryText));
        int padding = this.style.dp(ICON_BUTTON_PADDING_DP);
        reset.setPadding(padding, padding, padding, padding);
        reset.setBackground(this.style.ripple(ICON_BUTTON_DP / 2));
        reset.setContentDescription(RESET_PREFIX + slider.title());
        reset.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        controls.addView(reset,
                new LinearLayout.LayoutParams(this.style.dp(ICON_BUTTON_DP), this.style.dp(ICON_BUTTON_DP)));
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        controlsParams.topMargin = this.style.dp(SLIDER_TOP_MARGIN_DP);
        controlsParams.setMarginStart(this.style.dp(SettingsStyle.ICON_DP + ICON_TEXT_GAP_DP));
        row.addView(controls, controlsParams);

        int current = slider.read(this.context);
        bar.setProgress(current);
        showValue(slider, bar, value, reset, current);
        bar.setOnSeekBarChangeListener(SettingsRows.sliderListener(setting, new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                showValue(slider, seekBar, value, reset, progress);
                if (fromUser) {
                    slider.write(NavigationBarRows.this.context, progress);
                    onChange.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

        }));
        reset.setOnClickListener((view) -> {
            slider.write(this.context, slider.defaultValue());
            bar.setProgress(slider.defaultValue());
            setting.changed();
            onChange.run();
        });
        if (!slider.isSupported()) {
            bar.setEnabled(false);
            row.setAlpha(UNSUPPORTED_ROW_ALPHA);
        }
        addRow(group, row);
    }

    private LinearLayout heading(String iconName, String title, String description) {
        LinearLayout heading = new LinearLayout(this.context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        iconParams.setMarginEnd(this.style.dp(ICON_TEXT_GAP_DP));
        heading.addView(icon(this.style.hostIcon(iconName, this.style.secondaryText)), iconParams);
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(title, TITLE_SP, this.style.primaryText, null));
        if (description != null && !description.isEmpty()) {
            labels.addView(this.style.text(description, SUPPORTING_SP, this.style.secondaryText, null));
        }
        heading.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return heading;
    }

    private SeekBar seekBar(SliderSetting slider) {
        SeekBar bar = new SeekBar(this.context);
        LayerDrawable track = new LayerDrawable(
                new Drawable[] { new SliderTrack(this.context, this.style.accent, this.primaryContainer) });
        track.setId(0, android.R.id.progress);
        bar.setProgressDrawable(track);
        GradientDrawable handle = new GradientDrawable();
        handle.setColor(this.style.accent);
        handle.setCornerRadius(this.style.dp(HANDLE_RADIUS_DP));
        handle.setSize(this.style.dp(HANDLE_WIDTH_DP), this.style.dp(SLIDER_HEIGHT_DP));
        bar.setThumb(handle);
        bar.setSplitTrack(false);
        bar.setBackground(null);
        int inset = this.style.dp(HANDLE_WIDTH_DP) / 2;
        bar.setPadding(inset, 0, inset, 0);
        bar.setMax(slider.max());
        return bar;
    }

    private void showValue(SliderSetting slider, SeekBar bar, TextView value, ImageView reset, int progress) {
        value.setText(slider.label(progress));
        bar.setContentDescription(slider.title() + ". " + value.getText());
        boolean changed = slider.isSupported() && progress != slider.defaultValue();
        reset.setEnabled(changed);
        reset.setImageAlpha(changed ? ENABLED_ICON_ALPHA : DISABLED_ICON_ALPHA);
    }

    private void addRow(LinearLayout group, LinearLayout row) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        if (group.getChildCount() > 0) {
            params.topMargin = this.style.dp(ROW_GAP_DP);
        }
        group.addView(row, params);
        int last = group.getChildCount() - 1;
        for (int index = 0; index <= last; index++) {
            View child = group.getChildAt(index);
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(this.style.cardSurface);
            float top = this.style.dp((index == 0) ? GROUP_OUTER_RADIUS_DP : GROUP_INNER_RADIUS_DP);
            float bottom = this.style.dp((index == last) ? GROUP_OUTER_RADIUS_DP : GROUP_INNER_RADIUS_DP);
            surface.setCornerRadii(new float[] { top, top, top, top, bottom, bottom, bottom, bottom });
            child.setBackground(child.hasOnClickListeners()
                    ? new RippleDrawable(ColorStateList.valueOf(this.pressed), surface, null) : surface);
        }
    }

    private ImageView icon(Drawable drawable) {
        ImageView icon = new ImageView(this.context);
        icon.setImageDrawable(drawable);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    private Drawable resetIcon(int tint) {
        return this.style.hostIcon(FloatingBarSetting.iconPrefix() + RESET_ICON_SUFFIX, tint);
    }

    private static int blend(int from, int to, float amount) {
        return Color.rgb(mix(Color.red(from), Color.red(to), amount), mix(Color.green(from), Color.green(to), amount),
                mix(Color.blue(from), Color.blue(to), amount));
    }

    private static int mix(int from, int to, float amount) {
        return Math.round(from + (to - from) * amount);
    }

}
