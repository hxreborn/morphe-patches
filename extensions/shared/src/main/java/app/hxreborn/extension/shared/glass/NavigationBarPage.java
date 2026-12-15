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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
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

    public static final String SUMMARY = "Glass, labels and size";

    public static final String STYLES_SUMMARY = "Style, labels and size";

    private static final String NOTE = "Changes here apply after a restart. You will be asked once when you leave";

    private static final String STYLE_GROUP = "Style";

    private static final String STYLE_TITLE = "Navigation bar style";

    private static final String CANCEL = "Cancel";

    private static final String GLASS_GROUP = "Glass";

    private static final String LABELS_GROUP = "Labels";

    private static final String LABELS_TITLE = "Show labels";

    private static final String LABELS_DESCRIPTION = "Shows the tab names under the icons";

    private static final String SELECTION_GROUP = "Selection";

    private static final String SIZE_GROUP = "Size";

    private static final String RESET_TITLE = "Reset navigation bar";

    private static final String RESET_QUESTION = "Reset navigation bar settings?";

    private static final int NOTE_TOP_MARGIN_DP = 8;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int PREVIEW_BOTTOM_GAP_DP = 8;

    private final Context context;

    private final SettingsMenu menu;

    private final SettingsStyle style;

    private final NavigationBarRows rows;

    private final GlassPreview preview;

    private final SharedPreferences stylePreferences;

    private final boolean styleOffered;

    private final List<SliderSetting> glassSettings = new ArrayList<>();

    private final List<FloatingBarSetting> sizeSettings = FloatingBarSetting.sizeSettings();

    private final LinearLayout settingsColumn;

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
        this.glassSettings.add(FloatingBarSetting.EDGE);
        this.settingsColumn = MenuLayout.createColumn(this.context);
    }

    public static String summary(Context context) {
        if (FloatingBarSetting.offersStyle()) {
            return NavigationBarText.text(context, "summary_styles", STYLES_SUMMARY);
        }
        return NavigationBarText.text(context, "summary", SUMMARY);
    }

    private String text(String name, String english) {
        return NavigationBarText.text(this.context, name, english);
    }

    private BarStyle currentStyle() {
        return BarStyleSetting.style(this.stylePreferences, this.styleOffered);
    }

    View create() {
        LinearLayout page = MenuLayout.createColumn(this.context);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(NavigationBarPage::applySystemBarInsets);
        page.addView(this.style.appBar(text("title", TITLE), this.menu::closePage));
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.setMargins(inset, 0, inset, this.style.dp(PREVIEW_BOTTOM_GAP_DP));
        page.addView(this.preview, previewParams);
        this.settingsColumn.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        showSettings();
        ScrollView scroll = new ScrollView(this.context);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(this.settingsColumn,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showSettings() {
        this.settingsColumn.removeAllViews();
        this.settingsColumn.addView(this.rows.note(text("note", NOTE)), spaced(NOTE_TOP_MARGIN_DP));
        BarStyle barStyle = currentStyle();
        if (this.styleOffered) {
            addStyleRow(barStyle);
        }
        if (barStyle == BarStyle.LIQUID_GLASS) {
            addSliders(text("group_glass", GLASS_GROUP), this.glassSettings);
        }
        RestartSetting labels = setting(LabelsSetting.key(), () -> LabelsSetting.isShown(this.context));
        LinearLayout labelsGroup = this.rows.card();
        this.rows.switchRow(labelsGroup, LabelsSetting.iconName(), text("labels_title", LABELS_TITLE),
                text("labels_description", LABELS_DESCRIPTION),
                LabelsSetting.isShown(this.context),
                savingThenNotifying((shown) -> LabelsSetting.setShown(this.context, shown), labels));
        this.settingsColumn.addView(this.rows.sectionHeader(text("group_labels", LABELS_GROUP)));
        this.settingsColumn.addView(labelsGroup);
        addSelectionRows(barStyle);
        addSliders(text("group_size", SIZE_GROUP), this.sizeSettings);
        this.settingsColumn.addView(this.rows.resetButton(text("reset_title", RESET_TITLE), this::confirmReset));
    }

    private void addStyleRow(BarStyle barStyle) {
        LinearLayout group = this.rows.card();
        RestartSetting restart = setting(BarStyleSetting.key(), () -> currentStyle().key());
        this.rows.choiceRow(group, BarStyleSetting.iconName(), text("style", STYLE_TITLE), null,
                barStyle.label(this.context), restart, this::chooseStyle);
        this.settingsColumn.addView(this.rows.sectionHeader(text("group_style", STYLE_GROUP)));
        this.settingsColumn.addView(group);
    }

    private void chooseStyle(RestartSetting restart) {
        BarStyle[] styles = BarStyle.values();
        String[] labels = new String[styles.length];
        for (int index = 0; index < styles.length; index++) {
            labels[index] = styles[index].label(this.context);
        }
        AlertDialog dialog = new AlertDialog.Builder(this.context, this.style.dialogTheme())
            .setTitle(text("style", STYLE_TITLE))
            .setSingleChoiceItems(labels, currentStyle().ordinal(), (shown, which) -> {
                shown.dismiss();
                selectStyle(styles[which], restart);
            })
            .setNegativeButton(MenuStrings.text(this.context, "hx_menu_cancel", CANCEL), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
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
                this.rows.unsupportedSwitchRow(group, selection.iconName(), selection.title(this.context),
                        selection.description(this.context));
                continue;
            }
            RestartSetting restart = setting(selection.key(), () -> selection.isEnabled(this.context));
            LinearLayout row = this.rows.switchRow(group, selection.iconName(), selection.title(this.context),
                    selection.description(this.context), selection.isEnabled(this.context),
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
            this.rows.sliderRow(group, slider, setting(slider.key(), () -> slider.read(this.context)),
                    this.preview::update);
        }
        this.settingsColumn.addView(this.rows.sectionHeader(title));
        this.settingsColumn.addView(group);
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
        this.menu.confirm(
                MenuConfirmation.reset(this.context, text("reset_question", RESET_QUESTION), null, this::reset));
    }

    private void reset() {
        for (SliderSetting slider : this.glassSettings) {
            slider.write(this.context, slider.defaultValue());
        }
        for (SliderSetting slider : this.sizeSettings) {
            slider.write(this.context, slider.defaultValue());
        }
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

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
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
