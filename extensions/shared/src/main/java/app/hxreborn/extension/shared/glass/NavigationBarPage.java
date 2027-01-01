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
package app.hxreborn.extension.shared.glass;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ImageSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.LargeTitlePage;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

public final class NavigationBarPage {

    public static final String TITLE = "Navigation bar";

    public static final String PAGE_KEY = "navigation_bar_page";

    public static final String SUMMARY = "Glass, labels and size";

    public static final String STYLES_SUMMARY = "Style, labels and size";

    private static final String NOTE = "Changes here apply after a restart. You will be asked once when you leave";

    private static final String STYLE_GROUP = "Style";

    private static final String STYLE_TITLE = "Navigation bar style";

    private static final String CANCEL = "Cancel";

    private static final String GLASS_GROUP = "Glass";

    private static final String PRESET_KEY = "navigation_bar_preset";

    private static final String PRESET_TITLE = "Preset";

    private static final String PRESET_DESCRIPTION = "Sets the glass and border at once";

    private static final String PRESET_CUSTOM = "Custom";

    private static final String PRESET_ICON_SUFFIX = "preset";

    private static final String TINT_TITLE = "Tint color";

    private static final String TINT_DESCRIPTION = "Colors the bar. Auto follows the app";

    private static final String SWATCH_PLACEHOLDER = "   ";

    private static final String LABELS_GROUP = "Labels";

    private static final String LABELS_TITLE = "Show labels";

    private static final String LABELS_DESCRIPTION = "Shows the tab names under the icons";

    private static final String SELECTION_GROUP = "Selection";

    private static final String SIZE_GROUP = "Size";

    private static final String RESET_TITLE = "Reset navigation bar";

    private static final String RESET_QUESTION = "Reset navigation bar settings?";

    private static final int NOTE_TOP_MARGIN_DP = 8;

    private static final int PREVIEW_BOTTOM_GAP_DP = 8;

    private static final int SWATCH_DP = 14;

    private static final int SWATCH_OUTLINE_DP = 1;

    private final Context context;

    private final SettingsMenu menu;

    private final SettingsStyle style;

    private final NavigationBarRows rows;

    private final GlassPreview preview;

    private final SharedPreferences stylePreferences;

    private final boolean styleOffered;

    private final List<SliderSetting> glassSettings = new ArrayList<>();

    private final List<SliderSetting> presetSettings;

    private final List<FloatingBarSetting> sizeSettings = FloatingBarSetting.sizeSettings();

    private final LinearLayout settingsColumn;

    private TextView presetValue;

    private final Map<SelectionSetting, LinearLayout> dependentRows = new EnumMap<>(SelectionSetting.class);

    private NavigationBarPage(Builder builder) {
        this.context = builder.preview.getContext();
        this.menu = builder.menu;
        this.style = builder.style;
        this.rows = new NavigationBarRows(this.context, builder.style, builder.rows);
        this.preview = builder.preview;
        if (builder.styleSourced) {
            this.stylePreferences = builder.stylePreferences;
            this.styleOffered = builder.styleOffered;
        } else {
            this.stylePreferences = FloatingBarSetting.preferences(this.context);
            this.styleOffered = FloatingBarSetting.offersStyle();
        }
        this.preview.setSurfaceColor(builder.style.surfaceContainer);
        this.glassSettings.addAll(builder.glassSettings);
        this.presetSettings = new ArrayList<>(this.glassSettings);
        this.presetSettings.add(FloatingBarSetting.REFRACTION);
        this.presetSettings.add(FloatingBarSetting.SHINE);
        this.presetSettings.add(FloatingBarSetting.EDGE);
        this.glassSettings.add(FloatingBarSetting.EDGE);
        this.settingsColumn = MenuLayout.createColumn(this.context);
    }

    public static String summary(Context context) {
        if (FloatingBarSetting.offersStyle()) {
            return NavigationBarText.text(context, "summary_styles", STYLES_SUMMARY);
        }
        return NavigationBarText.text(context, "summary", SUMMARY);
    }

    public static void addRow(PatchesMenuScreen menu, LinearLayout card, View floatingBarSwitch, String iconName,
            List<? extends SliderSetting> glassSettings, Runnable open) {
        Context context = menu.activity();
        register(menu, context, glassSettings);
        View row = menu.rows()
            .searchablePageRow(card, PAGE_KEY, iconName, NavigationBarText.text(context, "title", TITLE),
                    summary(context), open);
        menu.rows().requires(row, floatingBarSwitch);
    }

