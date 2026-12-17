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
(function () {
  var styleId = "hx-input-spacing";
  if (location.pathname.indexOf("/guest") === 0 || document.getElementById(styleId)) return;
  var styleElement = document.createElement("style");
  styleElement.id = styleId;
  styleElement.textContent = "[style*=\"visibility: hidden\"] textarea{max-height:calc(1lh + 0.5rem) !important;}" +
    "[style*=\"visibility: hidden\"] .composer-toolbar{max-height:3rem !important;}" +
    ".lumo-chat-container:has([style*=\"visibility: hidden\"] textarea){padding-bottom:0 !important;}";
  (document.head || document.documentElement).appendChild(styleElement);
})();
