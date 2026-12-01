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
package app.hxreborn.extension.pepper.alerts;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.pepper.auth.AccountToken;
import app.hxreborn.extension.pepper.auth.SigningCredentials;

public final class LocalAlertsActivity extends Activity {

    static final String SAVED_KEYWORD_EXTRA = "app.hxreborn.extension.pepper.SAVED_KEYWORD";

    static final String LIST_FULL_EXTRA = "app.hxreborn.extension.pepper.LIST_FULL";

    private static final String LOG_TAG = "hxPepper";

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private static final String TITLE = "Local keyword alerts";

    private static final String NOTE_PREFIX = "Stored on this device. The app checks for new deals about every ";

    private static final String NOTE_SUFFIX = " minutes and notifies you about each match.";

    private static final String EMPTY_TITLE = "No local alerts";

    private static final String EMPTY_BODY = "Save an alert from a search while signed out, or copy the alerts of "
            + "your account.";

    private static final String DELETE = "Delete";

    private static final String ADD_TO_ACCOUNT = "Add to account";

    private static final String SAVED_PREFIX = "Saved: ";

    private static final String FULL_NOTICE = "The list is full. Delete an alert before adding another.";

    private static final String MIN_TEMPERATURE_PREFIX = "Minimum temperature ";

    private static final String DEGREE = "°";

    private static final String PRICE_RANGE_PREFIX = "Price ";

    private static final String PRICE_RANGE_SEPARATOR = " to ";

    private static final String COPY_ACCOUNT_ALERTS = "Copy account alerts";

    private static final String COPIED_PREFIX = "Account alerts copied: ";

    private static final String IN_ACCOUNT_NOTICE = "Also in your account, which sends its notifications";

    private static final String ADDED_SUFFIX = " is now in your account, which sends its notifications";

    private static final String ADD_FAILED_PREFIX = "Could not add to your account: ";

    private LocalAlertStore store;

    private AccountAlerts accountAlerts;

    private AlertsScreenStyle style;

    private List<LocalAlert> account = Collections.emptyList();

    private Button copyButton;

    private LinearLayout rows;

