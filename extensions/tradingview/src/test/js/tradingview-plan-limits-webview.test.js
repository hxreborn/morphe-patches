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
const fs = require('fs');
const assert = require('assert');
const { test, mock } = require('node:test');
const script = fs.readFileSync(__dirname + '/../../main/js/tradingview-plan-limits-webview.js', 'utf8');

const LIVE = 'widgetdata.tradingview.com';
const REPLAY = 'history-data.tradingview.com';
const PAGE = 'data.tradingview.com';
const LIVE_SYMBOL = '={"currency-id":"USD","symbol":"NZDUSD"}';
const REPLAY_SYMBOL = '={"replay":"rs_1","symbol":{"currency-id":"USD","symbol":"NZDUSD"}}';
const POINT = 1766440799;

const encode = (m, p) => {
  const body = JSON.stringify({ m, p });
  return `~m~${body.length}~m~${body}`;
};
const decode = data => data.split(/~m~\d+~m~/).filter(Boolean).map(body => JSON.parse(body));

function loadScript() {
  class NativeWebSocket extends EventTarget {
    constructor(url) {
      super();
      this.url = url;
      this.sent = [];
      window.onSocket?.(this);
    }
    close() {
      this.closed = true;
      setTimeout(() => this.dispatchEvent(new Event('close')), 0);
    }
    get onmessage() { return this.handler; }
    set onmessage(handler) { this.handler = handler; }
    send(data) { this.sent.push(...decode(data)); }
  }
  global.window = { WebSocket: NativeWebSocket, user: {} };
  (0, eval)(script);
  return window;
}

function openChart(host = REPLAY) {
  const socket = new (loadScript().WebSocket)('wss://' + host + '/socket.io/websocket');
  const received = [];
  socket.onmessage = event => received.push(...decode(event.data));
  return {
    socket,
    received,
    send: (m, ...p) => socket.send(encode(m, p)),
    receive: (m, ...p) => socket.handler({ data: encode(m, p) }),
    sent: (...methods) => socket.sent.filter(message => methods.includes(message.m)),
  };
}

function openReplayBeforeStartPoint() {
  const chart = openChart();
  chart.send('chart_create_session', 'cs_1', '');
  chart.send('replay_create_session', 'rs_1');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('replay_add_series', 'rs_1', 'add', LIVE_SYMBOL, '60');
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_1', '60', 300, '');
  assert.deepStrictEqual(chart.sent('create_series'), [], 'series waits for the start point');
  return chart;
}

const REALTIME_UPDATES = { m: 'set_data_quality', p: ['high'] };

withTimers('live chart hosts send updates in real time after every connect', () => {
  const page = loadScript();
  page.WEBSOCKET_HOST = PAGE;
  for (const host of [LIVE, LIVE, PAGE]) {
    const socket = new page.WebSocket('wss://' + host + '/socket.io/websocket');
    assert.deepStrictEqual(socket.sent, [], host + ': nothing is sent before the socket opens');
    socket.dispatchEvent(new Event('open'));
    assert.deepStrictEqual(socket.sent, [REALTIME_UPDATES], host);
  }
});

test('other hosts keep their own update pace', () => {
  const page = loadScript();
  for (const host of [REPLAY, 'prodata.tradingview.com']) {
    const socket = new page.WebSocket('wss://' + host + '/socket.io/websocket');
    socket.dispatchEvent(new Event('open'));
    assert.deepStrictEqual(socket.sent, [], host);
  }
});

function openLiveChart(refreshMs) {
  const chart = openChart(LIVE);
  window.hxChartRefreshMs = refreshMs;
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(1000);
  chart.received.length = 0;
  chart.tick = close => chart.receive('du', 'cs_1', { s1: { s: [{ i: 9, v: [60, 1, 1, 1, close, close * 10] }], t: 't1' } });
  chart.closes = () => chart.received.filter(message => message.m === 'du').map(message => message.p[1].s1.s[0].v[4]);
  return chart;
}

