(function () {
  'use strict';

  const API = {
    plugins: '/api/plugins',
    pluginStats: '/api/plugins/stats',
    unregister: (id) => `/api/plugins/unregister/${encodeURIComponent(id)}`,
    installScript: (hostIp, platformUrl, gitUrl) => {
      const params = new URLSearchParams();
      if (hostIp) params.set('hostIp', hostIp);
      if (platformUrl) params.set('platformUrl', platformUrl);
      if (gitUrl) params.set('gitUrl', gitUrl);
      return '/api/plugins/install-script' + (params.toString() ? '?' + params : '');
    },
    unregisterByHost: (hostIp) => `/api/plugins/by-host/${encodeURIComponent(hostIp)}`,
    recordings: '/api/recordings',
    recordingStats: '/api/recordings/stats',
    recordingById: (id) => `/api/recordings/${encodeURIComponent(id)}`,
    recordingsByHost: (ip, limit = 50) =>
      `/api/recordings/host/${encodeURIComponent(ip)}?limit=${limit}`,
    recordingsByPlugin: (id, limit = 50) =>
      `/api/recordings/plugin/${encodeURIComponent(id)}?limit=${limit}`,
  };

  function get(url) {
    return fetch(url).then((r) => {
      if (!r.ok) throw new Error(r.statusText || 'Request failed');
      return r.json();
    });
  }

  function del(url) {
    return fetch(url, { method: 'DELETE' }).then((r) => {
      if (r.status === 404) return { success: false };
      if (!r.ok) throw new Error(r.statusText || 'Request failed');
      return r.json().catch(() => ({}));
    });
  }

  // --- Tabs ---
  document.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      const tab = btn.dataset.tab;
      document.querySelectorAll('.nav-btn').forEach((b) => b.classList.remove('active'));
      document.querySelectorAll('.panel').forEach((p) => p.classList.remove('active'));
      btn.classList.add('active');
      document.getElementById('panel-' + tab).classList.add('active');
      if (tab === 'plugins') loadPluginStats().then(renderPluginStats);
      if (tab === 'recordings') loadRecordingStats().then(renderRecordingStats);
    });
  });

  // --- Plugin stats ---
  function loadPluginStats() {
    return get(API.pluginStats);
  }

  function renderPluginStats(stats) {
    if (!stats) return;
    document.getElementById('plugin-total').textContent = stats.total ?? 0;
    document.getElementById('plugin-active').textContent = stats.active ?? 0;
    document.getElementById('plugin-offline').textContent = stats.offline ?? 0;
  }

  // --- Plugins list ---
  function loadPlugins(hostIp) {
    const url = hostIp
      ? API.plugins + '?hostIp=' + encodeURIComponent(hostIp)
      : API.plugins;
    return get(url);
  }

  function renderPlugins(plugins) {
    const tbody = document.getElementById('plugins-tbody');
    if (!plugins || plugins.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" class="empty">暂无插件</td></tr>';
      return;
    }
    tbody.innerHTML = plugins
      .map((p) => {
        const host = p.hostInfo
          ? [p.hostInfo.ipAddress, p.hostInfo.hostname].filter(Boolean).join(' / ') || '—'
          : '—';
        const lastHb = p.lastHeartbeat
          ? new Date(p.lastHeartbeat).toLocaleString('zh-CN')
          : '—';
        const statusClass = (p.status === 'ACTIVE') ? 'badge-active' : 'badge-offline';
        return (
          '<tr>' +
          '<td><code>' + escapeHtml(p.pluginInstanceId || '') + '</code></td>' +
          '<td>' + escapeHtml(p.pluginName || '') + '</td>' +
          '<td>' + escapeHtml(p.version || '') + '</td>' +
          '<td>' + escapeHtml(host) + '</td>' +
          '<td><span class="badge ' + statusClass + '">' + escapeHtml(p.status || '') + '</span></td>' +
          '<td class="time-cell">' + escapeHtml(lastHb) + '</td>' +
          '<td><button type="button" class="btn btn-danger btn-sm btn-unregister" data-id="' + escapeAttr(p.pluginInstanceId) + '">解绑</button></td>' +
          '</tr>'
        );
      })
      .join('');

    tbody.querySelectorAll('.btn-unregister').forEach((b) => {
      b.addEventListener('click', () => {
        const id = b.dataset.id;
        if (!id || !confirm('确定解绑该插件？')) return;
        del(API.unregister(id)).then((res) => {
          if (res && res.success) {
            refreshPlugins();
            loadPluginStats().then(renderPluginStats);
          } else {
            alert('解绑失败：' + (res && res.error ? res.error : '插件不存在'));
          }
        }).catch((e) => alert('解绑失败：' + e.message));
      });
    });
  }

  function refreshPlugins() {
    const hostIp = document.getElementById('filter-host-ip').value.trim();
    const tbody = document.getElementById('plugins-tbody');
    tbody.innerHTML = '<tr><td colspan="7" class="empty">加载中…</td></tr>';
    loadPlugins(hostIp || null)
      .then(renderPlugins)
      .catch(() => {
        tbody.innerHTML = '<tr><td colspan="7" class="empty">加载失败</td></tr>';
      });
  }

  document.getElementById('btn-refresh-plugins').addEventListener('click', refreshPlugins);
  document.getElementById('filter-host-ip').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') refreshPlugins();
  });

  // --- 指定 IP 安装：从 Git 拉取代码并生成在目标机器上执行的安装脚本 ---
  document.getElementById('btn-generate-install').addEventListener('click', () => {
    const hostIp = document.getElementById('install-host-ip').value.trim();
    const platformUrl = document.getElementById('install-platform-url').value.trim();
    const gitUrl = document.getElementById('install-git-url').value.trim();
    const url = API.installScript(hostIp || null, platformUrl || null, gitUrl || null);
    const pre = document.getElementById('install-script-output');
    pre.textContent = '生成中…';
    fetch(url)
      .then((r) => {
        if (!r.ok) throw new Error(r.statusText);
        return r.text();
      })
      .then((text) => {
        pre.textContent = text;
      })
      .catch((e) => {
        pre.textContent = '获取失败：' + e.message;
      });
  });

  // --- 指定 IP 卸载 ---
  document.getElementById('btn-uninstall-by-host').addEventListener('click', () => {
    const hostIp = document.getElementById('uninstall-host-ip').value.trim();
    const resultEl = document.getElementById('uninstall-result');
    resultEl.hidden = true;
    if (!hostIp) {
      resultEl.textContent = '请填写主机 IP';
      resultEl.className = 'result-msg error';
      resultEl.hidden = false;
      return;
    }
    del(API.unregisterByHost(hostIp))
      .then((res) => {
        resultEl.hidden = false;
        if (res && res.success) {
          resultEl.textContent = res.message || '已卸载 ' + (res.unregisteredCount || 0) + ' 个插件';
          resultEl.className = 'result-msg success';
          refreshPlugins();
          loadPluginStats().then(renderPluginStats);
        } else {
          resultEl.textContent = '操作失败';
          resultEl.className = 'result-msg error';
        }
      })
      .catch((e) => {
        resultEl.textContent = '请求失败：' + e.message;
        resultEl.className = 'result-msg error';
        resultEl.hidden = false;
      });
  });

  // --- Recordings ---
  function loadRecordingStats() {
    return get(API.recordingStats);
  }

  function renderRecordingStats(stats) {
    if (!stats) return;
    document.getElementById('rec-total').textContent = stats.totalCount ?? 0;
  }

  function loadRecordings() {
    const hostIp = document.getElementById('filter-rec-host').value.trim();
    const pluginId = document.getElementById('filter-rec-plugin').value.trim();
    if (hostIp) return get(API.recordingsByHost(hostIp));
    if (pluginId) return get(API.recordingsByPlugin(pluginId));
    return get(API.recordings + '?limit=50');
  }

  function renderRecordings(list) {
    const tbody = document.getElementById('recordings-tbody');
    if (!list || list.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" class="empty">暂无录制数据</td></tr>';
      return;
    }
    tbody.innerHTML = list
      .map((r) => {
        const time = r.timestamp
          ? new Date(r.timestamp).toLocaleString('zh-CN')
          : (r.receivedTime ? new Date(r.receivedTime).toLocaleString('zh-CN') : '—');
        const host = r.hostInfo && r.hostInfo.ipAddress ? r.hostInfo.ipAddress : '—';
        const req = r.request
          ? (r.request.method || '') + ' ' + (r.request.uri || '')
          : '—';
        const status = r.response ? r.response.status : '—';
        return (
          '<tr>' +
          '<td class="time-cell">' + escapeHtml(time) + '</td>' +
          '<td><code>' + escapeHtml((r.traceId || '').slice(0, 12)) + '…</code></td>' +
          '<td>' + escapeHtml(host) + '</td>' +
          '<td class="req-cell">' + escapeHtml(req) + '</td>' +
          '<td>' + escapeHtml(String(status)) + '</td>' +
          '<td><button type="button" class="btn btn-primary btn-sm link btn-detail" data-id="' + escapeAttr(r.id) + '">详情</button></td>' +
          '</tr>'
        );
      })
      .join('');

    tbody.querySelectorAll('.btn-detail').forEach((b) => {
      b.addEventListener('click', () => {
        const id = b.dataset.id;
        if (!id) return;
        get(API.recordingById(id)).then(showDetailModal).catch((e) => alert('加载失败：' + e.message));
      });
    });
  }

  function queryRecordings() {
    const tbody = document.getElementById('recordings-tbody');
    tbody.innerHTML = '<tr><td colspan="6" class="empty">加载中…</td></tr>';
    loadRecordings()
      .then(renderRecordings)
      .catch(() => {
        tbody.innerHTML = '<tr><td colspan="6" class="empty">加载失败</td></tr>';
      });
    loadRecordingStats().then(renderRecordingStats);
  }

  document.getElementById('btn-load-recordings').addEventListener('click', queryRecordings);

  // --- Detail modal ---
  function showDetailModal(rec) {
    if (!rec) return;
    
    const req = rec.request || {};
    const res = rec.response || {};
    const reqText = JSON.stringify(
      {
        method: req.method,
        uri: req.uri,
        queryString: req.queryString,
        headers: req.headers,
        body: req.body,
      },
      null,
      2
    );
    const resText = JSON.stringify(
      { status: res.status, headers: res.headers, body: res.body },
      null,
      2
    );
    document.getElementById('detail-request').textContent = reqText || '(无)';
    document.getElementById('detail-response').textContent = resText || '(无)';

    const rpcWrap = document.getElementById('detail-rpc-wrap');
    const rpcPre = document.getElementById('detail-rpc');
    if (rec.subInvocations && rec.subInvocations.length > 0) {
      rpcWrap.style.display = 'block';
      rpcPre.textContent = JSON.stringify(rec.subInvocations, null, 2);
    } else {
      rpcWrap.style.display = 'none';
    }

    const overlay = document.getElementById('modal-overlay');
    overlay.hidden = false;
    // 防止背景滚动
    document.body.style.overflow = 'hidden';
  }

  function hideDetailModal() {
    const overlay = document.getElementById('modal-overlay');
    overlay.hidden = true;
    // 恢复背景滚动
    document.body.style.overflow = '';
  }

  // 关闭按钮事件
  document.getElementById('modal-close').addEventListener('click', hideDetailModal);
  
  // 点击背景关闭
  document.getElementById('modal-overlay').addEventListener('click', (e) => {
    if (e.target.id === 'modal-overlay') {
      hideDetailModal();
    }
  });
  
  // ESC键关闭
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      const overlay = document.getElementById('modal-overlay');
      if (!overlay.hidden) {
        hideDetailModal();
      }
    }
  });

  function escapeHtml(s) {
    if (s == null) return '';
    const div = document.createElement('div');
    div.textContent = s;
    return div.innerHTML;
  }

  function escapeAttr(s) {
    if (s == null) return '';
    return String(s)
      .replace(/&/g, '&amp;')
      .replace(/"/g, '&quot;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }

  // --- Init ---
  loadPluginStats().then(renderPluginStats);
  refreshPlugins();
})();
