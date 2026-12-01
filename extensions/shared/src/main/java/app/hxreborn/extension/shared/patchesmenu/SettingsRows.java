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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public abstract class SettingsRows {

    private static final int SECTION_HEADER_START_PADDING_DP = 4;

    private static final int SECTION_HEADER_TOP_PADDING_DP = 24;

    private static final int SECTION_HEADER_BOTTOM_PADDING_DP = 8;

    private static final int DESCRIPTION_TOP_PADDING_DP = 2;

    private static final int ROW_MIN_HEIGHT_DP = 64;

    private static final int ROW_VERTICAL_PADDING_DP = 14;

    private static final int ICON_END_MARGIN_DP = 16;

    private static final int SWITCH_START_MARGIN_DP = 16;

    private static final int SWITCH_WIDTH_DP = 40;

    private static final int SWITCH_HEIGHT_DP = 21;

    private static final int FIELD_LABEL_WIDTH_DP = 112;

    private static final int AMOUNT_START_MARGIN_DP = 16;

    private static final int CHEVRON_STROKE_DP = 2;

    private static final float DISABLED_ROW_ALPHA = 0.5f;

    private final Context context;

    private final SettingsStyle style;

    protected SettingsRows(Context context, SettingsStyle style) {
        this.context = context;
        this.style = style;
    }

    public TextView sectionHeader(String title) {
        TextView header = this.style.text(title, SettingsStyle.SECTION_SP, this.style.secondaryText, this.style.medium);
        header.setPadding(this.style.dp(SECTION_HEADER_START_PADDING_DP), this.style.dp(SECTION_HEADER_TOP_PADDING_DP),
                0, this.style.dp(SECTION_HEADER_BOTTOM_PADDING_DP));
        SettingsStyle.markHeading(header);
        return header;
    }

    public LinearLayout card() {
        LinearLayout card = new LinearLayout(this.context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(this.style.rounded(this.style.cardSurface, this.style.cardRadiusDp()));
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        card.setClipToOutline(true);
        return card;
    }

    public LinearLayout switchRow(LinearLayout card, int iconId, String title, String description, boolean checked,
            RestartSetting setting, SwitchChangeListener listener) {
        return createSwitchRow(card, iconId, title, description, checked, (enabled) -> {
            listener.onChanged(enabled);
            setting.changed();
        });
    }

    public LinearLayout switchRow(LinearLayout card, String iconName, String title, String description, boolean checked,
            RestartSetting setting, SwitchChangeListener listener) {
        return createSwitchRow(card, iconName, title, description, checked, (enabled) -> {
            listener.onChanged(enabled);
            setting.changed();
        });
    }

    public void choiceRow(LinearLayout card, int iconId, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, iconId, title, description, () -> action.show(setting));
    }

    public void choiceRow(LinearLayout card, String iconName, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, iconName, title, description, () -> action.show(setting));
    }

    public void sliderRow(LinearLayout card, SliderSetting slider, RestartSetting setting, Runnable onChange) {
        addDivider(card);
        LinearLayout row = createRowContainer(this.style.iconResource(slider.iconName()));
        LinearLayout column = rowColumn(row);
        LinearLayout heading = new LinearLayout(this.context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(
                this.style.text(slider.title(), SettingsStyle.ROW_TITLE_SP, this.style.primaryText, this.style.medium),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView amount = this.style.text("", SettingsStyle.BODY_SP, this.style.secondaryText, null);
        LinearLayout.LayoutParams amountParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        amountParams.setMarginStart(this.style.dp(AMOUNT_START_MARGIN_DP));
        heading.addView(amount, amountParams);
        column.addView(heading);
        column.addView(rowDescription(slider.description()));

        int value = slider.read(this.context);
        SeekBar bar = new SeekBar(this.context);
        bar.setMax(slider.max());
        bar.setProgress(value);
        showAmount(slider, bar, amount, value);
        ColorStateList accent = ColorStateList.valueOf(this.style.accent);
        bar.setProgressTintList(accent);
        bar.setThumbTintList(accent);
        bar.setOnSeekBarChangeListener(sliderListener(setting, new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                showAmount(slider, seekBar, amount, progress);
                if (fromUser) {
                    slider.write(SettingsRows.this.context, progress);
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
        column.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP)));
        boolean supported = slider.isSupported();
        bar.setEnabled(supported);
        if (!supported) {
            row.setAlpha(DISABLED_ROW_ALPHA);
        }
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addDivider(LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(this.context);
        divider.setBackgroundColor(this.style.divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params
            .setMarginStart(this.style.dp(SettingsStyle.SCREEN_INSET_DP + SettingsStyle.ICON_DP + ICON_END_MARGIN_DP));
        card.addView(divider, params);
    }

    private LinearLayout rowColumn(LinearLayout row) {
        LinearLayout column = new LinearLayout(this.context);
        column.setOrientation(LinearLayout.VERTICAL);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return column;
    }

    private TextView rowDescription(String text) {
        TextView description = this.style.text(text, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        description.setPadding(0, this.style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        return description;
    }

    private static void showAmount(SliderSetting slider, SeekBar bar, TextView amount, int value) {
        amount.setText(slider.label(value));
        bar.setContentDescription(slider.title() + ". " + amount.getText());
    }

    public static SeekBar.OnSeekBarChangeListener sliderListener(RestartSetting setting,
            SeekBar.OnSeekBarChangeListener listener) {
        return new SeekBar.OnSeekBarChangeListener() {
            private boolean touching;

            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                listener.onProgressChanged(bar, progress, fromUser);
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                this.touching = true;
                listener.onStartTrackingTouch(bar);
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                listener.onStopTrackingTouch(bar);
                if (this.touching) {
                    this.touching = false;
                    setting.changed();
                }
            }
        };
    }

    protected LinearLayout createSwitchRow(LinearLayout card, String iconName, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        return createSwitchRow(card, this.style.iconResource(iconName), title, description, checked, listener);
    }

    @SuppressWarnings("SameParameterValue")
    protected LinearLayout createSwitchRow(LinearLayout card, int iconId, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, title, description);
        LinearLayout.LayoutParams params = switchLayoutParams();
        params.setMarginStart(this.style.dp(SWITCH_START_MARGIN_DP));
        attachSwitch(row, checked, this.style.accent, listener, params);
        row.setBackground(this.style.ripple(0));
        row.setContentDescription(title + ". " + description);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        return row;
    }

    @SuppressWarnings("SameParameterValue")
    public void actionRow(LinearLayout card, int iconId, String title, String description, Runnable action) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, title, description);
        row.setBackground(this.style.ripple(0));
        row.setOnClickListener((view) -> action.run());
    }

    public void pageRow(LinearLayout card, String iconName, String title, String description, Runnable open) {
        LinearLayout row = baseRow(card, this.style.iconResource(iconName));
        addTitleAndDescription(row, title, description);
        addTrailingIcon(row, new ChevronDrawable(this.style.secondaryText, this.style.dp(CHEVRON_STROKE_DP)));
        row.setBackground(this.style.ripple(0));
        row.setOnClickListener((view) -> open.run());
    }

    public void valueRow(LinearLayout card, int iconId, String label, String value) {
        LinearLayout row = baseRow(card, iconId);
        TextView labelView = this.style.text(label, valueSizeSp(), this.style.secondaryText, null);
        row.addView(labelView, new LinearLayout.LayoutParams(this.style.dp(FIELD_LABEL_WIDTH_DP),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView valueView = this.style.text(value, valueSizeSp(), this.style.primaryText, null);
        row.addView(valueView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    public void patchRow(LinearLayout card, String title, String description) {
        if (card.getChildCount() > 0) {
            divider(card);
        }
        LinearLayout row = new LinearLayout(this.context);
        row.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        addTitleAndDescription(row, title, description);
        card.addView(row);
    }

    public void actionRow(LinearLayout card, String iconName, String title, String description, Runnable action) {
        actionRow(card, this.style.iconResource(iconName), title, description, action);
    }

    public void valueRow(LinearLayout card, String iconName, String label, String value) {
        valueRow(card, this.style.iconResource(iconName), label, value);
    }

    public void expandableRow(LinearLayout card, String title, String description, int chevronIcon) {
        if (card.getChildCount() > 0) {
            divider(card, SettingsStyle.SCREEN_INSET_DP);
        }
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        row.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(title, SettingsStyle.BODY_SP, this.style.primaryText, null));
        TextView details = this.style.text(description, rowDescriptionSizeSp(), this.style.secondaryText, null);
        details.setPadding(0, this.style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        details.setSingleLine(false);
        details.setEllipsize(null);
        details.setVisibility(View.GONE);
        labels.addView(details);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = addTrailingIcon(row, this.style.hostIcon(chevronIcon, this.style.secondaryText));
        row.setBackground(this.style.ripple(0));
        boolean hasDescription = description != null && !description.isEmpty();
        chevron.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
        row.setContentDescription(hasDescription ? title + ". Collapsed." : title);
        labels.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        row.setFocusable(hasDescription);
        if (hasDescription) {
            row.setOnClickListener((view) -> {
                boolean expanding = details.getVisibility() == View.GONE;
                details.setVisibility(expanding ? View.VISIBLE : View.GONE);
                chevron.setRotation(expanding ? 180f : 0f);
                row.setContentDescription(expanding ? title + ". Expanded. " + description : title + ". Collapsed.");
            });
        }
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private ImageView addTrailingIcon(LinearLayout row, Drawable drawable) {
        ImageView icon = new ImageView(this.context);
        icon.setImageDrawable(drawable);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        params.setMarginStart(this.style.dp(SWITCH_START_MARGIN_DP));
        row.addView(icon, params);
        return icon;
    }

    protected float rowDescriptionSizeSp() {
        return SettingsStyle.BODY_SP;
    }

    protected float valueSizeSp() {
        return SettingsStyle.BODY_SP;
    }

    protected boolean showMissingIcons() {
        return true;
    }

    protected abstract void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params);

    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(this.style.dp(SWITCH_WIDTH_DP), this.style.dp(SWITCH_HEIGHT_DP));
    }

    private LinearLayout baseRow(LinearLayout card, int iconId) {
        if (card.getChildCount() > 0) {
            divider(card);
        }
        LinearLayout row = createRowContainer(iconId);
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    protected LinearLayout createRowContainer(int iconId) {
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(minimumRowHeightDp()));
        row.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        Drawable drawable = this.style.hostIcon(iconId, this.style.primaryText);
        if (drawable != null || showMissingIcons()) {
            ImageView icon = new ImageView(this.context);
            icon.setImageDrawable(drawable);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                    this.style.dp(SettingsStyle.ICON_DP));
            configureRowIconParams(iconParams);
            row.addView(icon, iconParams);
        }
        return row;
    }

    protected int minimumRowHeightDp() {
        return ROW_MIN_HEIGHT_DP;
    }

    protected void configureRowIconParams(LinearLayout.LayoutParams params) {
        params.setMarginEnd(this.style.dp(ICON_END_MARGIN_DP));
    }

    private void addTitleAndDescription(LinearLayout row, String title, String description) {
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(this.style.text(title, SettingsStyle.ROW_TITLE_SP, this.style.primaryText, this.style.medium));
        TextView body = this.style.text(description, rowDescriptionSizeSp(), this.style.secondaryText, null);
        body.setPadding(0, this.style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        labels.addView(body);
    }

    private void divider(LinearLayout card) {
        divider(card, SettingsStyle.SCREEN_INSET_DP + SettingsStyle.ICON_DP + ICON_END_MARGIN_DP);
    }

    private void divider(LinearLayout card, int startInsetDp) {
        View divider = new View(this.context);
        divider.setBackgroundColor(this.style.divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMarginStart(this.style.dp(startInsetDp));
        card.addView(divider, params);
    }

}
