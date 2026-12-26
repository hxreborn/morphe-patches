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

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public abstract class PatchesSettingsDialogBase implements PatchesMenuScreen {

    private final Activity activity;

    private final Dialog dialog;

    private final RestartReminder restartReminder = new RestartReminder(this::showRestartPrompt, this::restartMenu);

    private final MenuPages pages = new MenuPages();

    private final MenuContent content = new MenuContent(this, this.pages);

    private String restartMessage;

    private String restartLogTag;

    private Runnable restartAction;

    private LargeTopAppBar largeTopAppBar;

    private ScrollView screenScroll;

    protected PatchesSettingsDialogBase(Activity activity, Dialog dialog) {
        this.activity = activity;
        this.dialog = dialog;
        this.restartReminder.trackRunningValues(RunningValues.of(activity));
        if (dialog instanceof PatchesMenuDialog) {
            ((PatchesMenuDialog) dialog).attach(this.restartReminder, this::navigateBack);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PredictiveBack.attach(this.pages, dialog.getOnBackInvokedDispatcher());
        }
    }

    protected static Dialog createMenuDialog(Activity activity, int theme) {
        return new PatchesMenuDialog(activity, theme);
    }

    @Override
    public final Activity activity() {
        return this.activity;
    }

    @Override
    public Set<String> appliedPatchNames() {
        Set<String> names = rows().patchStates().names();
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

    @Override
    public final RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return this.restartReminder.setting(key, policy, value);
    }

    @Override
    public final void openPage(View page) {
        this.pages.open(this.dialog.findViewById(android.R.id.content), page);
    }

    @Override
    public final void closePage() {
        this.pages.close();
    }

    private boolean navigateBack() {
        return this.pages.close() || this.content.closeSearch();
    }

    private void closeSearchOrMenu() {
        if (!navigateBack()) {
            this.dialog.dismiss();
        }
    }

    @Override
    public final void confirm(MenuConfirmation confirmation) {
        showConfirmation(confirmation);
    }

    protected final void configureRestart(String message, String logTag, Runnable restart) {
        this.restartMessage = message;
        this.restartLogTag = logTag;
        this.restartAction = restart;
    }

    protected final void requestRestart() {
        this.restartReminder.requestRestart();
    }

    protected final void requestRestartIfPending() {
        if (this.restartReminder.requiresRestart()) {
            requestRestart();
        }
    }

    private void showRestartPrompt(RestartPrompt prompt) {
        if (this.activity.isFinishing() || this.activity.isDestroyed()) {
            prompt.dismissed();
            return;
        }
        String message = this.restartMessage;
        if (message == null) {
            message = this.activity.getApplicationInfo().loadLabel(this.activity.getPackageManager())
                    + " must restart to apply the change";
        }
        showConfirmation(MenuConfirmation.restart(this.activity, message, prompt));
    }

    protected void showConfirmation(MenuConfirmation confirmation) {
        AlertDialog dialog = new AlertDialog.Builder(this.activity).setTitle(confirmation.title)
            .setMessage(confirmation.message)
            .setNegativeButton(confirmation.cancelLabel, (shown, which) -> confirmation.cancel())
            .setPositiveButton(confirmation.confirmLabel, (shown, which) -> confirmation.confirm())
            .show();
        dialog.setOnDismissListener((shown) -> confirmation.dismissed());
        styleConfirmation(dialog);
    }

    private void restartMenu() {
        if (this.restartAction != null) {
            this.restartAction.run();
            return;
        }
        MenuRestart.restart(this.activity, null, this.restartLogTag);
    }

    protected final Dialog dialog() {
        return this.dialog;
    }

    protected abstract View createContent();

    protected final void confirmReset(Runnable reset) {
        confirmReset(reset, () -> refreshContent(this.screenScroll), this::requestRestartIfPending);
    }

    protected final void confirmReset(Runnable reset, Runnable refresh, Runnable afterReset) {
        showConfirmation(MenuConfirmation.reset(this.activity, () -> {
            reset.run();
            refresh.run();
            if (afterReset != null) {
                afterReset.run();
            }
        }));
    }

    protected final void confirmRestart(String message, String logTag, Runnable restart) {
        configureRestart(message, logTag, restart);
        requestRestart();
    }

    protected void showConfirmationDialog(String title, String message, String confirmLabel, String cancelLabel,
            Runnable onConfirm) {
        AlertDialog confirmation = new AlertDialog.Builder(this.activity).setTitle(title)
            .setMessage(message)
            .setNegativeButton(cancelLabel, null)
            .setPositiveButton(confirmLabel, (dialog, which) -> onConfirm.run())
            .show();
        styleConfirmation(confirmation);
    }

    protected void styleConfirmation(AlertDialog confirmation) {
        confirmation.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);
        confirmation.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
    }

    private View createScreen(View appBar, View content) {
        LinearLayout screen = MenuLayout.createColumn(this.activity);
        screen.addView(appBar);
        MenuLayout.addWeightedContent(screen, content);
        return screen;
    }

    protected final View createLargeTitleScreen(String title, ScrollView scroll) {
        this.largeTopAppBar = style().largeTopAppBar(title, this::closeSearchOrMenu, null);
        this.largeTopAppBar.collapseOnScroll(scroll);
        this.screenScroll = scroll;
        return createScreen(this.largeTopAppBar.pinnedRow(), scroll);
    }

    protected final void refreshContent(ViewGroup container) {
        this.content.rebuild(() -> {
            container.removeAllViews();
            View created = createContent();
            container
                .addView((this.largeTopAppBar != null) ? this.largeTopAppBar.wrapWithLargeTitle(created) : created);
        });
    }

    protected final View createSectionedContent(List<MenuSection> sections, Runnable reset) {
        return this.content.create(sections, reset, this.largeTopAppBar, this.screenScroll);
    }

}
