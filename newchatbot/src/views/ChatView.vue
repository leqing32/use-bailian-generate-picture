<template>
  <div class="layout">
    <!-- ==================== 遮罩层 ==================== -->
    <div v-if="sidebarOpen" class="overlay" @click="sidebarOpen = false"></div>

    <!-- ==================== 左侧大胶囊按钮 ==================== -->
    <div class="capsule">
      <button class="capsule-btn" @click="sidebarOpen = true" title="历史会话">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
          <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
        </svg>
      </button>
      <div class="capsule-divider"></div>
      <button class="capsule-btn" @click="newConversation" title="新对话">
        <svg width="20" height="20" viewBox="0 0 16 16" fill="none">
          <path d="M8 3v10M3 8h10" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
        </svg>
      </button>
    </div>

    <!-- ==================== 侧边栏（滑动抽屉） ==================== -->
    <aside :class="['sidebar', { open: sidebarOpen }]">
      <div class="sidebar-brand">
        <span class="brand-icon">〈</span>
        <span class="brand-name">哈吉米</span>
        <button class="close-sidebar" @click="sidebarOpen = false">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
            <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
      </div>

      <button class="new-chat-btn" @click="newConversation">
        <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
          <path d="M8 3v10M3 8h10" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
        </svg>
        新对话
      </button>

      <div class="conv-list">
        <div v-for="conv in conversations" :key="conv.id"
          :class="['conv-item', { active: conv.id === currentConvId }]"
          @click="switchConversation(conv.id)">
          <div class="conv-title">{{ conv.title }}</div>
          <div class="conv-meta">{{ formatTime(conv.updatedAt) }}</div>
        </div>
        <div v-if="!conversations.length" class="conv-empty">暂无对话</div>
      </div>

      <div class="sidebar-bottom">
        <button class="nav-btn" @click="$router.push('/gallery')">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="2" y="2" width="12" height="12" rx="2" stroke="currentColor" stroke-width="1.5"/>
            <circle cx="6" cy="6" r="1.5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M2 11l3-3 2 2 3-3 4 4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
          图片画廊
        </button>
        <div class="user-info">
          <span class="user-avatar">{{ userInitial }}</span>
          <span class="user-name">{{ user?.nickname || user?.username }}</span>
          <button class="logout-btn" @click="logout" title="退出登录">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M6 3H3a1 1 0 00-1 1v8a1 1 0 001 1h3M11 11l3-3-3-3M14 8H6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
        </div>
      </div>
    </aside>

    <!-- ==================== 主区域 ==================== -->
    <main class="main">
      <!-- 顶部栏 -->
      <header class="chat-header">
        <h2 class="chat-title">{{ currentConv?.title || '哈吉米 AI' }}</h2>
        <div class="header-right">
          <!-- 模型选择胶囊 -->
          <div class="model-select">
            <button :class="['model-pill', { active: selectedModel === 'ollama' }]"
              @click="selectedModel = 'ollama'">
              <span class="dot-local"></span>Ollama
            </button>
            <button :class="['model-pill', { active: selectedModel === 'bailian' }]"
              @click="selectedModel = 'bailian'">
              <span class="dot-cloud"></span>百炼
            </button>
          </div>
          <button class="gallery-btn" @click="$router.push('/gallery')" title="图片画廊">
            <svg width="18" height="18" viewBox="0 0 16 16" fill="none">
              <rect x="2" y="2" width="12" height="12" rx="2" stroke="currentColor" stroke-width="1.5"/>
              <circle cx="6" cy="6" r="1.5" stroke="currentColor" stroke-width="1.5"/>
              <path d="M2 11l3-3 2 2 3-3 4 4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
      </header>

      <!-- 消息列表 -->
      <div v-if="messages.length || loading" class="messages" ref="msgRef">
        <div v-for="(msg, i) in messages" :key="i"
          :class="['msg-row', msg.role === 'user' ? 'msg-user' : 'msg-ai']">
          <div class="msg-avatar" :class="msg.role">
            {{ msg.role === 'user' ? userInitial : 'AI' }}
          </div>
          <div class="msg-content">
            <img v-if="msg.messageType === 'image' && msg.content.startsWith('http')"
              :src="msg.content" class="msg-img" alt="生成的图片"
              @click="previewImage = msg.content" />
            <div v-else-if="msg.messageType === 'image'" class="msg-text">{{ msg.content }}</div>
            <div v-else class="msg-text">{{ msg.content }}</div>
            <div v-if="msg.durationMs" class="msg-time">{{ msg.durationMs }}ms</div>
          </div>
        </div>
        <div v-if="loading" class="msg-row msg-ai">
          <div class="msg-avatar">AI</div>
          <div class="msg-content">
            <div class="typing"><span></span><span></span><span></span></div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">〈</div>
        <h2>哈吉米 AI 智能助手</h2>
        <p class="empty-hint">在下方输入消息开始新对话</p>
        <div class="empty-model-info">
          当前模型：<span class="dot" :class="selectedModel === 'ollama' ? 'dot-local' : 'dot-cloud'"></span>
          {{ selectedModel === 'ollama' ? 'Ollama（本地）' : '百炼（云端）' }}
        </div>
      </div>

      <!-- 输入栏 -->
      <footer class="input-bar">
        <div class="input-wrap">
          <input ref="inputRef" v-model="text"
            @keyup.enter="send" placeholder="输入消息，按 Enter 发送..."
            :disabled="loading" class="input" />
          <button class="send-btn" @click="send" :disabled="loading || !text.trim()">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <line x1="22" y1="2" x2="11" y2="13"/>
              <polygon points="22 2 15 22 11 13 2 9 22 2"/>
            </svg>
          </button>
        </div>
      </footer>

      <!-- 图片预览 -->
      <div v-if="previewImage" class="preview-overlay" @click="previewImage = ''">
        <img :src="previewImage" class="preview-img" alt="预览" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api.js'

