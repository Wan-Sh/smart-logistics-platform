<template>
  <el-drawer
    v-model="visible"
    size="460px"
    class="ai-chat-drawer"
    :show-close="true"
    @close="stopPolling"
  >
    <template #header>
      <div class="drawer-hd">
        <div class="drawer-hd-left">
          <div class="drawer-avatar" :class="{ 'is-human': !!humanSessionId }">
            <svg v-if="humanSessionId" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 18v-6a9 9 0 0 1 18 0v6" />
              <path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z" />
            </svg>
            <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              <path d="M8 10h.01" />
              <path d="M12 10h.01" />
              <path d="M16 10h.01" />
            </svg>
          </div>
          <div class="drawer-hd-info">
            <div class="drawer-hd-title">智能客服</div>
            <div class="drawer-hd-status">
              <span :class="['status-pill', humanSessionId ? 'status-pill--success' : 'status-pill--primary']">
                {{ humanSessionId ? '人工专员已接入' : '智能问答在线' }}
              </span>
            </div>
          </div>
        </div>
        <button
          type="button"
          class="tactile-btn tactile-btn--sm"
          :class="{ 'is-active tactile-btn--accent-active': !!humanSessionId }"
          :disabled="sending || !!humanSessionId"
          @click="sendQuick('转人工', 'handoff')"
        >
          {{ humanSessionId ? '人工服务中' : '转人工客服' }}
        </button>
      </div>
    </template>

    <div class="chat-layout">
      <div v-if="humanSessionId" class="human-banner">
        <span class="dot"></span>
        <span>人工客服服务中 · 您发送的消息将直达客服专员</span>
      </div>

      <div ref="chatBoxRef" class="chat-box">
        <div v-for="(m, idx) in messages" :key="m.key || idx" :class="['msg-row', m.role]">
          <div v-if="m.role === 'system'" class="sys-pill">{{ m.text }}</div>

          <div v-else class="msg-col">
            <div v-if="m.role === 'ai' || m.role === 'service'" class="msg-sender">
              <span v-if="m.role === 'service'" class="staff-badge">人工客服</span>
              <span class="sender-name">{{ m.role === 'service' ? (m.senderName || '客服专员') : '智能客服' }}</span>
              <span v-if="m.time" class="msg-time num-mono">{{ m.time }}</span>
            </div>

            <div class="bubble">
              <div class="bubble-text">{{ m.text }}</div>
              <div v-if="m.source" class="bubble-meta">
                <span :class="['source-badge', isLlmSource(m.source) ? 'source-badge--ai' : 'source-badge--kb']">
                  {{ isLlmSource(m.source) ? '智能大模型' : '平台知识库' }}
                </span>
              </div>
            </div>

            <div v-if="m.role === 'user' && m.time" class="msg-time msg-time--user num-mono">
              {{ m.time }}
            </div>
          </div>
        </div>

        <div v-if="sending" class="msg-row ai">
          <div class="msg-col">
            <div class="bubble typing-bubble" aria-label="正在回复">
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
            </div>
          </div>
        </div>
      </div>

      <div class="quick-bar">
        <div class="quick-label">快捷咨询</div>
        <div class="quick-chips">
          <button
            v-for="chip in quickQuestions"
            :key="chip.key"
            type="button"
            class="tactile-pill quick-chip"
            :class="{ 'is-active': activeChipKey === chip.key }"
            :disabled="sending"
            @click="sendQuick(chip.text, chip.key)"
          >
            {{ chip.label }}
          </button>
        </div>
      </div>

      <div class="chat-composer">
        <el-input
          v-model="input"
          :placeholder="humanSessionId ? '请输入回复内容' : '请输入您的问题'"
          :disabled="sending"
          clearable
          @keyup.enter="send()"
        />
        <button
          type="button"
          class="tactile-btn tactile-btn--primary send-btn"
          :disabled="sending || !input.trim()"
          @click="send()"
        >
          <svg v-if="!sending" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="22" y1="2" x2="11" y2="13" />
            <polygon points="22 2 15 22 11 13 2 9 22 2" />
          </svg>
          <span>{{ sending ? '发送中' : '发送' }}</span>
        </button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, computed, nextTick, onBeforeUnmount } from 'vue'
import { apiFetch } from '../api'

const visible = ref(false)
const input = ref('')
const sending = ref(false)
const chatBoxRef = ref(null)
const activeChipKey = ref('')

const humanSessionId = ref(null)
const syncedMsgIds = new Set()
let pollTimer = null
let chipTimer = null

function formatTime(raw) {
  const normalized = typeof raw === 'string' ? raw.replace(' ', 'T') : raw
  const d = normalized ? new Date(normalized) : new Date()
  if (Number.isNaN(d.getTime())) return ''
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  return `${hh}:${mm}`
}

const messages = ref([
  {
    key: 'welcome',
    role: 'ai',
    time: formatTime(),
    text: '您好！我是智能物流运输平台智能客服，支持咨询货源发布、运费托管结算、货损理赔与路径规划。如需人工介入，请点击右上角“转人工客服”或直接发送“转人工”。'
  }
])