    public static void register(SettingsMenu menu, Context context, List<? extends SliderSetting> glassSettings) {
        List<SliderSetting> sliders = new ArrayList<>(glassSettings);
        sliders.add(FloatingBarSetting.EDGE);
        sliders.add(FloatingBarSetting.REFRACTION);
        sliders.add(FloatingBarSetting.SHINE);
        sliders.add(FloatingBarSetting.SHADOW);
        sliders.addAll(FloatingBarSetting.sizeSettings());
        for (SliderSetting slider : sliders) {
            menu.setting(slider.key(), RestartPolicy.ON_LEAVE, () -> slider.read(context));
        }
        if (FloatingBarSetting.offersStyle()) {
            menu.setting(BarStyleSetting.key(), RestartPolicy.ON_LEAVE, () -> BarStyleSetting.style(context).key());
        }
        menu.setting(TintSetting.key(), RestartPolicy.ON_LEAVE,
                () -> TintSetting.color(FloatingBarSetting.preferences(context)).key());
        menu.setting(LabelsSetting.key(), RestartPolicy.ON_LEAVE, () -> LabelsSetting.isShown(context));
        for (SelectionSetting selection : SelectionSetting.values()) {
            menu.setting(selection.key(), RestartPolicy.ON_LEAVE, () -> selection.isEnabled(context));
        }
    }

    private String text(String name, String english) {
        return NavigationBarText.text(this.context, name, english);
    }

    private BarStyle currentStyle() {
        return BarStyleSetting.style(this.stylePreferences, this.styleOffered);
    }

    View create() {
        LinearLayout pinnedPreview = MenuLayout.createColumn(this.context);
        pinnedPreview.setPadding(0, 0, 0, this.style.dp(PREVIEW_BOTTOM_GAP_DP));
        pinnedPreview.addView(this.preview, fullWidth());
        LinearLayout content = MenuLayout.createColumn(this.context);
        content.addView(pinnedPreview, fullWidth());
        content.addView(this.settingsColumn, fullWidth());
        showSettings();
        return LargeTitlePage.create(this.context, this.style, text("title", TITLE), this.menu::closePage, content,
                pinnedPreview);
    }

    private static LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void showSettings() {
        this.settingsColumn.removeAllViews();
        this.settingsColumn.addView(this.rows.note(text("note", NOTE)), spaced(NOTE_TOP_MARGIN_DP));
        BarStyle barStyle = currentStyle();
        addStyleGroup(barStyle);
        addGlassGroup(barStyle);
        RestartSetting labels = setting(LabelsSetting.key(), () -> LabelsSetting.isShown(this.context));
        LinearLayout labelsGroup = this.rows.card();
        this.rows.switchRow(labelsGroup, labels.key(), LabelsSetting.iconName(), text("labels_title", LABELS_TITLE),
                text("labels_description", LABELS_DESCRIPTION), LabelsSetting.isShown(this.context),
                savingThenNotifying((shown) -> LabelsSetting.setShown(this.context, shown), labels));
        this.settingsColumn.addView(this.rows.sectionHeader(text("group_labels", LABELS_GROUP)));
        this.settingsColumn.addView(labelsGroup);
        addSelectionRows(barStyle);
        addSliders(text("group_size", SIZE_GROUP), this.sizeSettings);
        this.settingsColumn.addView(this.rows.resetButton(text("reset_title", RESET_TITLE), this::confirmReset));
    }

    private void addStyleGroup(BarStyle barStyle) {
        LinearLayout group = this.rows.card();
        this.presetValue = null;
        if (barStyle == BarStyle.LIQUID_GLASS && this.presetSettings.size() == GlassPreset.SETTING_COUNT) {
            addPresetRow(group);
        }
        if (this.styleOffered) {
            addStyleRow(group, barStyle);
        }
        if (group.getChildCount() > 0) {
            this.settingsColumn.addView(this.rows.sectionHeader(text("group_style", STYLE_GROUP)));
            this.settingsColumn.addView(group);
        }
    }

    private void addPresetRow(LinearLayout group) {
        this.presetValue = this.rows.valueActionRow(group, PRESET_KEY,
                FloatingBarSetting.iconPrefix() + PRESET_ICON_SUFFIX, text("preset", PRESET_TITLE),
                text("preset_description", PRESET_DESCRIPTION), this::choosePreset);
        showPreset();
    }

    private void showPreset() {
        if (this.presetValue == null) {
            return;
        }
        GlassPreset preset = GlassPreset.matching(this.context, this.presetSettings);
        this.presetValue.setText((preset != null) ? preset.label(this.context) : text("preset_custom", PRESET_CUSTOM));
        this.rows.showAsDefault(this.presetValue, preset == GlassPreset.DEFAULT);
    }

    private void choosePreset() {
        GlassPreset[] presets = GlassPreset.values();
        String[] labels = new String[presets.length];
        for (int index = 0; index < presets.length; index++) {
            labels[index] = presets[index].label(this.context);
        }
        GlassPreset current = GlassPreset.matching(this.context, this.presetSettings);
        choose(text("preset", PRESET_TITLE), labels, (current != null) ? current.ordinal() : -1, (which) -> {
            presets[which].apply(this.context, this.presetSettings);
            showSettings();
            this.preview.update();
        });
    }