const router = useRouter()

// ========== 状态 ==========
const conversations = ref([])
const currentConvId = ref(null)
const messages = ref([])
const text = ref('')
const loading = ref(false)
const sidebarOpen = ref(false)
const msgRef = ref(null)
const inputRef = ref(null)
const previewImage = ref('')

// 模型选择（从 localStorage 读取，默认 ollama）
const selectedModel = ref(localStorage.getItem('selectedModel') || 'ollama')
watch(selectedModel, (val) => localStorage.setItem('selectedModel', val))

// 用户信息
const user = computed(() => {
  try { return JSON.parse(localStorage.getItem('user')) }
  catch { return null }
})
const userInitial = computed(() => {
  if (!user.value) return '?'
  return (user.value.nickname || user.value.username).charAt(0).toUpperCase()
})

const currentConv = computed(() => {
  return conversations.value.find(c => c.id === currentConvId.value)
})

// ========== 初始化 ==========
onMounted(() => {
  fetchConversations()
  nextTick(() => { if (inputRef.value) inputRef.value.focus() })
})

// ========== 方法 ==========

async function fetchConversations() {
  try {
    const res = await api.get('/conversations')
    if (res.success) {
      conversations.value = res.data || []
    }
  } catch (e) {
    console.error('获取会话列表失败', e)
  }
}

function newConversation() {
  currentConvId.value = null
  messages.value = []
  text.value = ''
  sidebarOpen.value = false
  nextTick(() => { if (inputRef.value) inputRef.value.focus() })
}

