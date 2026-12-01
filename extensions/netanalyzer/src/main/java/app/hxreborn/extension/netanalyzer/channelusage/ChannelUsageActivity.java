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
package app.hxreborn.extension.netanalyzer.channelusage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.netanalyzer.chart.ChartView;
import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class ChannelUsageActivity extends HostScreenActivity {

    private static final String TAG = "hxNetAnalyzer";

    private static final TextStyle CAPTION = new TextStyle(11, 16, 0.5f, TextStyle.MEDIUM);

    private static final String SIGNAL_PREFERENCES = "WifiSignal";

    private static final String BAND_KEY = "lastUsedWifiSignalBand";

    private static final double BAR_CENTER_OFFSET = 0.5;

    private static final int Y_LINES = 11;

    private static final int CAPTION_HORIZONTAL_DP = 4;

    private static final int CAPTION_TOP_DP = 3;

    private static final int CAPTION_BOTTOM_DP = 6;

    private final ChannelUsage.Colors colors = new ChannelUsage.Colors();

    private final BroadcastReceiver receiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            refresh();
        }

    };

    private WifiManager wifi;

    private SharedPreferences preferences;

    private ChannelUsage.Band band;

    private ChartView chart;

    @Override
    protected String screenTitle() {
        return "Wi-Fi Signal";
    }

    @Override
    protected void buildContent() {
        this.wifi = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        this.preferences = getSharedPreferences(SIGNAL_PREFERENCES, MODE_PRIVATE);
        final ChannelUsage.Band[] bands = ChannelUsage.Band.values();
        this.band = bands[Math.max(0, Math.min(bands.length - 1, this.preferences.getInt(BAND_KEY, 0)))];
        addToolbarIcon(MaterialIcons.SWITCH_FREQUENCY, "Switch Frequency", (view) -> switchBand());

        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        this.chart = new ChartView(this, this.palette.grid, this.palette.rowTitle);
        this.chart.yAxis.setRange(0, ChannelUsage.Y_AXIS_MAX);
        this.chart.yAxis.setLabelCount(Y_LINES, true);
        this.chart.yAxis.formatter = (value) -> "";
        body.addView(this.chart, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        final TextView caption = text("Channel", CAPTION, this.palette.rowTitle);
        caption.setGravity(Gravity.CENTER_HORIZONTAL);
        caption.setPaddingRelative(dp(CAPTION_HORIZONTAL_DP), caption.getPaddingTop() + dp(CAPTION_TOP_DP),
                dp(CAPTION_HORIZONTAL_DP), caption.getPaddingBottom() + dp(CAPTION_BOTTOM_DP));
        body.addView(caption, matchWidth());
        replaceBody(body);
    }

    @Override
    protected void onStart() {
        super.onStart();
        final IntentFilter filter = new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(this.receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(this.receiver, filter);
        }
        refresh();
        requestScan();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(this.receiver);
        super.onStop();
    }

    private void switchBand() {
        final ChannelUsage.Band[] bands = ChannelUsage.Band.values();
        ChannelUsage.Band next = bands[(this.band.ordinal() + 1) % bands.length];
        if (next == ChannelUsage.Band.GHZ_6 && !supports6GHzBand()) {
            next = bands[0];
        }
        this.band = next;
        this.preferences.edit().putInt(BAND_KEY, next.ordinal()).apply();
        refresh();
    }

    private boolean supports6GHzBand() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && this.wifi.is6GHzBandSupported();
    }

    @SuppressLint("MissingPermission")
    @SuppressWarnings("deprecation")
    private void requestScan() {
        try {
            this.wifi.startScan();
        } catch (SecurityException ex) {
            Log.w(TAG, "Wi-Fi scan not permitted", ex);
        }
    }

    @SuppressLint("MissingPermission")
    @SuppressWarnings("deprecation")
    private void refresh() {
        final List<ChannelUsage.Network> scanned = new ArrayList<>();
        try {
            for (ScanResult result : this.wifi.getScanResults()) {
                scanned.add(ChannelUsage.Network.of(result.SSID, result.BSSID, result.frequency, result.level,
                        result.channelWidth, result.centerFreq0, result.centerFreq1));
            }
        } catch (SecurityException ex) {
            scanned.clear();
        }
        final ChannelUsage usage = new ChannelUsage(this.band, scanned);
        this.chart.xAxis.setRange(this.band.axisMin, this.band.axisMax);
        this.chart.xAxis.setLabelCount(this.band.labelCount, false);
        final ChannelUsage.Band shown = this.band;
        this.chart.xAxis.formatter = (value) -> shown.tickLabel((int) Math.round(value));
        final List<ChartView.Bar> bars = new ArrayList<>();
        for (Map.Entry<Integer, List<ChannelUsage.Network>> stack : usage.stacks().entrySet()) {
            final int bucket = stack.getKey();
            if (bucket < this.band.firstBucket || bucket >= this.band.endBucket) {
                continue;
            }
            final List<ChannelUsage.Network> networks = stack.getValue();
            final double[] heights = new double[networks.size()];
            final int[] segmentColors = new int[networks.size()];
            for (int i = 0; i < networks.size(); i++) {
                heights[i] = usage.segmentHeight(networks.get(i));
                segmentColors[i] = this.colors.of(this.band, networks.get(i));
            }
            bars.add(new ChartView.Bar(bucket + BAR_CENTER_OFFSET, heights, segmentColors));
        }
        this.chart.setBars(bars);
    }

}
