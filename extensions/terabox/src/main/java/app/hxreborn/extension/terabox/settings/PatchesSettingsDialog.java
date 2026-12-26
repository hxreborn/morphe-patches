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
package app.hxreborn.extension.terabox.settings;

import java.util.Arrays;
import java.util.Collection;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.navigation.NavigationTab;
import app.hxreborn.extension.terabox.navigation.StartPage;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int CONFIRMATION_MAX_WIDTH_DP = 360;

    private static final int CONFIRMATION_SIDE_MARGIN_DP = 24;

    private static final String START_PAGE_DESCRIPTION = "Chooses the tab shown at launch";

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    private TextView startPageValue;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        this(activity, style, new SettingsRows(activity, style));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style, SettingsRows rows) {
        super(activity, createMenuDialog(activity, 0));
        this.activity = activity;
        configureRestart("TeraBox must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.getContext().getTheme().setTo(activity.getTheme());
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View screen = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        refreshContent(this.scroll);
        this.dialog.setContentView(screen);
        Window window = this.dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            styleWindow(window);
        }
        this.dialog.show();
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        LinearLayout navigation = cards.card(SettingSection.NAVIGATION);
        addStartPageRow(navigation);
        addNavigationTabRows(navigation);
        for (PatchSetting patchSetting : PatchSetting.values()) {
            cards.addSwitch(patchSetting.section, patchSetting);
        }
        return createSectionedContent(cards.sections(), () -> confirmReset(PatchSettings::resetToDefaults));
    }

    private void addStartPageRow(LinearLayout card) {
        this.startPageValue = null;
        if (AppliedPatches.isApplied("startPage")) {
            this.startPageValue = this.rows.choiceRow(card, "hx_terabox_ic_start_page",
                    AppliedPatches.name("startPage"), START_PAGE_DESCRIPTION, shownStartPage().label,
                    setting(StartPage.KEY, RestartPolicy.REQUIRED, StartPage::saved), this::chooseStartPage);
        }
    }

    private void addNavigationTabRows(LinearLayout card) {
        if (!AppliedPatches.isApplied("hideNavigationButtons")) {
            return;
        }
        for (NavigationTab tab : NavigationTab.values()) {
            this.rows.switchRow(card, tab.icon, tab.title(), tab.description(), tab.isHidden(),
                    setting(tab.key(), RestartPolicy.REQUIRED, tab::isHidden), (hidden) -> setTabHidden(tab, hidden));
        }
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    private static StartPage shownStartPage() {
        return NavigationTab.HOME.isHidden() ? StartPage.FILES : StartPage.saved();
    }

    private void setTabHidden(NavigationTab tab, boolean hidden) {
        tab.setHidden(hidden);
        if (this.startPageValue != null) {
            this.startPageValue.setText(shownStartPage().label);
        }
    }

    private void chooseStartPage(RestartSetting setting) {
        StartPage current = shownStartPage();
        StartPage[] pages = NavigationTab.HOME.isHidden() ? new StartPage[] { StartPage.FILES } : StartPage.values();
        String[] labels = new String[pages.length];
        for (int index = 0; index < pages.length; index++) {
            labels[index] = pages[index].label;
        }
        AlertDialog chooser = new AlertDialog.Builder(this.activity).setTitle(AppliedPatches.name("startPage"))
            .setSingleChoiceItems(labels, Arrays.asList(pages).indexOf(current), (dialog, which) -> {
                dialog.dismiss();
                if (pages[which] != current) {
                    StartPage.save(pages[which]);
                    refreshContent(this.scroll);
                    setting.changed();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
        styleConfirmation(chooser);
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        super.styleConfirmation(confirmation);
        Window window = confirmation.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
            int available = this.activity.getResources().getDisplayMetrics().widthPixels
                    - 2 * this.style.dp(CONFIRMATION_SIDE_MARGIN_DP);
            window.setLayout(Math.min(this.style.dp(CONFIRMATION_MAX_WIDTH_DP), available),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            styleConfirmationText(window.getDecorView());
        }
        MaterialDialogStyle.tintChoices(confirmation, this.style);
    }

    private void styleConfirmationText(View view) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(this.style.primaryText);
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                styleConfirmationText(group.getChildAt(index));
            }
        }
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        int flags = this.activity.getWindow().getDecorView().getSystemUiVisibility();
        window.getDecorView().setSystemUiVisibility(flags);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