async function switchConversation(id) {
  if (currentConvId.value === id) return
  sidebarOpen.value = false
  currentConvId.value = id
  messages.value = []
  loading.value = true
  try {
    const res = await api.get(`/conversations/${id}`)
    if (res.success && res.data) {
      messages.value = res.data.messages || []
    }
  } catch (e) {
    console.error('加载消息失败', e)
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

async function send() {
  const msg = text.value.trim()
  if (!msg || loading.value) return
  text.value = ''

  messages.value.push({ role: 'user', content: msg, messageType: 'text' })
  loading.value = true
  scrollToBottom()

  try {
    const res = await api.post('/send', {
      message: msg,
      conversationId: currentConvId.value,
      modelType: selectedModel.value
    })

    if (res.success) {
      messages.value.push({
        role: 'assistant',
        content: res.message,
        messageType: res.type || 'text',
        durationMs: res.duration
      })
      if (res.conversationId && res.conversationId !== currentConvId.value) {
        currentConvId.value = res.conversationId
      }
      await fetchConversations()
    } else {
      messages.value.push({ role: 'assistant', content: '请求失败: ' + (res.message || '未知错误'), messageType: 'text' })
    }
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '网络错误，请稍后重试', messageType: 'text' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}

function scrollToBottom() {
  nextTick(() => {
    if (msgRef.value) msgRef.value.scrollTop = msgRef.value.scrollHeight
  })
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return d.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

watch(messages, () => scrollToBottom(), { deep: true })
</script>

<style scoped>
/* ========== 布局 ========== */
.layout { display: flex; height: 100%; background: #fff; position: relative; }

/* ========== 遮罩层 ========== */
.overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.4);
  z-index: 99; animation: fadeIn 0.2s ease;
}
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

/* ========== 左侧大胶囊按钮 ========== */
.capsule {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 20px;
  padding: 6px 0;
  box-shadow: 0 2px 10px rgba(0,0,0,0.06);
}
.capsule-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  color: #6b7280;
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.2s;
}
.capsule-btn:hover { background: #f0fdf4; color: #059669; }
.capsule-divider {
  width: 20px;
  height: 1px;
  background: #e5e7eb;
  margin: 2px 0;
}

/* ========== 侧边栏 ========== */
.sidebar {
  position: fixed; top: 0; left: -280px; width: 260px; height: 100%;
  background: #111827; color: #d1d5db; display: flex; flex-direction: column;
  z-index: 100; transition: left 0.25s ease; box-shadow: 4px 0 20px rgba(0,0,0,0.2);
}
.sidebar.open { left: 0; }

.sidebar-brand {
  display: flex; align-items: center; gap: 8px; padding: 18px 16px 14px;
}
.brand-icon { font-size: 22px; font-weight: 800; color: #34d399; }
.brand-name { flex: 1; font-size: 17px; font-weight: 700; color: #fff; }
.close-sidebar {
  background: none; border: none; color: #6b7280; cursor: pointer;
  padding: 4px; border-radius: 4px; display: flex;
}
.close-sidebar:hover { color: #e5e7eb; background: #1f2937; }

.new-chat-btn {
  display: flex; align-items: center; gap: 8px;
  margin: 0 12px 12px; padding: 9px 14px;
  border: 1px solid #374151; border-radius: 10px; background: transparent;
  color: #d1d5db; font-size: 13px; cursor: pointer; transition: all 0.2s; font-family: inherit;
}
.new-chat-btn:hover { background: #1f2937; border-color: #059669; color: #fff; }

.conv-list { flex: 1; overflow-y: auto; padding: 0 8px; }
.conv-item {
  padding: 10px 12px; border-radius: 8px; cursor: pointer;
  transition: background 0.15s; margin-bottom: 2px;
}
.conv-item:hover { background: #1f2937; }
.conv-item.active { background: rgba(5,150,105,0.15); border-left: 3px solid #059669; }
.conv-title {
  font-size: 14px; font-weight: 500; color: #e5e7eb;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.conv-meta { font-size: 11px; color: #6b7280; margin-top: 2px; }
.conv-empty { text-align: center; padding: 24px 16px; color: #6b7280; font-size: 13px; }

.sidebar-bottom { border-top: 1px solid #1f2937; padding: 8px; }
.nav-btn {
  display: flex; align-items: center; gap: 8px; width: 100%;
  padding: 9px 12px; border: none; border-radius: 8px; background: transparent;
  color: #9ca3af; font-size: 13px; cursor: pointer; transition: all 0.2s; font-family: inherit;
  margin-bottom: 4px;
}
.nav-btn:hover { background: #1f2937; color: #e5e7eb; }
.user-info { display: flex; align-items: center; gap: 8px; padding: 8px 12px; border-radius: 8px; }
.user-avatar {
  width: 28px; height: 28px; border-radius: 50%; background: #059669;
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; flex-shrink: 0;
}
.user-name { flex: 1; font-size: 13px; color: #d1d5db; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.logout-btn { background: none; border: none; color: #6b7280; cursor: pointer; padding: 4px; border-radius: 4px; display: flex; transition: color 0.2s; }
.logout-btn:hover { color: #ef4444; }

/* ========== 主区域 ========== */
.main { flex: 1; display: flex; flex-direction: column; background: #fff; min-width: 0; padding-left: 64px; }

/* 顶栏 */
.chat-header {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 20px; border-bottom: 1px solid #f3f4f6; flex-shrink: 0;
}
.chat-title { flex: 1; font-size: 16px; font-weight: 600; color: #111827; }

.header-right { display: flex; align-items: center; gap: 10px; }

/* 模型选择胶囊 */
.model-select {
  display: flex;
  background: #f3f4f6;
  border-radius: 100px;
  padding: 2px;
  gap: 0;
}
.model-pill {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border: none;
  border-radius: 100px;
  background: transparent;
  color: #6b7280;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
  white-space: nowrap;
}
.model-pill.active {
  background: #fff;
  color: #059669;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}
.dot { width: 6px; height: 6px; border-radius: 50%; display: inline-block; }
.dot-local { width: 6px; height: 6px; border-radius: 50%; display: inline-block; background: #34d399; box-shadow: 0 0 6px rgba(52,211,153,0.5); }
.dot-cloud { width: 6px; height: 6px; border-radius: 50%; display: inline-block; background: #60a5fa; box-shadow: 0 0 6px rgba(96,165,250,0.5); }

.gallery-btn {
  background: none; border: none; color: #9ca3af; cursor: pointer;
  padding: 6px; border-radius: 8px; display: flex; transition: all 0.2s;
}
.gallery-btn:hover { background: #f3f4f6; color: #059669; }

/* 消息列表 */
.messages { flex: 1; overflow-y: auto; padding: 20px 24px; display: flex; flex-direction: column; gap: 16px; }
.msg-row { display: flex; gap: 10px; max-width: 800px; width: 100%; animation: msgIn 0.25s ease both; }
@keyframes msgIn { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: translateY(0); } }
.msg-user { align-self: flex-end; flex-direction: row-reverse; }
.msg-ai { align-self: flex-start; }

.msg-avatar {
  width: 30px; height: 30px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: 700; flex-shrink: 0;
}
.msg-avatar.user { background: #059669; color: #fff; }
.msg-avatar.bot, .msg-avatar:not(.user) { background: #f3f4f6; color: #6b7280; }

.msg-content {
  max-width: 75%; padding: 10px 14px; border-radius: 12px;
  line-height: 1.6; font-size: 14px;
}
.msg-user .msg-content { background: #059669; color: #fff; border-bottom-right-radius: 4px; }
.msg-ai .msg-content { background: #f9fafb; color: #111827; border-bottom-left-radius: 4px; }
.msg-text { white-space: pre-wrap; word-break: break-word; }
.msg-img { max-width: 100%; max-height: 400px; border-radius: 8px; cursor: pointer; transition: opacity 0.2s; display: block; }
.msg-img:hover { opacity: 0.9; }
.msg-time { font-size: 10px; color: rgba(255,255,255,0.5); margin-top: 4px; text-align: right; }
.msg-ai .msg-time { color: #9ca3af; }

/* 打字动画 */
.typing { display: flex; gap: 4px; padding: 4px 0; }
.typing span {
  width: 7px; height: 7px; border-radius: 50%; background: #9ca3af; animation: bounce 1.4s infinite;
}
.typing span:nth-child(2) { animation-delay: 0.2s; }
.typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes bounce { 0%,60%,100% { transform: translateY(0); opacity: 0.3; } 30% { transform: translateY(-8px); opacity: 1; } }

/* 空状态 */
.empty-state {
  flex: 1; display: flex; flex-direction: column; align-items: center;
  justify-content: center; gap: 10px; color: #9ca3af;
}
.empty-icon { font-size: 42px; font-weight: 800; color: #d1d5db; }
.empty-state h2 { font-size: 18px; font-weight: 700; color: #374151; }
.empty-hint { font-size: 14px; }
.empty-model-info {
  margin-top: 4px; font-size: 12px; color: #6b7280;
  display: flex; align-items: center; gap: 4px;
}

/* 输入栏 */
.input-bar { flex-shrink: 0; padding: 14px 20px 18px; border-top: 1px solid #f3f4f6; }
.input-wrap { display: flex; gap: 10px; max-width: 800px; margin: 0 auto; }
.input {
  flex: 1; padding: 11px 16px; border: 1px solid #d1d5db; border-radius: 12px;
  font-size: 14px; outline: none; transition: border-color 0.2s, box-shadow 0.2s;
  font-family: inherit; background: #fff; color: #111827;
}
.input::placeholder { color: #9ca3af; }
.input:focus { border-color: #059669; box-shadow: 0 0 0 3px rgba(5,150,105,0.1); }
.input:disabled { opacity: 0.5; }
.send-btn {
  width: 44px; border-radius: 12px; border: none;
  background: linear-gradient(135deg, #059669, #047857); color: #fff;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  transition: opacity 0.2s, transform 0.15s; flex-shrink: 0;
}
.send-btn:hover:not(:disabled) { opacity: 0.9; transform: scale(1.04); }
.send-btn:active:not(:disabled) { transform: scale(0.95); }
.send-btn:disabled { opacity: 0.3; cursor: not-allowed; }

/* 图片预览 */
.preview-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.8);
  display: flex; align-items: center; justify-content: center; z-index: 200; cursor: pointer;
}
.preview-img { max-width: 90%; max-height: 90%; border-radius: 8px; }
</style>
