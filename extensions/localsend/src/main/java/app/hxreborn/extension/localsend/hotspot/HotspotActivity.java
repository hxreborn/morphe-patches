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
package app.hxreborn.extension.localsend.hotspot;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.localsend.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;

@SuppressWarnings("unused")
@TargetApi(Build.VERSION_CODES.O)
public final class HotspotActivity extends Activity implements HotspotListener {

    private static final int PERMISSION_REQUEST = 1;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int GAP_DP = 16;

    private static final int COLUMN_GAP_DP = 24;

    private static final int FREE_SPACE_DIVISOR = 3;

    private static final int QR_MAX_DP = 480;

    private static final float PORTRAIT_HEIGHT_SHARE = 0.36f;

    private static final int QR_MIN_DP = 200;

    private static final int LANDSCAPE_RESERVED_DP = 320;

    private static final int QR_QUIET_ZONE_MODULES = 4;

    private static final int QR_CARD_RADIUS_DP = 24;

    private static final int QR_CARD_PADDING_DP = 8;

    private static final int ART_SIZE_DP = 120;

    private static final int ART_ICON_DP = 56;

    private static final int DETAIL_PADDING_DP = 16;

    private static final int DETAIL_ROW_GAP_DP = 12;

    private static final int COPY_TARGET_DP = 48;

    private static final int COPY_ICON_DP = 24;

    private static final int BUTTON_HEIGHT_DP = 52;

    private static final int BUTTON_RADIUS_DP = 26;

    private static final float TONAL_AMOUNT = 0.2f;

    private static final float BUTTON_SP = 16;

    private static final float VALUE_SP = 17;

    private static final float LABEL_SP = 13;

    private SettingsStyle style;

    private HotspotStrings strings;

    private TextView body;

    private View art;

    private View codeCard;

    private ImageView code;

    private View details;

    private TextView network;

    private TextView password;

    private TextView note;