withTimers('without a chosen speed every update passes at once', () => {
  const chart = openLiveChart(0);
  chart.tick(1);
  chart.tick(2);
  assert.deepStrictEqual(chart.closes(), [1, 2]);
});

withTimers('a slower speed releases all updates together, the last one last', () => {
  const chart = openLiveChart(5000);
  let deliveries = 0;
  const deliver = chart.socket.onmessage;
  chart.socket.onmessage = event => { deliveries++; deliver(event); };
  for (let elapsed = 500; elapsed <= 9500; elapsed += 100) {
    mock.timers.tick(100);
    if (elapsed % 1000 === 0) chart.tick(elapsed / 1000);
  }
  assert.deepStrictEqual(chart.closes(), [1, 2, 3, 4, 5, 6, 7, 8, 9]);
  assert.strictEqual(deliveries, 2);
});

withTimers('held updates arrive without another message', () => {
  const chart = openLiveChart(5000);
  chart.tick(1);
  mock.timers.tick(3999);
  assert.deepStrictEqual(chart.closes(), []);
  mock.timers.tick(1);
  assert.deepStrictEqual(chart.closes(), [1]);
});

withTimers('a new bar closes the last one on time', () => {
  const chart = openLiveChart(10000);
  chart.tick(1);
  chart.receive('timescale_update', 'cs_1', { s1: { s: [{ i: 10, v: [120, 2, 2, 2, 2, 5] }] } }, { index: 10, changes: [120] });
  assert.deepStrictEqual(chart.received.map(message => message.m), ['du', 'timescale_update']);
});

withTimers('indicator values that follow a new bar do not wait', () => {
  const chart = openLiveChart(10000);
  chart.receive('timescale_update', 'cs_1', { s1: { s: [{ i: 10, v: [120, 2, 2, 2, 2, 5] }] } }, { index: 10, changes: [120] });
  mock.timers.tick(100);
  chart.receive('du', 'cs_1', { st1: { st: [{ i: 10, v: [120, 2] }], t: 'st1' } });
  assert.deepStrictEqual(chart.received.map(message => message.m), ['timescale_update', 'du']);
  mock.timers.tick(1000);
  chart.tick(3);
  assert.deepStrictEqual(chart.received.length, 2, 'the next price update waits again');
});

withTimers('quotes, heartbeats and drawings do not wait', () => {
  const chart = openLiveChart(10000);
  const passed = [];
  chart.socket.onmessage = event => passed.push(event.data);
  chart.tick(1);
  chart.receive('qsd', 'qs_1', { n: 'NZDUSD', s: 'ok', v: { lp: 1 } });
  chart.socket.handler({ data: '~m~4~m~~h~7' });
  assert.deepStrictEqual(passed, [encode('qsd', ['qs_1', { n: 'NZDUSD', s: 'ok', v: { lp: 1 } }]), '~m~4~m~~h~7']);
  chart.receive('du', 'cs_1', { pointset_1: DRAWING });
  assert.deepStrictEqual(decode(passed[2]).map(message => Object.keys(message.p[1])), [['s1'], ['pointset_1']]);
});

withTimers('returning to the fastest speed releases held updates', () => {
  const chart = openLiveChart(10000);
  chart.tick(1);
  window.hxChartRefreshMs = 0;
  chart.tick(2);
  assert.deepStrictEqual(chart.closes(), [1, 2]);
});

withTimers('a closed connection drops its held updates', () => {
  const chart = openLiveChart(5000);
  chart.tick(1);
  chart.socket.dispatchEvent(new Event('close'));
  mock.timers.tick(5000);
  assert.deepStrictEqual(chart.closes(), []);
});

withTimers('replay keeps its own pace', () => {
  const chart = openReplayBeforeStartPoint();
  window.hxChartRefreshMs = 10000;
  chart.receive('du', 'cs_2', { s1: { s: [{ i: 9, v: [60, 1, 1, 1, 7, 1] }] } });
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'du').length, 1);
});

const localRange = (point, seconds) => `r,${point - seconds * 1500}:${point}`;

function withTimers(name, body) {
  test(name, () => {
    mock.timers.enable({ apis: ['setTimeout', 'setInterval', 'Date'] });
    try {
      body();
    } finally {
      mock.timers.reset();
    }
  });
}

