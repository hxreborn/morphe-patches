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
package app.hxreborn.extension.keepa.wishlist;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.settings.SettingsStyle;
import app.hxreborn.extension.keepa.theme.KeepaScreen;
import app.hxreborn.extension.keepa.theme.KeepaViews;
import app.hxreborn.extension.keepa.theme.StartupTheme;
import app.hxreborn.extension.shared.patchesmenu.MaterialSwitch;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

@SuppressWarnings("unused")
public final class WishlistActivity extends Activity implements SyncListener {

    private static final int[] DROP_PERCENTS = { 5, 10, 15, 20, 25, 30, 40, 50 };

    private static final long SYNC_CHECK_INTERVAL_MS = 500;

    private final Runnable renderAfterSync = this::renderAfterSync;

    private KeepaViews views;

    private WishlistStore store;

    private SyncText syncText;

    private ScrollView scroll;

    private Button syncButton;

    private TextView syncSummary;

    private TextView dropPercentText;

    private WishlistSync sync;

    private WishlistLinkDialog linkDialog;

    private boolean inBackground;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int theme = appTheme();
        if (theme != 0) {
            setTheme(StartupTheme.select(this, theme));
        }
        super.onCreate(savedInstanceState);
        if (!WishlistBridge.isConnected()) {
            setResult(RESULT_OK);
            finish();
            return;
        }
        this.views = new KeepaViews(this);
        this.store = new WishlistStore(this);
        this.syncText = new SyncText(this);
        this.scroll = new ScrollView(this);
        this.syncButton = this.views.button("", this.views.accent, (ignored) -> onSyncButton());
        View header = this.views.header(text("hx_keepa_menu_wishlist", "Amazon wishlist"), text("hx_menu_back", "Back"),
                this::finish);
        setContentView(new KeepaScreen(this.views, header, this.scroll, this.syncButton).createContent());
        this.sync = (WishlistSync) getLastNonConfigurationInstance();
        if (this.sync != null) {
            this.sync.setListener(this);
            render();
        }
    }

    @Override
    public Object onRetainNonConfigurationInstance() {
        return this.sync;
    }

    @Override
    protected void onStart() {
        super.onStart();
        this.inBackground = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.sync == null) {
            render();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        this.scroll.removeCallbacks(this.renderAfterSync);
        this.inBackground = true;
        suspendKeepaInBackground();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (this.sync != null && !isChangingConfigurations()) {
            this.sync.stop();
        }
        if (this.linkDialog != null) {
            this.linkDialog.dismiss();
        }
    }

    @Override
    public void onReading(int products) {
        this.syncSummary.setText(this.syncText.reading(products));
    }

    @Override
    public void onAdding(int added, int total) {
        this.syncSummary.setText(this.syncText.adding(added, total));
    }

    @Override
    public void onFinished(SyncResult result) {
        this.sync = null;
        suspendKeepaInBackground();
        if (!isDestroyed()) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            render();
        }
    }

    private void suspendKeepaInBackground() {
        if (this.inBackground && !isFinishing() && !isChangingConfigurations()) {
            WishlistBridge.suspendKeepa(WishlistBridge::send);
        }
    }

    private void onSyncButton() {
        Wishlist list = this.store.list();
        if (this.sync != null) {
            this.syncButton.setEnabled(false);
            this.sync.stop();
        } else if (list == null) {
            chooseList(null);
        } else if (WishlistSync.isRunning()) {
            String message = WishlistSync.isStopping()
                    ? text("hx_keepa_wishlist_still_stopping", "The last sync is still stopping") : syncRunningText();
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
            this.sync = new WishlistSync(list, SyncOptions.read(this), new WishlistReader(getApplicationContext()),
                    WishlistBridge::send, this.store, this);
            render();
            this.sync.start();
        }
    }

    private void render() {
        Wishlist list = this.store.list();
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.views.dp(KeepaViews.GUTTER_DP), 0, this.views.dp(KeepaViews.GUTTER_DP),
                this.views.dp(KeepaViews.CARD_GAP_DP));
        column.addView(this.views.sectionHeader(text("hx_keepa_wishlist_list", "List")));
        column.addView(listCard(list));
        column.addView(this.views.sectionHeader(text("hx_keepa_menu_products", "Products")));
        column.addView(optionsCard());
        this.scroll.removeAllViews();
        this.scroll.addView(column,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.syncButton.setEnabled(true);
        this.syncButton.setText(syncButtonLabel(list));
        this.scroll.removeCallbacks(this.renderAfterSync);
        if (this.sync == null && WishlistSync.isSyncing()) {
            this.scroll.postDelayed(this.renderAfterSync, SYNC_CHECK_INTERVAL_MS);
        }
    }

    private void renderAfterSync() {
        if (WishlistSync.isRunning()) {
            this.scroll.postDelayed(this.renderAfterSync, SYNC_CHECK_INTERVAL_MS);
        } else {
            render();
        }
    }

    private String syncButtonLabel(Wishlist list) {
        if (this.sync != null) {
            return text("hx_keepa_wishlist_stop", "Stop");
        }
        return (list != null) ? text("hx_keepa_wishlist_sync_now", "Sync now")
                : text("hx_keepa_wishlist_choose_list", "Choose list");
    }

    private View listCard(Wishlist list) {
        LinearLayout card = this.views.card();
        boolean syncing = this.sync != null || WishlistSync.isSyncing();
        if (list == null) {
            card.addView(
                    this.views
                        .row(text("hx_keepa_wishlist_no_list", "No list chosen"),
                                this.views.secondaryLine(text("hx_keepa_wishlist_how_to_choose",
                                        "Open your list in Browse and tap the sync icon. "
                                                + "Sign in to Amazon there if the list is private")),
                                null, null, null));
        } else {
            card.addView(this.views.row(list.name, this.views.secondaryLine(this.syncText.products(list)),
                    trailingText(text("hx_keepa_wishlist_change", "Change"), this.views.accent),
                    this.views.topRoundedRipple(), () -> chooseList(list)));
            if (syncing) {
                this.syncSummary = this.views
                    .secondaryLine((this.sync != null) ? this.syncText.reading(0) : syncRunningText());
                card.addView(this.views.divider());
                card.addView(this.views.row(text("hx_keepa_wishlist_syncing", "Syncing"), this.syncSummary, null, null,
                        null));
            } else {
                SyncResult last = this.store.lastSync();
                if (last != null) {
                    card.addView(this.views.divider());
                    card.addView(lastSyncRow(list, last));
                }
            }
            card.addView(this.views.divider());
            card.addView(weeklyRow(syncing ? this.views.bottomRoundedRipple() : this.views.rectangularRipple()));
        }
        if (!syncing) {
            card.addView(this.views.divider());
            card.addView(linkRow());
        }
        return card;
    }

    private View weeklyRow(Drawable ripple) {
        String title = text("hx_keepa_wishlist_weekly", "Sync every week");
        MaterialSwitch weekly = materialSwitch(title, SyncOptions.syncsWeekly(this),
                (enabled) -> SyncOptions.saveSyncWeekly(this, enabled));
        return this.views.row(title, this.views.secondaryLine(
                text("hx_keepa_wishlist_weekly_description", "When Keepa opens and the last sync is over a week old")),
                weekly, ripple, weekly::toggle);
    }

    private View linkRow() {
        return this.views.row(text("hx_keepa_wishlist_link", "Use a list link"),
                this.views
                    .secondaryLine(text("hx_keepa_wishlist_link_description", "Public lists need no Amazon sign-in")),
                trailingText(text("hx_keepa_wishlist_link_paste", "Paste"), this.views.accent),
                this.views.bottomRoundedRipple(), this::showLinkDialog);
    }

    private void showLinkDialog() {
        this.linkDialog = new WishlistLinkDialog(this, this.views, this.store, new WishlistReader(this), this::render);
        this.linkDialog.show();
    }

    private View lastSyncRow(Wishlist list, SyncResult last) {
        String title = text("hx_keepa_wishlist_last_sync", "Last sync");
        TextView summary = this.views.secondaryLine(this.syncText.result(last));
        if (last.status != SyncStatus.DONE && last.status != SyncStatus.STOPPED) {
            summary.setTextColor(this.views.danger);
        }
        if (last.status.opensAmazon()) {
            return this.views.row(title, summary,
                    trailingText(text("hx_keepa_wishlist_open", "Open"), this.views.accent),
                    this.views.rectangularRipple(), () -> openBrowse(list, list.path()));
        }
        return this.views.row(title, summary, trailingText(this.syncText.time(last.finishedAt), this.views.muted), null,
                null);
    }

    private View optionsCard() {
        SyncOptions options = SyncOptions.read(this);
        LinearLayout card = this.views.card();
        this.dropPercentText = trailingText(this.syncText.percent(options.dropPercent), this.views.accent);
        card.addView(this.views.row(text("hx_keepa_wishlist_price_drop", "Alert at price drop"),
                this.views
                    .secondaryLine(text("hx_keepa_wishlist_price_drop_description", "For products added from now on")),
                this.dropPercentText, this.views.topRoundedRipple(), this::chooseDropPercent));
        card.addView(this.views.divider());
        String removeTitle = text("hx_keepa_wishlist_remove_deleted", "Remove deleted products");
        MaterialSwitch remove = materialSwitch(removeTitle, options.removeDeleted, this::setRemoveDeleted);
        card.addView(this.views.row(removeTitle,
                this.views.secondaryLine(text("hx_keepa_wishlist_remove_deleted_description",
                        "Also bought ones. Only products added by this sync")),
                remove, this.views.bottomRoundedRipple(), remove::toggle));
        return card;
    }

    private MaterialSwitch materialSwitch(String title, boolean checked, SwitchChangeListener listener) {
        MaterialSwitch view = new MaterialSwitch(this, new SettingsStyle(this));
        view.setChecked(checked);
        view.setListener(listener);
        view.setContentDescription(title);
        return view;
    }

    private String syncRunningText() {
        return text("hx_keepa_wishlist_running", "A sync is running");
    }

    private void setRemoveDeleted(boolean enabled) {
        SyncOptions.saveRemoveDeleted(this, enabled);
        if (this.sync != null) {
            this.sync.setRemoveDeleted(enabled);
        }
    }

    private TextView trailingText(String content, int color) {
        return this.views.text(content, color, KeepaViews.BODY_SP);
    }

    private void chooseDropPercent() {
        int current = SyncOptions.read(this).dropPercent;
        CharSequence[] labels = new CharSequence[DROP_PERCENTS.length];
        int checked = -1;
        for (int index = 0; index < DROP_PERCENTS.length; index++) {
            labels[index] = this.syncText.percent(DROP_PERCENTS[index]);
            if (DROP_PERCENTS[index] == current) {
                checked = index;
            }
        }
        new AlertDialog.Builder(this).setTitle(text("hx_keepa_wishlist_price_drop", "Alert at price drop"))
            .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                dialog.dismiss();
                SyncOptions.saveDropPercent(this, DROP_PERCENTS[which]);
                this.dropPercentText.setText(labels[which]);
                if (this.sync != null) {
                    this.sync.setDropPercent(DROP_PERCENTS[which]);
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void chooseList(Wishlist current) {
        Toast
            .makeText(this, text("hx_keepa_wishlist_tap_sync_icon", "Open your list, then tap the sync icon"),
                    Toast.LENGTH_LONG)
            .show();
        openBrowse(current, Wishlist.LISTS_PATH);
    }

    private void openBrowse(Wishlist list, String path) {
        try {
            JSONObject arguments = new JSONObject().put("domain", (list != null) ? list.domain : 0).put("path", path);
            WishlistBridge.send("openBrowse", arguments, (reply) -> {
            });
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot encode the Browse address", ex);
        }
        setResult(RESULT_OK);
        finish();
    }

    private String text(String name, String english) {
        return MenuStrings.text(this, name, english);
    }

    private static int appTheme() {
        return 0;
    }

}
