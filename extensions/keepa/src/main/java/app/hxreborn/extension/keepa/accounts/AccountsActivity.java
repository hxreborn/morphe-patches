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
package app.hxreborn.extension.keepa.accounts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.theme.KeepaScreen;
import app.hxreborn.extension.keepa.theme.KeepaViews;
import app.hxreborn.extension.keepa.theme.StartupTheme;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class AccountsActivity extends Activity {

    private static final int BADGE_SP = 12;

    private static final int BADGE_PAD_H_DP = 8;

    private static final int BADGE_PAD_V_DP = 4;

    private static final int PILL_RADIUS_DP = 100;

    private static final int BADGE_ALPHA = 0x33;

    private static final long MINUTE_MS = 60_000L;

    private static final String[] TAG_PLACEMENTS = { Accounts.TAG_BELOW, Accounts.TAG_FLAG, Accounts.TAG_OFF };

    private static final String[] TAG_PLACEMENT_LABELS = { "Below the image", "Beside the flag", "Hidden" };

    private KeepaViews views;

    private ScrollView scroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int theme = appTheme();
        if (theme != 0) {
            setTheme(StartupTheme.select(this, theme));
        }
        super.onCreate(savedInstanceState);
        this.views = new KeepaViews(this);
        this.scroll = new ScrollView(this);
        final View header = this.views.header("Accounts", MenuStrings.text(this, "hx_menu_back", "Back"), this::finish);
        setContentView(new KeepaScreen(this.views, header, this.scroll, addButton()).createContent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        final LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.views.dp(KeepaViews.GUTTER_DP), 0, this.views.dp(KeepaViews.GUTTER_DP), 0);

        final Accounts accounts;
        try {
            accounts = AccountStore.of(this).load();
        } catch (JSONException exception) {
            column.addView(paragraph("Stored accounts could not be read. Reset removes them from this device. "
                    + "Add each account again afterwards."));
            column.addView(this.views.button("Reset accounts", this.views.danger, (ignored) -> {
                AccountStore.of(this).reset();
                render();
            }));
            this.scroll.removeAllViews();
            this.scroll.addView(column);
            return;
        }
        if (accounts.all().isEmpty()) {
            column.addView(
                    paragraph("No accounts. Each account tracks up to " + Account.FREE_TRACKING_LIMIT + " products."));
        } else {
            column.addView(this.views.sectionHeader(MenuStrings.text(this, "hx_keepa_menu_tracking", "Tracking")));
            column.addView(summaryCard(accounts));
            column
                .addView(this.views.sectionHeader(MenuStrings.text(this, "hx_keepa_accounts_saved", "Saved accounts")));
            for (Account account : primaryFirst(accounts)) {
                column.addView(accountCard(account, account.id.equals(accounts.primaryId())), accountCardParams());
            }
        }
        this.scroll.removeAllViews();
        this.scroll.addView(column,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private List<Account> primaryFirst(Accounts accounts) {
        final List<Account> ordered = new ArrayList<>();
        for (Account account : accounts.all()) {
            if (account.id.equals(accounts.primaryId())) {
                ordered.add(0, account);
            } else {
                ordered.add(account);
            }
        }
        return ordered;
    }

    private View paragraph(String content) {
        final TextView message = this.views.text(content, this.views.muted, KeepaViews.BODY_SP);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_GAP_DP),
                this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_GAP_DP));
        message.setLayoutParams(params);
        return message;
    }

    private View summaryCard(Accounts accounts) {
        final LinearLayout card = this.views.card();

        final LinearLayout totals = MenuLayout.createColumn(this);
        totals.setPadding(this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_PAD_DP),
                this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_PAD_DP));
        final TextView title = this.views.title(accounts.summary());
        totals.addView(title);
        totals.addView(this.views.progress(accounts.trackedTotal(), accounts.limitTotal()));
        totals.addView(this.views.secondaryLine((accounts.all().size() != 1)
                ? "Primary: the account shown in Keepa settings. Each account keeps its own session."
                : "Add an account for " + Account.FREE_TRACKING_LIMIT + " more trackings."));
        card.addView(totals);

        if (accounts.all().size() > 1) {
            card.addView(this.views.divider());
            card.addView(settingRow("Account for new trackings", allocationSummary(accounts),
                    this.views.rectangularRipple(), () -> showAllocationPicker(accounts)));
            card.addView(this.views.divider());
            card.addView(settingRow("Account on each product", tagPlacementLabel(accounts.tagPlacement()),
                    this.views.bottomRoundedRipple(), () -> showTagPlacementPicker(accounts)));
        }
        return card;
    }

    private View settingRow(String title, String summary, Drawable background, Runnable action) {
        final View row = this.views.row(title, this.views.secondaryLine(summary), null, background, action);
        row.setContentDescription(title + ". " + summary);
        return row;
    }

    private String allocationSummary(Accounts accounts) {
        final Account pinned = accounts.find(accounts.allocationId());
        if (pinned == null) {
            return "Automatic: primary until full, then the next";
        }
        return pinned.username;
    }

    private String tagPlacementLabel(String placement) {
        return TAG_PLACEMENT_LABELS[Math.max(0, Arrays.asList(TAG_PLACEMENTS).indexOf(placement))];
    }

    private void showAllocationPicker(Accounts accounts) {
        final List<String> labels = new ArrayList<>();
        final List<String> ids = new ArrayList<>();
        labels.add("Automatic");
        ids.add(Accounts.AUTOMATIC);
        for (Account account : accounts.all()) {
            labels.add(account.username);
            ids.add(account.id);
        }
        showChoice("Account for new trackings", labels, Math.max(0, ids.indexOf(accounts.allocationId())),
                (which) -> AccountBridge.update(this, (stored) -> stored.setAllocation(ids.get(which))));
    }

    private void showTagPlacementPicker(Accounts accounts) {
        final int checked = Math.max(0, Arrays.asList(TAG_PLACEMENTS).indexOf(accounts.tagPlacement()));
        showChoice("Account on each product", Arrays.asList(TAG_PLACEMENT_LABELS), checked,
                (which) -> AccountBridge.update(this, (stored) -> stored.setTagPlacement(TAG_PLACEMENTS[which])));
    }

    private void showChoice(String title, List<String> labels, int checked, ChoiceListener choice) {
        new AlertDialog.Builder(this).setTitle(title)
            .setSingleChoiceItems(labels.toArray(new CharSequence[0]), checked, (dialog, which) -> {
                dialog.dismiss();
                try {
                    choice.chosen(which);
                    render();
                } catch (JSONException exception) {
                    showSaveError();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private View accountCard(final Account account, boolean primary) {
        final LinearLayout card = this.views.card();
        card.setPadding(this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_PAD_DP),
                this.views.dp(KeepaViews.CARD_PAD_DP), this.views.dp(KeepaViews.CARD_PAD_DP));
        card.setBackground(this.views.roundedRipple(this.views.surface));
        card.setClickable(true);
        card.setFocusable(true);

        final LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView name = this.views.title(account.username);
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        headerRow.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (primary) {
            final LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeParams.setMarginStart(this.views.dp(KeepaViews.CARD_PAD_DP));
            headerRow.addView(primaryBadge(), badgeParams);
        }
        card.addView(headerRow);

        if (!account.email.isEmpty()) {
            card.addView(this.views.secondaryLine(account.email));
        }
        final String state = stateLine(account);
        final TextView stateView = this.views.secondaryLine(state);
        if (needsAttention(account)) {
            stateView.setTextColor(this.views.danger);
        }
        card.addView(stateView);

        card.setContentDescription(account.username + ((primary) ? ", primary" : "") + ". " + state);
        card.setOnClickListener((ignored) -> showActions(account, primary));
        return card;
    }

    private LinearLayout.LayoutParams accountCardParams() {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = this.views.dp(KeepaViews.CARD_GAP_DP);
        return params;
    }

    private View primaryBadge() {
        final TextView badge = new TextView(this);
        badge.setText("Primary");
        badge.setTextColor(this.views.accent);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, BADGE_SP);
        badge.setTypeface(this.views.medium);
        badge.setIncludeFontPadding(false);
        badge.setPadding(this.views.dp(BADGE_PAD_H_DP), this.views.dp(BADGE_PAD_V_DP), this.views.dp(BADGE_PAD_H_DP),
                this.views.dp(BADGE_PAD_V_DP));
        badge.setBackground(
                this.views.roundedFill(SettingsStyle.colorWithAlpha(this.views.accent, BADGE_ALPHA), PILL_RADIUS_DP));
        return badge;
    }

    private boolean needsAttention(Account account) {
        return account.state == AccountState.INVALID || (account.limit > 0 && account.tracked >= account.limit);
    }

    private String stateLine(Account account) {
        final long now = System.currentTimeMillis();
        if (account.state == AccountState.INVALID) {
            return "Signed out. Sign in again.";
        }
        if (account.isThrottled(now)) {
            final long minutes = Math.max(1, (account.throttledUntil - now + MINUTE_MS - 1) / MINUTE_MS);
            return "Rate limited, " + minutes + " min left";
        }
        if (account.limit > 0 && account.tracked >= account.limit) {
            return "Full, " + account.tracked + " / " + account.limit + " tracked";
        }
        return account.tracked + " / " + account.limitOrDefault() + " tracked";
    }

    private void showActions(final Account account, boolean primary) {
        final List<String> labels = new ArrayList<>();
        final List<Runnable> actions = new ArrayList<>();
        if (account.state == AccountState.INVALID) {
            labels.add("Sign in again");
            actions.add(() -> writePending("reauth", account.id));
        } else if (!primary) {
            labels.add("Set as primary");
            actions.add(() -> writePending("switch", account.id));
        }
        labels.add("Remove…");
        actions.add(() -> confirmRemove(account));
        new AlertDialog.Builder(this).setTitle(account.username)
            .setItems(labels.toArray(new CharSequence[0]), (dialog, which) -> actions.get(which).run())
            .show();
    }

    private void confirmRemove(final Account account) {
        final String products = (account.tracked != 1) ? account.tracked + " tracked products" : "1 tracked product";
        new AlertDialog.Builder(this).setTitle("Remove " + account.username + "?")
            .setMessage("keepa.com keeps its " + products + ". This device stops showing "
                    + ((account.tracked != 1) ? "them" : "it") + " and stops their push notifications.")
            .setPositiveButton("Remove", (dialog, which) -> writePending("remove", account.id))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private View addButton() {
        return this.views.button("Add account", this.views.accent, (ignored) -> {
            Toast.makeText(this, "Sign in to the account to add.", Toast.LENGTH_LONG).show();
            writePending("add", null);
        });
    }

    private void writePending(String operation, String id) {
        try {
            final JSONObject pending = new JSONObject().put("op", operation);
            if (id != null) {
                pending.put("id", id);
            }
            AccountBridge.requestOperation(this, pending);
            setResult(RESULT_OK);
            finish();
        } catch (JSONException exception) {
            showSaveError();
        }
    }

    private void showSaveError() {
        Toast.makeText(this, "Change not saved. Try again.", Toast.LENGTH_LONG).show();
    }

    static int appTheme() {
        return 0;
    }

}
