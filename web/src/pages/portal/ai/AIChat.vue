<template>
  <div class="page-container ai-chat-page">
    <div class="page-header">
      <h2>AI 智能助手</h2>
      <p>智能问答、图书推荐、阅读助手</p>
    </div>

    <div class="chat-layout">
      <div class="glass-card chat-main">
        <div class="chat-messages" ref="messagesRef">
          <div v-if="messages.length === 0" class="chat-empty">
            <div class="chat-empty-icon">
              <el-icon :size="48"><MagicStick /></el-icon>
            </div>
            <h3>你好！我是智慧图书馆的 AI 助手</h3>
            <p>我可以帮你找书、推荐书单、解答图书馆规则，试试下面的快捷问题吧</p>
          </div>

          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="message-row"
            :class="msg.role"
          >
            <div v-if="msg.role === 'assistant'" class="message-avatar assistant-avatar">
              <el-icon><MagicStick /></el-icon>
            </div>
            <div class="message-bubble">
              <div class="message-text">{{ msg.content }}</div>
              <div v-if="msg.books?.length" class="message-books">
                <div v-for="book in msg.books" :key="book.id" class="message-book-chip" @click="goBookDetail(book.id)">
                  <span class="chip-title">{{ book.title }}</span>
                  <span class="chip-author">{{ book.author }}</span>
                </div>
              </div>
              <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
            </div>
            <div v-if="msg.role === 'user'" class="message-avatar user-avatar">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.username?.charAt(0)?.toUpperCase() || 'U' }}
              </el-avatar>
            </div>
          </div>

          <div v-if="waiting" class="message-row assistant">
            <div class="message-avatar assistant-avatar">
              <el-icon><MagicStick /></el-icon>
            </div>
            <div class="message-bubble thinking-bubble">
              <span class="thinking-dot" /><span class="thinking-dot" /><span class="thinking-dot" />
            </div>
          </div>
        </div>

        <div class="chat-input-area">
          <div class="preset-bar" v-if="messages.length <= 1">
            <span class="preset-label">快捷提问</span>
            <el-button
              v-for="preset in presets"
              :key="preset.label"
              size="small"
              round
              @click="handlePreset(preset)"
            >
              <el-icon v-if="preset.icon" :size="14"><component :is="preset.icon" /></el-icon>
              {{ preset.label }}
            </el-button>
          </div>
          <div class="input-row">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="2"
              placeholder="输入你的问题..."
              :disabled="waiting"
              @keydown.enter.exact.prevent="sendMessage()"
              resize="none"
              class="chat-textarea"
            />
            <el-button
              type="primary"
              :disabled="!String(inputText || '').trim() || waiting"
              :loading="waiting"
              @click="sendMessage()"
              class="send-btn"
              circle
            >
              <el-icon><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { chat } from '@/api/ai'
import { useUserStore } from '@/stores/user'
import { MagicStick, Search, Reading, InfoFilled, Promotion } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const inputText = ref('')
const messages = ref([])
const waiting = ref(false)
const messagesRef = ref(null)

const presets = [
  { label: '帮我找书', prompt: '帮我推荐几本好书，我最近想开始阅读', icon: Search },
  { label: '推荐书单', prompt: '能给我推荐一份经典阅读书单吗', icon: Reading },
  { label: '图书馆规则', prompt: '请问图书馆的借阅规则和开放时间是什么', icon: InfoFilled },
]