withTimers('start point set by the page releases the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, localRange(POINT, 3600)]]);
});

withTimers('start point sent by the server releases the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.receive('replay_point', 'rs_1', POINT);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, localRange(POINT, 3600)]]);
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'replay_point').length, 1, 'page still gets the point');
});

const hoursFromPoint = hours => hours.map(hour => POINT + 1 + hour * 3600);

function receiveCandles(chart, times) {
  chart.receive('timescale_update', 'cs_1', { s1: { s: times.map((time, i) => ({ i, v: [time, 1, 1, 1, 1] })), t: 't1' } },
    { index: 0, zoffset: 0, changes: times, marks: [], index_diff: [] });
}

function openReplayWithDrawing() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  mock.timers.tick(10);
  receiveCandles(chart, hoursFromPoint([-3, -2, -1, 0]));
  chart.receive('du', 'cs_1', { pointset_1: DRAWING });
  return chart;
}

const DRAWING = { plots: [{ index: 0, value: [0, 1] }, { index: 1, value: [5, 2] }], t: 'turnaround' };

function finishSeries(chart) {
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(10);
  const cleared = chart.received.findIndex(message => message.m === 'timescale_update' && !message.p[2].changes.length);
  assert.notStrictEqual(cleared, -1, 'chart is cleared before the cut candles');
  return chart.received.slice(cleared + 1);
}

const drawingsIn = messages => messages.filter(message => message.m === 'du').map(message => message.p[1]);

withTimers('drawings keep their points after a jump, also past the last candle', () => {
  const afterClear = finishSeries(openReplayWithDrawing());
  assert.deepStrictEqual(drawingsIn(afterClear), [{ pointset_1: DRAWING }]);
  assert.deepStrictEqual(afterClear.map(message => message.m), ['timescale_update', 'du', 'series_completed']);
});

withTimers('drawings keep their points when the same start point is chosen again', () => {
  const chart = openReplayWithDrawing();
  finishSeries(chart);
  chart.received.length = 0;
  chart.send('replay_reset', 'rs_1', 'again', POINT);
  mock.timers.tick(10);
  assert.deepStrictEqual(drawingsIn(chart.received), [{ pointset_1: DRAWING }]);
});

withTimers('a jump skips deleted drawings', () => {
  const chart = openReplayWithDrawing();
  chart.send('remove_pointset', 'cs_1', 'pointset_1');
  assert.deepStrictEqual(drawingsIn(finishSeries(chart)), [{}]);
});

withTimers('resolution switch before the start point still creates the series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '15', '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'hx_sym_1', '15', 300, localRange(POINT, 900)] }]);
});

withTimers('switch to a daily chart before the start point creates the series on the server', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '1D', '');
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'sym_1', '1D', 300, ''] }]);
});

withTimers('leaving Replay before the start point creates the live series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('resolve_symbol', 'cs_1', 'sym_2', LIVE_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_2', '60', '');
  chart.send('replay_delete_session', 'rs_1');
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series'),
    [{ m: 'create_series', p: ['cs_1', 's1', 't2', 'sym_2', '60', 300, ''] }]);
  mock.timers.tick(60000);
  assert.strictEqual(chart.sent('create_series', 'modify_series').length, 1, 'no second request later');
});

withTimers('series modified before the start point is sent as modify_series', () => {
  const chart = openChart();
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_0', '60', 300, '');
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p),
    [['cs_1', 's1', 't2', 'hx_sym_1', '60', localRange(POINT, 3600)]]);
});

withTimers('missing start point loads the live series and a late one starts replay', () => {
  const chart = openReplayBeforeStartPoint();
  mock.timers.tick(10000);
  assert.deepStrictEqual(chart.sent('resolve_symbol').map(message => message.p[1]), ['sym_1', 'hx_sym_1']);
  assert.deepStrictEqual(chart.sent('create_series').map(message => message.p), [['cs_1', 's1', 't1', 'hx_sym_1', '60', 300, '']]);
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p),
    [['cs_1', 's1', 't1', 'hx_sym_1', '60', localRange(POINT, 3600)]]);
});

