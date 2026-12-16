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
package app.hxreborn.extension.deepseek.cache;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

final class StaleFiles {

    static final List<String> FOLDERS = Collections
        .unmodifiableList(Arrays.asList("image_cache", "coil3_disk_cache", "mermaid_cache"));

    private static final String JOURNAL = "journal";

    private static final String JOURNAL_TEMP = "journal.tmp";

    private static final String JOURNAL_BACKUP = "journal.bkp";

    private StaleFiles() {
    }

    static int delete(File cacheDir, long cutoff) {
        File root = canonical(cacheDir);
        if (root == null) {
            return 0;
        }
        int deleted = 0;
        for (String folder : FOLDERS) {
            File directory = new File(root, folder);
            if (directory.isDirectory() && isInside(root, directory)) {
                deleted += deleteIn(root, directory, cutoff);
            }
        }
        return deleted;
    }

    private static int deleteIn(File root, File directory, long cutoff) {
        File[] children = directory.listFiles();
        if (children == null) {
            return 0;
        }
        int deleted = 0;
        for (File child : children) {
            if (!isRealChild(root, directory, child)) {
                continue;
            }
            if (child.isDirectory()) {
                deleted += deleteIn(root, child, cutoff);
            } else if (child.isFile() && !isJournal(child.getName())
                    && CacheAge.expired(child.lastModified(), cutoff) && child.delete()) {
                deleted++;
            }
        }
        return deleted;
    }

    private static boolean isJournal(String name) {
        return JOURNAL.equals(name) || JOURNAL_TEMP.equals(name) || JOURNAL_BACKUP.equals(name);
    }

    private static boolean isRealChild(File root, File directory, File child) {
        File canonical = canonical(child);
        return canonical != null && canonical.equals(new File(directory, child.getName())) && isInside(root, canonical);
    }

    private static boolean isInside(File root, File path) {
        File canonical = canonical(path);
        return canonical != null && canonical.getPath().startsWith(root.getPath() + File.separator);
    }

    private static File canonical(File file) {
        try {
            return file.getCanonicalFile();
        } catch (IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cache path could not be resolved", ex);
            return null;
        }
    }

}
