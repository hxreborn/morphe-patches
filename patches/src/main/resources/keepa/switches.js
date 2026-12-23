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
(() => {
  const BRIDGE_CLASS = "app.hxreborn.extension.keepa.settings.SettingsBridge";

  function logFailure(where, err) {
    console.error("HX " + where + ": " + ((err && (err.stack || err.message)) || err));
  }
  function callBridge(method) {
    return java.lang.Class.forName(BRIDGE_CLASS)
      .getMethod(method, [android.content.Context.class])
      .invoke(null, [com.tns.NativeScriptApplication.getInstance()]);
  }
  function readSwitches() {
    try {
      return JSON.parse(String(callBridge("switches")));
    } catch (err) {
      logFailure("switches", err);
      return { amoled: true, offerCounts: true, priceIncrease: true };
    }
  }
  globalThis.hxKeepaSwitches = readSwitches();
  globalThis.hxKeepaOpenMenu = () => {
    try {
      callBridge("openMenu");
    } catch (err) {
      logFailure("openMenu", err);
    }
  };
})();
