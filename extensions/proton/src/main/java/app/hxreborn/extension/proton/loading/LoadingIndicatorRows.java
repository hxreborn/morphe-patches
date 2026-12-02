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
package app.hxreborn.extension.proton.loading;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppliedPatches;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class LoadingIndicatorRows {

    private LoadingIndicatorRows() {
    }

    public static void add(PatchesSettingsActivity activity, List<View> rows) {
        rows.add(activity.patchSwitchRow(PatchesIcons.PROGRESS_ACTIVITY, AppliedPatches.loadingIndicatorName(),
                AppliedPatches.loadingIndicatorDescription(), LoadingIndicator.isEnabled(),
                activity.setting(LoadingIndicator.KEY, RestartPolicy.LIVE, LoadingIndicator::isEnabled),
                LoadingIndicator::setEnabled));
    }

}
