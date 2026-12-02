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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.List;

enum PublishedFile {

    BUNDLE("/patches-bundle.json", "bundle.", "Bundle", 64L * RepositoryFiles.BYTES_PER_KIBIBYTE,
            List.of("text/plain", "application/json"), CheckPolicy.AUTOMATIC_INTERVAL_MS),

    CHANGELOG("/CHANGELOG.md", "changelog.", "Changelog",
            2L * RepositoryFiles.BYTES_PER_KIBIBYTE * RepositoryFiles.BYTES_PER_KIBIBYTE,
            List.of("text/plain", "text/markdown"), CheckPolicy.CHANGELOG_INTERVAL_MS);

    final String path;

    final String keyPrefix;

    final String name;

    final long limitBytes;

    final List<String> contentTypes;

    final long automaticIntervalMs;

    PublishedFile(String path, String keyPrefix, String name, long limitBytes, List<String> contentTypes,
            long automaticIntervalMs) {
        this.path = path;
        this.keyPrefix = keyPrefix;
        this.name = name;
        this.limitBytes = limitBytes;
        this.contentTypes = contentTypes;
        this.automaticIntervalMs = automaticIntervalMs;
    }

}
