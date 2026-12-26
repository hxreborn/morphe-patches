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
package app.hxreborn.extension.pepper.alerts;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.pepper.auth.AccountToken;
import app.hxreborn.extension.pepper.auth.SigningCredentials;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;

public final class LocalAlertsActivity extends Activity {

    static final String SAVED_KEYWORD_EXTRA = "app.hxreborn.extension.pepper.SAVED_KEYWORD";

    static final String LIST_FULL_EXTRA = "app.hxreborn.extension.pepper.LIST_FULL";

    private static final String LOG_TAG = "hxPepper";

    private static final List<Integer> PRESET_MIN_TEMPERATURES = Arrays.asList(0, 50, 100, 200);

    private static final int MAX_CUSTOM_TEMPERATURE = 9999;

    private static final int CHIP_GAP_DP = 8;

    private static final int LABEL_GAP_DP = 4;

    private static final String KEYWORD_STATE = "keyword";

    private static final String CUSTOM_TEXT_STATE = "custom_temperature_text";

    private static final String MIN_TEMPERATURE_STATE = "min_temperature";

    private static final String CUSTOM_CHOSEN_STATE = "custom_temperature_chosen";

    private static final String TITLE = "Local keyword alerts";

    private static final String NOTIFICATIONS_OFF = "Notifications are off, so matches cannot reach you.";

    private static final String TURN_ON = "Turn on";

    private static final String NEW_ALERT = "New alert";

    private static final String KEYWORD_HINT = "Keyword, for example lego";

    private static final String MIN_TEMPERATURE = "Minimum temperature";

    private static final String ANY = "Any";

    private static final String CUSTOM = "Custom";

    private static final String CUSTOM_HINT = "For example 1200";

    private static final String ADD_ALERT = "Add alert";

    private static final String EMPTY_KEYWORD = "Enter a keyword first";

    private static final String INVALID_TEMPERATURE = "Enter a temperature from 0 to " + MAX_CUSTOM_TEMPERATURE;

    private static final String DUPLICATE_SUFFIX = " is already in your alerts";

    private static final String UPDATE_FREQUENCY = "Update frequency";

    private static final String YOUR_ALERTS = "Your alerts";

    private static final String COUNT_SEPARATOR = " of ";

    private static final String EMPTY_STATE = "No alerts yet. Add one above.";

    private static final String ANY_TEMPERATURE = "Any temperature";

    private static final String FROM_TEMPERATURE_PREFIX = "From ";

    private static final String DEGREE = "°";

    private static final String PRICE_RANGE_PREFIX = "Price ";

    private static final String PRICE_RANGE_SEPARATOR = " to ";

    private static final String ACCOUNT = "Account";

    private static final String MOVE_TO_ACCOUNT = "Move to account";

    private static final String DELETE = "Delete";

    private static final String DELETE_TITLE = "Delete alert?";

    private static final String DELETE_MESSAGE_PREFIX = "This removes the alert for ";

    private static final String DELETE_MESSAGE_SUFFIX = ".";

    private static final String CANCEL = "Cancel";

    private static final String SAVED_PREFIX = "Saved: ";

    private static final String FULL_NOTICE = "The list is full. Delete an alert before adding another.";

    private static final String MOVED_SUFFIX = " is now in your Pepper account";

    private static final String MOVE_FAILED_PREFIX = "Couldn't move ";

    private static final String MOVE_FAILED_SUFFIX = " to your Pepper account";

    private static final String ACCOUNT_FOOTER = " Pepper sends the notifications for alerts marked Account.";

    private LocalAlertStore store;

    private AccountAlerts accountAlerts;

    private AlertsScreenStyle style;

    private UpdateFrequencySection updateFrequency;

    private LinearLayout notificationsBanner;

    private EditText keywordField;

    private EditText customTemperatureField;

    private RadioGroup temperatureChips;

    private int minTemperature;

    private boolean customTemperature;

    private TextView count;

    private LinearLayout rows;

    private TextView emptyState;

    private TextView footer;