    private void addStyleRow(LinearLayout group, BarStyle barStyle) {
        RestartSetting restart = setting(BarStyleSetting.key(), () -> currentStyle().key());
        TextView value = this.rows.choiceRow(group, BarStyleSetting.iconName(), text("style", STYLE_TITLE), null,
                barStyle.label(this.context), restart, this::chooseStyle);
        this.rows.showAsDefault(value, barStyle == BarStyle.LIQUID_GLASS);
    }

    private void addGlassGroup(BarStyle barStyle) {
        LinearLayout group = this.rows.card();
        boolean glass = barStyle == BarStyle.LIQUID_GLASS;
        if (glass) {
            for (SliderSetting slider : this.glassSettings) {
                if (slider != FloatingBarSetting.EDGE) {
                    addSlider(group, slider);
                }
            }
        }
        addTintRow(group);
        if (glass) {
            addSlider(group, FloatingBarSetting.REFRACTION);
            addSlider(group, FloatingBarSetting.SHINE);
            addSlider(group, FloatingBarSetting.EDGE);
        }
        addSlider(group, FloatingBarSetting.SHADOW);
        this.settingsColumn.addView(this.rows.sectionHeader(text("group_glass", GLASS_GROUP)));
        this.settingsColumn.addView(group);
    }

    private TintColor currentTint() {
        return TintSetting.color(this.stylePreferences);
    }

    private void addTintRow(LinearLayout group) {
        RestartSetting restart = setting(TintSetting.key(), () -> currentTint().key());
        TintColor tint = currentTint();
        TextView value = this.rows.choiceRow(group, TintSetting.iconName(), text("tint", TINT_TITLE),
                text("tint_description", TINT_DESCRIPTION), "", restart, this::chooseTint);
        value.setText(swatched(tint));
        this.rows.showAsDefault(value, tint == TintColor.AUTO);
    }