withTimers('replay session deleted before the start point loads the live series', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_delete_session', 'rs_1');
  chart.send('resolve_symbol', 'cs_1', 'sym_2', LIVE_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_2', '60', '');
  mock.timers.tick(10000);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series').map(message => [message.m, message.p[3]]),
    [['create_series', 'hx_sym_1'], ['modify_series', 'sym_2']]);
});

withTimers('series removed before the start point is never requested', () => {
  const chart = openReplayBeforeStartPoint();
  chart.send('remove_series', 'cs_1', 's1');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  mock.timers.tick(60000);
  assert.deepStrictEqual(chart.sent('create_series', 'modify_series', 'remove_series'), []);
});

const hoursAround = hoursFromPoint([-3, -2, -1, 0, 1, 2, 3]);

function receiveSeries(chart, times) {
  receiveCandles(chart, times);
  chart.receive('series_completed', 'cs_1', 's1', 'streaming', 't1');
  mock.timers.tick(10);
}

function playHourlyReplay() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  receiveSeries(chart, hoursAround);
  chart.send('replay_start', 'rs_1', 'play', 1000);
  mock.timers.tick(1000);
  chart.received.length = 0;
  return chart;
}

const replayMessages = messages => messages.filter(message => message.m.startsWith('replay_')).map(({ m, p }) => [m, ...p.slice(1)]);

withTimers('a playing replay continues on the server after a switch to a daily chart', () => {
  const chart = playHourlyReplay();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '1D', '');
  mock.timers.tick(1000);
  assert.deepStrictEqual(replayMessages(chart.received), [], 'replay does not end between the charts');
  chart.send('replay_stop', 'rs_1', 'stop');
  chart.send('replay_add_series', 'rs_1', 'daily', LIVE_SYMBOL, '1D');
  chart.send('replay_start', 'rs_1', 'resume', 1000);
  mock.timers.tick(5000);
  assert.deepStrictEqual(replayMessages(chart.received), [['replay_ok', 'stop'], ['replay_point', POINT + 3600]]);
  assert.deepStrictEqual(replayMessages(chart.sent('replay_stop', 'replay_reset', 'replay_start')),
    [['replay_reset', 'hx_sync', POINT + 3600], ['replay_start', 'resume', 1000]]);
});

withTimers('a playing replay waits for the candles of the new resolution', () => {
  const chart = playHourlyReplay();
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '15', '');
  mock.timers.tick(3000);
  assert.deepStrictEqual(replayMessages(chart.received), []);
  receiveSeries(chart, [2, 3, 4, 5, 6].map(quarters => POINT + 1 + quarters * 900));
  mock.timers.tick(1000);
  assert.deepStrictEqual(replayMessages(chart.received), [['replay_point', POINT + 3600 + 900]]);
});

withTimers('a switch to an hourly chart stops the replay that plays on the server', () => {
  const chart = openChart();
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('replay_add_series', 'rs_1', 'daily', LIVE_SYMBOL, '1D');
  chart.send('create_series', 'cs_1', 's1', 't1', 'sym_1', '1D', 300, '');
  chart.send('replay_reset', 'rs_1', 'reset', POINT);
  chart.send('replay_start', 'rs_1', 'play', 1000);
  chart.send('replay_add_series', 'rs_1', 'hourly', LIVE_SYMBOL, '60');
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('replay_stop', 'rs_1', 'stop');
  chart.send('replay_start', 'rs_1', 'resume', 1000);
  assert.deepStrictEqual(replayMessages(chart.sent('replay_stop', 'replay_start')),
    [['replay_start', 'play', 1000], ['replay_stop', 'hx_sync']]);
  chart.received.length = 0;
  chart.receive('replay_point', 'rs_1', POINT + 86400);
  chart.receive('replay_ok', 'rs_1', 'hx_sync');
  chart.receive('replay_error', 'rs_1', 'hx_sync', 'nothing_to_stop', []);
  receiveSeries(chart, hoursAround);
  mock.timers.tick(990);
  assert.deepStrictEqual(replayMessages(chart.received).filter(([method]) => method !== 'replay_ok' && method !== 'replay_resolutions'),
    [['replay_point', POINT], ['replay_point', POINT + 3600]]);
});

