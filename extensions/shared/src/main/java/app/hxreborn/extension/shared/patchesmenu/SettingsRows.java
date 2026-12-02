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

import java.util.List;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public abstract class SettingsRows {

    public static final String LOG_TAG = "hxPatchesMenu";

    private static final int SECTION_HEADER_START_PADDING_DP = 16;

    private static final int SECTION_HEADER_TOP_PADDING_DP = 20;

    private static final int SECTION_HEADER_BOTTOM_PADDING_DP = 8;

    private static final float TITLE_SP = 16f;

    private static final float SUPPORTING_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ROW_PADDING_DP = 16;

    private static final int ROW_GAP_DP = 2;

    private static final int GROUP_OUTER_RADIUS_DP = 20;

    private static final int GROUP_INNER_RADIUS_DP = 4;

    private static final int ICON_END_MARGIN_DP = 16;

    private static final int TRAILING_START_MARGIN_DP = 16;

    private static final int CHEVRON_STROKE_DP = 2;

    private static final int SLIDER_TOP_MARGIN_DP = 12;

    private static final int SLIDER_HEIGHT_DP = 44;

    private static final int HANDLE_WIDTH_DP = 4;

    private static final int HANDLE_RADIUS_DP = 2;

    private static final int ICON_BUTTON_DP = 48;

    private static final int ICON_BUTTON_PADDING_DP = 12;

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

    private static final int RESET_BUTTON_TOP_MARGIN_DP = 24;

    private static final int ABOUT_CARD_TOP_MARGIN_DP = 24;

    private static final float VALUE_MAX_WIDTH_FRACTION = 0.3f;

    private static final int DISABLED_ICON_ALPHA = 97;

    private static final int ENABLED_ICON_ALPHA = 255;

    private static final float UNSUPPORTED_ROW_ALPHA = 0.5f;

    private static final String RESET_PREFIX = "Reset ";

    private static final String APP_VERSION_TITLE = "App version";

    private static final String BUNDLE_TITLE = "Patch bundle";

    private static final String VERSION_CLIP_LABEL = "Version info";

    private static final String VERSION_COPIED = "Copied version info";

    private static final String BUNDLE_MESSAGE = "Hi from hxreborn. Thanks for patching!";

    private static final int BUNDLE_MESSAGE_TAPS = 7;

    private static final int BUNDLE_COUNTDOWN_TAPS = 4;

    private final Context context;

    private final SettingsStyle style;

    private final int pressed;

    private int bundleTaps;

    private Toast toast;

    private final PatchStates patchStates = new PatchStates();

    protected SettingsRows(Context context, SettingsStyle style) {
        this.context = context;
        this.style = style;
        this.pressed = (style.primaryText & 0x00FFFFFF) | (SettingsStyle.PRESSED_ALPHA << 24);
    }

    public TextView sectionHeader(String title) {
        TextView header = this.style.text(title, SettingsStyle.SECTION_SP, this.style.accent, this.style.medium);
        header.setPadding(this.style.dp(SECTION_HEADER_START_PADDING_DP), this.style.dp(SECTION_HEADER_TOP_PADDING_DP),
                0, this.style.dp(SECTION_HEADER_BOTTOM_PADDING_DP));
        SettingsStyle.markHeading(header);
        return header;
    }

    public LinearLayout card() {
        LinearLayout group = new LinearLayout(this.context);
        group.setOrientation(LinearLayout.VERTICAL);
        return group;
    }

    public void addRow(LinearLayout group, View row) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        if (group.getChildCount() > 0) {
            params.topMargin = this.style.dp(ROW_GAP_DP);
        }
        group.addView(row, params);
        int last = group.getChildCount() - 1;
        for (int index = 0; index <= last; index++) {
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(this.style.cardSurface);
            float top = this.style.dp((index == 0) ? GROUP_OUTER_RADIUS_DP : GROUP_INNER_RADIUS_DP);
            float bottom = this.style.dp((index == last) ? GROUP_OUTER_RADIUS_DP : GROUP_INNER_RADIUS_DP);
            surface.setCornerRadii(new float[] { top, top, top, top, bottom, bottom, bottom, bottom });
            group.getChildAt(index)
                .setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed), surface, null));
        }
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

    public LinearLayout patchSwitchRow(LinearLayout card, int iconId, String patchName, String description,
            boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        return patchSwitchRow(card, iconId, patchName, patchName, description, checked, setting, listener);
    }

    public LinearLayout patchSwitchRow(LinearLayout card, int iconId, String patchName, String title,
            String description, boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        this.patchStates.trackSwitch(patchName, setting);
        return switchRow(card, iconId, title, description, checked, setting, listener);
    }

    public LinearLayout patchSwitchRow(LinearLayout card, String iconName, String patchName, String description,
            boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        this.patchStates.trackSwitch(patchName, setting);
        return switchRow(card, iconName, patchName, description, checked, setting, listener);
    }

    public PatchStates patchStates() {
        return this.patchStates;
    }

    public void choiceRow(LinearLayout card, int iconId, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, iconId, title, description, () -> action.show(setting));
    }

    public void choiceRow(LinearLayout card, String iconName, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, iconName, title, description, () -> action.show(setting));
    }

    public void choiceRow(LinearLayout card, int iconId, String title, String description, String value,
            RestartSetting setting, ChoiceAction action) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, title, description);
        addTrailingValue(row).setText(value);
        row.setOnClickListener((view) -> action.show(setting));
    }

    public void choiceRow(LinearLayout card, String iconName, String title, String description, String value,
            RestartSetting setting, ChoiceAction action) {
        choiceRow(card, this.style.iconResource(iconName), title, description, value, setting, action);
    }

    public void patchChoiceRow(LinearLayout card, String iconName, String patchName, String description, String value,
            RestartSetting setting, ChoiceAction action) {
        this.patchStates.trackSwitch(patchName, setting);
        this.patchStates.report(patchName, true);
        choiceRow(card, iconName, patchName, description, value, setting, action);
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
        params.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        attachSwitch(row, checked, this.style.accent, listener, params);
        row.setContentDescription(hasText(description) ? title + ". " + description : title);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        return row;
    }

    @SuppressWarnings("SameParameterValue")
    public void actionRow(LinearLayout card, int iconId, String title, String description, Runnable action) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, title, description);
        row.setOnClickListener((view) -> action.run());
    }

    public void actionRow(LinearLayout card, String iconName, String title, String description, Runnable action) {
        actionRow(card, this.style.iconResource(iconName), title, description, action);
    }

    public void pageRow(LinearLayout card, String iconName, String title, String description, Runnable open) {
        LinearLayout row = baseRow(card, this.style.iconResource(iconName));
        addTitleAndDescription(row, title, description);
        addTrailingIcon(row, new ChevronDrawable(this.style.secondaryText, this.style.dp(CHEVRON_STROKE_DP)));
        row.setOnClickListener((view) -> open.run());
    }

    public void valueRow(LinearLayout card, int iconId, String label, String value) {
        addTitleAndText(baseRow(card, iconId), label, value, valueSizeSp());
    }

    public void valueRow(LinearLayout card, String iconName, String label, String value) {
        valueRow(card, this.style.iconResource(iconName), label, value);
    }

    public void addAboutSection(LinearLayout column, List<View> aboutRows) {
        if (aboutRows.isEmpty()) {
            return;
        }
        LinearLayout about = card();
        for (View row : aboutRows) {
            addRow(about, row);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(ABOUT_CARD_TOP_MARGIN_DP);
        column.addView(about, params);
    }

    public void versionRows(LinearLayout card, int infoIconId, int bundleIconId, String bundleVersion) {
        String appVersion = appVersion();
        String versionInfo = this.context.getApplicationInfo().loadLabel(this.context.getPackageManager()) + " "
                + appVersion + ", patches " + bundleVersion;
        LinearLayout version = baseRow(card, infoIconId);
        addTitleAndText(version, APP_VERSION_TITLE, appVersion, valueSizeSp());
        version.setOnClickListener((view) -> {
            this.bundleTaps = 0;
            copyVersionInfo(versionInfo);
        });
        LinearLayout bundle = baseRow(card, bundleIconId);
        addTitleAndText(bundle, BUNDLE_TITLE, bundleVersion, valueSizeSp());
        bundle.setOnClickListener((view) -> countBundleTap(versionInfo));
    }

    public void versionRows(LinearLayout card, String infoIconName, String bundleIconName, String bundleVersion) {
        versionRows(card, this.style.iconResource(infoIconName), this.style.iconResource(bundleIconName),
                bundleVersion);
    }

    public void patchRow(LinearLayout card, String title, String description) {
        patchRow(card, 0, title, description);
    }

    public void patchRow(LinearLayout card, String iconName, String title, String description) {
        patchRow(card, this.style.iconResource(iconName), title, description);
    }

    public void patchRow(LinearLayout card, int iconId, String title, String description) {
        addTitleAndDescription(baseRow(card, iconId), title, description);
    }

    public void expandableRow(LinearLayout card, String title, String description, int chevronIcon) {
        expandableRow(card, 0, title, description, chevronIcon);
    }

    public void expandableRow(LinearLayout card, String iconName, String title, String description, int chevronIcon) {
        expandableRow(card, this.style.iconResource(iconName), title, description, chevronIcon);
    }

    public void expandableRow(LinearLayout card, int iconId, String title, String description, int chevronIcon) {
        LinearLayout row = baseRow(card, iconId);
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(title, TITLE_SP, this.style.primaryText, null));
        TextView details = this.style.text(description, rowDescriptionSizeSp(), this.style.secondaryText, null);
        details.setSingleLine(false);
        details.setEllipsize(null);
        details.setVisibility(View.GONE);
        labels.addView(details);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = addTrailingIcon(row, this.style.hostIcon(chevronIcon, this.style.secondaryText));
        boolean hasDescription = hasText(description);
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
    }

    public void sliderRow(LinearLayout card, SliderSetting slider, RestartSetting setting, Runnable onChange) {
        LinearLayout row = new LinearLayout(this.context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP),
                this.style.dp(ROW_PADDING_DP));
        LinearLayout heading = new LinearLayout(this.context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        addLeadingIcon(heading, this.style.iconResource(slider.iconName()));
        addTitleAndDescription(heading, slider.title(), slider.description());
        TextView value = addTrailingValue(heading);
        row.addView(heading);

        LinearLayout controls = new LinearLayout(this.context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        SeekBar bar = seekBar(slider);
        controls.addView(bar, new LinearLayout.LayoutParams(0, this.style.dp(SLIDER_HEIGHT_DP), 1f));
        ImageView reset = icon(this.style.hostIcon(resetIconResource(), this.style.secondaryText));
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
        controlsParams.setMarginStart(this.style.dp(SettingsStyle.ICON_DP + ICON_END_MARGIN_DP));
        row.addView(controls, controlsParams);

        int current = slider.read(this.context);
        bar.setProgress(current);
        showValue(slider, bar, value, reset, current);
        bar.setOnSeekBarChangeListener(sliderListener(setting, new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                showValue(slider, seekBar, value, reset, progress);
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
        addRow(card, row);
    }

    public View note(String text) {
        LinearLayout note = new LinearLayout(this.context);
        note.setGravity(Gravity.CENTER_VERTICAL);
        note.setBackground(this.style.rounded(this.style.secondaryContainer, NOTE_RADIUS_DP));
        note.setPadding(this.style.dp(NOTE_HORIZONTAL_PADDING_DP), this.style.dp(NOTE_VERTICAL_PADDING_DP),
                this.style.dp(NOTE_HORIZONTAL_PADDING_DP), this.style.dp(NOTE_VERTICAL_PADDING_DP));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(NOTE_ICON_DP),
                this.style.dp(NOTE_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(NOTE_ICON_GAP_DP));
        note.addView(icon(this.style.hostIcon(resetIconResource(), this.style.primaryText)), iconParams);
        note.addView(this.style.text(text, SUPPORTING_SP, this.style.primaryText, null),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return note;
    }

    public View resetButton(String label, Runnable action) {
        LinearLayout button = new LinearLayout(this.context);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(BUTTON_MIN_HEIGHT_DP));
        button.setPadding(this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP),
                this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed),
                this.style.rounded(this.style.secondaryContainer, BUTTON_RADIUS_DP), null));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(BUTTON_ICON_DP),
                this.style.dp(BUTTON_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(BUTTON_ICON_GAP_DP));
        button.addView(icon(this.style.hostIcon(resetIconResource(), this.style.primaryText)), iconParams);
        button.addView(this.style.text(label, LABEL_SP, this.style.primaryText, this.style.medium));
        button.setOnClickListener((view) -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(RESET_BUTTON_TOP_MARGIN_DP);
        button.setLayoutParams(params);
        return button;
    }

    public View resetButton(Runnable action) {
        return resetButton(PatchesMenuText.RESET_TITLE, action);
    }

    protected int resetIconResource() {
        return 0;
    }

    protected float rowDescriptionSizeSp() {
        return SUPPORTING_SP;
    }

    protected float valueSizeSp() {
        return SUPPORTING_SP;
    }

    protected boolean showMissingIcons() {
        return true;
    }

    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        MaterialSwitch toggle = new MaterialSwitch(this.context, this.style);
        toggle.setChecked(checked);
        toggle.setListener(listener);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    protected LinearLayout createRowContainer(int iconId) {
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(minimumRowHeightDp()));
        row.setPadding(this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP),
                this.style.dp(ROW_PADDING_DP));
        addLeadingIcon(row, iconId);
        return row;
    }

    protected int minimumRowHeightDp() {
        return ROW_MIN_HEIGHT_DP;
    }

    protected void configureRowIconParams(LinearLayout.LayoutParams params) {
        params.setMarginEnd(this.style.dp(ICON_END_MARGIN_DP));
    }

    private LinearLayout baseRow(LinearLayout card, int iconId) {
        LinearLayout row = createRowContainer(iconId);
        addRow(card, row);
        return row;
    }

    private void addLeadingIcon(LinearLayout row, int iconId) {
        Drawable drawable = this.style.hostIcon(iconId, this.style.secondaryText);
        if (drawable == null && !showMissingIcons()) {
            return;
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        configureRowIconParams(iconParams);
        row.addView(icon(drawable), iconParams);
    }

    private void addTitleAndDescription(LinearLayout row, String title, String description) {
        addTitleAndText(row, title, description, rowDescriptionSizeSp());
    }

    private void addTitleAndText(LinearLayout row, String title, String text, float textSizeSp) {
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(this.style.text(title, TITLE_SP, this.style.primaryText, null));
        if (hasText(text)) {
            labels.addView(this.style.text(text, textSizeSp, this.style.secondaryText, null));
        }
    }

    protected TextView addTrailingValue(LinearLayout row) {
        TextView value = this.style.text("", LABEL_SP, this.style.accent, this.style.medium);
        value.setGravity(Gravity.END);
        value.setMaxWidth(
                Math.round(this.context.getResources().getDisplayMetrics().widthPixels * VALUE_MAX_WIDTH_FRACTION));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        row.addView(value, params);
        return value;
    }

    private ImageView addTrailingIcon(LinearLayout row, Drawable drawable) {
        ImageView icon = icon(drawable);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        params.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        row.addView(icon, params);
        return icon;
    }

    private ImageView icon(Drawable drawable) {
        ImageView icon = new ImageView(this.context);
        icon.setImageDrawable(drawable);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    private SeekBar seekBar(SliderSetting slider) {
        SeekBar bar = new SeekBar(this.context);
        LayerDrawable track = new LayerDrawable(
                new Drawable[] { new SliderTrack(this.context, this.style.accent, this.style.primaryContainer) });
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

    private String appVersion() {
        try {
            String name = this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 0).versionName;
            return (name != null) ? name : "";
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Package info lookup failed", ex);
            return "";
        }
    }

    private void countBundleTap(String versionInfo) {
        this.bundleTaps++;
        if (this.bundleTaps >= BUNDLE_MESSAGE_TAPS) {
            this.bundleTaps = 0;
            showToast(BUNDLE_MESSAGE);
            return;
        }
        if (this.bundleTaps >= BUNDLE_COUNTDOWN_TAPS) {
            int remaining = BUNDLE_MESSAGE_TAPS - this.bundleTaps;
            showToast(remaining + ((remaining == 1) ? " more tap" : " more taps"));
            return;
        }
        copyVersionInfo(versionInfo);
    }

    private void copyVersionInfo(String versionInfo) {
        ClipboardManager clipboard = this.context.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(VERSION_CLIP_LABEL, versionInfo));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            showToast(VERSION_COPIED);
        }
    }

    private void showToast(String text) {
        if (this.toast != null) {
            this.toast.cancel();
        }
        this.toast = Toast.makeText(this.context, text, Toast.LENGTH_SHORT);
        this.toast.show();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

}