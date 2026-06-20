<template>
  <div class="gallery-page">
    <!-- 顶部栏 -->
    <header class="gallery-header">
      <button class="back-btn" @click="$router.push('/')">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
          <line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/>
        </svg>
        返回对话
      </button>
      <h1 class="gallery-title">图片画廊</h1>
    </header>

    <!-- 图片网格 -->
    <div class="gallery-grid" v-if="images.length">
      <div v-for="img in images" :key="img.id" class="gallery-card">
        <div class="img-wrap">
          <img :src="img.imageUrl" :alt="img.prompt" @click="preview(img.imageUrl)" />
        </div>
        <div class="card-body">
          <p class="card-prompt">{{ img.prompt }}</p>
          <div class="card-meta">
            <span class="card-date">{{ formatDate(img.createdAt) }}</span>
            <button class="card-delete" @click="deleteImage(img.id)" title="删除">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="gallery-empty">
      <div class="empty-icon">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#d1d5db" stroke-width="1.5">
          <rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><path d="M21 15l-5-5L5 21"/>
        </svg>
      </div>
      <h3>暂无图片</h3>
      <p>在对话中生成图片后，它们会出现在这里</p>
      <button class="back-chat-btn" @click="$router.push('/')">去对话</button>
    </div>

    <!-- 图片预览 -->
    <div v-if="previewUrl" class="preview-overlay" @click="previewUrl = ''">
      <img :src="previewUrl" class="preview-img" alt="预览" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../utils/api.js'

const images = ref([])
const previewUrl = ref('')

onMounted(() => {
  fetchImages()
})

async function fetchImages() {
  try {
    const res = await api.get('/gallery')
    if (res.success) {
      images.value = res.data || []
    }
  } catch (e) {
    console.error('加载图片列表失败', e)
  }
}

function preview(url) {
  previewUrl.value = url
}

async function deleteImage(id) {
  if (!confirm('确定删除这张图片吗？')) return
  try {
    const res = await api.delete(`/gallery/${id}`)
    if (res.success) {
      images.value = images.value.filter(i => i.id !== id)
    }
  } catch (e) {
    console.error('删除失败', e)
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleDateString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  })
}
</script>

<style scoped>
.gallery-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f9fafb;
}

/* 顶栏 */
.gallery-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  flex-shrink: 0;
}
.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  background: #fff;
  color: #374151;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}
.back-btn:hover { background: #f9fafb; border-color: #9ca3af; }
.gallery-title { font-size: 18px; font-weight: 700; color: #111827; }

/* 网格 */
.gallery-grid {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  align-content: start;
}

.gallery-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  transition: box-shadow 0.2s;
}
.gallery-card:hover { box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06); }

.img-wrap {
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f3f4f6;
  cursor: pointer;
}
.img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.img-wrap img:hover { transform: scale(1.03); }

.card-body {
  padding: 12px 14px;
}
.card-prompt {
  font-size: 13px;
  color: #374151;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8px;
}
.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-date {
  font-size: 11px;
  color: #9ca3af;
}
.card-delete {
  background: none;
  border: none;
  color: #9ca3af;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: color 0.2s, background 0.2s;
}
.card-delete:hover { color: #ef4444; background: #fef2f2; }

/* 空状态 */
.gallery-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #9ca3af;
}
.gallery-empty h3 { font-size: 18px; color: #6b7280; }
.gallery-empty p { font-size: 14px; }

.back-chat-btn {
  margin-top: 8px;
  padding: 10px 24px;
  border: none;
  border-radius: 10px;
  background: #059669;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
}
.back-chat-btn:hover { opacity: 0.9; }

/* 预览 */
.preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  cursor: pointer;
}
.preview-img {
  max-width: 90%;
  max-height: 90%;
  border-radius: 8px;
}
</style>