function requestDepth() {
  const chart = openReplayBeforeStartPoint();
  chart.send('replay_get_depth', 'rs_1', 'depth', LIVE_SYMBOL, '60');
  assert.strictEqual(chart.sent('replay_get_depth').length, 0, 'depth read from the chart history first');
  return chart;
}
const DEPTH_REQUEST = [{ m: 'replay_get_depth', p: ['rs_1', 'depth', LIVE_SYMBOL, '60'] }];

withTimers('first bar of the history answers the depth request once', () => {
  const chart = requestDepth();
  chart.receive('timescale_update', 'hx_depth_depth', {}, { index: 0, changes: [1735794000] });
  mock.timers.tick(60000);
  assert.deepStrictEqual(chart.received.filter(message => message.m === 'replay_depth').map(message => message.p),
    [['rs_1', 'depth', 1735794000 + 3600, 'limit']]);
  assert.deepStrictEqual(chart.sent('replay_get_depth'), []);
});

for (const [name, method, params] of [
  ['refused depth session', 'critical_error', ['hx_depth_depth', 'max sessions', '']],
  ['protocol error', 'protocol_error', ['wrong data']],
  ['silent server', null, []],
]) {
  withTimers(`${name} hands the depth request to the server`, () => {
    const chart = requestDepth();
    if (method) chart.receive(method, ...params);
    mock.timers.tick(10000);
    assert.deepStrictEqual(chart.sent('replay_get_depth'), DEPTH_REQUEST);
    assert.deepStrictEqual(chart.sent('chart_delete_session').map(message => message.p), [['hx_depth_depth']]);
  });
}

function openPage(reachable = {}) {
  const page = loadScript();
  const network = { live: true, replay: true, page: true, connectMs: 300, ...reachable };
  const hosts = { [LIVE]: 'live', [REPLAY]: 'replay', [PAGE]: 'page' };
  page.onSocket = socket => {
    const { host } = new URL(socket.url);
    const reachable = network[hosts[host]];
    const connectMs = (host === LIVE && network.liveConnectMs) || network.connectMs;
    if (reachable === 'silent') return;
    setTimeout(() => {
      if (!socket.closed) socket.dispatchEvent(new Event(reachable ? 'open' : 'close'));
    }, connectMs);
  };
  page.WEBSOCKET_HOST = PAGE;
  const reached = [];
  const connection = {
    _suggestedHost: LIVE,
    connected: network.live === true,
    socket: null,
    listeners: [],
    getHost() { return this._suggestedHost; },
    isConnected() { return this.connected; },
    on(event, listener) { if (event === 'disconnect') this.listeners.push(listener); },
    drop() {
      const { socket } = this;
      this.socket = null;
      if (this.connected) {
        this.connected = false;
        this.listeners.splice(0).forEach(listener => listener());
      }
      socket?.close();
    },
    disconnect() {
      clearTimeout(this.retry);
      this.drop();
    },
    connect() {
      const socket = new page.WebSocket(`wss://${this._suggestedHost}/socket.io/websocket`);
      this.socket = socket;
      socket.addEventListener('open', () => {
        if (this.socket !== socket) return;
        this.connected = true;
        if (this.replaying) restoreReplay();
      });
      socket.addEventListener('close', () => {
        if (this.socket === socket) this.retry = setTimeout(() => this.connect(), 5000);
      });
    },
    send(message) {
      if (this.connected) reached.push([this._suggestedHost, JSON.parse(message).m]);
      return this.connected;
    },
  };
  page.WSBackendConnection = connection;
  const send = (m, ...p) => connection.send(JSON.stringify({ m, p }));
  function restoreReplay() {
    send('replay_create_session', 'rs_1');
    if (connection.started) setTimeout(() => {
      assert.ok(connection.connected, 'replay restored on an open connection');
      send('replay_reset', 'rs_1', 'reset', POINT);
    }, 0);
  }
  if (!connection.connected) connection.connect();
  return {
    network,
    connection,
    send,
    restoreReplay,
    reached: method => reached.filter(([, name]) => name === method).map(([host]) => host),
    cut(...hosts) {
      hosts.forEach(host => { network[host] = false; });
      connection.drop();
      connection.connect();
    },
    wait(milliseconds) {
      for (let passed = 0; passed < milliseconds; passed += 100) mock.timers.tick(100);
    },
  };
}

