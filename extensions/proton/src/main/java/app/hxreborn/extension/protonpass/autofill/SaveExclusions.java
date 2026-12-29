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
package app.hxreborn.extension.protonpass.autofill;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import android.text.TextUtils;
import android.view.View;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class SaveExclusions {

    static final String KEY = "never_save_packages";

    private static final String SEPARATOR = ",";

    private SaveExclusions() {

    }

    public static boolean isPatched() {
        return false;
    }

    public static boolean isExcluded(boolean excludedByHost, String packageName) {
        return excludedByHost || (isPatched() && packages().contains(packageName));
    }

    public static void addRow(SettingsScreen screen, List<View> rows, String patchName) {
        screen.reportPatchState(patchName, !packages().isEmpty());
        rows.add(screen.choiceRow(PatchesIcons.KEY_OFF, patchName, summary(packages().size()),
                screen.setting(KEY, RestartPolicy.LIVE, SaveExclusions::storedPackages),
                (change) -> new SaveExclusionPicker(screen.activity(), () -> {
                    screen.recreateContent();
                    change.changed();
                }).show()));
    }

    static Set<String> packages() {
        final String stored = storedPackages();
        return stored.isEmpty() ? Collections.emptySet() : new TreeSet<>(Arrays.asList(stored.split(SEPARATOR)));
    }

    static void setPackages(Set<String> packages) {
        PatchSettings.setString(KEY, TextUtils.join(SEPARATOR, new TreeSet<>(packages)));
    }

    static String summary(int count) {
        if (count == 0) {
            return "None";
        }
        return count + ((count == 1) ? " app" : " apps");
    }

    private static String storedPackages() {
        return PatchSettings.getString(KEY, "");
    }

}
