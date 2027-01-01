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
package app.hxreborn.extension.proton.settings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.materialswitch.MaterialSwitches;
import app.hxreborn.extension.proton.theme.AmoledTheme;
import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase implements SettingsScreen {

    public static final int CARD_PADDING_DP = 16;

    public static final int ROW_TITLE_SP = 16;

    public static final int ROW_SUMMARY_SP = 14;

    public static final float DISABLED_ROW_ALPHA = 0.5f;

    private static final int SWATCH_SIZE_DP = 26;

    private static final int SWATCH_START_MARGIN_DP = 16;

    private static final int BLACK_CARD_CHANNEL_SUM = 48;

    private static final int RAISED_DARK_SURFACE = 0xFF1C1C1E;

    private static final String RESET_FAILED = "Couldn't reset. Try again";

    private int screenBackgroundColor;

    private int cardBackgroundColor;

    private int textNormColor;

    private int textWeakColor;

    private ScrollView content;

    private LargeTopAppBar largeTopAppBar;

    private final Map<View, View> requiredSwitches = new LinkedHashMap<>();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(PatchesTheme.withNightMode(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createContent());
    }

    @Override
    protected void initializeSettings() {
        final int backgroundNormColor = PatchesTheme.backgroundNorm(this);
        this.screenBackgroundColor = (AmoledTheme.isEnabled() && PatchesTheme.isDark(backgroundNormColor)) ? Color.BLACK
                : backgroundNormColor;
        final int secondaryColor = PatchesTheme.compositeOver(PatchesTheme.backgroundSecondary(this),
                backgroundNormColor);
        this.cardBackgroundColor = (Color.red(secondaryColor) + Color.green(secondaryColor)
                + Color.blue(secondaryColor) < BLACK_CARD_CHANNEL_SUM) ? RAISED_DARK_SURFACE : secondaryColor;
        this.textNormColor = PatchesTheme.textNorm(this);
        this.textWeakColor = PatchesTheme.textWeak(this);
    }

    @Override
    protected SettingsStyle createStyle() {
        return new SettingsStyle(this, this.screenBackgroundColor, this.cardBackgroundColor, this.textNormColor,
                this.textWeakColor);
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        return new PatchesSettingsRows(this, style);
    }

    @Override
    protected boolean showScreenOnCreate() {
        return false;
    }

    @Override
    protected boolean styleSystemBarsOnCreate() {
        return false;
    }

    @Override
    protected View createContent() {
        final LinearLayout screen = MenuLayout.createColumn(this);
        screen.setBackgroundColor(this.screenBackgroundColor);
        screen.setOnApplyWindowInsetsListener(this::applySystemBarInsets);
        this.content = new ScrollView(this);
        style().fadeScrollEdges(this.content);
        this.largeTopAppBar = addLargeTopAppBar(screen, this.content);
        MenuLayout.addWeightedContent(screen, this.content);
        recreateContent();
        return screen;
    }

    @Override
    protected boolean resetToDefaults() {
        final boolean saved = preferencesForRestart().edit().clear().commit();
        return restoreLauncherIcon(this) && saved;
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected String logTag() {
        return "hxProton";
    }

    @Override
    protected String restartMessage() {
        CharSequence appName = getApplicationInfo().loadLabel(getPackageManager());
        return appName + " must restart to apply the change";
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateContent();
    }

    @Override
    public void recreateContent() {
        if (this.content != null) {
            rebuildContent(this::showSections);
        }
    }

    private void showSections() {
        this.content.removeAllViews();
        rows().patchStates().clear();
        final SectionCards<ProtonSection> cards = new SectionCards<>(this, ProtonSection.class);
        final AppSettings appSettings = AppSettingsBinding.current();

        final List<View> generalRows = new ArrayList<>();
        appSettings.generalRows(this, generalRows);
        addUpgradePromotionRows(this, generalRows);
        addRows(cards.card(ProtonSection.GENERAL), generalRows);

        final List<View> layoutRows = new ArrayList<>();
        addNavigationRows(this, layoutRows);
        appSettings.layoutRows(this, layoutRows);
        addRows(cards.card(ProtonSection.LAYOUT), layoutRows);

        addRows(cards.card(ProtonSection.APPEARANCE), appearanceRows());

        for (Map.Entry<View, View> required : this.requiredSwitches.entrySet()) {
            rows().requires(required.getKey(), required.getValue());
        }
        this.requiredSwitches.clear();

        final View column = createSectionedContent(cards.sections(), this::confirmSettingsReset);
        this.content.addView(this.largeTopAppBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private List<View> appearanceRows() {
        final List<View> appearanceRows = new ArrayList<>();
        addAccentColorRows(this, appearanceRows);
        if (AmoledTheme.isPatched()) {
            final View amoledRow = patchSwitchRow(PatchesIcons.DARK_MODE,
                    AppliedPatches.name(AppliedPatches.AMOLED_DARK_THEME),
                    AppliedPatches.description(AppliedPatches.AMOLED_DARK_THEME), AmoledTheme.isEnabled(),
                    setting(AmoledTheme.KEY, RestartPolicy.REQUIRED, AmoledTheme::isEnabled), AmoledTheme::setEnabled);
            final View dimRow = switchRow(PatchesIcons.BRIGHTNESS_MEDIUM, "Dim raised surfaces",
                    "Dims bars, cards, banners and sheets", AmoledTheme.isDimRaisedSurfacesEnabled(),
                    setting(AmoledTheme.DIM_RAISED_SURFACES_KEY, RestartPolicy.REQUIRED,
                            () -> PatchSettings.isEnabled(AmoledTheme.DIM_RAISED_SURFACES_KEY, false)),
                    AmoledTheme::setDimRaisedSurfacesEnabled);
            appearanceRows.add(amoledRow);
            appearanceRows.add(dimRow);
            requireSwitch(dimRow, amoledRow);
        }
        if (MaterialSwitches.isPatched()) {
            appearanceRows
                .add(patchSwitchRow(PatchesIcons.TOGGLE_ON, AppliedPatches.name(AppliedPatches.MATERIAL_SWITCHES),
                        AppliedPatches.description(AppliedPatches.MATERIAL_SWITCHES), MaterialSwitches.isEnabled(),
                        setting(MaterialSwitches.KEY, RestartPolicy.REQUIRED, MaterialSwitches::isEnabled),
                        MaterialSwitches::setEnabled));
        }
        addLoadingIndicatorRows(this, appearanceRows);
        addLauncherIconRows(this, appearanceRows);
        return appearanceRows;
    }

    public void requireSwitch(View row, View switchRow) {
        this.requiredSwitches.put(row, switchRow);
    }

    @Override
    public Set<String> appliedPatchNames() {
        return AppliedPatches.appliedNames();
    }

    public static void addUpgradePromotionRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addNavigationRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addAccentColorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addLoadingIndicatorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addLauncherIconRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static boolean restoreLauncherIcon(Context context) {
        return true;
    }

    @Override
    public View layoutSwitchRow(String iconName, String title, String summary, final String key, RestartPolicy policy) {
        return switchRow(iconName, title, summary, PatchSettings.isEnabled(key, false),
                setting(key, policy, () -> PatchSettings.isEnabled(key, false)),
                (checked) -> PatchSettings.setEnabled(key, checked));
    }

    @Override
    public View switchRow(String iconName, String title, String summary, boolean checked, RestartSetting change,
            final CheckedChangeListener onChange) {
        final LinearLayout scratch = rows().card();
        rows().switchRow(scratch, iconName, title, summary, checked, change, onChange::onCheckedChanged);
        return detach(scratch);
    }

    @Override
    public View patchSwitchRow(String iconName, String patchName, String summary, boolean checked,
            RestartSetting change, CheckedChangeListener onChange) {
        final LinearLayout scratch = rows().card();
        rows().patchSwitchRow(scratch, iconName, patchName, summary, checked, change, onChange::onCheckedChanged);
        return detach(scratch);
    }

    @Override
    public void reportPatchState(String patchName, boolean active) {
        rows().patchStates().report(patchName, active);
    }

    public int textNormColor() {
        return this.textNormColor;
    }

    public int textWeakColor() {
        return this.textWeakColor;
    }

    public boolean isDarkTheme() {
        return PatchesTheme.isDark(this.cardBackgroundColor);
    }

    @Override
    public View choiceRow(String iconName, String title, String value, RestartSetting change, ChoiceAction action) {
        return choiceRow(iconName, title, value, null, change, action);
    }

    public View choiceRow(String iconName, String title, String value, Integer swatchColor, RestartSetting change,
            ChoiceAction action) {
        final LinearLayout scratch = rows().card();
        rows().choiceRow(scratch, iconName, title, null, value, change, action);
        final LinearLayout row = (LinearLayout) detach(scratch);
        if (swatchColor != null) {
            final LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(dp(SWATCH_SIZE_DP),
                    dp(SWATCH_SIZE_DP));
            swatchParams.setMarginStart(dp(SWATCH_START_MARGIN_DP));
            final View swatchView = new View(this);
            swatchView.setBackground(PatchesTheme.createCircle(swatchColor));
            row.addView(swatchView, swatchParams);
        }
        return row;
    }

    @Override
    public Activity activity() {
        return this;
    }

    @Override
    public View pageRow(String key, String iconName, String title, String summary, Runnable open) {
        final LinearLayout scratch = rows().card();
        rows().pageRow(scratch, key, iconName, title, summary, open);
        return detach(scratch);
    }

    public int dp(int value) {
        return PatchesTheme.dpToPx(this, value);
    }

    private static View detach(LinearLayout scratch) {
        final View row = scratch.getChildAt(0);
        scratch.removeView(row);
        return row;
    }

    @Override
    public void addSection(LinearLayout column, String title, List<View> sectionRows) {
        if (sectionRows.isEmpty()) {
            return;
        }

        column.addView(rows().sectionHeader(title));
        final LinearLayout card = rows().card();
        addRows(card, sectionRows);
        column.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addRows(LinearLayout card, List<View> sectionRows) {
        for (View row : sectionRows) {
            rows().addRow(card, row);
        }
    }

    private void confirmSettingsReset() {
        confirmReset(() -> {
            final boolean saved = resetToDefaults();
            recreateContent();
            if (!saved) {
                Toast.makeText(this, RESET_FAILED, Toast.LENGTH_SHORT).show();
                return;
            }
            confirmRestartIfPending();
        });
    }

}
