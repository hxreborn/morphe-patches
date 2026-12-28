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
  const PAGE_LIMIT = 300;
  const PAGE_DELAY_MS = 400;
  const SERVER_ERROR = 500;
  const ITEMS = 'li[data-itemid],li[id^="itemWrapper_"]';
  const NEXT_PAGE = 'input[name="showMoreUrl"],input.showMoreUrl';
  const TITLE = '[id^="listTitle_"],#profile-list-name';
  const CAPTCHA = 'form[action*="validateCaptcha"],#captchacharacters';
  const ASIN_PATTERNS = [/ASIN:([A-Z0-9]{10})\|/, /amzn1\.asin\.([A-Z0-9]{10})/, /\/dp\/([A-Z0-9]{10})/];

  class Refusal extends Error {
    constructor(status, reason = status) {
      super(reason);
      this.status = status;
    }
  }

  const read = { status: "running", id: "", name: "", items: [] };
  window.hxWishlistRead = read;

  const unreadable = (reason) => new Refusal("unreadable", reason);

  const delay = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

  function asinOf({ outerHTML }) {
    return ASIN_PATTERNS.map((pattern) => outerHTML.match(pattern)?.[1]).find(Boolean) ?? "";
  }

  function itemsOf(page) {
    return [...page.querySelectorAll(ITEMS)].map((item) => ({
      id: item.getAttribute("data-itemid") ?? item.id.replace("itemWrapper_", ""),
      asin: asinOf(item),
    }));
  }

  function requireListPage(page, address) {
    if (new URL(address, location.href).pathname.startsWith("/ap/")) throw new Refusal("signIn");
    if (page.querySelector(CAPTCHA)) throw new Refusal("captcha");
    return page;
  }

  async function fetchPage(address) {
    const response = await fetch(address, {
      credentials: "include",
      headers: { "X-Requested-With": "XMLHttpRequest" },
    });
    const html = await response.text();
    const page = requireListPage(new DOMParser().parseFromString(html, "text/html"), response.url);
    if (!response.ok) throw unreadable(`HTTP ${response.status}`);
    return page;
  }

  function nextAddress(page) {
    const next = page.querySelector(NEXT_PAGE);
    if (!next) throw unreadable("no next page field");
    const address = new URL(next.value, location.href);
    const token = address.searchParams.get("paginationToken");
    if (token === null) throw unreadable("no page token");
    if (address.origin !== location.origin) throw unreadable("next page on another site");
    return token ? address.href : null;
  }

  async function* pages() {
    const visited = new Set();
    let page = requireListPage(document, location.href);
    const [{ responseStatus }] = performance.getEntriesByType("navigation");
    if (responseStatus >= SERVER_ERROR) throw unreadable(`HTTP ${responseStatus}`);
    for (;;) {
      yield page;
      const address = nextAddress(page);
      if (!address) return;
      if (visited.has(address)) throw unreadable("repeated page");
      if (visited.size === PAGE_LIMIT) throw unreadable("too many pages");
      visited.add(address);
      await delay(PAGE_DELAY_MS);
      page = await fetchPage(address);
    }
  }

  function readTitle(page) {
    const title = page.querySelector(TITLE);
    if (!title) throw new Refusal("empty");
    read.id = title.id.match(/^listTitle_(.+)/)?.[1] ?? page.querySelector("input#listId")?.value ?? "";
    read.name = title.textContent.trim();
  }

  async function readList() {
    const itemIds = new Set();
    for await (const page of pages()) {
      if (page === document) readTitle(page);
      const added = itemsOf(page).filter(({ id }) => !itemIds.has(id));
      added.forEach(({ id }) => itemIds.add(id));
      read.items.push(...added);
    }
    return read.items.length ? "complete" : "empty";
  }

  readList()
    .catch((err) => {
      console.error(`HX wishlist read: ${err instanceof Refusal ? err.message : err.name}`);
      return err.status ?? "unreadable";
    })
    .then((status) => {
      read.status = status;
    });
})();