const quickQuestions = computed(() => {
  const base = [
    { key: 'cargo', label: '如何发布货源', text: '货源如何发布和定价？' },
    { key: 'escrow', label: '运费托管结算', text: '运费托管和结算流程是什么？' },
    { key: 'claim', label: '货损理赔说明', text: '遇到货损或延误怎么申请理赔？' }
  ]
  if (!humanSessionId.value) {
    base.push({ key: 'handoff-chip', label: '转人工客服', text: '转人工' })
  }
  return base
})

function isLlmSource(source) {
  if (!source) return false
  return source === 'ai_rag' || String(source).includes('deepseek')
}

function scrollToBottom(instant = false) {
  nextTick(() => {
    if (!chatBoxRef.value) return
    if (typeof chatBoxRef.value.scrollTo === 'function') {
      chatBoxRef.value.scrollTo({
        top: chatBoxRef.value.scrollHeight,
        behavior: instant ? 'auto' : 'smooth'
      })
    } else {
      chatBoxRef.value.scrollTop = chatBoxRef.value.scrollHeight
    }
  })
}

function appendServerMessages(list) {
  let added = false
  for (const item of list || []) {
    const k = `srv-${item.id}`
    if (syncedMsgIds.has(k)) continue
    syncedMsgIds.add(k)
    const role = item.sender_role === 'USER'
      ? 'user'
      : (item.sender_role === 'SERVICE' ? 'service' : 'system')
    messages.value.push({
      key: k,
      role,
      senderName: item.sender_name || '',
      time: formatTime(item.created_at),
      text: item.content || ''
    })
    added = true
  }
  if (added) scrollToBottom()
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(async () => {
    if (!visible.value || !humanSessionId.value) return
    try {
      const res = await apiFetch(`/api/chat-sessions/${humanSessionId.value}/messages`)
      appendServerMessages(res.messages)
      if (res.handled) {
        humanSessionId.value = null
        stopPolling()
      }
    } catch (_) {}
  }, 2500)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

async function open() {
  visible.value = true
  try {
    const res = await apiFetch('/api/chat-sessions/my-active')
    if (res && res.active && res.session_id) {
      humanSessionId.value = res.session_id
      appendServerMessages(res.messages)
      startPolling()
    } else if (humanSessionId.value) {
      // Previously active session may have been closed while drawer was closed
      try {
        const latest = await apiFetch(`/api/chat-sessions/${humanSessionId.value}/messages`)
        appendServerMessages(latest.messages)
      } catch (_) {}
      humanSessionId.value = null
      stopPolling()
    }
  } catch (_) {}
  scrollToBottom(true)
}

function sendQuick(text, key) {
  if (sending.value) return
  activeChipKey.value = key
  if (chipTimer) clearTimeout(chipTimer)
  chipTimer = setTimeout(() => {
    activeChipKey.value = ''
  }, 420)
  send(text)
}

async function send(presetText) {
  const raw = typeof presetText === 'string' ? presetText : input.value
  const q = String(raw || '').trim()
  if (!q || sending.value) return
  if (typeof presetText !== 'string') {
    input.value = ''
  }
  sending.value = true

  // Mode 1: In active human customer service session -> direct multi-turn messaging
  if (humanSessionId.value) {
    try {
      const created = await apiFetch(`/api/chat-sessions/${humanSessionId.value}/messages`, {
        method: 'POST',
        body: JSON.stringify({ content: q })
      })
      if (created && created.id) {
        appendServerMessages([{
          id: created.id,
          sender_role: 'USER',
          sender_name: created.sender_name,
          created_at: created.created_at,
          content: q
        }])
      }
    } catch (e) {
      // If session was just closed by staff, sync final messages and fall back to AI mode
      if (String(e.message || '').includes('已结束')) {
        try {
          const latest = await apiFetch(`/api/chat-sessions/${humanSessionId.value}/messages`)
          appendServerMessages(latest.messages)
        } catch (_) {}
        humanSessionId.value = null
        stopPolling()
        if (!input.value) input.value = q
        scrollToBottom()
      } else {
        messages.value.push({ key: `err-${Date.now()}`, role: 'system', text: '消息发送失败：' + e.message })
        scrollToBottom()
      }
    } finally {
      sending.value = false
    }
    return
  }

  // Mode 2: Normal AI customer service
  const localKey = `local-u-${Date.now()}`
  messages.value.push({ key: localKey, role: 'user', time: formatTime(), text: q })
  scrollToBottom()
  try {
    const res = await apiFetch('/api/ai/chat', { method: 'POST', body: JSON.stringify({ question: q }) })
    if (res.handoff_human && res.session_id) {
      humanSessionId.value = res.session_id
      // Sync server messages (avoid duplicating the user message we just pushed)
      const latest = await apiFetch(`/api/chat-sessions/${res.session_id}/messages`)
      const srvList = latest.messages || []
      // Mark the latest USER message matching `q` as already rendered locally
      for (let i = srvList.length - 1; i >= 0; i--) {
        if (srvList[i].sender_role === 'USER' && srvList[i].content === q) {
          syncedMsgIds.add(`srv-${srvList[i].id}`)
          break
        }
      }
      appendServerMessages(srvList)
      startPolling()
    } else {
      messages.value.push({
        key: `local-ai-${Date.now()}`,
        role: 'ai',
        time: formatTime(),
        text: res.reply || res.answer || '暂未获取到回复',
        source: res.source || 'local_rag_fallback'
      })
      scrollToBottom()
    }
  } catch (e) {
    messages.value.push({
      key: `err-${Date.now()}`,
      role: 'ai',
      time: formatTime(),
      text: '服务请求失败：' + e.message,
      source: 'fallback'
    })
    scrollToBottom()
  } finally {
    sending.value = false
  }
}

onBeforeUnmount(() => {
  stopPolling()
  if (chipTimer) clearTimeout(chipTimer)
})
defineExpose({ open })
</script>

<style scoped>
:deep(.el-drawer__body) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.drawer-hd {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-right: 8px;
}

.drawer-hd-left {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.drawer-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0f1b24 0%, #0f766e 100%);
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(15, 27, 36, 0.2);
}

.drawer-avatar.is-human {
  background: linear-gradient(135deg, #065f46 0%, #059669 100%);
}

.drawer-hd-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.drawer-hd-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.drawer-hd-status {
  display: flex;
  align-items: center;
}

.drawer-hd-status .status-pill {
  padding: 1px 8px;
  font-size: 11px;
}

.chat-layout {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.human-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 12px;
  border-radius: var(--radius-md);
  background: var(--accent-emerald-soft);
  border: 1px solid var(--accent-emerald-border);
  font-size: 12.5px;
  color: #065f46;
  font-weight: 600;
  flex-shrink: 0;
}

.human-banner .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent-emerald);
  flex-shrink: 0;
  box-shadow: 0 0 0 3px rgba(5, 150, 105, 0.2);
}

