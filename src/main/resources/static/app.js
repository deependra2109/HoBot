'use strict';

const API_BASE   = 'http://localhost:8080';
const USER_ID    = 'Deependra';
let   sessionId  = null;

const messagesEl  = document.getElementById('messages');
const chatInput   = document.getElementById('chatInput');
const sendBtn     = document.getElementById('sendBtn');


function scrollBottom() {
  requestAnimationFrame(() => {
    messagesEl.scrollTop = messagesEl.scrollHeight;
  });
}

function timeNow() {
  return new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
}

function autoGrow() {
  chatInput.style.height = 'auto';
  chatInput.style.height = Math.min(chatInput.scrollHeight, 120) + 'px';
}



function renderMarkdown(raw) {
  const codeBlocks = [];


  let working = raw.replace(/```(\w+)?\n([\s\S]*?)```/g, (match, lang, code) => {
    const escaped = escapeHtml(code.replace(/\n$/, ''));
    const langClass = lang ? ` class="language-${escapeHtml(lang)}"` : '';
    const html = `<div class="code-block"><pre><code${langClass}>${escaped}</code></pre></div>`;
    codeBlocks.push(html);
    return `\u0000CODEBLOCK${codeBlocks.length - 1}\u0000`;
  });

  working = escapeHtml(working);

  working = working.replace(/`([^`\n]+)`/g, '<code class="inline-code">$1</code>');

  working = working.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');

  working = working.replace(/\n/g, '<br>');

  working = working.replace(/\u0000CODEBLOCK(\d+)\u0000/g, (_, i) => codeBlocks[Number(i)]);

  return working;
}


function appendMessage(role, content, isHtml = false) {
  const wrap = document.createElement('div');
  wrap.className = `message ${role === 'user' ? 'user' : ''}`;

  const avatarHtml = role === 'ai'
    ? `<div class="msg-avatar">H</div>`
    : `<div class="msg-avatar user-av">
         <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
           <circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7"/>
         </svg>
       </div>`;

  let bubbleContent;
  if (isHtml) {
    bubbleContent = content;
  } else if (role === 'ai') {
    bubbleContent = renderMarkdown(content);
  } else {
    bubbleContent = escapeHtml(content);
  }

  wrap.innerHTML = `
    ${avatarHtml}
    <div class="bubble ${role}">${bubbleContent}</div>
  `;

  messagesEl.appendChild(wrap);
  scrollBottom();
  return wrap;
}

function escapeHtml(text) {
  const d = document.createElement('div');
  d.appendChild(document.createTextNode(text));
  return d.innerHTML;
}


let typingEl = null;

function showTyping() {
  typingEl = document.createElement('div');
  typingEl.className = 'typing-indicator';
  typingEl.innerHTML = `
    <div class="msg-avatar">H</div>
    <div class="typing-dots">
      <span class="typing-dot"></span>
      <span class="typing-dot"></span>
      <span class="typing-dot"></span>
    </div>
  `;
  messagesEl.appendChild(typingEl);
  scrollBottom();
}

function hideTyping() {
  if (typingEl) {
    typingEl.remove();
    typingEl = null;
  }
}


async function sendToAPI(userMessage) {
  const payload = { userId: USER_ID, message: userMessage };
  if (sessionId) payload.sessionId = sessionId;

  const res = await fetch(`${API_BASE}/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.error || `HTTP ${res.status}`);
  }

  const data = await res.json();
  if (data.sessionId) sessionId = data.sessionId;   // persist session for context
  return data.reply;
}


async function handleSend() {
  const text = chatInput.value.trim();
  if (!text) return;

  appendMessage('user', text);
  chatInput.value = '';
  autoGrow();
  sendBtn.disabled = true;

  showTyping();

  try {
    const reply = await sendToAPI(text);
    hideTyping();
    appendMessage('ai', reply);
  } catch (err) {
    hideTyping();
    appendMessage('ai', `Sorry, I ran into an issue: ${err.message}. Make sure the backend is running on ${API_BASE}.`);
    console.error('[HoBot] API error:', err);
  } finally {
    sendBtn.disabled = false;
    chatInput.focus();
  }
}


function setupNav() {
  document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', () => {
      document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
      item.classList.add('active');
    });
  });
}


function setupAttach() {
  document.getElementById('attachBtn')?.addEventListener('click', () => {
    const inp = document.createElement('input');
    inp.type = 'file';
    inp.accept = '*/*';
    inp.onchange = e => {
      const file = e.target.files[0];
      if (file) appendMessage('user', `📎 Attached: ${file.name}`);
    };
    inp.click();
  });

  document.getElementById('imageBtn')?.addEventListener('click', () => {
    const inp = document.createElement('input');
    inp.type = 'file';
    inp.accept = 'image/*';
    inp.onchange = e => {
      const file = e.target.files[0];
      if (!file) return;
      const url = URL.createObjectURL(file);
      const img = `<img src="${url}" style="max-width:100%;border-radius:8px;margin-top:6px;" alt="Attached image">`;
      appendMessage('user', img, true);
    };
    inp.click();
  });
}


document.addEventListener('DOMContentLoaded', () => {
  sendBtn.addEventListener('click', handleSend);

  chatInput.addEventListener('keydown', e => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  });

  chatInput.addEventListener('input', autoGrow);

  setupNav();
  setupAttach();
});