    private LinearLayout emptyState;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.store = new LocalAlertStore(this);
        this.accountAlerts = AccountAlerts.of(this);
        this.style = new AlertsScreenStyle(this);
        this.style.applyWindowColors(getWindow());
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int side = this.style.contentSidePadding();
        content.setPadding(side, 0, side, this.style.dp(AlertsScreenStyle.SECTION_GAP_DP));
        content.addView(this.style.detail(NOTE_PREFIX + AlertScheduler.PERIOD_MS / MILLIS_PER_MINUTE + NOTE_SUFFIX));
        String saved = getIntent().getStringExtra(SAVED_KEYWORD_EXTRA);
        if (saved != null) {
            content.addView(this.style.emphasis(SAVED_PREFIX + saved), spaced(AlertsScreenStyle.SECTION_GAP_DP));
        }
        if (getIntent().getBooleanExtra(LIST_FULL_EXTRA, false)) {
            content.addView(this.style.emphasis(FULL_NOTICE), spaced(AlertsScreenStyle.SECTION_GAP_DP));
        }
        this.copyButton = this.style.pillButton(COPY_ACCOUNT_ALERTS, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyAccountAlerts();
            }
        });
        LinearLayout.LayoutParams copyParams = spaced(AlertsScreenStyle.SECTION_GAP_DP);
        copyParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        content.addView(this.copyButton, copyParams);
        this.rows = new LinearLayout(this);
        this.rows.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.rows, spaced(AlertsScreenStyle.SECTION_GAP_DP - AlertsScreenStyle.CARD_GAP_DP));
        this.emptyState = emptyState();
        content.addView(this.emptyState, spaced(AlertsScreenStyle.SECTION_GAP_DP));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(this.style.pageColor());
        root.addView(this.style.toolbar(TITLE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        }));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(root);
        root.requestApplyInsets();
    }

    @Override
    protected void onResume() {
        super.onResume();
        showAlerts();
    }

    private LinearLayout emptyState() {
        LinearLayout empty = new LinearLayout(this);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.addView(this.style.emptyImage());
        TextView title = this.style.emphasis(EMPTY_TITLE);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.addView(title, spaced(AlertsScreenStyle.SECTION_GAP_DP));
        TextView body = this.style.detail(EMPTY_BODY);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        empty.addView(body, spaced(AlertsScreenStyle.CARD_GAP_DP));
        return empty;
    }

    private void showAlerts() {
        this.rows.removeAllViews();
        this.account = this.accountAlerts.alerts();
        Set<String> accountKeywords = AccountAlerts.keywordsOf(this.account);
        boolean signedIn = this.accountAlerts.isSignedIn();
        List<LocalAlert> alerts = this.store.alerts();
        for (LocalAlert alert : alerts) {
            boolean inAccount = accountKeywords.contains(alert.normalizedKeyword());
            this.rows.addView(row(alert, inAccount, signedIn && !inAccount), spaced(AlertsScreenStyle.CARD_GAP_DP));
        }
        this.copyButton.setVisibility(this.account.isEmpty() ? View.GONE : View.VISIBLE);
        this.emptyState.setVisibility(alerts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void copyAccountAlerts() {
        int copied = 0;
        for (LocalAlert alert : this.account) {
            LocalAlert saved = this.store.add(alert);
            if (saved == null) {
                Toast.makeText(this, FULL_NOTICE, Toast.LENGTH_LONG).show();
                break;
            }
            if (saved == alert) {
                copied++;
            }
        }
        AlertScheduler.ensureScheduled(this);
        Toast.makeText(this, COPIED_PREFIX + copied, Toast.LENGTH_SHORT).show();
        showAlerts();
    }

    private void addToAccount(final LocalAlert alert, final View button) {
        AlertsScreenStyle.setBusy(button, true);
        final SigningCredentials credentials = this.store.credentials();
        final String domain = getString(LocalAlerts.domainResourceId());
        new Thread(new Runnable() {
            @Override
            public void run() {
                final boolean added = addedToAccount(alert, credentials, domain);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showAddResult(alert, button, added);
                    }
                });
            }
        }, "hxAddAlert").start();
    }

    private boolean addedToAccount(LocalAlert alert, SigningCredentials credentials, String domain) {
        AccountToken token = this.accountAlerts.token();
        if (credentials == null || token == null) {
            return false;
        }
        try {
            return new AccountAlertRequest(this, credentials, token, domain).add(alert);
        } catch (IOException ex) {
            Log.w(LOG_TAG, "Keyword alert could not be added to the account", ex);
            return false;
        }
    }

    private void showAddResult(LocalAlert alert, View button, boolean added) {
        if (isDestroyed()) {
            return;
        }
        if (!added) {
            AlertsScreenStyle.setBusy(button, false);
            Toast.makeText(this, ADD_FAILED_PREFIX + alert.getKeyword(), Toast.LENGTH_LONG).show();
            return;
        }
        this.store.remove(alert.getId());
        AlertScheduler.ensureScheduled(this);
        Toast.makeText(this, alert.getKeyword() + ADDED_SUFFIX, Toast.LENGTH_LONG).show();
        showAlerts();
    }

    private View row(final LocalAlert alert, boolean inAccount, boolean canAdd) {
        LinearLayout card = this.style.card();
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.body(alert.getKeyword()));
        String filters = describeFilters(alert);
        if (!filters.isEmpty()) {
            labels.addView(this.style.detail(filters));
        }
        if (inAccount) {
            labels.addView(this.style.detail(IN_ACCOUNT_NOTICE));
        }
        card.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (canAdd) {
            card.addView(this.style.addButton(ADD_TO_ACCOUNT, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    addToAccount(alert, view);
                }
            }));
        }
        card.addView(this.style.deleteButton(DELETE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LocalAlertsActivity.this.store.remove(alert.getId());
                AlertScheduler.ensureScheduled(LocalAlertsActivity.this);
                showAlerts();
            }
        }));
        return card;
    }

    private String describeFilters(LocalAlert alert) {
        StringBuilder filters = new StringBuilder();
        if (alert.getMinTemperature() > 0) {
            filters.append(MIN_TEMPERATURE_PREFIX).append(alert.getMinTemperature()).append(DEGREE);
        }
        if (alert.getMinPrice() != null || alert.getMaxPrice() != null) {
            if (filters.length() > 0) {
                filters.append(", ");
            }
            filters.append(PRICE_RANGE_PREFIX)
                .append(priceText(alert.getMinPrice()))
                .append(PRICE_RANGE_SEPARATOR)
                .append(priceText(alert.getMaxPrice()));
        }
        return filters.toString();
    }

    private static String priceText(Integer price) {
        return (price != null) ? price.toString() : "";
    }

    private LinearLayout.LayoutParams spaced(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

}
