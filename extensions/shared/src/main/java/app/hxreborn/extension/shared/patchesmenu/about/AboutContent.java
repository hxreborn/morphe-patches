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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import android.content.pm.PackageManager;
import android.util.Log;
import android.view.View;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.update.CheckScope;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateCheck;

public final class AboutContent {

    private static final String LINE_SEPARATOR = "\n";

    private static final String PRE_RELEASE_MARK = "-";

    public final AboutHost host;

    final String appName;

    final String appVersion;

    final String bundleVersion;

    final SupportState support;

    final String targetVersion;

    final PatchCatalog catalog;

    final CheckScope checkScope;

    final UpdateCheck check;

    private AboutContent(AboutHost host, AboutInfoValues facts, String appVersion) {
        this.host = host;
        this.appName = hasText(facts.appName) ? facts.appName : applicationLabel(host);
        this.appVersion = appVersion;
        this.bundleVersion = orEmpty(host.bundleVersion());
        this.support = SupportState.parse(facts.supportState);
        this.targetVersion = orEmpty(facts.targetVersion);
        this.catalog = PatchCatalog.parse(facts.catalog, host.appliedPatchNames());
        this.checkScope = new CheckScope(this.bundleVersion, this.appName, lines(facts.changelogScopes),
                lines(facts.familyScopes), new HashSet<>(lines(facts.familyPatchNames)), facts.updateCheckEnabled);
        this.check = UpdateCheck.of(host.activity(), this.checkScope);
    }

    static AboutContent of(AboutHost host) {
        return of(host, AboutInfoValues.fromPatch(), installedVersion(host));
    }

    static AboutContent of(AboutHost host, AboutInfoValues facts, String appVersion) {
        return new AboutContent(host, facts, appVersion);
    }

    public String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.host.activity(), name, english, arguments);
    }

    String patchName(CatalogEntry entry) {
        return MenuStrings.patchName(this.host.activity(), entry.name);
    }

    String patchDescription(CatalogEntry entry) {
        return MenuStrings.patchDescription(this.host.activity(), entry.name, entry.description);
    }

    String appLabel() {
        return this.appVersion.isEmpty() ? this.appName : this.appName + " " + this.appVersion;
    }

    public View loadingIndicator(String description) {
        LoadingIndicatorView indicator = new LoadingIndicatorView(this.host.activity());
        indicator.setIndicatorColor(this.host.style().accent);
        indicator.setIndeterminate(true);
        indicator.setContentDescription(description);
        if (description == null) {
            indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        return indicator;
    }

    boolean preRelease() {
        return this.bundleVersion.contains(PRE_RELEASE_MARK);
    }

    private static String installedVersion(AboutHost host) {
        try {
            String name = host.activity()
                .getPackageManager()
                .getPackageInfo(host.activity().getPackageName(), 0).versionName;
            return orEmpty(name);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(SettingsRows.LOG_TAG, "Package info lookup failed", ex);
            return "";
        }
    }

    private static String applicationLabel(AboutHost host) {
        return host.activity().getApplicationInfo().loadLabel(host.activity().getPackageManager()).toString();
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static List<String> lines(String value) {
        List<String> lines = new ArrayList<>();
        if (value == null) {
            return lines;
        }
        for (String line : value.split(LINE_SEPARATOR)) {
            if (!line.trim().isEmpty()) {
                lines.add(line.trim());
            }
        }
        return lines;
    }

    private static String orEmpty(String value) {
        return (value != null) ? value : "";
    }

}
