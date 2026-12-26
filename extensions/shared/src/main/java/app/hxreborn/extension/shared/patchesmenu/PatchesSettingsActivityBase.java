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
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public abstract class PatchesSettingsActivityBase extends Activity implements PatchesMenuScreen {

    private final RestartReminder restartReminder = new RestartReminder(this::showRestartPrompt, this::restartApp);

    private final MenuPages pages = new MenuPages();

    private final MenuContent content = new MenuContent(this, this.pages);

    private SettingsStyle style;

    private SettingsRows rows;

    private LargeTopAppBar appBar;

    private ScrollView screenScroll;

    private Bundle pagesToOpen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int theme = settingsTheme();
        if (theme != 0) {
            setTheme(theme);
        }
        super.onCreate(savedInstanceState);
        this.restartReminder.trackRunningValues(RunningValues.of(this));
        this.restartReminder.restore(savedInstanceState);
        initializeSettings();
        this.style = createStyle();
        this.rows = createRows(this.style);
        if (showScreenOnCreate()) {
            setContentView(createScreen());
        }
        if (styleSystemBarsOnCreate()) {
            styleSystemBars(getWindow());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::navigateBack);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PredictiveBack.attach(this.pages, getOnBackInvokedDispatcher());
        }
    }

    @Override
    public final RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return this.restartReminder.setting(key, policy, value);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (savedInstanceState != null) {
            this.content.restore(MenuPosition.restore(savedInstanceState), this.screenScroll);
            this.pagesToOpen = savedInstanceState;
        } else {
            this.pagesToOpen = getIntent().getExtras();
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        if (this.pagesToOpen != null) {
            PageRoutes.open(this.pagesToOpen, findViewById(android.R.id.content));
            this.pagesToOpen = null;
        }
    }

    @Override
    public final void openPage(View page) {
        this.pages.open(findViewById(android.R.id.content), page);
    }

    @Override
    public final void closePage() {
        this.pages.close();
    }

    @Override
    public final void confirm(MenuConfirmation confirmation) {
        showConfirmation(confirmation);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        this.content.position(this.screenScroll).save(state);
        PageRoutes.save(state, this.pages.openPages());
        this.restartReminder.save(state);
    }

    @Override
    public void finish() {
        if (this.restartReminder.bypassLeave()) {
            super.finish();
            return;
        }
        this.restartReminder.leave(() -> super.finish());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        navigateBack();
    }

    private void navigateBack() {
        if (this.pages.close() || this.content.closeSearch()) {
            return;
        }
        finish();
    }

    private void showRestartPrompt(RestartPrompt prompt) {
        if (this.isFinishing() || this.isDestroyed()) {
            prompt.dismissed();
            return;
        }
        showConfirmation(MenuConfirmation.restart(this, restartMessage(), prompt));
    }

    protected void showConfirmation(MenuConfirmation confirmation) {
        AlertDialog dialog = showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(confirmation.title)
            .setMessage(confirmation.message)
            .setPositiveButton(confirmation.confirmLabel, (shown, which) -> confirmation.confirm())
            .setNegativeButton(confirmation.cancelLabel, (shown, which) -> confirmation.cancel()));
        dialog.setOnDismissListener((shown) -> confirmation.dismissed());
    }

    protected void styleSystemBars(Window window) {
        this.style.styleSystemBars(window);
    }

    protected View createScreen() {
        LinearLayout screen = MenuLayout.createColumn(this);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(this::applySystemBarInsets);
        ScrollView scroll = new ScrollView(this);
        this.screenScroll = scroll;
        View content;
        if (usesLargeTopAppBar()) {
            content = addLargeTopAppBar(screen, scroll).wrapWithLargeTitle(createContent());
        } else {
            screen.addView(this.style.appBar(PatchesMenuText.MENU_TITLE, this::finish));
            content = createContent();
        }
        scroll.addView(content,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        MenuLayout.addWeightedContent(screen, scroll);
        return screen;
    }

    protected final View createSectionedContent(List<MenuSection> sections, Runnable reset) {
        return this.content.create(sections, reset, this.appBar, this.screenScroll);
    }

    protected final void rebuildContent(Runnable build) {
        this.content.rebuild(build);
    }

    protected final LargeTopAppBar addLargeTopAppBar(LinearLayout screen, ScrollView scroll) {
        this.screenScroll = scroll;
        this.appBar = this.style.largeTopAppBar(PatchesMenuText.MENU_TITLE, this::navigateBack, null);
        screen.addView(this.appBar.pinnedRow());
        this.appBar.collapseOnScroll(scroll);
        return this.appBar;
    }

    @SuppressWarnings("deprecation")
    protected WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        }
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

    @Override
    public Activity activity() {
        return this;
    }

    @Override
    public final SettingsStyle style() {
        return this.style;
    }

    @Override
    public final SettingsRows rows() {
        return this.rows;
    }

    @Override
    public Set<String> appliedPatchNames() {
        Set<String> names = this.rows.patchStates().names();
        for (String name : extraAppliedPatchNames()) {
            if (name != null) {
                names.add(name);
            }
        }
        return names;
    }

    protected Collection<String> extraAppliedPatchNames() {
        return Collections.emptyList();
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return true;
    }

    protected final List<View> aboutRows() {
        List<View> rows = new ArrayList<>();
        MenuAboutRows.add(this, rows);
        return rows;
    }

    protected final void refreshContent() {
        MenuPosition position = this.content.position(this.screenScroll);
        this.pages.clear();
        setContentView(createScreen());
        this.content.restore(position, this.screenScroll);
    }

    protected boolean styleSystemBarsOnCreate() {
        return true;
    }

    protected boolean showScreenOnCreate() {
        return true;
    }

    protected int settingsTheme() {
        return 0;
    }

    protected abstract View createContent();

    protected final String appVersion() {
        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            return (version != null) ? version : "";
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(logTag(), "Package info lookup failed for " + getPackageName(), ex);
            return "unknown";
        }
    }

    protected final void confirmReset() {
        confirmReset(() -> {
            boolean saved = resetToDefaults();
            if (refreshAfterReset()) {
                refreshContent();
            }
            if (!saved) {
                Toast
                    .makeText(this, MenuStrings.text(this, "hx_menu_reset_failed", "Couldn't reset. Try again"),
                            Toast.LENGTH_SHORT)
                    .show();
                return;
            }
            confirmRestartIfPending();
        });
    }

    protected final void confirmReset(Runnable resetAction) {
        showConfirmation(MenuConfirmation.reset(this,
                MenuConfirmation.withDeletions(resetDescription(), resetAlsoDeletes()), resetAction));
    }

    protected String resetDescription() {
        return MenuStrings.text(this, "hx_menu_reset_description", PatchesMenuText.RESET_DESCRIPTION);
    }

    protected String resetAlsoDeletes() {
        return null;
    }

    protected boolean refreshAfterReset() {
        return true;
    }

    public int dialogTheme() {
        return this.style.dialogTheme();
    }

    protected final void confirmRestart() {
        this.restartReminder.requestRestart();
    }

    protected final void confirmRestartIfPending() {
        if (this.restartReminder.requiresRestart()) {
            confirmRestart();
        }
    }

    protected void showConfirmationDialog(String title, String message, String confirmLabel, String cancelLabel,
            Runnable onConfirm) {
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(title)
            .setMessage(message)
            .setPositiveButton(confirmLabel, (dialog, which) -> onConfirm.run())
            .setNegativeButton(cancelLabel, null));
    }

    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.show();
        MaterialDialogStyle.apply(dialog, this.style);
        return dialog;
    }

    protected abstract void initializeSettings();

    protected abstract SettingsStyle createStyle();

    protected SettingsRows createRows(SettingsStyle style) {
        return new SettingsRows(this, style);
    }

    protected abstract boolean resetToDefaults();

    protected abstract String logTag();

    protected abstract String restartMessage();

    protected SharedPreferences preferencesForRestart() {
        return null;
    }

    protected final void restartWithSavedPreferences() {
        this.restartReminder.restart();
    }

    protected void restartApp() {
        MenuRestart.restart(this, preferencesForRestart(), logTag());
    }

}
