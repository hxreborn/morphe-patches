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
package app.hxreborn.extension.aliexpress.sharing;

final class FakeShareContent implements ShareContent {

    private final String contentUrl;

    private String content;

    private String originalContent;

    FakeShareContent(String contentUrl, String text) {
        this.contentUrl = contentUrl;
        this.content = text;
        this.originalContent = text;
    }

    @Override
    public String patch_getContentUrl() {
        return this.contentUrl;
    }

    @Override
    public String patch_getContent() {
        return this.content;
    }

    @Override
    public void patch_setContent(String content) {
        this.content = content;
    }

    @Override
    public String patch_getOriginalContent() {
        return this.originalContent;
    }

    @Override
    public void patch_setOriginalContent(String content) {
        this.originalContent = content;
    }

}
