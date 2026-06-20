<template>
  <div class="login-page">
    <div class="login-card">
      <!-- 左上角品牌标识 -->
      <div class="brand-corner">
        <span class="brand-icon">〈</span>
        <span class="brand-name">哈吉米</span>
      </div>

      <!-- 表单区域 -->
      <div class="form-container">
        <h1 class="form-title">{{ isLogin ? '登录' : '注册' }}</h1>
        <p class="form-subtitle">{{ isLogin ? '欢迎回来' : '创建你的账号' }}</p>

        <!-- 切换标签 -->
        <div class="tabs">
          <button :class="['tab', { active: isLogin }]" @click="isLogin = true">登录</button>
          <button :class="['tab', { active: !isLogin }]" @click="isLogin = false">注册</button>
        </div>

        <!-- 错误提示 -->
        <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>

        <!-- 用户名 -->
        <div class="field">
          <label>用户名</label>
          <input
            v-model="username"
            type="text"
            placeholder="输入用户名"
            @keyup.enter="submit"
            :disabled="loading"
          />
        </div>

        <!-- 密码 -->
        <div class="field">
          <label>密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="输入密码"
            @keyup.enter="submit"
            :disabled="loading"
          />
        </div>

        <!-- 提交按钮 -->
        <button class="submit-btn" @click="submit" :disabled="loading || !username || !password">
          <span v-if="loading" class="spinner"></span>
          <span v-else>{{ isLogin ? '登录' : '注册' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api.js'

const router = useRouter()
const isLogin = ref(true)
const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function submit() {
  if (!username.value.trim() || !password.value.trim()) return
  loading.value = true
  errorMsg.value = ''

  try {
    const endpoint = isLogin.value ? '/auth/login' : '/auth/register'
    const res = await api.post(endpoint, {
      username: username.value.trim(),
      password: password.value
    })

    if (res.success && res.data) {
      // 保存 token 和用户信息
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify({
        userId: res.data.userId,
        username: res.data.username,
        nickname: res.data.nickname
      }))
      router.push('/')
    } else {
      errorMsg.value = res.message || '操作失败'
    }
  } catch (e) {
    errorMsg.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ========== 页面容器 ========== */
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0fdf4 0%, #ecfdf5 50%, #f0fdf4 100%);
}

/* ========== 卡片 ========== */
.login-card {
  position: relative;
  width: 420px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06), 0 1px 2px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

/* 顶部品牌条 */
.brand-corner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 20px 24px 0;
}
.brand-icon {
  font-size: 20px;
  font-weight: 800;
  color: #059669;
}
.brand-name {
  font-size: 16px;
  font-weight: 700;
  color: #065f46;
}

/* 表单 */
.form-container {
  padding: 24px 32px 36px;
}
.form-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 4px;
}
.form-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 24px;
}

/* 切换标签 */
.tabs {
  display: flex;
  gap: 0;
  margin-bottom: 20px;
  background: #f3f4f6;
  border-radius: 10px;
  padding: 3px;
}
.tab {
  flex: 1;
  padding: 8px 0;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}
.tab.active {
  background: #fff;
  color: #059669;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

/* 错误提示 */
.error-msg {
  padding: 10px 14px;
  background: #fef2f2;
  color: #dc2626;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}

/* 输入框 */
.field {
  margin-bottom: 16px;
}
.field label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
}
.field input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #d1d5db;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
  font-family: inherit;
  background: #fff;
  color: #111827;
}
.field input:focus {
  border-color: #059669;
  box-shadow: 0 0 0 3px rgba(5, 150, 105, 0.1);
}
.field input::placeholder { color: #9ca3af; }
.field input:disabled { opacity: 0.5; }

/* 提交按钮 */
.submit-btn {
  width: 100%;
  padding: 11px 0;
  margin-top: 8px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(135deg, #059669, #047857);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.15s;
  font-family: inherit;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.submit-btn:hover:not(:disabled) { opacity: 0.9; }
.submit-btn:active:not(:disabled) { transform: scale(0.98); }
.submit-btn:disabled { opacity: 0.4; cursor: not-allowed; }

/* 加载动画 */
.spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