function formatTime(date) {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const isToday = d.toDateString() === now.toDateString()
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  if (isToday) return `${hh}:${mm}`
  return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${hh}:${mm}`
}

async function scrollToBottom() {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

function addMessage(role, content, extra = {}) {
  messages.value.push({ role, content, createdAt: new Date(), ...extra })
  scrollToBottom()
}

async function sendMessage(text) {
  const content = (typeof text === 'string' ? text : String(inputText.value || '')).trim()
  if (!content || waiting.value) return

  addMessage('user', content)
  inputText.value = ''
  waiting.value = true

  try {
    const res = await chat(content)
    waiting.value = false
    if (res.code === 200) {
      const data = res.data || {}
      const reply = data.reply || data.content || data.message || '抱歉，我没有理解你的问题，请换个方式提问吧'
      addMessage('assistant', reply, { books: data.books || [] })
    }
  } catch (e) {
    waiting.value = false
    addMessage('assistant', '抱歉，我暂时无法回答，请稍后再试')
    console.error('AI 对话失败', e)
  }
}

function handlePreset(preset) {
  sendMessage(preset.prompt)
}

function goBookDetail(id) {
  if (id) router.push(`/book/${id}`)
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped lang="scss">
.ai-chat-page {
  max-width: 800px;
}

.chat-layout {
  height: calc(100vh - 220px);
  min-height: 500px;
}

.chat-main {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  padding: 0;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  &::-webkit-scrollbar {
    width: 4px;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(16, 185, 129, 0.2);
    border-radius: 4px;
  }
}

.chat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  text-align: center;
  padding: 40px 0;

  h3 {
    font-size: 18px;
    color: #374151;
    margin: 16px 0 8px;
  }

  p {
    font-size: 14px;
    max-width: 360px;
    line-height: 1.6;
  }
}

.chat-empty-icon {
  color: #10b981;
  opacity: 0.6;
}

.message-row {
  display: flex;
  gap: 10px;
  max-width: 85%;

  &.user {
    align-self: flex-end;
    flex-direction: row-reverse;
  }

  &.assistant {
    align-self: flex-start;
  }
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.assistant-avatar {
  background: linear-gradient(135deg, #10b981, #34d399);
  color: #fff;
}

.user-avatar {
  flex-shrink: 0;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.6;
  position: relative;

  .message-row.user & {
    background: #10b981;
    color: #fff;
    border-bottom-right-radius: 4px;
  }

  .message-row.assistant & {
    background: rgba(243, 244, 246, 0.8);
    color: #374151;
    border-bottom-left-radius: 4px;
  }
}

.message-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.message-time {
  font-size: 11px;
  opacity: 0.6;
  margin-top: 4px;
  text-align: right;
}

.message-books {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);

  .message-row.assistant & {
    border-top-color: rgba(0, 0, 0, 0.06);
  }
}

.message-book-chip {
  display: flex;
  flex-direction: column;
  padding: 8px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 12px;

  .message-row.user & {
    background: rgba(255, 255, 255, 0.2);

    &:hover {
      background: rgba(255, 255, 255, 0.3);
    }
  }

  .message-row.assistant & {
    background: rgba(16, 185, 129, 0.08);

    &:hover {
      background: rgba(16, 185, 129, 0.15);
    }
  }
}

.chip-title {
  font-weight: 600;
}

.chip-author {
  opacity: 0.7;
  font-size: 11px;
}

.thinking-bubble {
  padding: 16px 20px;
  display: flex;
  gap: 4px;
  align-items: center;
}

.thinking-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  animation: thinking 1.4s infinite;

  &:nth-child(2) { animation-delay: 0.2s; }
  &:nth-child(3) { animation-delay: 0.4s; }
}

@keyframes thinking {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

.chat-input-area {
  padding: 16px 20px;
  border-top: 1px solid rgba(16, 185, 129, 0.1);
}

.preset-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.preset-label {
  font-size: 12px;
  color: #9ca3af;
  margin-right: 4px;
}

.input-row {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-textarea {
  flex: 1;

  :deep(.el-input__wrapper) {
    border-radius: 12px !important;
    background: rgba(243, 244, 246, 0.6);
    box-shadow: none !important;
    border: 1px solid rgba(16, 185, 129, 0.12);

    &:hover {
      border-color: rgba(16, 185, 129, 0.3);
    }

    &.is-focus {
      border-color: #10b981;
      box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.1) !important;
    }
  }

  :deep(.el-textarea__inner) {
    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: rgba(16, 185, 129, 0.2);
      border-radius: 4px;
    }
  }
}

.send-btn {
  flex-shrink: 0;
  margin-bottom: 2px;

  .el-icon {
    font-size: 18px;
  }
}
</style>
