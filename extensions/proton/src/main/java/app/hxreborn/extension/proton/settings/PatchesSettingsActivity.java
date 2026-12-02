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
package app.hxreborn.extension.proton.settings;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase implements SettingsScreen {

    public static final int CARD_PADDING_DP = 16;

    public static final int ROW_TITLE_SP = 16;

    public static final int ROW_SUMMARY_SP = 14;

    public static final float DISABLED_ROW_ALPHA = 0.5f;

    private static final int SCREEN_INSET_DP = 16;

    private static final int SCREEN_TOP_PADDING_DP = 0;

    private static final int SCREEN_BOTTOM_PADDING_DP = 24;

    private static final int ABOUT_CARD_TOP_MARGIN_DP = 24;

    private static final int SWATCH_SIZE_DP = 26;

    private static final int SWATCH_START_MARGIN_DP = 16;

    private static final int BLACK_CARD_CHANNEL_SUM = 48;

    private static final int RAISED_DARK_SURFACE = 0xFF1C1C1E;

    private static final String RESET_FAILED = "Couldn't reset. Try again.";

    private static final String ABOUT_TITLE = "About";

    private static final String APPLIED_PATCHES_TITLE = "Applied patches";

    private int screenBackgroundColor;

    private int cardBackgroundColor;

    private int textNormColor;

    private int textWeakColor;

    private final Map<String, RestartSetting> switchSettings = new HashMap<>();

    private final Map<String, Boolean> reportedStates = new HashMap<>();

    private ScrollView content;

    private LinearLayout smallTopAppBar;

    private LargeTopAppBar largeTopAppBar;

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
        final int secondaryColor = PatchesTheme.backgroundSecondary(this);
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
        return new PatchesSettingsPanel(this).createContent();
    }

    @Override
    protected boolean resetToDefaults() {
        return preferencesForRestart().edit().clear().commit();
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
        return appName + " must restart to apply the change.";
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateContent();
    }

    ScrollView prepareScreen(LinearLayout screen) {
        screen.setBackgroundColor(this.screenBackgroundColor);
        screen.setPadding(0, systemBarHeight("status_bar_height", 24), 0, systemBarHeight("navigation_bar_height", 0));
        this.smallTopAppBar = style().appBar(PatchesMenu.SETTINGS_ROW_TITLE, this::finish);
        screen.addView(this.smallTopAppBar);
        this.content = new ScrollView(this);
        style().fadeScrollEdges(this.content);
        return this.content;
    }

    @Override
    public void recreateContent() {
        if (this.content == null) {
            return;
        }

        this.content.removeAllViews();
        this.switchSettings.clear();
        this.reportedStates.clear();
        final LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(SCREEN_INSET_DP), dp(SCREEN_TOP_PADDING_DP), dp(SCREEN_INSET_DP),
                dp(SCREEN_BOTTOM_PADDING_DP));

        final AppSettings appSettings = AppSettingsBinding.current();
        final List<View> accountRows = new ArrayList<>();
        appSettings.accountRows(this, accountRows);
        addSection(column, "Accounts", accountRows);

        final List<View> generalRows = new ArrayList<>();
        appSettings.generalRows(this, generalRows);
        addUpgradePromotionRows(this, generalRows);
        addSection(column, "General", generalRows);

        final List<View> layoutRows = new ArrayList<>();
        addNavigationRows(this, layoutRows);
        appSettings.layoutRows(this, layoutRows);
        addSection(column, "Layout", layoutRows);

        final List<View> appearanceRows = new ArrayList<>();
        addAccentColorRows(this, appearanceRows);
        if (AmoledTheme.isPatched()) {
            appearanceRows.add(patchSwitchRow(PatchesIcons.DARK_MODE, AppliedPatches.amoledDarkThemeName(),
                    AppliedPatches.amoledDarkThemeDescription(), AmoledTheme.isEnabled(),
                    setting(AmoledTheme.KEY, RestartPolicy.REQUIRED, AmoledTheme::isEnabled), (enabled) -> {
                        AmoledTheme.setEnabled(enabled);
                        recreateContent();
                    }));
            if (AmoledTheme.isEnabled()) {
                appearanceRows.add(switchRow(PatchesIcons.BRIGHTNESS_MEDIUM, "Dim raised surfaces",
                        "Dims bars, cards, buttons and sheets.", AmoledTheme.isDimRaisedSurfacesEnabled(),
                        setting(AmoledTheme.DIM_RAISED_SURFACES_KEY, RestartPolicy.REQUIRED,
                                () -> PatchSettings.isEnabled(AmoledTheme.DIM_RAISED_SURFACES_KEY, false)),
                        (enabled) -> AmoledTheme.setDimRaisedSurfacesEnabled(enabled)));
            }
        }
        if (MaterialSwitches.isPatched()) {
            appearanceRows.add(patchSwitchRow(PatchesIcons.TOGGLE_ON, AppliedPatches.materialSwitchesName(),
                    AppliedPatches.materialSwitchesDescription(), MaterialSwitches.isEnabled(),
                    setting(MaterialSwitches.KEY, RestartPolicy.REQUIRED, MaterialSwitches::isEnabled),
                    (enabled) -> MaterialSwitches.setEnabled(enabled)));
        }
        addLoadingIndicatorRows(this, appearanceRows);
        addSection(column, "Appearance", appearanceRows);

        column.addView(rows().resetButton(this::confirmSettingsReset));

        final List<View> aboutRows = new ArrayList<>();
        addAboutRows(this, aboutRows);
        if (aboutRows.isEmpty()) {
            addAbout(column);
            addAppliedPatches(column);
        } else {
            addCard(column, aboutRows, this.dp(ABOUT_CARD_TOP_MARGIN_DP));
        }

        this.content.addView((this.largeTopAppBar != null) ? this.largeTopAppBar.wrapWithLargeTitle(column) : column,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public void switchToLargeTopAppBar() {
        if (this.largeTopAppBar != null) {
            return;
        }
        this.largeTopAppBar = style().largeTopAppBar(PatchesMenu.SETTINGS_ROW_TITLE, this::finish, null);
        ViewGroup screen = (ViewGroup) this.smallTopAppBar.getParent();
        screen.removeView(this.smallTopAppBar);
        screen.addView(this.largeTopAppBar.pinnedRow(), 0);
        this.largeTopAppBar.collapseOnScroll(this.content);
    }

    public static void addUpgradePromotionRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addNavigationRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addAccentColorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addLoadingIndicatorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addAboutRows(PatchesSettingsActivity activity, List<View> rows) {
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
        return switchRow(iconName, title, summary, checked, change, onChange, true);
    }

    @Override
    public View patchSwitchRow(String iconName, String patchName, String summary, boolean checked,
            RestartSetting change, CheckedChangeListener onChange) {
        if (change != null) {
            this.switchSettings.put(patchName, change);
        }
        return switchRow(iconName, patchName, summary, checked, change, onChange, true);
    }

    private View switchRow(String iconName, String title, String summary, boolean checked, RestartSetting change,
            final CheckedChangeListener onChange, boolean enabled) {
        final LinearLayout scratch = rows().card();
        final LinearLayout row = rows().switchRow(scratch, iconName, title, summary, checked, change,
                onChange::onCheckedChanged);
        detach(scratch);
        if (!enabled) {
            row.setAlpha(DISABLED_ROW_ALPHA);
            disable(row);
        }
        return row;
    }

    @Override
    public void reportPatchState(String patchName, boolean active) {
        if (patchName != null) {
            this.reportedStates.put(patchName, active);
        }
    }

    public Boolean patchState(String patchName) {
        RestartSetting setting = this.switchSettings.get(patchName);
        Object value = (setting != null) ? setting.current() : null;
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return this.reportedStates.get(patchName);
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

    public View pageRow(String iconName, String title, String summary, Runnable open) {
        final LinearLayout scratch = rows().card();
        rows().pageRow(scratch, iconName, title, summary, open);
        return detach(scratch);
    }

    public app.hxreborn.extension.shared.patchesmenu.SettingsStyle menuStyle() {
        return style();
    }

    public app.hxreborn.extension.shared.patchesmenu.SettingsRows menuRows() {
        return rows();
    }

    public int dp(int value) {
        return PatchesTheme.dpToPx(this, value);
    }

    private static void disable(View view) {
        view.setEnabled(false);
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                disable(group.getChildAt(index));
            }
        }
    }

    private static View detach(LinearLayout scratch) {
        final View row = scratch.getChildAt(0);
        scratch.removeView(row);
        return row;
    }

    private void addSection(LinearLayout column, String title, List<View> sectionRows) {
        if (sectionRows.isEmpty()) {
            return;
        }

        column.addView(rows().sectionHeader(title));
        addCard(column, sectionRows);
    }

    private void addCard(LinearLayout column, List<View> cardRows) {
        addCard(column, cardRows, 0);
    }

    private void addCard(LinearLayout column, List<View> cardRows, int topMargin) {
        final LinearLayout group = rows().card();
        for (View row : cardRows) {
            rows().addRow(group, row);
        }
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        column.addView(group, params);
    }

    private void addAbout(LinearLayout column) {
        column.addView(rows().sectionHeader(ABOUT_TITLE));
        final LinearLayout group = rows().card();
        rows().versionRows(group, PatchesIcons.INFO, PatchesIcons.EXTENSION, PatchesMenu.bundleVersion());
        column.addView(group);
    }

    private void addAppliedPatches(LinearLayout column) {
        final Map<String, String> applied = AppliedPatches.iconsByName();
        if (applied.isEmpty()) {
            return;
        }

        column.addView(rows().sectionHeader(APPLIED_PATCHES_TITLE));
        final LinearLayout group = rows().card();
        for (Map.Entry<String, String> patch : applied.entrySet()) {
            rows().patchRow(group, patch.getValue(), patch.getKey(), null);
        }
        column.addView(group);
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

    @SuppressLint("DiscouragedApi")
    private int systemBarHeight(String name, int fallbackDp) {
        final int identifier = getResources().getIdentifier(name, "dimen", "android");
        return (identifier > 0) ? getResources().getDimensionPixelSize(identifier) : dp(fallbackDp);
    }

}
