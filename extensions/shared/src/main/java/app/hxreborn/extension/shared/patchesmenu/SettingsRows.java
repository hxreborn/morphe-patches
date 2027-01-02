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

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsRows {

    public static final String LOG_TAG = "hxPatchesMenu";

    private static final int SECTION_HEADER_START_PADDING_DP = 16;

    private static final int SECTION_HEADER_TOP_PADDING_DP = 20;

    private static final int SECTION_HEADER_BOTTOM_PADDING_DP = 8;

    private static final float TITLE_SP = 16f;

    private static final float SUPPORTING_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ROW_PADDING_DP = 16;

    private static final int ICON_END_MARGIN_DP = 16;

    private static final int TRAILING_START_MARGIN_DP = 16;

    private static final int LEADING_VALUE_START_MARGIN_DP = 12;

    private static final int CHEVRON_STROKE_DP = 2;

    private static final int SLIDER_TOP_MARGIN_DP = 12;

    private static final int SLIDER_HEIGHT_DP = 44;

    private static final int HANDLE_WIDTH_DP = 4;

    private static final int HANDLE_RADIUS_DP = 2;

    private static final int ICON_BUTTON_DP = 48;

    private static final String RESET_FILL = "M 11.28 20.95 Q 8.2 20.7 6.1 18.43 Q 4 16.15 4 13.03 Q 4 "
            + "11.1 4.89 9.4 Q 5.78 7.7 "
            + "7.38 6.62 L 8.45 7.7 Q 7.05 8.53 6.28 9.96 Q 5.5 11.4 5.5 13.03 Q 5.5 15.53 7.15 "
            + "17.35 Q 8.8 19.18 11.28 19.45 L 11.28 20.95 Z M 12.78 20.95 L 12.78 19.45 Q 15.28 "
            + "19.15 16.9 17.34 Q 18.52 15.53 18.52 13.03 Q 18.52 10.3 16.64 8.41 Q 14.75 6.53 "
            + "12.03 6.53 L 11.53 6.53 L 13.03 8.03 L 11.95 9.1 L 8.62 5.78 L 11.95 2.45 L 13.03 "
            + "3.52 L 11.53 5.03 L 12.03 5.03 Q 15.38 5.03 17.7 7.36 Q 20.02 9.7 20.02 13.03 Q "
            + "20.02 16.15 17.94 18.43 Q 15.85 20.7 12.78 20.95 Z";

    private static final int ICON_BUTTON_PADDING_DP = 12;

    private static final int NOTE_RADIUS_DP = 20;

    private static final int NOTE_HORIZONTAL_PADDING_DP = 16;

    private static final int NOTE_VERTICAL_PADDING_DP = 14;

    private static final int NOTE_ICON_DP = 20;

    private static final int NOTE_ICON_GAP_DP = 12;

    private static final int FOOTER_NOTE_TOP_MARGIN_DP = 16;

    private static final int FOOTER_NOTE_HORIZONTAL_PADDING_DP = 16;

    private static final int BUTTON_MIN_HEIGHT_DP = 48;

    private static final int BUTTON_RADIUS_DP = 24;

    private static final int BUTTON_HORIZONTAL_PADDING_DP = 24;

    private static final int BUTTON_VERTICAL_PADDING_DP = 8;

    private static final int BUTTON_ICON_DP = 18;

    private static final int BUTTON_ICON_GAP_DP = 8;

    private static final int RESET_BUTTON_TOP_MARGIN_DP = 24;

    private static final int ABOUT_CARD_TOP_MARGIN_DP = 24;

    private static final float VALUE_MAX_WIDTH_FRACTION = 0.35f;

    private static final int DISABLED_ICON_ALPHA = 97;

    private static final int ENABLED_ICON_ALPHA = 255;

    private static final float UNSUPPORTED_ROW_ALPHA = 0.5f;

    private static final String RESET_FORMAT = "Reset %1$s";

    private static final String REQUIRES_FORMAT = "Requires %1$s";

    private static final String REPLACED_FORMAT = "Replaced by %1$s";

    private static final float STACKED_VALUE_FONT_SCALE = 1.3f;

    private static final int STACKED_VALUE_TOP_MARGIN_DP = 4;

    private final Context context;

    private final SettingsStyle style;

    private final int pressed;

    private final PatchStates patchStates = new PatchStates();

    private Runnable restrictionListener;

    private boolean revertingSwitch;

    public SettingsRows(Context context, SettingsStyle style) {
        this.context = context;
        this.style = style;
        this.pressed = (style.primaryText & 0x00FFFFFF) | (SettingsStyle.PRESSED_ALPHA << 24);
    }

    public TextView sectionHeader(String title) {
        TextView header = this.style.text(title, SettingsStyle.SECTION_SP, this.style.accentText, this.style.medium);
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
        group.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        shapeRows(group);
    }

    protected void shapeRows(LinearLayout group) {
        List<View> shown = new ArrayList<>();
        for (int index = 0; index < group.getChildCount(); index++) {
            View row = group.getChildAt(index);
            if (row.getVisibility() != View.GONE) {
                shown.add(row);
            }
        }
        int last = shown.size() - 1;
        for (int index = 0; index <= last; index++) {
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(this.style.cardSurface);
            roundCorners(surface, this.style.groupRadius(index == 0), this.style.groupRadius(index == last));
            View row = shown.get(index);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed), surface, null));
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) row.getLayoutParams();
            params.topMargin = (index == 0) ? 0 : this.style.dp(SettingsStyle.ROW_GAP_DP);
            row.setLayoutParams(params);
        }
    }

    public static void roundCorners(GradientDrawable surface, float top, float bottom) {
        surface.setCornerRadii(new float[] { top, top, top, top, bottom, bottom, bottom, bottom });
    }

    public static GradientDrawable surface(View row) {
        return (GradientDrawable) ((RippleDrawable) row.getBackground()).getDrawable(0);
    }

    public static View lastRow(LinearLayout card) {
        return card.getChildAt(card.getChildCount() - 1);
    }

    public void requires(View row, View switchRow) {
        RowLabels labels = RowLabels.of(switchRow);
        Runnable update = () -> requires(row, labels.title(),
                Boolean.TRUE.equals(SwitchRowAccessibility.checkedIn(switchRow)));
        labels.addSwitchListener(update);
        update.run();
    }

    public void requires(View row, String requiredTitle, boolean met) {
        restrict(row, requiredTitle,
                met ? null : MenuStrings.text(this.context, "hx_navbar_requires", REQUIRES_FORMAT, requiredTitle));
    }

    public void replacedBy(View row, String replacementTitle, boolean replaced) {
        restrict(row, replacementTitle, replaced
                ? MenuStrings.text(this.context, "hx_menu_replaced_by", REPLACED_FORMAT, replacementTitle) : null);
    }

    private void restrict(View row, String requiredTitle, String requirement) {
        RowLabels.of(row).require(requiredTitle, requirement);
        if (this.restrictionListener != null) {
            this.restrictionListener.run();
        } else {
            showUnlessRestricted(row);
        }
    }

    void showUnlessRestricted(View row) {
        row.setVisibility((RowLabels.of(row).requirement() != null) ? View.GONE : View.VISIBLE);
        shapeRows((LinearLayout) row.getParent());
    }

    void setRestrictionListener(Runnable listener) {
        this.restrictionListener = listener;
    }

    public LinearLayout switchRow(LinearLayout card, int iconId, String title, String description, boolean checked,
            RestartSetting setting, SwitchChangeListener listener) {
        return createSwitchRow(card, setting.key(), iconId, title, description, checked, (enabled) -> {
            listener.onChanged(enabled);
            setting.changed();
        });
    }

    public LinearLayout switchRow(LinearLayout card, String iconName, String title, String description, boolean checked,
            RestartSetting setting, SwitchChangeListener listener) {
        return createSwitchRow(card, setting.key(), iconName, title, description, checked, (enabled) -> {
            listener.onChanged(enabled);
            setting.changed();
        });
    }

    public LinearLayout savedPatchSwitchRow(LinearLayout card, String iconName, String patchName, String description,
            boolean checked, RestartSetting setting, SwitchSaveListener listener) {
        this.patchStates.trackSwitch(patchName, setting);
        LinearLayout[] created = new LinearLayout[1];
        created[0] = createSwitchRow(card, setting.key(), iconName, MenuStrings.patchName(this.context, patchName),
                description, checked, (enabled) -> save(created[0], enabled, setting, listener));
        return summarized(created[0], patchName, description);
    }

    private void save(View row, boolean enabled, RestartSetting setting, SwitchSaveListener listener) {
        if (this.revertingSwitch) {
            return;
        }
        if (listener.onSave(enabled)) {
            setting.changed();
            return;
        }
        Toast
            .makeText(this.context,
                    MenuStrings.text(this.context, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                    Toast.LENGTH_SHORT)
            .show();
        this.revertingSwitch = true;
        row.post(() -> {
            row.performClick();
            this.revertingSwitch = false;
        });
    }

    private LinearLayout summarized(LinearLayout row, String patchName, String description) {
        RowLabels.of(row)
            .describe(description, MenuStrings.patchSummary(this.context, patchName, RowSummary.of(description)));
        markRisk(row, patchName);
        return row;
    }

    private void markRisk(LinearLayout row, String patchName) {
        addRiskMark(row, MenuStrings.patchRisk(this.context, patchName));
    }

    public void addRiskMark(LinearLayout row, String risk) {
        if (risk != null && row.getChildAt(0) instanceof ImageView) {
            new RiskMark(this.context, this.style, risk).addTo(row);
        }
    }

    public void addRiskMarks(ListView choices, int firstRisky, String risk) {
        int checked = choices.getCheckedItemPosition();
        choices.setAdapter(new RiskChoiceAdapter(choices.getAdapter(), firstRisky, this.style, risk));
        choices.setItemChecked(checked, true);
        choices.setOnItemLongClickListener((list, view, position, id) -> {
            if (view instanceof RiskChoiceRow row) {
                row.showRisk();
                return true;
            }
            return false;
        });
    }

    public LinearLayout patchSwitchRow(LinearLayout card, int iconId, String patchName, String description,
            boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        return patchSwitchRow(card, iconId, patchName, MenuStrings.patchName(this.context, patchName), description,
                checked, setting, listener);
    }

    public LinearLayout patchSwitchRow(LinearLayout card, int iconId, String patchName, String title,
            String description, boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        this.patchStates.trackSwitch(patchName, setting);
        return summarized(switchRow(card, iconId, title, description, checked, setting, listener), patchName,
                description);
    }

    public LinearLayout patchSwitchRow(LinearLayout card, String iconName, String patchName, String description,
            boolean checked, RestartSetting setting, SwitchChangeListener listener) {
        this.patchStates.trackSwitch(patchName, setting);
        return summarized(switchRow(card, iconName, MenuStrings.patchName(this.context, patchName), description,
                checked, setting, listener), patchName, description);
    }

    public PatchStates patchStates() {
        return this.patchStates;
    }

    public void choiceRow(LinearLayout card, int iconId, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, setting.key(), iconId, title, description, () -> action.show(setting));
    }

    public void choiceRow(LinearLayout card, String iconName, String title, String description, RestartSetting setting,
            ChoiceAction action) {
        actionRow(card, setting.key(), iconName, title, description, () -> action.show(setting));
    }

    public TextView choiceRow(LinearLayout card, int iconId, String title, String description, String value,
            RestartSetting setting, ChoiceAction action) {
        TextView valueView = valueActionRow(card, setting.key(), iconId, title, description,
                () -> action.show(setting));
        valueView.setText(value);
        return valueView;
    }

    public TextView choiceRow(LinearLayout card, String iconName, String title, String description, String value,
            RestartSetting setting, ChoiceAction action) {
        return choiceRow(card, this.style.iconResource(iconName), title, description, value, setting, action);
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

    protected LinearLayout createSwitchRow(LinearLayout card, String key, String iconName, String title,
            String description, boolean checked, SwitchChangeListener listener) {
        return createSwitchRow(card, key, this.style.iconResource(iconName), title, description, checked, listener);
    }

    @SuppressWarnings("SameParameterValue")
    protected LinearLayout createSwitchRow(LinearLayout card, String key, int iconId, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, key, title, description);
        LinearLayout.LayoutParams params = switchLayoutParams();
        params.setMarginStart(this.style.dp(TRAILING_START_MARGIN_DP));
        row.setAccessibilityDelegate(new SwitchRowAccessibility());
        attachSwitch(row, checked, this.style.accent, (enabled) -> {
            RowLabels.of(row).notifyUsed();
            listener.onChanged(enabled);
            RowLabels.of(row).notifySwitched();
            row.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        }, params);
        row.setContentDescription(hasText(description) ? title + ". " + description : title);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        return row;
    }

    @SuppressWarnings("SameParameterValue")
    public LinearLayout actionRow(LinearLayout card, String key, int iconId, String title, String description,
            Runnable action) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, key, title, description);
        setAction(row, action);
        return row;
    }

    private static void setAction(LinearLayout row, Runnable action) {
        row.setOnClickListener((view) -> {
            RowLabels.of(row).notifyUsed();
            action.run();
        });
    }

    public LinearLayout actionRow(LinearLayout card, String key, String iconName, String title, String description,
            Runnable action) {
        return actionRow(card, key, this.style.iconResource(iconName), title, description, action);
    }

    public TextView valueActionRow(LinearLayout card, String key, String iconName, String title, String description,
            Runnable action) {
        return valueActionRow(card, key, this.style.iconResource(iconName), title, description, action);
    }

    public TextView valueActionRow(LinearLayout card, String key, int iconId, String title, String description,
            Runnable action) {
        return valueActionRow(card, key, iconId, title, description, null, action);
    }

    public TextView valueActionRow(LinearLayout card, String key, String iconName, String title, String description,
            View leadingValueView, Runnable action) {
        return valueActionRow(card, key, this.style.iconResource(iconName), title, description, leadingValueView,
                action);
    }

    public TextView valueActionRow(LinearLayout card, String key, int iconId, String title, String description,
            View leadingValueView, Runnable action) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndDescription(row, key, title, description);
        TextView value = addTrailingValue(row);
        if (leadingValueView != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(leadingValueView.getLayoutParams());
            params.setMarginStart(this.style.dp(LEADING_VALUE_START_MARGIN_DP));
            row.addView(leadingValueView, stacksValues() ? row.getChildCount() : row.indexOfChild(value), params);
        }
        setAction(row, action);
        return value;
    }

    public LinearLayout pageRow(LinearLayout card, String key, String iconName, String title, String description,
            Runnable open) {
        return valuePageRow(card, key, iconName, title, description, null, open);
    }

    public LinearLayout patchPageRow(LinearLayout card, String key, String iconName, String patchName, String title,
            String description, Runnable open) {
        LinearLayout row = pageRow(card, key, iconName, title, description, open);
        markRisk(row, patchName);
        return row;
    }

    LinearLayout valuePageRow(LinearLayout card, String key, String iconName, String title, String description,
            String value, Runnable open) {
        LinearLayout row = baseRow(card, (iconName != null) ? this.style.iconResource(iconName) : 0);
        addTitleAndDescription(row, key, title, description);
        if (hasText(value)) {
            addTrailingValue(row).setText(value);
        }
        addTrailingIcon(row, new ChevronDrawable(this.style.secondaryText, this.style.dp(CHEVRON_STROKE_DP)));
        setAction(row, open);
        return row;
    }

    public LinearLayout searchablePageRow(LinearLayout card, String key, String iconName, String title,
            String description, Runnable open) {
        LinearLayout row = pageRow(card, key, iconName, title, description, open);
        RowLabels.of(row).opensPage(open, iconName);
        return row;
    }

    public void valueRow(LinearLayout card, String key, int iconId, String label, String value) {
        addTitleAndText(baseRow(card, iconId), key, label, value, valueSizeSp());
    }

    public void valueRow(LinearLayout card, String key, String iconName, String label, String value) {
        valueRow(card, key, this.style.iconResource(iconName), label, value);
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

    public LinearLayout patchRow(LinearLayout card, String key, String iconName, String title, String description) {
        return patchRow(card, key, this.style.iconResource(iconName), title, description);
    }

    public LinearLayout patchRow(LinearLayout card, String key, int iconId, String title, String description) {
        LinearLayout row = baseRow(card, iconId);
        addTitleAndText(row, key, title, description, rowDescriptionSizeSp()).describe(description,
                RowSummary.of(description));
        return row;
    }

    public LinearLayout sliderRow(LinearLayout card, SliderSetting slider, RestartSetting setting, Runnable onChange) {
        LinearLayout row = new LinearLayout(this.context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP), this.style.dp(ROW_PADDING_DP),
                this.style.dp(ROW_PADDING_DP));
        LinearLayout heading = new LinearLayout(this.context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        addLeadingIcon(heading, this.style.iconResource(slider.iconName()));
        String title = slider.title(this.context);
        addTitleAndDescription(heading, setting.key(), title, slider.description(this.context));
        TextView value = addTrailingValue(heading);
        row.addView(heading);

        LinearLayout controls = new LinearLayout(this.context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        SeekBar bar = seekBar(slider);
        controls.addView(bar, new LinearLayout.LayoutParams(0, this.style.dp(SLIDER_HEIGHT_DP), 1f));
        ImageView reset = icon(resetIcon(this.style.secondaryText));
        int padding = this.style.dp(ICON_BUTTON_PADDING_DP);
        reset.setPadding(padding, padding, padding, padding);
        reset.setBackground(this.style.ripple(ICON_BUTTON_DP / 2));
        reset.setContentDescription(MenuStrings.text(this.context, "hx_menu_reset_setting", RESET_FORMAT, title));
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
        showValue(slider, title, bar, value, reset, current);
        bar.setOnSeekBarChangeListener(sliderListener(setting, new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                showValue(slider, title, seekBar, value, reset, progress);
                if (fromUser) {
                    RowLabels.of(row).notifyUsed();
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
            RowLabels.of(row).notifyUsed();
            slider.write(this.context, slider.defaultValue());
            bar.setProgress(slider.defaultValue());
            setting.changed();
            onChange.run();
        });
        if (!slider.isSupported()) {
            showUnsupported(row, bar);
        }
        addRow(card, row);
        return row;
    }

    protected void showUnsupported(View row, View control) {
        control.setEnabled(false);
        row.setEnabled(false);
        row.setAlpha(UNSUPPORTED_ROW_ALPHA);
    }

    public View footerNote(LinearLayout column, String text) {
        View note = this.style.text(text, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        note.setPadding(this.style.dp(FOOTER_NOTE_HORIZONTAL_PADDING_DP), 0,
                this.style.dp(FOOTER_NOTE_HORIZONTAL_PADDING_DP), 0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(FOOTER_NOTE_TOP_MARGIN_DP);
        column.addView(note, params);
        return note;
    }

    public View note(String text) {
        LinearLayout note = new LinearLayout(this.context);
        note.setGravity(Gravity.CENTER_VERTICAL);
        note.setBackground(this.style.rounded(this.style.tonalContainer, NOTE_RADIUS_DP));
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

    public View resetButton(String label, Runnable action) {
        LinearLayout button = new LinearLayout(this.context);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(BUTTON_MIN_HEIGHT_DP));
        button.setPadding(this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP),
                this.style.dp(BUTTON_HORIZONTAL_PADDING_DP), this.style.dp(BUTTON_VERTICAL_PADDING_DP));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed),
                this.style.rounded(this.style.tonalContainer, BUTTON_RADIUS_DP), null));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(BUTTON_ICON_DP),
                this.style.dp(BUTTON_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(BUTTON_ICON_GAP_DP));
        button.addView(icon(resetIcon(this.style.primaryText)), iconParams);
        button.addView(this.style.text(label, LABEL_SP, this.style.primaryText, this.style.medium));
        button.setOnClickListener((view) -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(RESET_BUTTON_TOP_MARGIN_DP);
        button.setLayoutParams(params);
        return button;
    }

    public View resetButton(Runnable action) {
        return resetButton(MenuStrings.text(this.context, "hx_menu_reset_title", PatchesMenuText.RESET_TITLE), action);
    }

    private static PathIcon resetIcon(int color) {
        return new PathIcon(color, null, RESET_FILL, false);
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

    public final void addSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        attachSwitch(row, checked, accent, listener, params);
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

    protected static void attachHostSwitch(LinearLayout row, CompoundButton toggle, boolean checked,
            SwitchChangeListener listener, LinearLayout.LayoutParams params) {
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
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
        Drawable drawable = this.style.hostIcon(iconId, this.style.primaryText);
        if (drawable == null && !showMissingIcons()) {
            return;
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        configureRowIconParams(iconParams);
        row.addView(icon(drawable), iconParams);
    }

    private void addTitleAndDescription(LinearLayout row, String key, String title, String description) {
        addTitleAndText(row, key, title, description, rowDescriptionSizeSp()).describe(description,
                (description != null) ? RowSummary.withoutPeriod(description) : null);
    }

    private RowLabels addTitleAndText(LinearLayout row, String key, String title, String text, float textSizeSp) {
        RowLabels labels = new RowLabels(this.context, this.style, key, title, TITLE_SP, text, textSizeSp);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return labels;
    }

    public void showAsDefault(TextView value, boolean unchanged) {
        value.setTextColor(unchanged ? this.style.secondaryText : this.style.accentText);
        value.setTypeface(unchanged ? Typeface.DEFAULT : this.style.medium);
    }

    private boolean stacksValues() {
        return this.context.getResources().getConfiguration().fontScale >= STACKED_VALUE_FONT_SCALE;
    }

    protected TextView addTrailingValue(LinearLayout row) {
        TextView value = this.style.text("", LABEL_SP, this.style.accentText, this.style.medium);
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
        RowLabels labels = RowLabels.of(row);
        labels.setValue(value);
        if (stacksValues()) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = this.style.dp(STACKED_VALUE_TOP_MARGIN_DP);
            labels.addView(value, params);
            return value;
        }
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
                new Drawable[] { new SliderTrack(this.context, this.style.accent, this.style.tonalContainer) });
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

    private void showValue(SliderSetting slider, String title, SeekBar bar, TextView value, ImageView reset,
            int progress) {
        value.setText(slider.label(this.context, progress));
        bar.setContentDescription(title + ". " + value.getText());
        boolean changed = slider.isSupported() && progress != slider.defaultValue();
        showAsDefault(value, !changed);
        reset.setEnabled(changed);
        reset.setImageAlpha(changed ? ENABLED_ICON_ALPHA : DISABLED_ICON_ALPHA);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

}