.chat-box {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 12px;
  background: var(--bg-canvas);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.msg-row {
  display: flex;
}

.msg-row.user {
  justify-content: flex-end;
}

.msg-row.ai,
.msg-row.service {
  justify-content: flex-start;
}

.msg-row.system {
  justify-content: center;
}

.msg-col {
  max-width: 86%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.msg-row.user .msg-col {
  align-items: flex-end;
}

.msg-sender {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 2px;
}

.sender-name {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.staff-badge {
  background: var(--accent-emerald);
  color: #ffffff;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 10px;
  font-weight: 700;
}

.msg-time {
  font-size: 11px;
  color: var(--text-placeholder);
}

.msg-time--user {
  padding-right: 2px;
}

.sys-pill {
  background: var(--bg-surface-subtle);
  color: var(--text-muted);
  border: 1px solid var(--border-subtle);
  font-size: 12px;
  padding: 4px 12px;
  border-radius: var(--radius-pill);
  text-align: center;
  max-width: 92%;
  line-height: 1.45;
}

.bubble {
  padding: 10px 13px;
  font-size: 13.5px;
  line-height: 1.58;
  white-space: pre-wrap;
  word-break: break-word;
}

.msg-row.user .bubble {
  background: linear-gradient(180deg, #11847b 0%, #0f766e 100%);
  color: #ffffff;
  border: 1px solid #0c625b;
  border-radius: 14px 14px 4px 14px;
  box-shadow: 0 2px 6px rgba(15, 118, 110, 0.22);
}

.msg-row.ai .bubble {
  background: var(--bg-surface);
  color: var(--text-primary);
  border: 1px solid var(--border-subtle);
  border-radius: 14px 14px 14px 4px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.05);
}

.msg-row.service .bubble {
  background: var(--accent-emerald-soft);
  color: #064e3b;
  border: 1px solid var(--accent-emerald-border);
  border-radius: 14px 14px 14px 4px;
  box-shadow: 0 1px 3px rgba(5, 150, 105, 0.08);
}

.bubble-meta {
  margin-top: 8px;
  padding-top: 6px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  gap: 6px;
}

.source-badge {
  display: inline-flex;
  align-items: center;
  padding: 1px 8px;
  border-radius: var(--radius-pill);
  font-size: 11px;
  font-weight: 600;
}

.source-badge--ai {
  background: var(--accent-primary-soft);
  color: var(--accent-primary);
  border: 1px solid var(--accent-primary-border);
}

.source-badge--kb {
  background: var(--bg-surface-muted);
  color: var(--text-muted);
  border: 1px solid var(--border-subtle);
}

.typing-bubble {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 12px 16px;
}

.typing-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent-primary);
  opacity: 0.45;
  animation: chatBounce 1.1s infinite ease-in-out;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.16s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.32s;
}

@keyframes chatBounce {
  0%, 80%, 100% { transform: translateY(0); opacity: 0.35; }
  40% { transform: translateY(-4px); opacity: 1; }
}

.quick-bar {
  display: flex;
  flex-direction: column;
  gap: 7px;
  flex-shrink: 0;
}

.quick-label {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.quick-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.quick-chip {
  padding: 5px 11px;
  font-size: 12px;
}

.quick-chip:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.chat-composer {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--border-subtle);
  flex-shrink: 0;
}

.send-btn {
  flex-shrink: 0;
  min-width: 82px;
}
</style>
