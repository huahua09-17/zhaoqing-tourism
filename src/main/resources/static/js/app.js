/* 肇庆文旅 · 山水砚都 —— 交互脚本
   包含智能导游「小庆」对话、CSRF 处理与通用交互 */
(function () {
  'use strict';

  function csrfHeaders() {
    var token = document.querySelector('meta[name="_csrf"]');
    var header = document.querySelector('meta[name="_csrf_header"]');
    var h = {};
    if (token && header) h[header.content] = token.content;
    return h;
  }

  function escapeHtml(s) {
    return String(s == null ? '' : s)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  window.guideAsk = function (question, btn) {
    var box = document.getElementById('chatMessages');
    if (!box) return;
    var q = (question || '').trim();
    if (!q) return;

    // 渲染用户消息
    var userMsg = document.createElement('div');
    userMsg.className = 'msg user';
    userMsg.innerHTML = '<div class="avatar" style="background:#dfe9e6;display:grid;place-items:center;font-weight:700;color:#0f6f66">我</div>' +
      '<div><div class="bubble">' + escapeHtml(q) + '</div></div>';
    box.appendChild(userMsg);
    box.scrollTop = box.scrollHeight;
    if (btn) btn.disabled = true;

    var thinking = document.createElement('div');
    thinking.className = 'msg bot';
    thinking.innerHTML = '<img class="avatar" src="/images/xiaoqing.svg" alt="小庆">' +
      '<div><div class="bubble">小庆正在为您检索砚都知识库…</div></div>';
    box.appendChild(thinking);
    box.scrollTop = box.scrollHeight;

    var headers = Object.assign({'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'}, csrfHeaders());
    fetch('/guide/ask', {
      method: 'POST',
      headers: headers,
      body: 'question=' + encodeURIComponent(q) + '&sessionId=' + encodeURIComponent(sessionStorage.getItem('zq_session') || 'guest')
    }).then(function (r) {
      if (!r.ok) throw new Error('请求失败 ' + r.status);
      return r.json();
    }).then(function (data) {
      thinking.remove();
      var bubble = '<div class="msg-meta"><span>智能导游「小庆」</span>' +
        '<span class="badge-tech">' + escapeHtml(data.intentLabel) + '</span>' +
        '<span class="badge-tech">' + escapeHtml(data.source) + '</span></div>' +
        '<div class="bubble">' + escapeHtml(data.answer) + '</div>';
      if (data.matchedSpot) {
        bubble += '<div class="chat-spots"><a class="chat-spot" href="/attractions/' + data.matchedSpot.id + '">' +
          '<img src="' + escapeHtml(data.matchedSpot.imageUrl) + '" alt="">' +
          '<span><b>' + escapeHtml(data.matchedSpot.name) + '</b> · 查看详情</span></a></div>';
      } else if (data.recommendedSpots && data.recommendedSpots.length) {
        bubble += '<div class="chat-spots">' + data.recommendedSpots.map(function (s) {
          return '<a class="chat-spot" href="/attractions/' + s.id + '"><img src="' + escapeHtml(s.imageUrl) + '" alt="">' +
            '<span>' + escapeHtml(s.name) + '</span></a>';
        }).join('') + '</div>';
      }
      var botMsg = document.createElement('div');
      botMsg.className = 'msg bot';
      botMsg.innerHTML = '<img class="avatar" src="/images/xiaoqing.svg" alt="小庆"><div>' + bubble + '</div>';
      box.appendChild(botMsg);
      box.scrollTop = box.scrollHeight;
      if (data.quickQuestions) renderQuick(data.quickQuestions);
    }).catch(function (err) {
      thinking.remove();
      var errMsg = document.createElement('div');
      errMsg.className = 'msg bot';
      errMsg.innerHTML = '<img class="avatar" src="/images/xiaoqing.svg" alt="小庆">' +
        '<div><div class="bubble">抱歉，小庆暂时未能连接服务：' + escapeHtml(err.message) + '</div></div>';
      box.appendChild(errMsg);
    }).finally(function () {
      if (btn) btn.disabled = false;
    });
  };

  function renderQuick(list) {
    var bar = document.getElementById('quickQuestions');
    if (!bar) return;
    bar.innerHTML = '';
    list.forEach(function (q) {
      var b = document.createElement('button');
      b.type = 'button';
      b.textContent = q;
      b.onclick = function () { window.guideAsk(q, null); };
      bar.appendChild(b);
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    if (!sessionStorage.getItem('zq_session')) {
      sessionStorage.setItem('zq_session', 'S-' + Math.random().toString(36).slice(2, 10).toUpperCase());
    }
    var form = document.getElementById('chatForm');
    if (form) {
      form.addEventListener('submit', function (e) {
        e.preventDefault();
        var input = document.getElementById('chatInput');
        window.guideAsk(input.value, document.getElementById('chatSend'));
        input.value = '';
      });
    }
    var quick = document.getElementById('quickQuestions');
    if (quick) {
      quick.querySelectorAll('button').forEach(function (b) {
        b.addEventListener('click', function () { window.guideAsk(b.textContent, null); });
      });
    }
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
      el.addEventListener('submit', function (e) {
        if (!confirm(el.getAttribute('data-confirm') || '确认执行该操作？')) e.preventDefault();
      });
    });
  });
})();
