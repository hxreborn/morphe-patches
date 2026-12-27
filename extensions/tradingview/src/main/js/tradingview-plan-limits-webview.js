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
  if (window.hxPlanLimits) return;
  window.hxPlanLimits = true;
  var CHART_HOST = 'widgetdata.tradingview.com';
  var REPLAY_HOST = 'history-data.tradingview.com';
  var BACKUP_HOST_DELAY_MS = 1500;
  var HOST_RETRY_MS = 30000;
  var REPLAY_SESSION_TIMEOUT_MS = 15000;
  var REPLAY_ANSWER_TIMEOUT_MS = 5000;
  var REPLAY_CONNECT_DELAY_MS = 100;
  var RELATED_UPDATES_WINDOW_MS = 250;
  var REPLAY_PREFIX = '{"m":"replay_';
  var REPLAY_CREATE_PREFIX = '{"m":"replay_create_session"';
  var REPLAY_DELETE_PREFIX = '{"m":"replay_delete_session"';
  var SERVER_LIMITED_FEATURES = [
    'BAR_REPLAY_1S', 'BAR_REPLAY_1T',
    'SERVER_SIDE_ALERTS', 'NEWS_ALERTS', 'ALERTS_AI_CREATION', 'ALERTS_MULTICONDITIONS', 'ALERTS_ON_SECONDS',
    'ALERTS_NO_EXPIRATION', 'ALERTS_WEBHOOK', 'ALERTS_ON_EARNINGS', 'ALERTS_ON_FUNDAMENTAL_METRICS',
    'MULTIPLE_WATCHLISTS', 'IMPORT_WATCHLISTS', 'WATCHLIST_SYMBOLS',
    'MULTICOLOR_FLAGGED_SYMBOLS', 'MULTIFLAGGED_SYMBOLS_LISTS'
  ];
  var serverIntradayReplayPlans = {};
  var NativeWebSocket = window.WebSocket;
  var FRAME = '~m~';
  var LOOKBACK_BARS = 1500;
  var FULL_HISTORY_RANGE = 'r,0:1';
  var LONGEST_RESOLUTION = '12M';
  var DEPTH_SESSION_PREFIX = 'hx_depth_';
  var LOCAL_COMMANDS = ['replay_step', 'replay_start', 'replay_stop', 'replay_reset'];
  function localReplaySeconds(resolution) {
    var plan = (window.user && window.user.pro_plan) || 'free';
    if (serverIntradayReplayPlans[plan] || !/^\d+$/.test(resolution)) return 0;
    return Number(resolution) * 60;
  }
  function decodeFrames(data) {
    var bodies = [];
    while (data) {
      var end = data.indexOf(FRAME, FRAME.length);
      var length = Number(data.substring(FRAME.length, end));
      if (data.indexOf(FRAME) !== 0 || end < 0 || !(length >= 0) || end + FRAME.length + length > data.length) return null;
      bodies.push(data.substr(end + FRAME.length, length));
      data = data.substring(end + FRAME.length + length);
    }
    return bodies;
  }
  function encodeFrames(bodies) {
    var data = '';
    for (var i = 0; i < bodies.length; i++) data += FRAME + bodies[i].length + FRAME + bodies[i];
    return data;
  }
  function frame(method, params) {
    return encodeFrames([JSON.stringify({m: method, p: params})]);
  }
  function filterFrames(data, keep) {
    var bodies = decodeFrames(data);
    if (!bodies) return data;
    var kept = [];
    for (var i = 0; i < bodies.length; i++) {
      var message = bodies[i].charAt(0) === '{' ? parseMessage(bodies[i]) : null;
      var body = message ? keep(message, bodies[i]) : bodies[i];
      if (body) kept.push(body);
    }
    return encodeFrames(kept);
  }
  function parseMessage(body) {
    try { return originalParse(body); } catch (e) { return null; }
  }
  function attachLocalReplay(socket, isChartHost) {
    var nativeSend = socket.send;
    var nativeOnMessageSetter = Object.getOwnPropertyDescriptor(NativeWebSocket.prototype, 'onmessage').set;
    var pageOnMessage = null;
    var replayPoints = {};
    var replaySymbols = {};
    var autoplayTimers = {};
    var localCharts = {};
    var chartResolutions = {};
    var depthRequests = {};
    var seriesAwaitingPoint = {};
    var playingOnServer = {};
    var refusedPoints = {};
    var heldUpdates = [];
    var releaseTimer = null;
    var releasedAt = 0;
    var closed = false;
    function deliver(method, params) {
      if (!closed && pageOnMessage) pageOnMessage.call(socket, {data: frame(method, params)});
    }
    function deliverLater(method, params) {
      setTimeout(function () { deliver(method, params); }, 0);
    }
    function sendToServer(method, params) {
      nativeSend.call(socket, frame(method, params));
    }
    function hasLocalRequests() {
      for (var chart in localCharts) return true;
      for (var request in depthRequests) return true;
      return false;
    }
    function sessionCharts(session) {
      var charts = [];
      for (var id in localCharts) if (localCharts[id].session === session) charts.push(localCharts[id]);
      return charts;
    }
    function deleteChartSession(session) {
      delete localCharts[session];
      delete chartResolutions[session];
      delete seriesAwaitingPoint[session];
      var prefix = session + '|';
      for (var key in replaySymbols) if (key.indexOf(prefix) === 0) delete replaySymbols[key];
    }
    function deleteReplaySession(session) {
      stopAutoplay(session);
      delete autoplayTimers[session];
      delete playingOnServer[session];
      for (var id in seriesAwaitingPoint) {
        if (seriesAwaitingPoint[id].replaySession !== session) continue;
        requestLiveSeries(id);
        delete seriesAwaitingPoint[id];
      }
      delete replayPoints[session];
      for (var key in replaySymbols) if (replaySymbols[key].session === session) delete replaySymbols[key];
      sessionCharts(session).forEach(function (chart) { delete localCharts[chart.id]; });
    }
    function firstIndex(chart) {
      var first = Infinity;
      for (var index in chart.times) first = Math.min(first, Number(index));
      return first;
    }
    function cutIndex(chart) {
      var point = replayPoints[chart.session];
      var cut = -Infinity;
      for (var index in chart.times) {
        if (chart.times[index] + chart.seconds - 1 <= point) cut = Math.max(cut, Number(index));
      }
      return cut === -Infinity ? Math.min(0, firstIndex(chart)) - 1 : cut;
    }
    function storeAndTrimRows(chart, objects, cut) {
      for (var id in objects) {
        var object = objects[id];
        if (object.plots) chart.drawingPoints[id] = object;
        var key = object.s ? 's' : object.st ? 'st' : null;
        if (!key) continue;
        var stored = chart.objects[id] || (chart.objects[id] = {key: key, rows: {}, meta: {}});
        for (var field in object) if (field !== key && field !== 'lbs') stored.meta[field] = object[field];
        var shown = [];
        for (var r = 0; r < object[key].length; r++) {
          var row = object[key][r];
          stored.rows[row.i] = row;
          if (row.i <= cut) shown.push(row);
        }
        object[key] = shown;
        delete object.lbs;
      }
    }
    function reindexRows(chart, indexDiff) {
      for (var id in chart.objects) {
        var rows = chart.objects[id].rows;
        var moved = [];
        indexDiff.forEach(function (change) {
          var row = rows[change[0]];
          if (!row) return;
          delete rows[change[0]];
          row.i = change[1];
          moved.push(row);
        });
        moved.forEach(function (row) { rows[row.i] = row; });
      }
    }
    function recordTimescale(chart, scale) {
      if (!scale || typeof scale.index !== 'number') return;
      if (scale.index_diff) reindexRows(chart, scale.index_diff);
      if (scale.changes) for (var k = 0; k < scale.changes.length; k++) chart.times[scale.index + k] = scale.changes[k];
      if (scale.marks) scale.marks.forEach(function (mark) { chart.marks[mark[2]] = mark; });
      chart.zoffset = scale.zoffset || 0;
    }
    function trimTimescale(scale, cut) {
      if (!scale) return;
      if (scale.index > cut + 1) {
        scale.index = cut + 1;
        scale.changes = [];
      } else if (scale.changes) {
        scale.changes = scale.changes.slice(0, cut + 1 - scale.index);
      }
      if (scale.marks) scale.marks = scale.marks.filter(function (mark) { return mark[2] <= cut; });
    }
    function requestLocalDepth(params) {
      if (!localReplaySeconds(params[3]) || Object.values(chartResolutions).indexOf(params[3]) < 0) return false;
      var depthSession = DEPTH_SESSION_PREFIX + params[1];
      depthRequests[depthSession] = params;
      sendToServer('chart_create_session', [depthSession, '']);
      sendToServer('resolve_symbol', [depthSession, 'symbol', params[2]]);
      sendToServer('create_series', [depthSession, 'series', 's1', 'symbol', params[3], 1, FULL_HISTORY_RANGE]);
      setTimeout(function () { if (depthRequests[depthSession] === params) finishLocalDepth(depthSession, null); }, REPLAY_ANSWER_TIMEOUT_MS);
      return true;
    }
    function answerLocalDepth(depthSession, message) {
      if (!depthRequests[depthSession]) return;
      var firstTime = message.m === 'timescale_update' && message.p[2] && message.p[2].changes && message.p[2].changes[0];
      if (firstTime || /(_error|series_completed)$/.test(message.m)) finishLocalDepth(depthSession, firstTime);
    }
    function finishLocalDepth(depthSession, firstTime) {
      var params = depthRequests[depthSession];
      delete depthRequests[depthSession];
      sendToServer('chart_delete_session', [depthSession]);
      if (firstTime) deliverLater('replay_depth', [params[0], params[1], firstTime + localReplaySeconds(params[3]), 'limit']);
      else sendToServer('replay_get_depth', params);
    }
    function hasPoints(scale) {
      return !!scale && ['changes', 'marks', 'index_diff'].some(function (field) { return scale[field] && scale[field].length; });
    }
    function filterIncoming(message, body) {
      var params = message.p;
      if (message.m === 'replay_point') {
        if (autoplayTimers[params[0]]) return null;
        replayPoints[params[0]] = params[1];
        requestAwaitingSeries(params[0]);
      }
      if ((message.m === 'replay_ok' || message.m === 'replay_error') && params[1] === 'hx_sync') return null;
      if (params && String(params[0]).indexOf(DEPTH_SESSION_PREFIX) === 0) {
        answerLocalDepth(params[0], message);
        return null;
      }
      var chart = params && localCharts[params[0]];
      if (!chart) return body;
      if (message.m === 'symbol_resolved' && String(params[1]).indexOf('hx_') === 0) return null;
      if (message.m === 'series_timeframe' || message.m === 'tickmark_update') return null;
      if (message.m === 'series_completed') {
        if (params[2] === 'streaming') params[2] = 'replay';
        if (chart.cutSeriesPending) setTimeout(function () { deliverCutSeries(chart); }, 0);
      } else if (message.m === 'timescale_update' || message.m === 'du') {
        var scale = message.m === 'timescale_update' ? params[2] : null;
        recordTimescale(chart, scale);
        var cut = cutIndex(chart);
        var hadPoints = hasPoints(scale);
        trimTimescale(scale, cut);
        storeAndTrimRows(chart, params[1], cut);
        if (hadPoints && !hasPoints(scale)) {
          message.m = 'du';
          message.p = params.slice(0, 2);
        }
      } else {
        return body;
      }
      return JSON.stringify(message);
    }
    function deliverRange(chart, from, to, includeGraphics) {
      var start = Math.max(from, firstIndex(chart));
      var objects = {};
      for (var id in chart.objects) {
        var stored = chart.objects[id];
        var rows = [];
        for (var i = start; i <= to; i++) if (stored.rows[i]) rows.push(stored.rows[i]);
        if (!rows.length) continue;
        var object = {};
        for (var field in stored.meta) object[field] = stored.meta[field];
        if (!includeGraphics) object.ns = {d: '', indexes: 'nochange'};
        object[stored.key] = rows;
        objects[id] = object;
      }
      var changes = [];
      var marks = [];
      for (var t = start; t <= to; t++) {
        changes.push(chart.times[t]);
        if (chart.marks[t]) marks.push(chart.marks[t]);
      }
      deliver('timescale_update', [chart.id, objects, {
        index: start,
        zoffset: chart.zoffset || 0,
        changes: changes,
        marks: marks,
        index_diff: [],
        last_session_switches: {}
      }]);
    }
    function deliverCutSeries(chart) {
      if (localCharts[chart.id] !== chart) return;
      var first = firstIndex(chart);
      chart.cutSeriesPending = first === Infinity;
      if (chart.cutSeriesPending) return;
      var cut = cutIndex(chart);
      if (cut < first) {
        replayPoints[chart.session] = chart.times[first] + chart.seconds - 1;
        deliver('replay_point', [chart.session, replayPoints[chart.session]]);
        sessionCharts(chart.session).forEach(deliverCutSeries);
        return;
      }
      deliver('timescale_update', [chart.id, {}, {index: 0, zoffset: 0, changes: [], marks: [], index_diff: []}]);
      deliverRange(chart, first, cut, true);
      deliver('du', [chart.id, chart.drawingPoints]);
      deliver('series_completed', [chart.id, chart.seriesParams[1], 'replay', chart.seriesParams[2], {rt_update_period: 1}]);
    }
    function stepSession(session) {
      if (!(session in autoplayTimers)) return;
      var charts = sessionCharts(session);
      if (!charts.length || charts.some(function (chart) { return chart.cutSeriesPending; })) return;
      var cuts = charts.map(cutIndex);
      var next = Infinity;
      for (var c = 0; c < charts.length; c++) {
        var nextTime = charts[c].times[cuts[c] + 1];
        if (nextTime !== undefined) next = Math.min(next, nextTime + charts[c].seconds - 1);
      }
      if (next === Infinity) {
        stopAutoplay(session);
        deliver('replay_data_end', [session]);
        return;
      }
      replayPoints[session] = next;
      for (var k = 0; k < charts.length; k++) {
        var after = cutIndex(charts[k]);
        if (after > cuts[k]) deliverRange(charts[k], cuts[k] + 1, after, false);
      }
      deliver('replay_point', [session, next]);
    }
    function stopAutoplay(session) {
      if (autoplayTimers[session]) clearInterval(autoplayTimers[session]);
      autoplayTimers[session] = null;
    }
    function localRange(seconds, point) {
      return 'r,' + (point - seconds * LOOKBACK_BARS) + ':' + point;
    }
    function reloadChart(chart) {
      var range = localRange(chart.seconds, replayPoints[chart.session]);
      if (chart.range !== range) {
        chart.range = range;
        chart.cutSeriesPending = true;
        sendToServer('modify_series', chart.seriesParams.slice(0, 5).concat(range));
      } else if (!chart.cutSeriesPending) {
        setTimeout(function () {
          deliver('series_loading', chart.seriesParams.slice(0, 3));
          deliverCutSeries(chart);
        }, 0);
      }
    }
    function resolvePlainSymbol(chartSession, symbolId) {
      var replay = replaySymbols[chartSession + '|' + symbolId];
      var plainId = 'hx_' + symbolId;
      if (!replay.plainSymbolResolved) {
        replay.plainSymbolResolved = true;
        sendToServer('resolve_symbol', [chartSession, plainId, '=' + JSON.stringify(replay.symbol)]);
      }
      return plainId;
    }
    function requestLocalSeries(params, isCreate) {
      var chartSession = params[0];
      var awaiting = seriesAwaitingPoint[chartSession];
      var replacesCreate = !isCreate && !!awaiting && awaiting.isCreate;
      if (replacesCreate) {
        isCreate = true;
        params = params.slice(0, 5).concat(awaiting.params[5], params[5]);
      }
      chartResolutions[chartSession] = params[4];
      var symbolId = params[3];
      var replay = replaySymbols[chartSession + '|' + symbolId];
      var seconds = localReplaySeconds(params[4]);
      delete seriesAwaitingPoint[chartSession];
      if (!replay || !seconds) {
        delete localCharts[chartSession];
        if (replacesCreate) sendToServer('create_series', params);
        return replacesCreate;
      }
      if (replayPoints[replay.session] === undefined) {
        var pending = {replaySession: replay.session, params: params, isCreate: isCreate};
        seriesAwaitingPoint[chartSession] = pending;
        setTimeout(function () { if (seriesAwaitingPoint[chartSession] === pending) requestLiveSeries(chartSession); }, REPLAY_ANSWER_TIMEOUT_MS);
        return true;
      }
      if (!(replay.session in autoplayTimers)) autoplayTimers[replay.session] = null;
      var range = localRange(seconds, replayPoints[replay.session]);
      var seriesParams = params.slice();
      seriesParams[3] = resolvePlainSymbol(chartSession, symbolId);
      seriesParams[isCreate ? 6 : 5] = range;
      localCharts[chartSession] = {id: chartSession, session: replay.session, seconds: seconds, seriesParams: seriesParams, range: range,
        times: {}, objects: {}, marks: {}, drawingPoints: {}, cutSeriesPending: true};
      sendToServer(isCreate ? 'create_series' : 'modify_series', seriesParams);
      return true;
    }
    function requestLiveSeries(chartSession) {
      var series = seriesAwaitingPoint[chartSession];
      var liveParams = series.params.slice();
      liveParams[3] = resolvePlainSymbol(chartSession, series.params[3]);
      sendToServer(series.isCreate ? 'create_series' : 'modify_series', liveParams);
      if (series.isCreate) series.params = series.params.slice(0, 5).concat(series.params[6]);
      series.isCreate = false;
    }
    function requestAwaitingSeries(replaySession) {
      for (var id in seriesAwaitingPoint) {
        var series = seriesAwaitingPoint[id];
        if (series.replaySession === replaySession) requestLocalSeries(series.params, series.isCreate);
      }
    }
    function isLiveUpdate(body) {
      return body.indexOf('{"m":"du"') === 0 && body.indexOf('"plots"') < 0 && !Object.keys(replaySymbols).length;
    }
    function isIndependentOfUpdates(body) {
      return body.indexOf('~h~') === 0 || body.indexOf('{"m":"qsd"') === 0;
    }
    function takeHeldUpdates() {
      clearTimeout(releaseTimer);
      releaseTimer = null;
      return heldUpdates.splice(0);
    }
    function releaseHeldUpdates() {
      var updates = takeHeldUpdates();
      releasedAt = Date.now();
      if (pageOnMessage) pageOnMessage.call(socket, {data: encodeFrames(updates)});
    }
    function paceUpdates(data) {
      var bodies = decodeFrames(data);
      if (!bodies) return data;
      var interval = window.hxChartRefreshMs || 0;
      var now = Date.now();
      var ready = [];
      bodies.forEach(function (body) {
        if (isIndependentOfUpdates(body)) ready.push(body);
        else if (isLiveUpdate(body)) heldUpdates.push(body);
        else {
          ready = ready.concat(takeHeldUpdates(), body);
          releasedAt = now;
        }
      });
      if (heldUpdates.length) {
        var elapsed = now - releasedAt;
        if (elapsed >= interval) releasedAt = now;
        if (elapsed >= interval || elapsed < RELATED_UPDATES_WINDOW_MS) ready = ready.concat(takeHeldUpdates());
        else if (!releaseTimer) releaseTimer = setTimeout(releaseHeldUpdates, interval - elapsed);
      }
      return encodeFrames(ready);
    }
    function encodeSymbol(symbol) {
      return Object.keys(symbol).length === 1 ? symbol.symbol : '=' + JSON.stringify(symbol);
    }
    function refuseStartPoint(params) {
      if (refusedPoints[params[0]] === params[2]) return;
      refusedPoints[params[0]] = params[2];
      var refusedSymbols = {};
      for (var key in replaySymbols) {
        var replay = replaySymbols[key];
        if (replay.session === params[0]) refusedSymbols[encodeSymbol(replay.symbol)] = LONGEST_RESOLUTION;
      }
      deliver('replay_error', [params[0], params[1], 'point_too_deep', JSON.stringify({point: params[2], bad_resolutions: refusedSymbols})]);
    }
    function filterOutgoing(message, body) {
      var params = message.p || [];
      var method = message.m;
      if (isChartHost && method.indexOf('replay_') === 0) {
        if (method === 'replay_get_depth') deliverLater('replay_depth', [params[0], params[1], 0, 'limit']);
        if (method === 'replay_reset') setTimeout(function () { refuseStartPoint(params); }, 0);
        return null;
      }
      if (method === 'resolve_symbol') {
        var symbol = parseMessage(String(params[2]).substring(1));
        if (symbol && symbol.replay) replaySymbols[params[0] + '|' + params[1]] = {session: symbol.replay, symbol: symbol.symbol};
        if (isChartHost && symbol && symbol.symbol && symbol.symbol.replay) {
          var wrappedReplay = symbol.symbol;
          symbol.symbol = wrappedReplay.symbol;
          replaySymbols[params[0] + '|' + params[1]] = {session: wrappedReplay.replay, symbol: symbol};
        }
        return body;
      }
      if (!isChartHost && (method === 'create_series' || method === 'modify_series')) return requestLocalSeries(params, method === 'create_series') ? null : body;
      var awaiting = seriesAwaitingPoint[params[0]];
      if (method === 'remove_series' && awaiting && awaiting.params[1] === params[1]) {
        delete seriesAwaitingPoint[params[0]];
        if (awaiting.isCreate) return null;
      }
      if (method === 'chart_delete_session') deleteChartSession(params[0]);
      if (method === 'remove_pointset' && localCharts[params[0]]) delete localCharts[params[0]].drawingPoints[params[1]];
      if (method === 'request_more_tickmarks' && localCharts[params[0]]) return null;
      var session = params[0];
      var isLocalSession = session in autoplayTimers;
      if (method === 'replay_get_depth') return requestLocalDepth(params) ? null : body;
      if (method === 'replay_reset') {
        replayPoints[session] = params[2];
        requestAwaitingSeries(session);
      }
      if (method === 'replay_add_series' || method === 'replay_remove_series') {
        if (!localReplaySeconds(params[3])) {
          if (isLocalSession && method === 'replay_add_series') sendToServer('replay_reset', [session, 'hx_sync', replayPoints[session]]);
          return body;
        }
        if (!isLocalSession) autoplayTimers[session] = null;
        deliverLater('replay_ok', [session, params[1]]);
        if (method === 'replay_add_series') {
          deliverLater('replay_resolutions', [session, params[3], params[3]]);
          setTimeout(function () { sessionCharts(session).forEach(deliverCutSeries); }, 0);
        }
        return null;
      }
      if (method === 'replay_delete_session') {
        deleteReplaySession(session);
        return body;
      }
      var stopsLocalReplay = method === 'replay_stop' && !!autoplayTimers[session];
      var handledLocally = isLocalSession && LOCAL_COMMANDS.indexOf(method) >= 0
        && (sessionCharts(session).length > 0 || stopsLocalReplay);
      if (method === 'replay_stop' && playingOnServer[session]) {
        delete playingOnServer[session];
        if (handledLocally) sendToServer('replay_stop', [session, 'hx_sync']);
      }
      if (!handledLocally) {
        if (method === 'replay_start') playingOnServer[session] = true;
        return body;
      }
      deliverLater('replay_ok', [session, params[1]]);
      if (method !== 'replay_step') stopAutoplay(session);
      if (method === 'replay_step') {
        setTimeout(function () { for (var n = 0; n < (params[2] || 1); n++) stepSession(session); }, 0);
      } else if (method === 'replay_start') {
        autoplayTimers[session] = setInterval(function () { stepSession(session); }, params[2] || 1000);
      } else {
        deliverLater('replay_point', [session, replayPoints[session]]);
        if (method === 'replay_reset') sessionCharts(session).forEach(reloadChart);
      }
      return null;
    }
    socket.send = function (data) {
      if (typeof data !== 'string') return nativeSend.apply(socket, arguments);
      var kept;
      try {
        kept = filterFrames(data, filterOutgoing);
      } catch (e) {
        kept = data;
      }
      if (kept) nativeSend.call(socket, kept);
    };
    if (isChartHost) socket.addEventListener('open', function () { sendToServer('set_data_quality', ['high']); });
    socket.addEventListener('close', function () {
      closed = true;
      for (var session in autoplayTimers) stopAutoplay(session);
      replayPoints = {};
      replaySymbols = {};
      autoplayTimers = {};
      localCharts = {};
      chartResolutions = {};
      depthRequests = {};
      seriesAwaitingPoint = {};
      playingOnServer = {};
      takeHeldUpdates();
    });
    Object.defineProperty(socket, 'onmessage', {
      configurable: true,
      get: function () { return pageOnMessage; },
      set: function (handler) {
        pageOnMessage = handler;
        nativeOnMessageSetter.call(socket, handler && function (event) {
          var data = event.data;
          if (typeof data !== 'string' || data.indexOf(FRAME) !== 0) return handler.call(socket, event);
          var isUnfiltered = data.indexOf('"replay_') < 0 && !hasLocalRequests();
          var isPaced = window.hxChartRefreshMs || heldUpdates.length;
          if (isUnfiltered && !isPaced) return handler.call(socket, event);
          var kept;
          try {
            kept = isUnfiltered ? data : filterFrames(data, filterIncoming);
            if (isPaced) kept = paceUpdates(kept);
          } catch (e) {
            kept = data;
          }
          if (kept) handler.call(socket, {data: kept});
        });
      }
    });
  }
  var connection;
  var pageHost = CHART_HOST;
  var backupHostDelayMs = BACKUP_HOST_DELAY_MS;
  function isLiveHost(host) {
    return host === CHART_HOST || host === pageHost;
  }
  function reconnectTo(host) {
    if (connection._suggestedHost === host) return;
    connection._suggestedHost = host;
    connection.disconnect();
    connection.connect();
  }
  function whenHostAnswers(host, delayMs, onAnswer) {
    var probe = null;
    var timer = setTimeout(tryHost, delayMs);
    function tryHost() {
      var startedAt = Date.now();
      if (probe) probe.close();
      probe = new NativeWebSocket('wss://' + host + '/socket.io/websocket');
      probe.addEventListener('open', function () { onAnswer(Date.now() - startedAt); });
      timer = setTimeout(tryHost, HOST_RETRY_MS);
    }
    return function stopTrying() {
      clearTimeout(timer);
      if (probe) probe.close();
    };
  }
  function switchHostWhenUnreachable(socket, host) {
    var otherHost = host === CHART_HOST ? pageHost : CHART_HOST;
    var opened = false;
    var stopTrying = whenHostAnswers(otherHost, backupHostDelayMs, function () {
      if (isAwaited()) reconnectTo(otherHost);
    });
    function isAwaited() {
      return !opened && connection && !connection.isConnected() && connection.getHost() === host;
    }
    socket.addEventListener('open', function () {
      opened = true;
      stopTrying();
    });
    socket.addEventListener('close', function () {
      stopTrying();
      if (!isAwaited()) return;
      if (host === CHART_HOST) reconnectTo(pageHost);
      else connection._suggestedHost = CHART_HOST;
    });
  }
  function returnWhenChartHostAnswers(socket) {
    socket.addEventListener('close', whenHostAnswers(CHART_HOST, HOST_RETRY_MS, function (answerMs) {
      if (connection.getHost() !== pageHost) return;
      backupHostDelayMs = Math.max(BACKUP_HOST_DELAY_MS, 2 * answerMs);
      reconnectTo(CHART_HOST);
    }));
  }
  function ChartWebSocket(url, protocols) {
    var socket = arguments.length > 1 ? new NativeWebSocket(url, protocols) : new NativeWebSocket(url);
    if (String(url).indexOf('/socket.io/websocket') >= 0) {
      try {
        var host = String(url).split('/')[2];
        attachLocalReplay(socket, isLiveHost(host));
        if (isLiveHost(host)) switchHostWhenUnreachable(socket, host);
        if (host === pageHost && host !== CHART_HOST) returnWhenChartHostAnswers(socket);
      } catch (e) {
        return socket;
      }
    }
    return socket;
  }
  ChartWebSocket.prototype = NativeWebSocket.prototype;
  ['CONNECTING', 'OPEN', 'CLOSING', 'CLOSED'].forEach(function (name) { ChartWebSocket[name] = NativeWebSocket[name]; });
  window.WebSocket = ChartWebSocket;
  Object.defineProperty(window, 'WEBSOCKET_HOST', {
    configurable: true,
    get: function () { return CHART_HOST; },
    set: function (host) { pageHost = host; }
  });
  Object.defineProperty(window, 'WSBackendConnection', {
    configurable: true,
    get: function () { return connection; },
    set: function (value) {
      connection = value;
      if (connection && connection.send) routeReplayToReplayHost(connection);
    }
  });
  function routeReplayToReplayHost(backendConnection) {
    var originalSend = backendConnection.send;
    var replayTimer = null;
    var replayRetryAt = 0;
    var replaySessionOpened = false;
    var hostBeforeReplay = CHART_HOST;
    function stopWaitingForReplaySession() {
      clearTimeout(replayTimer);
      replayTimer = null;
    }
    function waitForReplaySession() {
      stopWaitingForReplaySession();
      replayTimer = setTimeout(function () {
        replayTimer = null;
        if (!backendConnection.isConnected() && !replaySessionOpened) replayRetryAt = Date.now() + REPLAY_SESSION_TIMEOUT_MS;
        replaySessionOpened = false;
        reconnectTo(hostBeforeReplay);
      }, REPLAY_SESSION_TIMEOUT_MS);
    }
    function connectToReplayHost() {
      if (backendConnection._suggestedHost === REPLAY_HOST) return;
      hostBeforeReplay = backendConnection._suggestedHost;
      reconnectTo(REPLAY_HOST);
      waitForReplaySession();
      backendConnection.on('disconnect', function () {
        if (backendConnection._suggestedHost === REPLAY_HOST && !replayTimer) waitForReplaySession();
      });
    }
    backendConnection.send = function (message) {
      if (typeof message === 'string') {
        var deletesReplay = message.indexOf(REPLAY_DELETE_PREFIX) === 0;
        if (deletesReplay) {
          replayRetryAt = 0;
          replaySessionOpened = false;
        }
        if (deletesReplay || message.indexOf(REPLAY_CREATE_PREFIX) === 0) stopWaitingForReplaySession();
        if (message.indexOf(REPLAY_PREFIX) === 0 && isLiveHost(backendConnection._suggestedHost)) {
          if (deletesReplay) return true;
          if (Date.now() < replayRetryAt) return originalSend.apply(this, arguments);
          stopWaitingForReplaySession();
          replayTimer = setTimeout(connectToReplayHost, REPLAY_CONNECT_DELAY_MS);
          return true;
        }
        if (message.indexOf(REPLAY_CREATE_PREFIX) === 0) replaySessionOpened = backendConnection.isConnected();
        if (deletesReplay && backendConnection._suggestedHost === REPLAY_HOST) {
          var sent = originalSend.apply(this, arguments);
          setTimeout(function () { reconnectTo(hostBeforeReplay); }, 0);
          return sent;
        }
      }
      return originalSend.apply(this, arguments);
    };
  }
  var originalParse = JSON.parse;
  JSON.parse = function () {
    var plans = originalParse.apply(this, arguments);
    if (!plans || !plans.free || !plans.free.MULTIPLE_CHARTS) return plans;
    var extended = {};
    var planName;
    for (planName in plans) {
      if (plans[planName] && plans[planName].extends) extended[plans[planName].extends] = true;
    }
    var topPlan = null;
    for (planName in plans) {
      if (!extended[planName] && plans[planName] && plans[planName].extends) topPlan = planName;
    }
    if (!topPlan) return plans;
    function resolvedFeatures(name) {
      var chain = [];
      for (var current = name; current && plans[current] && chain.indexOf(current) < 0; current = plans[current].extends) chain.unshift(current);
      var features = {};
      for (var i = 0; i < chain.length; i++) {
        for (var feature in plans[chain[i]]) {
          if (feature !== 'extends') features[feature] = plans[chain[i]][feature];
        }
      }
      return features;
    }
    var topFeatures = resolvedFeatures(topPlan);
    var unlocked = {};
    for (planName in plans) {
      var planFeatures = resolvedFeatures(planName);
      if (planFeatures.BAR_REPLAY_INTRADAY) serverIntradayReplayPlans[planName] = true;
      var copy = {};
      for (var name in topFeatures) copy[name] = topFeatures[name];
      for (var k = 0; k < SERVER_LIMITED_FEATURES.length; k++) {
        var limited = SERVER_LIMITED_FEATURES[k];
        if (limited in planFeatures) copy[limited] = planFeatures[limited];
        else delete copy[limited];
      }
      unlocked[planName] = copy;
    }
    for (planName in unlocked) plans[planName] = unlocked[planName];
    return plans;
  };
})();