function startReplay() {
  const page = openPage();
  page.connection.replaying = true;
  page.restoreReplay();
  page.wait(1000);
  page.connection.started = true;
  page.restoreReplay();
  page.wait(1000);
  assert.deepStrictEqual(page.reached('replay_reset'), [REPLAY]);
  return page;
}

for (const seconds of [4, 12, 17, 20, 28, 60]) {
  withTimers(`Replay comes back after ${seconds} s without network`, () => {
    const page = startReplay();
    page.cut('live', 'replay', 'page');
    page.wait(seconds * 1000);
    page.network.live = page.network.replay = page.network.page = true;
    page.wait(30000);
    assert.strictEqual(page.connection._suggestedHost, REPLAY);
    assert.deepStrictEqual(page.reached('replay_reset'), [REPLAY, REPLAY]);
  });
}

withTimers('unreachable replay server ends on the live server and refuses the start point', () => {
  const page = startReplay();
  page.cut('replay');
  page.wait(40000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.deepStrictEqual(page.reached('replay_reset').slice(-1), [LIVE], 'request reaches the socket that refuses it');
});

withTimers('Replay opened without a reachable server leaves the live chart alone after one try', () => {
  const page = openPage();
  page.network.replay = false;
  page.send('replay_create_session', 'rs_1');
  page.wait(17000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  page.send('replay_create_session', 'rs_2');
  page.wait(10000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.ok(page.connection.connected);
});

withTimers('Replay closed right after opening keeps the live server', () => {
  const page = openPage();
  page.send('replay_create_session', 'rs_1');
  page.send('replay_delete_session', 'rs_1');
  page.wait(1000);
  assert.strictEqual(page.connection._suggestedHost, LIVE);
  assert.ok(page.connection.connected);
});

for (const [name, live, milliseconds] of [['refused', false, 1000], ['silent', 'silent', 2500]]) {
  withTimers(`${name} live server hands the chart to the page server`, () => {
    const page = openPage({ live });
    page.wait(milliseconds);
    assert.strictEqual(page.connection.getHost(), PAGE);
    assert.ok(page.connection.connected);
    page.wait(60000);
    assert.strictEqual(page.connection.getHost(), PAGE, 'the live server is still unreachable');
    page.network.live = true;
    page.wait(31000);
    assert.strictEqual(page.connection.getHost(), LIVE);
    assert.ok(page.connection.connected);
  });
}

withTimers('live server lost while the chart is open hands it to the page server', () => {
  const page = openPage();
  page.cut('live');
  page.wait(1000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
});

withTimers('short interruption keeps the live server', () => {
  const page = openPage({ connectMs: 4000 });
  page.cut();
  page.wait(10000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
});

withTimers('live server that answers late gets the chart back once', () => {
  const page = openPage({ liveConnectMs: 5000 });
  page.cut();
  page.wait(2500);
  assert.strictEqual(page.connection.getHost(), PAGE);
  let interruptions = 0;
  const { disconnect } = page.connection;
  page.connection.disconnect = function () {
    if (this.connected) interruptions++;
    disconnect.call(this);
  };
  page.wait(600000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
  assert.strictEqual(interruptions, 1);
});

withTimers('silent live server still hands over on a slow network', () => {
  const page = openPage({ live: 'silent', connectMs: 8000 });
  page.wait(18000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
});

withTimers('slow connection still opens', () => {
  const page = openPage({ live: 'silent', page: 'silent' });
  page.wait(5000);
  page.network.live = page.network.page = true;
  page.network.connectMs = 15000;
  page.wait(60000);
  assert.ok(page.connection.connected);
});

withTimers('chart comes back after both servers were unreachable', () => {
  const page = openPage({ live: false, page: false });
  page.wait(20000);
  page.network.live = page.network.page = true;
  page.wait(40000);
  assert.strictEqual(page.connection.getHost(), LIVE);
  assert.ok(page.connection.connected);
});

withTimers('Replay on the page server keeps its server and returns there', () => {
  const page = openPage({ live: false });
  page.wait(10000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  page.connection.replaying = true;
  page.send('replay_create_session', 'rs_1');
  page.wait(1000);
  page.network.live = true;
  page.wait(60000);
  assert.strictEqual(page.connection.getHost(), REPLAY);
  page.network.live = page.connection.replaying = false;
  page.send('replay_delete_session', 'rs_1');
  page.wait(1000);
  assert.strictEqual(page.connection.getHost(), PAGE);
  assert.ok(page.connection.connected);
  page.network.live = true;
  page.wait(31000);
  assert.strictEqual(page.connection.getHost(), LIVE);
});

for (const [name, replaySymbol, plainSymbol] of [
  ['a Renko chart', '={"inputs":{"style":"ATR"},"symbol":{"replay":"rs_1","symbol":{"symbol":"FX:EURUSD"}},"type":"Renko!"}', '={"inputs":{"style":"ATR"},"symbol":{"symbol":"FX:EURUSD"},"type":"Renko!"}'],
  ['a symbol without options', '={"replay":"rs_1","symbol":{"symbol":"FX:EURUSD"}}', 'FX:EURUSD'],
]) {
  withTimers(`live server socket refuses the start point for ${name}`, () => {
    const { received, send } = openChart(LIVE);
    send('resolve_symbol', 'cs_1', 'sym_1', replaySymbol);
    send('replay_reset', 'rs_1', 'reset', POINT);
    mock.timers.tick(10);
    assert.deepStrictEqual(received.map(message => Object.keys(JSON.parse(message.p[3]).bad_resolutions)), [[plainSymbol]]);
  });
}

withTimers('live server socket refuses each start point of a session once', () => {
  const { received, send } = openChart(LIVE);
  send('replay_reset', 'rs_1', 'reset_1', POINT);
  mock.timers.tick(10);
  send('replay_reset', 'rs_1', 'reset_2', POINT);
  send('replay_reset', 'rs_1', 'reset_3', POINT + 60);
  send('replay_reset', 'rs_2', 'reset_4', POINT);
  mock.timers.tick(10);
  assert.deepStrictEqual(received.map(message => message.p[1]), ['reset_1', 'reset_3', 'reset_4']);
});

withTimers('live server socket sends every series request at once', () => {
  const chart = openChart(LIVE);
  chart.send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  chart.send('modify_series', 'cs_1', 's1', 't2', 'sym_1', '60', '');
  chart.send('modify_series', 'cs_1', 's1', 't3', 'sym_2', '60', '');
  assert.deepStrictEqual(chart.sent('modify_series').map(message => message.p[3]), ['sym_1', 'sym_2']);
});

withTimers('live server socket refuses the start point for every replay symbol', () => {
  const { socket, received, send } = openChart(LIVE);
  send('replay_create_session', 'rs_1');
  send('replay_get_depth', 'rs_1', 'depth', LIVE_SYMBOL, '1D');
  send('replay_reset', 'rs_1', 'reset', POINT);
  send('resolve_symbol', 'cs_1', 'sym_1', REPLAY_SYMBOL);
  mock.timers.tick(10);
  assert.deepStrictEqual(socket.sent.map(message => message.m), ['resolve_symbol']);
  assert.deepStrictEqual(received, [
    { m: 'replay_depth', p: ['rs_1', 'depth', 0, 'limit'] },
    { m: 'replay_error', p: ['rs_1', 'reset', 'point_too_deep', JSON.stringify({ point: POINT, bad_resolutions: { [LIVE_SYMBOL]: '12M' } })] },
  ]);
});
