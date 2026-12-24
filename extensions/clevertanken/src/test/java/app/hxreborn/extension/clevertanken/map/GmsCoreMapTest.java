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
package app.hxreborn.extension.clevertanken.map;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;

@RunWith(RobolectricTestRunner.class)
public final class GmsCoreMapTest {

    private static final String GMS_CORE = "app.revanced.android.gms";

    private Context context;

    @Before
    public void installAppFor64Bit() {
        this.context = RuntimeEnvironment.getApplication();
        this.context.getApplicationInfo().nativeLibraryDir = "/data/app/host/lib/arm64";
    }

    private void installGmsCore(String nativeLibraryDir) {
        PackageInfo gmsCore = new PackageInfo();
        gmsCore.packageName = GMS_CORE;
        gmsCore.applicationInfo = new ApplicationInfo();
        gmsCore.applicationInfo.packageName = GMS_CORE;
        gmsCore.applicationInfo.nativeLibraryDir = nativeLibraryDir;
        Shadows.shadowOf(this.context.getPackageManager()).installPackage(gmsCore);
    }

    @Test
    public void usesGmsCoreOfTheSameArchitecture() {
        installGmsCore("/data/app/gmscore/lib/arm64");

        assertEquals(0, GmsCoreMap.getServicesStatus(this.context, GMS_CORE));
    }

    @Test
    public void skipsGmsCoreOfAnotherArchitecture() {
        installGmsCore("/data/app/gmscore/lib/arm");

        assertEquals(1, GmsCoreMap.getServicesStatus(this.context, GMS_CORE));
    }

    @Test
    public void reportsMissingGmsCore() {
        assertEquals(1, GmsCoreMap.getServicesStatus(this.context, GMS_CORE));
    }

    @Test
    public void centersTheMessageInsideTheMap() {
        FrameLayout map = new FrameLayout(this.context);
        TextView message = new TextView(this.context);
        map.addView(message, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));

        GmsCoreMap.styleUnavailableMessage(message);
        map.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY));

        assertEquals(400, message.getMeasuredWidth());
        assertEquals(300, message.getMeasuredHeight());
        assertEquals(Gravity.CENTER, message.getGravity());
    }

}