    private CharSequence swatched(TintColor tint) {
        int size = this.style.dp(SWATCH_DP);
        GradientDrawable swatch = new GradientDrawable();
        swatch.setShape(GradientDrawable.OVAL);
        swatch.setColor(tint.swatch(this.style.accent));
        swatch.setStroke(this.style.dp(SWATCH_OUTLINE_DP), this.style.secondaryText);
        swatch.setBounds(0, 0, size, size);
        SpannableString label = new SpannableString(SWATCH_PLACEHOLDER + tint.label(this.context));
        label.setSpan(new ImageSpan(swatch, DynamicDrawableSpan.ALIGN_BASELINE), 0, 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return label;
    }

    private void chooseTint(RestartSetting restart) {
        TintColor[] tints = TintColor.values();
        CharSequence[] labels = new CharSequence[tints.length];
        for (int index = 0; index < tints.length; index++) {
            labels[index] = swatched(tints[index]);
        }
        choose(text("tint", TINT_TITLE), labels, currentTint().ordinal(), (which) -> {
            TintSetting.setColor(this.stylePreferences, tints[which]);
            this.preview.update();
            restart.changed();
            showSettings();
        });
    }

    private void choose(String title, CharSequence[] labels, int checked, IntChoice choice) {
        AlertDialog dialog = new AlertDialog.Builder(this.context, this.style.dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, checked, (shown, which) -> {
                shown.dismiss();
                choice.choose(which);
            })
            .setNegativeButton(MenuStrings.text(this.context, "hx_menu_cancel", CANCEL), null)
            .show();
        this.style.styleDialog(dialog);
    }

    private void chooseStyle(RestartSetting restart) {
        BarStyle[] styles = BarStyle.values();
        String[] labels = new String[styles.length];
        for (int index = 0; index < styles.length; index++) {
            labels[index] = styles[index].label(this.context);
        }
        choose(text("style", STYLE_TITLE), labels, currentStyle().ordinal(),
                (which) -> selectStyle(styles[which], restart));
    }

    private void selectStyle(BarStyle selected, RestartSetting restart) {
        if (selected == currentStyle()) {
            return;
        }
        BarStyleSetting.setStyle(this.stylePreferences, selected);
        this.preview.update();
        restart.changed();
        showSettings();
    }

    private void addSelectionRows(BarStyle barStyle) {
        LinearLayout group = this.rows.card();
        this.dependentRows.clear();
        for (SelectionSetting selection : SelectionSetting.values()) {
            if (selection == SelectionSetting.LENS && barStyle != BarStyle.LIQUID_GLASS) {
                continue;
            }
            if (!selection.isSupported()) {
                this.rows.unsupportedSwitchRow(group, selection.key(), selection.iconName(),
                        selection.title(this.context), selection.description(this.context));
                continue;
            }
            RestartSetting restart = setting(selection.key(), () -> selection.isEnabled(this.context));
            LinearLayout row = this.rows.switchRow(group, restart.key(), selection.iconName(),
                    selection.title(this.context), selection.description(this.context),
                    selection.isEnabled(this.context),
                    savingThenNotifying((enabled) -> saveSelection(selection, enabled), restart));
            if (selection.requiredSetting() != null) {
                this.dependentRows.put(selection, row);
                showAvailability(selection, row, selection.requiredSetting().isActive(this.context));
            }
        }
        this.settingsColumn.addView(this.rows.sectionHeader(text("group_selection", SELECTION_GROUP)));
        this.settingsColumn.addView(group);
    }

    private void saveSelection(SelectionSetting selection, boolean enabled) {
        selection.setEnabled(this.context, enabled);
        for (Map.Entry<SelectionSetting, LinearLayout> dependent : this.dependentRows.entrySet()) {
            if (dependent.getKey().requiredSetting() == selection) {
                showAvailability(dependent.getKey(), dependent.getValue(), enabled);
            }
        }
    }

    private void showAvailability(SelectionSetting selection, LinearLayout row, boolean available) {
        this.rows.showAvailability(row, selection.title(this.context),
                available ? selection.description(this.context) : selection.requirement(this.context), available);
    }

    private SwitchChangeListener savingThenNotifying(SwitchChangeListener save, RestartSetting restart) {
        return (checked) -> {
            save.onChanged(checked);
            this.preview.update();
            restart.changed();
        };
    }

    private void addSliders(String title, List<? extends SliderSetting> sliders) {
        LinearLayout group = this.rows.card();
        for (SliderSetting slider : sliders) {
            addSlider(group, slider);
        }
        this.settingsColumn.addView(this.rows.sectionHeader(title));
        this.settingsColumn.addView(group);
    }

    private void addSlider(LinearLayout group, SliderSetting slider) {
        if (slider instanceof FloatingBarSetting && !slider.isSupported()) {
            return;
        }
        this.rows.sliderRow(group, slider, setting(slider.key(), () -> slider.read(this.context)),
                this::showSliderChange);
    }

    private void showSliderChange() {
        this.preview.update();
        showPreset();
    }

    private LinearLayout.LayoutParams spaced(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

    private RestartSetting setting(String key, SettingValue value) {
        return this.menu.setting(key, RestartPolicy.ON_LEAVE, value);
    }

    private void confirmReset() {
        this.menu
            .confirm(MenuConfirmation.reset(this.context, text("reset_question", RESET_QUESTION), null, this::reset));
    }

    private void reset() {
        for (SliderSetting slider : this.glassSettings) {
            slider.write(this.context, slider.defaultValue());
        }
        for (SliderSetting slider : this.sizeSettings) {
            slider.write(this.context, slider.defaultValue());
        }
        for (SliderSetting slider : List.of(FloatingBarSetting.REFRACTION, FloatingBarSetting.SHINE,
                FloatingBarSetting.SHADOW)) {
            slider.write(this.context, slider.defaultValue());
        }
        TintSetting.setColor(this.stylePreferences, TintColor.AUTO);
        LabelsSetting.reset(this.context);
        if (this.styleOffered) {
            BarStyleSetting.reset(this.stylePreferences);
        }
        for (SelectionSetting selection : SelectionSetting.values()) {
            selection.setEnabled(this.context, selection.isEnabledByDefault());
        }
        showSettings();
        this.preview.update();
    }

    public static final class Builder {

        final SettingsMenu menu;

        final List<SliderSetting> glassSettings = new ArrayList<>();

        SettingsStyle style;

        SettingsRows rows;

        GlassPreview preview;

        SharedPreferences stylePreferences;

        boolean styleOffered;

        boolean styleSourced;

        public Builder(SettingsMenu menu) {
            this.menu = Objects.requireNonNull(menu, "menu");
        }

        public Builder style(SettingsStyle style) {
            this.style = style;
            return this;
        }

        public Builder rows(SettingsRows rows) {
            this.rows = rows;
            return this;
        }

        public Builder preview(GlassPreview preview) {
            this.preview = preview;
            return this;
        }

        public Builder glassSettings(List<? extends SliderSetting> glassSettings) {
            this.glassSettings.addAll(glassSettings);
            return this;
        }

        Builder styleSource(SharedPreferences preferences, boolean offered) {
            this.stylePreferences = preferences;
            this.styleOffered = offered;
            this.styleSourced = true;
            return this;
        }

        public void open() {
            Objects.requireNonNull(this.style, "style");
            Objects.requireNonNull(this.rows, "rows");
            Objects.requireNonNull(this.preview, "preview");
            this.menu.openPage(new NavigationBarPage(this).create());
        }

    }

}
