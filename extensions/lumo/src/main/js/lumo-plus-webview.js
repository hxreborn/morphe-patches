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
  if (window.hxLumoPlus) return;
  window.hxLumoPlus = true;
  var json = Response.prototype.json;
  Response.prototype.json = function () {
    return json.call(this).then(function (data) {
      var user = data && data.User;
      if (user && user.NumLumo === 0) user.NumLumo = 1;
      return data;
    });
  };
  function hideUpgradePrompts() {
    var style = document.createElement("style");
    style.textContent = ".lumo-upgrade-trigger,.manage-plan{display:none !important;}";
    document.head.appendChild(style);
  }
  if (document.head && document.readyState !== "loading") {
    hideUpgradePrompts();
  } else {
    window.addEventListener("DOMContentLoaded", hideUpgradePrompts);
  }
})();
