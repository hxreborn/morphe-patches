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
package hx.settings;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import android.content.Context;
import android.util.Log;
import app.morphe.extension.shared.Utils;

final class AppliedPatches {

    static final String ASSET = "hx_applied_patches";

    private AppliedPatches() {
    }

    static Set<String> names() {
        Context context = Utils.getContext();
        if (context == null) {
            return Collections.emptySet();
        }
        try (InputStream asset = context.getAssets().open(ASSET)) {
            return parse(asset);
        } catch (FileNotFoundException ex) {
            return Collections.emptySet();
        } catch (IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Applied patch names not read", ex);
            return Collections.emptySet();
        }
    }

    static Set<String> parse(InputStream asset) throws IOException {
        Set<String> names = new LinkedHashSet<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(asset, StandardCharsets.UTF_8));
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            if (!line.trim().isEmpty()) {
                names.add(line.trim());
            }
        }
        return names;
    }

}