    private boolean signedIn;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        this.store = new LocalAlertStore(this);
        this.accountAlerts = AccountAlerts.of(this);
        this.style = new AlertsScreenStyle(this);
        this.style.applyWindowColors(getWindow());
        this.updateFrequency = new UpdateFrequencySection(this, this.style, this.store, new Runnable() {
            @Override
            public void run() {
                showFooter();
            }
        });
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int side = this.style.contentSidePadding();
        content.setPadding(side, 0, side, this.style.dp(AlertsScreenStyle.SECTION_GAP_DP));
        String saved = getIntent().getStringExtra(SAVED_KEYWORD_EXTRA);
        if (saved != null) {
            content.addView(this.style.body(SAVED_PREFIX + saved), spaced(AlertsScreenStyle.CARD_GAP_DP));
        }
        if (getIntent().getBooleanExtra(LIST_FULL_EXTRA, false)) {
            content.addView(this.style.body(FULL_NOTICE), spaced(AlertsScreenStyle.CARD_GAP_DP));
        }
        this.notificationsBanner = notificationsBanner();
        content.addView(this.notificationsBanner, spaced(AlertsScreenStyle.CARD_GAP_DP));
        content.addView(newAlertCard(), spaced(AlertsScreenStyle.CARD_GAP_DP));
        if (state != null) {
            restoreNewAlert(state);
        }
        content.addView(sectionHeader(UPDATE_FREQUENCY), spaced(AlertsScreenStyle.SECTION_GAP_DP));
        content.addView(this.updateFrequency.createRow(), spaced(AlertsScreenStyle.CARD_GAP_DP));
        LinearLayout alertsHeader = sectionHeader(YOUR_ALERTS);
        this.count = this.style.detail("");
        alertsHeader.addView(this.count);
        content.addView(alertsHeader, spaced(AlertsScreenStyle.SECTION_GAP_DP));
        this.rows = new LinearLayout(this);
        this.rows.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.rows, spaced(0));
        this.emptyState = this.style.detail(EMPTY_STATE);
        this.emptyState.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(this.emptyState, spaced(AlertsScreenStyle.SECTION_GAP_DP));
        this.footer = this.style.detail("");
        content.addView(this.footer, spaced(AlertsScreenStyle.SECTION_GAP_DP));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(this.style.pageColor());
        ScrollView scroll = new ScrollView(this);
        LargeTopAppBar appBar = this.style.largeTopAppBar(TITLE, new Runnable() {
            @Override
            public void run() {
                finish();
            }
        });
        root.addView(appBar.pinnedRow());
        appBar.collapseOnScroll(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(content));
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
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString(KEYWORD_STATE, this.keywordField.getText().toString());
        state.putString(CUSTOM_TEXT_STATE, this.customTemperatureField.getText().toString());
        state.putInt(MIN_TEMPERATURE_STATE, this.minTemperature);
        state.putBoolean(CUSTOM_CHOSEN_STATE, this.customTemperature);
    }

    private void restoreNewAlert(Bundle state) {
        this.keywordField.setText(state.getString(KEYWORD_STATE));
        this.customTemperatureField.setText(state.getString(CUSTOM_TEXT_STATE));
        selectTemperature(state.getInt(MIN_TEMPERATURE_STATE), state.getBoolean(CUSTOM_CHOSEN_STATE));
        int chosen = this.customTemperature ? PRESET_MIN_TEMPERATURES.size()
                : PRESET_MIN_TEMPERATURES.indexOf(this.minTemperature);
        this.temperatureChips.check(this.temperatureChips.getChildAt(chosen).getId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.notificationsBanner.setVisibility(AlertNotifications.areEnabled(this) ? View.GONE : View.VISIBLE);
        this.updateFrequency.showSavedFrequency();
        showAlerts();
    }

    private LinearLayout notificationsBanner() {
        LinearLayout banner = this.style.banner();
        banner.addView(this.style.body(NOTIFICATIONS_OFF),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(this.style.filledButton(TURN_ON, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openNotificationSettings();
            }
        }), afterSibling(AlertsScreenStyle.CARD_GAP_DP));
        return banner;
    }

    private void openNotificationSettings() {
        Intent settings;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,
                    getPackageName());
        } else {
            settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", getPackageName(), null));
        }
        try {
            startActivity(settings);
        } catch (ActivityNotFoundException ex) {
            Log.w(LOG_TAG, "Notification settings could not be opened", ex);
        }
    }

    private LinearLayout newAlertCard() {
        LinearLayout card = this.style.sectionCard();
        card.addView(this.style.sectionTitle(NEW_ALERT));
        this.keywordField = this.style.outlinedField(KEYWORD_HINT, InputType.TYPE_CLASS_TEXT);
        this.keywordField.setOnEditorActionListener(addAlertOnImeDone());
        card.addView(this.keywordField, spaced(AlertsScreenStyle.FIELD_GAP_DP));
        card.addView(this.style.detail(MIN_TEMPERATURE), spaced(AlertsScreenStyle.SECTION_GAP_DP));
        this.temperatureChips = temperatureChips();
        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setFillViewport(true);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.addView(this.temperatureChips);
        card.addView(chipScroll, spaced(LABEL_GAP_DP));
        this.customTemperatureField = this.style.outlinedField(CUSTOM_HINT, InputType.TYPE_CLASS_NUMBER);
        this.customTemperatureField.setOnEditorActionListener(addAlertOnImeDone());
        this.customTemperatureField.setVisibility(View.GONE);
        card.addView(this.customTemperatureField, spaced(AlertsScreenStyle.FIELD_GAP_DP));
        card.addView(this.style.filledButton(ADD_ALERT, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addAlert();
            }
        }), spaced(AlertsScreenStyle.SECTION_GAP_DP));
        return card;
    }

    private TextView.OnEditorActionListener addAlertOnImeDone() {
        return new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView view, int actionId, KeyEvent event) {
                if (actionId != EditorInfo.IME_ACTION_DONE) {
                    return false;
                }
                addAlert();
                return true;
            }
        };
    }

    private RadioGroup temperatureChips() {
        RadioGroup chips = new RadioGroup(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setSaveFromParentEnabled(false);
        for (final int temperature : PRESET_MIN_TEMPERATURES) {
            RadioButton chip = this.style.filterChip((temperature == 0) ? ANY : temperature + DEGREE);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectTemperature(temperature, false);
                }
            });
            chips.addView(chip, chipParams(chips.getChildCount() > 0));
            if (temperature == 0) {
                chips.check(chip.getId());
            }
        }
        RadioButton custom = this.style.filterChip(CUSTOM);
        custom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectTemperature(0, true);
            }
        });
        chips.addView(custom, chipParams(true));
        return chips;
    }

    private void selectTemperature(int temperature, boolean custom) {
        this.minTemperature = temperature;
        this.customTemperature = custom;
        this.customTemperatureField.setVisibility(custom ? View.VISIBLE : View.GONE);
    }

    private RadioGroup.LayoutParams chipParams(boolean spaced) {
        RadioGroup.LayoutParams params = new RadioGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (spaced) {
            params.setMarginStart(this.style.dp(CHIP_GAP_DP));
        }
        return params;
    }

    private LinearLayout sectionHeader(String title) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(this.style.sectionTitle(title),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return header;
    }

    private void addAlert() {
        String keyword = this.keywordField.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (keyword.isEmpty()) {
            Toast.makeText(this, EMPTY_KEYWORD, Toast.LENGTH_SHORT).show();
            return;
        }
        Integer temperature = this.customTemperature
                ? WholeNumbers.parse(this.customTemperatureField.getText().toString(), 0, MAX_CUSTOM_TEMPERATURE)
                : Integer.valueOf(this.minTemperature);
        if (temperature == null) {
            Toast.makeText(this, INVALID_TEMPERATURE, Toast.LENGTH_SHORT).show();
            return;
        }
        if (this.store.hasKeyword(keyword)) {
            Toast.makeText(this, keyword + DUPLICATE_SUFFIX, Toast.LENGTH_SHORT).show();
            return;
        }
        LocalAlert saved = this.store
            .add(new LocalAlert(UUID.randomUUID().toString(), keyword, null, null, temperature));
        if (saved == null) {
            Toast.makeText(this, FULL_NOTICE, Toast.LENGTH_LONG).show();
            return;
        }
        AlertScheduler.ensureScheduled(this);
        AlertScheduler.requestImmediateRun(this);
        this.keywordField.setText("");
        showAlerts();
    }

    private void showAlerts() {
        this.rows.removeAllViews();
        this.signedIn = this.accountAlerts.isSignedIn();
        Set<String> accountKeywords = AccountAlerts.keywordsOf(this.accountAlerts.alerts());
        List<LocalAlert> alerts = this.store.alerts();
        for (LocalAlert alert : alerts) {
            boolean inAccount = accountKeywords.contains(alert.normalizedKeyword());
            this.rows.addView(row(alert, this.signedIn && inAccount, this.signedIn && !inAccount),
                    spaced(AlertsScreenStyle.CARD_GAP_DP));
        }
        this.count.setText(alerts.size() + COUNT_SEPARATOR + LocalAlertStore.MAX_ALERTS);
        this.emptyState.setVisibility(alerts.isEmpty() ? View.VISIBLE : View.GONE);
        showFooter();
    }

    private void showFooter() {
        this.footer.setText(this.updateFrequency.footer() + (this.signedIn ? ACCOUNT_FOOTER : ""));
    }

    private void moveToAccount(final LocalAlert alert, final View button) {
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
                        showMoveResult(alert, button, added);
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

    private void showMoveResult(LocalAlert alert, View button, boolean added) {
        if (added) {
            this.store.remove(alert.getId());
            AlertScheduler.ensureScheduled(getApplicationContext());
        }
        String result = added ? alert.getKeyword() + MOVED_SUFFIX
                : MOVE_FAILED_PREFIX + alert.getKeyword() + MOVE_FAILED_SUFFIX;
        Toast.makeText(getApplicationContext(), result, Toast.LENGTH_LONG).show();
        if (isDestroyed()) {
            return;
        }
        if (!added) {
            AlertsScreenStyle.setBusy(button, false);
            return;
        }
        showAlerts();
    }

    private View row(final LocalAlert alert, boolean inAccount, boolean canMove) {
        LinearLayout card = this.style.rowCard();
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.body(alert.getKeyword()));
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.HORIZONTAL);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.addView(this.style.detail(describeFilters(alert)));
        if (inAccount) {
            details.addView(this.style.accountChip(ACCOUNT), afterSibling(CHIP_GAP_DP));
        }
        labels.addView(details, spaced(LABEL_GAP_DP));
        if (canMove) {
            LinearLayout.LayoutParams moveParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            moveParams.topMargin = this.style.dp(AlertsScreenStyle.CARD_GAP_DP);
            labels.addView(this.style.outlinedButton(MOVE_TO_ACCOUNT, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveToAccount(alert, view);
                }
            }), moveParams);
        }
        card.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(this.style.deleteButton(DELETE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete(alert);
            }
        }));
        return card;
    }

    private void confirmDelete(final LocalAlert alert) {
        AlertDialog dialog = new AlertDialog.Builder(this, this.style.dialogTheme()).setTitle(DELETE_TITLE)
            .setMessage(DELETE_MESSAGE_PREFIX + alert.getKeyword() + DELETE_MESSAGE_SUFFIX)
            .setPositiveButton(DELETE, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    LocalAlertsActivity.this.store.remove(alert.getId());
                    AlertScheduler.ensureScheduled(LocalAlertsActivity.this);
                    showAlerts();
                }
            })
            .setNegativeButton(CANCEL, null)
            .show();
        this.style.applyDialogStyle(dialog);
    }

    private static String describeFilters(LocalAlert alert) {
        StringBuilder filters = new StringBuilder();
        if (alert.getMinTemperature() > 0) {
            filters.append(FROM_TEMPERATURE_PREFIX).append(alert.getMinTemperature()).append(DEGREE);
        } else {
            filters.append(ANY_TEMPERATURE);
        }
        if (alert.getMinPrice() != null || alert.getMaxPrice() != null) {
            filters.append(", ")
                .append(PRICE_RANGE_PREFIX)
                .append(priceText(alert.getMinPrice()))
                .append(PRICE_RANGE_SEPARATOR)
                .append(priceText(alert.getMaxPrice()));
        }
        return filters.toString();
    }

    private static String priceText(Integer price) {
        return (price != null) ? price.toString() : "";
    }

    private LinearLayout.LayoutParams afterSibling(int marginStartDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(this.style.dp(marginStartDp));
        return params;
    }

    private LinearLayout.LayoutParams spaced(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

}
