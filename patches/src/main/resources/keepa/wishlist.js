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
  const BRIDGE_CLASS = "app.hxreborn.extension.keepa.wishlist.WishlistBridge";
  const MESSAGE_MODULE = "./src/app/services/network/web-socket-message.ts";
  const LIST_PATH =
    /^https:\/\/www\.amazon\.(?:com(?:\.(?:au|br|mx))?|co\.(?:jp|uk)|ca|cn|de|es|fr|in|it|nl)\/(?:-\/[a-z_]+\/)?(?:hz\/wishlist\/ls|gp\/registry\/wishlist)(?:[/?#]|$)/i;
  const FIND_LIST = `(() => {
    const title = document.querySelector("[id^=listTitle_],#profile-list-name");
    if (!title) return null;
    const id = title.id.match(/^listTitle_(.+)/)?.[1] ?? document.querySelector("input#listId")?.value ?? "";
    return { id, name: title.textContent.trim() };
  })()`;
  const TAG = "amazon-wishlist";
  const NEW_PRICE = 1;
  const HIGHEST_TRACKING_LIMIT = 5000;
  const SIGNED_IN_ACCOUNT_TYPE = 2;
  const STATUS_OK = 200;
  const STATUS_UNAUTHORIZED = 401;
  const STATUS_RATE_LIMITED = 429;

  let network;
  let Message;
  let trackedList;
  let checkedOverviewRevision;
  let browsePath = "";

  function logFailure(where, err) {
    const { status, error } = err?.data ?? {};
    const detail = err instanceof Error ? (err.stack ?? err.message) : JSON.stringify({ status, type: error?.type });
    console.error(`HX wishlist ${where}: ${detail}`);
  }

  function callBridge(method, types, ...values) {
    java.lang.Class.forName(BRIDGE_CLASS).getMethod(method, types).invoke(null, values);
  }

  async function send(path, type, fields) {
    return network.request(Object.assign(new Message(path, type), fields));
  }

  function refusalOf(reply) {
    const { status, error } = reply ?? {};
    if (error?.type === "maxTrackingReached") return "full";
    if (status === STATUS_UNAUTHORIZED) return "signedOut";
    return status === STATUS_RATE_LIMITED ? "busy" : "failed";
  }

  function createDates(trackings = []) {
    return Object.fromEntries(trackings.map(({ asin, createDate }) => [asin, createDate]));
  }

  function hasNoTrackings({ status, trackings, trackingCount }) {
    return status === STATUS_OK && !trackings && trackingCount === undefined;
  }

  async function overview() {
    const reply = await send("user/trackingoverview", "", { perPage: HIGHEST_TRACKING_LIMIT, startIndex: -1 });
    if (hasNoTrackings(reply)) return { count: 0, limit: HIGHEST_TRACKING_LIMIT, tracked: {} };

    checkedOverviewRevision = reply.hxOverviewRevision;
    const { trackings = [], trackingCount: count, maxTrackingAllowed: limit, hxShared = [] } = reply;
    const refused = reply.hxRefused ?? (trackings.length < count ? "failed" : "");
    if (refused) return { refused };
    if (!Number.isInteger(count) || !(limit > 0)) return { refused: "failed" };

    const shared = hxShared.map((asin) => ({ asin, createDate: 0 }));
    return { count, limit, tracked: createDates([...trackings, ...shared]) };
  }

  function trackingRequest({ asins, domain, percent }) {
    return {
      asinList: asins,
      desiredPrices: [
        { domain, csvType: NEW_PRICE, isDrop: true, thresholdValue: null, minDeltaPercentage: -percent },
      ],
      desiredPricesInMainCurrency: true,
      expireNotify: true,
      individualNotificationInterval: -1,
      lightningDealsAlerts: false,
      mainDomainId: domain,
      metaData: JSON.stringify({ memo: "", tags: [TAG] }),
      minChangeBetweenNotifications: null,
      notificationType: [],
      notifyIf: null,
      overwriteExistingTrackings: false,
      skipIfNotInStock: false,
      ttl: network.storageService.getSettings().trackingTtl,
    };
  }

  async function sendImport(products) {
    try {
      return await send("track", "listImport", { trackingRequest: trackingRequest(products) });
    } catch (err) {
      if (!err?.data?.error && !err?.data?.trackings) throw err;
      logFailure("importProducts", err);
      return { ...err.data, isRejected: true };
    }
  }

  async function importProducts(products) {
    const reply = await sendImport(products);
    const isRefused = (reply.error || reply.isRejected) && reply.error?.type !== "productNotKnown";
    if (reply.trackings?.length) network.storageService.updateSetting("hasTrackings", true);
    markTrackedListStale();
    return {
      refused: reply.hxRefused || (isRefused ? refusalOf(reply) : ""),
      tracked: createDates(reply.trackings),
    };
  }

  async function removeProducts({ asins }) {
    await send("track", "deleteTracking", { asinBatch: asins, hxOverviewRevision: checkedOverviewRevision });
    markTrackedListStale();
    return {};
  }

  function markTrackedListStale() {
    if (trackedList) trackedList._reloadWhenShown = true;
  }

  async function openBrowse({ path, domain }) {
    browsePath = path;
    const uid = `${domain || network.storageService.getSettings().domain}-`;
    await network.navigationService.goToHomeTab("browse", "browse", { queryParams: { uid } });
    return {};
  }

  async function suspend() {
    network.handleAppSuspend();
    return {};
  }

  const accountOperations = { overview, importProducts, removeProducts };
  const screenOperations = { openBrowse, suspend };

  function autoSync() {
    if (network.storageService.getSettings().accountType !== SIGNED_IN_ACCOUNT_TYPE) return;
    callBridge("autoSync", [android.content.Context.class], com.tns.NativeScriptApplication.getInstance());
  }

  async function replyTo({ operation, ...args }) {
    try {
      if (operation in screenOperations) return await screenOperations[operation](args);
      if (network.storageService.getSettings().accountType !== SIGNED_IN_ACCOUNT_TYPE) return { refused: "signedOut" };
      if (!network.isAppInForeground) network.handleAppResume();
      return await accountOperations[operation](args);
    } catch (err) {
      logFailure(operation, err);
      return { refused: refusalOf(err?.data) };
    }
  }

  async function answer(json) {
    const { id, ...request } = JSON.parse(json);
    const reply = await replyTo(request);
    callBridge("answer", [java.lang.String.class, java.lang.String.class], id, JSON.stringify(reply));
  }

  function connect(service, require) {
    network = service;
    Message = Object.values(require(MESSAGE_MODULE)).find(({ name }) => name === "WebSocketMessage");
    const receiver = new android.webkit.ValueCallback({
      onReceiveValue: (json) => answer(String(json)).catch((err) => logFailure("answer", err)),
    });
    callBridge("connect", [android.webkit.ValueCallback.class], receiver);
  }

  async function findList(component) {
    const address = component.webViewCurrentUrl;
    const list = await component.browseWebView().nativeElement.executeJavaScript(FIND_LIST);
    return { ...list, address };
  }

  globalThis.hxKeepaWishlist = {
    async attach(service, require) {
      try {
        await null;
        if (service.hxSecondary) return;
        connect(service, require);
        autoSync();
      } catch (err) {
        logFailure("attach", err);
      }
    },
    resumed(service) {
      try {
        if (service === network) autoSync();
      } catch (err) {
        logFailure("resumed", err);
      }
    },
    watchTrackedList(component) {
      trackedList = component;
    },
    isListPage: (address) => LIST_PATH.test(address ?? ""),
    takeBrowsePath() {
      const path = browsePath;
      browsePath = "";
      return path;
    },
    async selectList(component) {
      try {
        const context = com.tns.NativeScriptApplication.getInstance();
        const list = JSON.stringify(await findList(component));
        callBridge("select", [android.content.Context.class, java.lang.String.class], context, list);
      } catch (err) {
        logFailure("selectList", err);
      }
    },
  };
})();
