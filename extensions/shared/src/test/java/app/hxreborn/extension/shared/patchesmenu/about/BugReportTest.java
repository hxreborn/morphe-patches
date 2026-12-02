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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.net.Uri;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class BugReportTest {

    private static final DeviceInfo DEVICE = new DeviceInfo("Pixel 8", "15", "arm64-v8a");

    private static Uri report(String appName, String appVersion, String bundleVersion, DeviceInfo device) {
        return Uri.parse(new BugReport(appName, appVersion, bundleVersion, device).url());
    }

    @Test
    public void linkOpensTheInAppForm() {
        Uri url = report("Proton Mail", "7.12.11", "1.95.0-dev.18", DEVICE);

        Assertions.assertThat(url.toString()).startsWith(BugReport.FORM_URL);
        Assertions.assertThat(url.getQueryParameter("template")).isEqualTo("in_app_report.yml");
    }

    @Test
    public void everyFieldIsFilled() {
        Uri url = report("Proton Mail", "7.12.11", "1.95.0-dev.18", DEVICE);

        Assertions.assertThat(url.getQueryParameter("title")).isEqualTo("bug(Proton Mail): ");
        Assertions.assertThat(url.getQueryParameter("app")).isEqualTo("Proton Mail 7.12.11");
        Assertions.assertThat(url.getQueryParameter("patches-version")).isEqualTo("1.95.0-dev.18");
        Assertions.assertThat(url.getQueryParameter("device")).isEqualTo("Pixel 8, Android 15");
        Assertions.assertThat(url.getQueryParameter("architecture")).isEqualTo("arm64-v8a");
        Assertions.assertThat(url.getQueryParameterNames())
            .containsExactlyInAnyOrder("template", "title", "app", "patches-version", "device", "architecture");
    }

    @Test
    public void architectureIsSentAsTheDeviceReportsIt() {
        DeviceInfo device = new DeviceInfo("Pixel 8", "15", "riscv64");

        Uri url = report("Pepper", "8.22.05", "1.0", device);

        Assertions.assertThat(url.getQueryParameter("architecture")).isEqualTo("riscv64");
    }

    @Test
    public void missingAppVersionSendsTheNameAlone() {
        Uri url = report("Pepper", "", "1.0", DEVICE);

        Assertions.assertThat(url.getQueryParameter("app")).isEqualTo("Pepper");
    }

    @Test
    public void titleAndValuesAreUrlEncoded() {
        String url = new BugReport("Proton Mail", "7.12.11", "1.0", DEVICE).url();

        Assertions.assertThat(url)
            .contains("&title=bug(Proton%20Mail)%3A%20&")
            .contains("&app=Proton%20Mail%207.12.11&")
            .contains("&device=Pixel%208%2C%20Android%2015&")
            .doesNotContain(" ");
    }

}