    private TextView toggle;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        this.style = new SettingsStyle(this);
        this.strings = new HotspotStrings(this);
        setTitle(this.strings.title());
        setContentView(createPage());
        this.style.styleSystemBars(getWindow());
    }

    @Override
    protected void onStart() {
        super.onStart();
        HotspotHost.attach(this);
        HotspotCredentials running = HotspotHost.running();
        if (running != null) {
            started(running);
        } else {
            stopped();
            this.toggle.setEnabled(!HotspotHost.pending());
        }
    }

    @Override
    protected void onStop() {
        HotspotHost.detach(this);
        super.onStop();
    }

    private View createPage() {
        LinearLayout column = MenuLayout.createColumn(this);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        this.art = createArt();
        this.codeCard = createCodeCard();
        LinearLayout textColumn = createTextColumn();
        if (isLandscape()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(createVisual(), new LinearLayout.LayoutParams(qrSidePx(), ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams textColumnParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textColumnParams.leftMargin = this.style.dp(COLUMN_GAP_DP);
            row.addView(textColumn, textColumnParams);
            column.addView(row, wrap());
        } else {
            textColumn.removeView(this.body);
            column.addView(this.body, wrap());
            column.addView(createVisual(), spaced(GAP_DP));
            column.addView(textColumn, spaced(GAP_DP));
        }

        LargeTopAppBar appBar = this.style.largeTopAppBar(this.strings.title(), this::finish, null);
        ScrollView scroll = new ScrollView(this);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        scroll.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int content = scroll.getChildAt(0).getHeight() - column.getPaddingTop();
            int free = (bottom - top) - content;
            int padding = Math.max(0, free / FREE_SPACE_DIVISOR);
            if (padding != column.getPaddingTop()) {
                column.setPadding(column.getPaddingLeft(), padding, column.getPaddingRight(),
                        column.getPaddingBottom());
            }
        });
        LinearLayout page = MenuLayout.createColumn(this);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(HotspotActivity::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        this.toggle = createToggle();
        LinearLayout bottomBar = MenuLayout.createColumn(this);
        bottomBar.setPadding(inset, this.style.dp(GAP_DP), inset, this.style.dp(GAP_DP));
        bottomBar.addView(this.toggle, wrap());
        page.addView(bottomBar);
        return page;
    }

    private LinearLayout createTextColumn() {
        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        this.body = this.style.text("", SettingsStyle.BODY_SP, this.style.secondaryText, null);
        this.body.setGravity(Gravity.CENTER_HORIZONTAL);
        textColumn.addView(this.body, wrap());
        this.details = createDetails();
        textColumn.addView(this.details, spaced(GAP_DP));
        this.note = this.style.text(this.strings.note(), SettingsStyle.BODY_SP, this.style.secondaryText, null);
        textColumn.addView(this.note, spaced(GAP_DP));
        return textColumn;
    }

    private View createArt() {
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(this.style.hostIcon("hx_localsend_ic_hotspot", this.style.accent));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int padding = this.style.dp((ART_SIZE_DP - ART_ICON_DP) / 2);
        icon.setPadding(padding, padding, padding, padding);
        int tonal = SettingsStyle.blend(this.style.screenBackground, this.style.accent, TONAL_AMOUNT);
        icon.setBackground(this.style.rounded(tonal, ART_SIZE_DP / 2));
        icon.setLayoutParams(
                new FrameLayout.LayoutParams(this.style.dp(ART_SIZE_DP), this.style.dp(ART_SIZE_DP), Gravity.CENTER));
        return icon;
    }

    private View createCodeCard() {
        int side = qrSidePx();
        this.code = new ImageView(this);
        this.code.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout card = new LinearLayout(this);
        card.setBackground(this.style.rounded(Color.WHITE, QR_CARD_RADIUS_DP));
        int padding = this.style.dp(QR_CARD_PADDING_DP);
        card.setPadding(padding, padding, padding, padding);
        card.addView(this.code, new LinearLayout.LayoutParams(side - 2 * padding, side - 2 * padding));
        card.setLayoutParams(new FrameLayout.LayoutParams(side, side, Gravity.CENTER));
        return card;
    }

    private View createDetails() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
        int padding = this.style.dp(DETAIL_PADDING_DP);
        card.setPadding(padding, padding, padding, padding);
        this.network = this.style.text("", VALUE_SP, this.style.primaryText, this.style.medium);
        this.password = this.style.text("", VALUE_SP, this.style.primaryText, this.style.medium);
        card.addView(detailRow(this.strings.networkLabel(), this.network), wrap());
        card.addView(detailRow(this.strings.passwordLabel(), this.password), spaced(DETAIL_ROW_GAP_DP));
        return card;
    }

    private View detailRow(String label, TextView value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(this.style.text(label, LABEL_SP, this.style.secondaryText, null), wrap());
        texts.addView(value, wrap());
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView copy = new ImageView(this);
        copy.setImageDrawable(this.style.hostIcon("hx_localsend_ic_clipboard", this.style.accent));
        copy.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int iconPadding = this.style.dp((COPY_TARGET_DP - COPY_ICON_DP) / 2);
        copy.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
        copy.setBackground(this.style.ripple(COPY_TARGET_DP / 2));
        copy.setContentDescription(this.strings.copy());
        copy.setOnClickListener((view) -> copyToClipboard(label, value.getText().toString()));
        row.addView(copy, new LinearLayout.LayoutParams(this.style.dp(COPY_TARGET_DP), this.style.dp(COPY_TARGET_DP)));
        return row;
    }

    private TextView createToggle() {
        TextView button = this.style.text("", BUTTON_SP, SettingsStyle.contentColorOn(this.style.accent),
                this.style.medium);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(BUTTON_HEIGHT_DP));
        button.setOnClickListener((view) -> toggle());
        return button;
    }

    private void styleToggle(boolean running) {
        int fill = running ? SettingsStyle.blend(this.style.screenBackground, this.style.accent, TONAL_AMOUNT)
                : this.style.accent;
        this.toggle.setTextColor(running ? this.style.accent : SettingsStyle.contentColorOn(this.style.accent));
        this.toggle.setBackground(new LayerDrawable(
                new Drawable[] { this.style.rounded(fill, BUTTON_RADIUS_DP), this.style.ripple(BUTTON_RADIUS_DP) }));
    }

    private boolean isLandscape() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private int qrSidePx() {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        int minimum = this.style.dp(QR_MIN_DP);
        if (isLandscape()) {
            int byWidth = (metrics.widthPixels - 2 * inset - this.style.dp(COLUMN_GAP_DP)) / 2;
            int byHeight = metrics.heightPixels - this.style.dp(LANDSCAPE_RESERVED_DP);
            return Math.max(minimum, Math.min(byWidth, byHeight));
        }
        int byWidth = Math.min(metrics.widthPixels - 2 * inset, this.style.dp(QR_MAX_DP));
        return Math.max(minimum, Math.min(byWidth, (int) (metrics.heightPixels * PORTRAIT_HEIGHT_SHARE)));
    }

    private FrameLayout createVisual() {
        FrameLayout visual = new FrameLayout(this);
        visual.addView(this.art);
        visual.addView(this.codeCard);
        return visual;
    }

    private void copyToClipboard(String label, String value) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, this.strings.copied(), Toast.LENGTH_SHORT).show();
        }
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams spaced(int topDp) {
        LinearLayout.LayoutParams params = wrap();
        params.topMargin = this.style.dp(topDp);
        return params;
    }

    private void toggle() {
        if (HotspotHost.running() != null) {
            HotspotHost.stop();
            return;
        }
        boolean nearbyDevices = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
        String permission = nearbyDevices ? Manifest.permission.NEARBY_WIFI_DEVICES
                : Manifest.permission.ACCESS_FINE_LOCATION;
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            String[] requested = nearbyDevices ? new String[] { permission }
                    : new String[] { permission, Manifest.permission.ACCESS_COARSE_LOCATION };
            requestPermissions(requested, PERMISSION_REQUEST);
            return;
        }
        begin();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode != PERMISSION_REQUEST) {
            return;
        }
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            begin();
        } else {
            failed(HotspotHost.FAILED_NOT_ALLOWED);
        }
    }

    private void begin() {
        this.toggle.setEnabled(false);
        HotspotHost.start(this);
    }

    @Override
    public void started(HotspotCredentials credentials) {
        this.body.setText(this.strings.scan());
        this.code.setImageDrawable(qrDrawable(credentials.qrPayload()));
        this.art.setVisibility(View.GONE);
        this.codeCard.setVisibility(View.VISIBLE);
        this.network.setText(credentials.ssid);
        this.password.setText(credentials.password);
        this.details.setVisibility(View.VISIBLE);
        this.note.setVisibility(View.VISIBLE);
        this.toggle.setText(this.strings.stop());
        styleToggle(true);
        this.toggle.setEnabled(true);
    }

    @Override
    public void stopped() {
        this.body.setText(this.strings.idle());
        this.art.setVisibility(View.VISIBLE);
        this.codeCard.setVisibility(View.GONE);
        this.details.setVisibility(View.GONE);
        this.note.setVisibility(View.GONE);
        this.toggle.setText(this.strings.start());
        styleToggle(false);
        this.toggle.setEnabled(true);
    }

    @Override
    public void failed(int reason) {
        stopped();
        this.body
            .setText((reason == HotspotHost.FAILED_NOT_ALLOWED) ? this.strings.notAllowed() : this.strings.failed());
    }

    private BitmapDrawable qrDrawable(String payload) {
        boolean[][] modules = QrCode.encode(payload);
        int span = modules.length + QR_QUIET_ZONE_MODULES * 2;
        int inner = Math.max(1, (qrSidePx() - 2 * this.style.dp(QR_CARD_PADDING_DP)) / span);
        int side = span * inner;
        int[] pixels = new int[side * side];
        for (int y = 0; y < side; y++) {
            for (int x = 0; x < side; x++) {
                int row = y / inner - QR_QUIET_ZONE_MODULES;
                int column = x / inner - QR_QUIET_ZONE_MODULES;
                boolean dark = row >= 0 && row < modules.length && column >= 0 && column < modules.length
                        && modules[row][column];
                pixels[y * side + x] = dark ? Color.BLACK : Color.WHITE;
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(pixels, side, side, Bitmap.Config.ARGB_8888);
        BitmapDrawable drawable = new BitmapDrawable(getResources(), bitmap);
        drawable.setFilterBitmap(false);
        return drawable;
    }

}
