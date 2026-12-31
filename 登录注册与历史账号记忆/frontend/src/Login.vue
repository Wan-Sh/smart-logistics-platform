<template>
  <div class="auth-shell">
    <!-- Left Brand Showcase Panel -->
    <aside class="brand-panel">
      <div class="brand-grid-bg" aria-hidden="true"></div>
      <div class="brand-inner">
        <header class="brand-header">
          <div class="brand-titles">
            <h1 class="brand-heading">干线货运协同调度</h1>
            <p class="brand-desc">面向货主、承运司机、客服与运营的一体化调度平台</p>
          </div>
        </header>

        <!-- Custom Geometric Dispatch Route Network Illustration -->
        <div class="route-visual" aria-hidden="true">
          <svg viewBox="0 0 520 260" fill="none" xmlns="http://www.w3.org/2000/svg" class="route-svg">
            <defs>
              <linearGradient id="trunkGradA" x1="64" y1="196" x2="444" y2="66" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stop-color="#f59e0b" />
                <stop offset="48%" stop-color="#14b8a6" />
                <stop offset="100%" stop-color="#34d399" />
              </linearGradient>
              <linearGradient id="trunkGradB" x1="92" y1="90" x2="438" y2="192" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stop-color="#38bdf8" stop-opacity="0.85" />
                <stop offset="100%" stop-color="#14b8a6" stop-opacity="0.9" />
              </linearGradient>
              <radialGradient id="hubHalo" cx="50%" cy="50%" r="50%">
                <stop offset="0%" stop-color="#14b8a6" stop-opacity="0.32" />
                <stop offset="100%" stop-color="#14b8a6" stop-opacity="0" />
              </radialGradient>
            </defs>

            <!-- Subtle Coordinate Frame & Ticks -->
            <rect x="16" y="16" width="488" height="228" rx="14" fill="rgba(12, 27, 37, 0.58)" stroke="rgba(148, 179, 200, 0.16)" />
            <g stroke="rgba(148, 179, 200, 0.10)" stroke-width="1">
              <line x1="16" y1="74" x2="504" y2="74" />
              <line x1="16" y1="132" x2="504" y2="132" />
              <line x1="16" y1="190" x2="504" y2="190" />
              <line x1="138" y1="16" x2="138" y2="244" />
              <line x1="260" y1="16" x2="260" y2="244" />
              <line x1="382" y1="16" x2="382" y2="244" />
            </g>

            <!-- Secondary Feeder Corridors -->
            <path d="M92 90 C158 70, 202 114, 260 128 C318 142, 374 176, 438 192"
              stroke="url(#trunkGradB)" stroke-width="1.6" stroke-dasharray="5 5" stroke-linecap="round" />
            <path d="M128 212 C182 178, 212 150, 260 128"
              stroke="rgba(148, 179, 200, 0.36)" stroke-width="1.4" stroke-dasharray="4 4" stroke-linecap="round" />
            <path d="M260 128 C306 106, 344 76, 382 112"
              stroke="rgba(148, 179, 200, 0.32)" stroke-width="1.4" stroke-dasharray="4 4" stroke-linecap="round" />

            <!-- Primary Trunk Dispatch Line -->
            <path d="M64 196 C128 196, 172 146, 260 128 C342 112, 380 76, 444 66"
              stroke="url(#trunkGradA)" stroke-width="3" stroke-linecap="round" />

            <!-- Central Dispatch Hub Glow -->
            <circle cx="260" cy="128" r="38" fill="url(#hubHalo)" />
            <circle cx="260" cy="128" r="18" stroke="rgba(20, 184, 166, 0.36)" stroke-width="1.2" stroke-dasharray="3 3" />

            <!-- Origin Node -->
            <g transform="translate(64, 196)">
              <circle r="11" fill="rgba(245, 158, 11, 0.18)" />
              <circle r="5.5" fill="#f59e0b" stroke="#0f1b24" stroke-width="2" />
            </g>

            <!-- Feeder Nodes -->
            <circle cx="92" cy="90" r="4.5" fill="#38bdf8" stroke="#0f1b24" stroke-width="1.8" />
            <circle cx="128" cy="212" r="4" fill="#94a3b8" stroke="#0f1b24" stroke-width="1.5" />
            <circle cx="382" cy="112" r="4.2" fill="#5eead4" stroke="#0f1b24" stroke-width="1.5" />
            <circle cx="438" cy="192" r="4.5" fill="#38bdf8" stroke="#0f1b24" stroke-width="1.8" />

            <!-- Central Hub Node -->
            <g transform="translate(260, 128)">
              <circle r="9" fill="#0f766e" stroke="#5eead4" stroke-width="2" />
              <circle r="3" fill="#ffffff" />
            </g>

            <!-- Destination Node -->
            <g transform="translate(444, 66)">
              <circle r="11" fill="rgba(52, 211, 153, 0.18)" />
              <circle r="5.5" fill="#34d399" stroke="#0f1b24" stroke-width="2" />
            </g>

            <!-- Clean Architectural Node Labels -->
            <g font-family="PingFang SC, Microsoft YaHei UI, sans-serif" font-size="11" font-weight="600">
              <rect x="44" y="210" width="52" height="20" rx="5" fill="rgba(15, 27, 36, 0.86)" stroke="rgba(245, 158, 11, 0.42)" />
              <text x="70" y="224" text-anchor="middle" fill="#fcd34d">起运仓</text>

              <rect x="225" y="150" width="70" height="20" rx="5" fill="rgba(15, 27, 36, 0.90)" stroke="rgba(45, 212, 191, 0.45)" />
              <text x="260" y="164" text-anchor="middle" fill="#99f6e4">调度中枢</text>

              <rect x="414" y="34" width="60" height="20" rx="5" fill="rgba(15, 27, 36, 0.86)" stroke="rgba(52, 211, 153, 0.45)" />
              <text x="444" y="48" text-anchor="middle" fill="#a7f3d0">签收节点</text>
            </g>
          </svg>
        </div>

        <!-- Three Concise Platform Capability Highlights -->
        <ul class="capability-list">
          <li class="capability-item">
            <span class="capability-icon" aria-hidden="true">
              <svg viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 14L8 10L11 13L16 6" />
                <path d="M13 6H16V9" />
              </svg>
            </span>
            <div class="capability-copy">
              <h2 class="capability-title">智能调度估价</h2>
              <p class="capability-text">结合干线里程、货重与车型实时核算运费，辅助高效配载接单。</p>
            </div>
          </li>

          <li class="capability-item">
            <span class="capability-icon" aria-hidden="true">
              <svg viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="5" cy="14" r="2" />
                <circle cx="15" cy="6" r="2" />
                <path d="M7 13C10 12 10 8 13 7" />
              </svg>
            </span>
            <div class="capability-copy">
              <h2 class="capability-title">干线可视追踪</h2>
              <p class="capability-text">干线路径地图直观呈现，发运、在途、签收与回单状态全程同步。</p>
            </div>
          </li>

          <li class="capability-item">
            <span class="capability-icon" aria-hidden="true">
              <svg viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
                <path d="M10 2.5L16.5 5.5V10.5C16.5 14.2 13.7 16.8 10 18C6.3 16.8 3.5 14.2 3.5 10.5V5.5L10 2.5Z" />
                <path d="M7.5 10.2L9.2 11.9L12.8 8.3" />
              </svg>
            </span>
            <div class="capability-copy">
              <h2 class="capability-title">四端协同托管</h2>
              <p class="capability-text">货主、司机、客服与运营四端联动，运费托管结算与纠纷仲裁留痕。</p>
            </div>
          </li>
        </ul>
      </div>
    </aside>

    <!-- Right Auth Form Panel -->
    <main class="form-panel">
      <section class="auth-card" :class="{ 'auth-card--wide': mode === 'register' }">
        <header class="auth-card-header">
          <div class="card-brand-mark" aria-hidden="true">
            <svg viewBox="0 0 36 36" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="2" y="2" width="32" height="32" rx="9" fill="rgba(15, 118, 110, 0.10)" stroke="#0f766e" stroke-width="1.5" />
              <path d="M9.5 23.5L15 13L21 19.5L26.5 11.5" stroke="#0f766e" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" />
              <circle cx="9.5" cy="23.5" r="2.25" fill="#f59e0b" />
              <circle cx="15" cy="13" r="2" fill="#0f766e" />
              <circle cx="21" cy="19.5" r="2" fill="#0f766e" />
              <circle cx="26.5" cy="11.5" r="2.5" fill="#14b8a6" stroke="#0f766e" stroke-width="1.1" />
            </svg>
          </div>
          <h2 class="auth-card-title">智能物流运输平台</h2>
        </header>

        <!-- Tactile 3-State Login / Register Switcher -->
        <div class="tactile-tab-group mode-switcher" role="tablist" aria-label="登录或注册模式切换">
          <button
            type="button"
            role="tab"
            :aria-selected="mode === 'login'"
            class="tactile-tab mode-tab"
            :class="{ 'is-active': mode === 'login' }"
            @click="switchMode('login')"
          >
            登录
          </button>
          <button
            type="button"
            role="tab"
            :aria-selected="mode === 'register'"
            class="tactile-tab mode-tab"
            :class="{ 'is-active': mode === 'register' }"
            @click="switchMode('register')"
          >
            注册
          </button>
        </div>

        <!-- LOGIN FORM -->
        <el-form
          v-if="mode === 'login'"
          label-position="top"
          class="auth-form"
          @submit.prevent="doLogin"
        >
          <!-- Username Input + Floating Autofill Dropdown -->
          <el-form-item label="账号" class="username-form-item">
            <div ref="usernameBoxRef" class="username-field-wrap">
              <el-input
                ref="usernameInputRef"
                v-model.trim="loginForm.username"
                placeholder="请输入账号"
                size="large"
                clearable
                autocomplete="username"
                @focus="onUsernameFocus"
                @click="onUsernameFocus"
                @input="onUsernameInput"
                @keydown="onUsernameKeydown"
              >
                <template v-if="savedAccounts.length > 0" #suffix>
                  <button
                    type="button"
                    class="history-toggle-btn"
                    :class="{ 'is-open': showAutofill }"
                    title="展开或收起已保存账号"
                    aria-label="展开或收起已保存账号"
                    @mousedown.prevent
                    @click.stop="toggleAutofillDropdown"
                  >
                    <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M4.5 6.5L8 10L11.5 6.5" />
                    </svg>
                  </button>
                </template>
              </el-input>

              <!-- Floating Account Picker Popover (inspired by LoginWidget.cpp) -->
              <transition name="autofill-pop">
                <div
                  v-if="showAutofill && filteredSavedAccounts.length > 0"
                  class="autofill-popover"
                  role="listbox"
                  aria-label="已保存账号列表"
                  @mousedown.prevent
                >
                  <div class="autofill-header">
                    <span>已保存账号</span>
                    <button
                      type="button"
                      class="autofill-clear-btn"
                      @click.stop="clearAllSavedAccounts"
                    >
                      清空全部
                    </button>
                  </div>
                  <ul class="autofill-list">
                    <li
                      v-for="(item, idx) in filteredSavedAccounts"
                      :key="item.username"
                      role="option"
                      :aria-selected="highlightedIndex === idx"
                      class="autofill-row"
                      :class="{
                        'is-highlighted': highlightedIndex === idx,
                        'is-current': loginForm.username === item.username
                      }"
                      @mouseenter="highlightedIndex = idx"
                      @click="selectSavedAccount(item)"
                    >
                      <span class="autofill-key-icon" aria-hidden="true">
                        <svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round">
                          <circle cx="6.5" cy="9" r="3" />
                          <path d="M9.5 9H15.5M13.5 9V11.2M15.5 9V10.6" />
                        </svg>
                      </span>
                      <div class="autofill-info">
                        <div class="autofill-primary">
                          <span class="autofill-username">{{ item.username }}</span>
                          <span v-if="item.realName && item.realName !== item.username" class="autofill-realname">
                            {{ item.realName }}
                          </span>
                          <span v-if="item.role" class="autofill-role-tag" :class="roleBadgeClass(item.role)">
                            {{ roleShortLabel(item.role) }}
                          </span>
                        </div>
                        <div class="autofill-secondary">
                          <span v-if="item.hasPassword" class="autofill-dots num-mono">
                            {{ maskDots(item.passwordLen) }}
                          </span>
                          <span v-else class="autofill-no-pwd">仅记住账号，需输入密码</span>
                        </div>
                      </div>
                      <button
                        type="button"
                        class="autofill-del-btn"
                        :title="`删除已保存账号 ${item.username}`"
                        :aria-label="`删除已保存账号 ${item.username}`"
                        @mousedown.prevent.stop
                        @click.stop="removeSavedAccount(item.username)"
                      >
                        <svg viewBox="0 0 14 14" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round">
                          <path d="M3.8 3.8L10.2 10.2M10.2 3.8L3.8 10.2" />
                        </svg>
                      </button>
                    </li>
                  </ul>
                </div>
              </transition>
            </div>
          </el-form-item>

          <el-form-item label="密码">
            <el-input
              ref="passwordInputRef"
              v-model="loginForm.password"
              type="password"
              show-password
              placeholder="请输入密码"
              size="large"
              autocomplete="current-password"
              @focus="hideAutofill"
              @keyup.enter="doLogin"
            />
          </el-form-item>

          <div class="login-options-row">
            <el-checkbox v-model="rememberPassword" class="remember-checkbox">
              记住密码
            </el-checkbox>
          </div>

          <el-button
            ref="loginSubmitRef"
            type="primary"
            size="large"
            class="submit-btn"
            :loading="loading"
            @click="doLogin"
          >
            登 录
          </el-button>
        </el-form>

        <!-- REGISTER FORM -->
        <el-form
          v-else
          label-position="top"
          require-asterisk-position="right"
          class="auth-form register-form"
          @submit.prevent="doRegister"
        >
          <el-form-item label="注册角色">
            <el-radio-group v-model="regForm.role" class="role-group">
              <el-radio-button value="SHIPPER">货主</el-radio-button>
              <el-radio-button value="DRIVER">司机</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="账号" required>
                <el-input v-model.trim="regForm.username" placeholder="请输入3~32位账号" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="密码" required>
                <el-input v-model="regForm.password" type="password" show-password placeholder="请输入至少6位密码" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item label="姓名 / 企业">
                <el-input v-model.trim="regForm.real_name" placeholder="请输入姓名或企业名称" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系电话">
                <el-input v-model.trim="regForm.phone" placeholder="请输入联系电话" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <template v-if="regForm.role === 'SHIPPER'">
            <el-form-item label="常用货物类型">
              <el-select
                v-model="regForm.common_goods_list"
                multiple
                collapse-tags
                collapse-tags-tooltip
                clearable
                placeholder="请选择常用货物类型"
                style="width: 100%"
              >
                <el-option v-for="item in GOODS_OPTIONS" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
            <el-form-item label="常用地址">
              <el-input v-model.trim="regForm.address" placeholder="请输入常用发货/收货地址" clearable />
            </el-form-item>
          </template>

          <template v-else>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="车牌号">
                  <el-input v-model.trim="regForm.plate_no" placeholder="请输入车牌号" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="车型">
                  <el-select
                    v-model="regForm.vehicle_type"
                    clearable
                    placeholder="请选择车型"
                    style="width: 100%"
                  >
                    <el-option v-for="item in VEHICLE_OPTIONS" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="当前城市">
                  <el-select
                    v-model="regForm.current_city"
                    filterable
                    clearable
                    placeholder="请选择城市"
                    style="width: 100%"
                  >
                    <el-option v-for="city in CITY_OPTIONS" :key="city" :label="city" :value="city" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="返程意向区域">
                  <el-select
                    v-model="regForm.return_region"
                    clearable
                    placeholder="请选择区域"
                    style="width: 100%"
                  >
                    <el-option v-for="reg in REGION_OPTIONS" :key="reg" :label="reg" :value="reg" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="doRegister">
            注 册 并 登 录
          </el-button>
        </el-form>

        <div v-if="errMsg" class="auth-error-banner" role="alert">
          <svg class="error-icon" viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <circle cx="9" cy="9" r="7" />
            <path d="M9 5.5V9.5" />
            <circle cx="9" cy="12.5" r="0.6" fill="currentColor" stroke="none" />
          </svg>
          <span>{{ errMsg }}</span>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { apiFetch } from './api'

const emit = defineEmits(['success'])
const mode = ref('login')
const loading = ref(false)
const errMsg = ref('')

const STORAGE_KEY = 'smart_logistics_saved_accounts'
const CRED_KEY = 'SLP#2026!CredKey'
const MAX_SAVED_ACCOUNTS = 12

const GOODS_OPTIONS = [
  '普货', '日用品', '电子产品', '建材', '农产品', '易碎品', '冷链', '大件设备', '化工品'
]

const VEHICLE_OPTIONS = [
  '面包车',
  '4.2米厢式货车',
  '6.8米高栏车',
  '9.6米厢式货车',
  '9.6米冷藏车',
  '13米平板车',
  '17.5米大板车'
]

const CITY_OPTIONS = [
  '北京', '天津', '石家庄', '太原', '呼和浩特',
  '沈阳', '大连', '长春', '哈尔滨',
  '上海', '南京', '苏州', '杭州', '宁波', '合肥', '福州', '厦门', '南昌', '济南', '青岛',
  '郑州', '武汉', '长沙',
  '广州', '深圳', '南宁', '海口',
  '重庆', '成都', '贵阳', '昆明',
  '西安', '兰州', '乌鲁木齐'
]

const REGION_OPTIONS = ['华北', '东北', '华东', '华中', '华南', '西南', '西北']

const loginForm = ref({ username: '', password: '' })
const rememberPassword = ref(true)
const regForm = ref({
  role: 'SHIPPER',
  username: '',
  password: '',
  real_name: '',
  phone: '',
  common_goods_list: [],
  address: '',
  plate_no: '',
  vehicle_type: '',
  current_city: '',
  return_region: ''
})

// ---------------- Remembered Accounts State & Safe Persistence ----------------
const savedAccounts = ref([])
const showAutofill = ref(false)
const highlightedIndex = ref(-1)
const suppressAutofillUntil = ref(0)

const usernameBoxRef = ref(null)
const usernameInputRef = ref(null)
const passwordInputRef = ref(null)
const loginSubmitRef = ref(null)

function encodePassword(plain) {
  if (!plain) return ''
  try {
    const encoder = new TextEncoder()
    const bytes = encoder.encode(String(plain))
    const keyBytes = encoder.encode(CRED_KEY)
    let binary = ''
    for (let i = 0; i < bytes.length; i++) {
      binary += String.fromCharCode(bytes[i] ^ keyBytes[i % keyBytes.length])
    }
    return btoa(binary)
  } catch {
    return ''
  }
}

function decodePassword(encoded) {
  if (!encoded || typeof encoded !== 'string') return ''
  try {
    const binary = atob(encoded)
    const keyBytes = new TextEncoder().encode(CRED_KEY)
    const out = new Uint8Array(binary.length)
    for (let i = 0; i < binary.length; i++) {
      out[i] = binary.charCodeAt(i) ^ keyBytes[i % keyBytes.length]
    }
    return new TextDecoder().decode(out)
  } catch {
    return ''
  }
}

function loadSavedAccounts() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    if (!Array.isArray(parsed)) return []

    const seen = new Set()
    const cleaned = []
    for (const entry of parsed) {
      if (!entry || typeof entry !== 'object') continue
      const username = typeof entry.username === 'string' ? entry.username.trim() : ''
      if (!username || seen.has(username)) continue
      seen.add(username)

      const passwordEnc = typeof entry.passwordEnc === 'string' ? entry.passwordEnc : ''
      const decodedPwd = passwordEnc ? decodePassword(passwordEnc) : ''
      const passwordLen = decodedPwd
        ? decodedPwd.length
        : (typeof entry.passwordLen === 'number' && entry.passwordLen > 0 ? Math.min(entry.passwordLen, 24) : 0)

      cleaned.push({
        username,
        passwordEnc: decodedPwd ? passwordEnc : '',
        passwordLen,
        hasPassword: Boolean(decodedPwd),
        role: typeof entry.role === 'string' ? entry.role : '',
        realName: typeof entry.realName === 'string' ? entry.realName : '',
        lastLoginAt: typeof entry.lastLoginAt === 'number' && Number.isFinite(entry.lastLoginAt) ? entry.lastLoginAt : 0
      })
    }

    cleaned.sort((a, b) => b.lastLoginAt - a.lastLoginAt)
    return cleaned.slice(0, MAX_SAVED_ACCOUNTS)
  } catch {
    return []
  }
}

function persistSavedAccounts(list) {
  try {
    const serializable = list.slice(0, MAX_SAVED_ACCOUNTS).map(item => ({
      username: item.username,
      passwordEnc: item.passwordEnc || '',
      passwordLen: item.passwordLen || 0,
      role: item.role || '',
      realName: item.realName || '',
      lastLoginAt: item.lastLoginAt || Date.now()
    }))
    localStorage.setItem(STORAGE_KEY, JSON.stringify(serializable))
  } catch {
    // Ignore storage quota or private-mode restriction errors safely
  }
}

function saveAccountRecord({ username, password, savePwd, role, realName }) {
  const cleanUser = String(username || '').trim()
  if (!cleanUser) return

  const passwordEnc = savePwd && password ? encodePassword(password) : ''
  const passwordLen = passwordEnc ? String(password).length : 0

  const nextEntry = {
    username: cleanUser,
    passwordEnc,
    passwordLen,
    hasPassword: Boolean(passwordEnc),
    role: role || '',
    realName: realName || '',
    lastLoginAt: Date.now()
  }

  const remaining = savedAccounts.value.filter(item => item.username !== cleanUser)
  const updated = [nextEntry, ...remaining].slice(0, MAX_SAVED_ACCOUNTS)
  savedAccounts.value = updated
  persistSavedAccounts(updated)
}

function removeSavedAccount(username) {
  const updated = savedAccounts.value.filter(item => item.username !== username)
  savedAccounts.value = updated
  persistSavedAccounts(updated)
  if (filteredSavedAccounts.value.length === 0) {
    showAutofill.value = false
    highlightedIndex.value = -1
  } else if (highlightedIndex.value >= filteredSavedAccounts.value.length) {
    highlightedIndex.value = filteredSavedAccounts.value.length - 1
  }
}

function clearAllSavedAccounts() {
  savedAccounts.value = []
  persistSavedAccounts([])
  showAutofill.value = false
  highlightedIndex.value = -1
}

const filteredSavedAccounts = computed(() => {
  const q = (loginForm.value.username || '').trim().toLowerCase()
  if (!q) return savedAccounts.value
  return savedAccounts.value.filter(item =>
    item.username.toLowerCase().includes(q) ||
    (item.realName && item.realName.toLowerCase().includes(q))
  )
})

function maskDots(len) {
  const count = Math.max(4, Math.min(Number(len) || 6, 16))
  return '\u2022'.repeat(count)
}

function roleShortLabel(role) {
  return {
    ADMIN: '管理',
    SERVICE: '客服',
    SHIPPER: '货主',
    DRIVER: '司机'
  }[role] || role
}

function roleBadgeClass(role) {
  return {
    ADMIN: 'role-badge--admin',
    SERVICE: 'role-badge--service',
    SHIPPER: 'role-badge--shipper',
    DRIVER: 'role-badge--driver'
  }[role] || 'role-badge--default'
}

// ---------------- Autofill Dropdown & Keyboard Interactions ----------------
function onUsernameFocus() {
  if (loading.value) return
  if (Date.now() < suppressAutofillUntil.value) return
  if (filteredSavedAccounts.value.length > 0) {
    showAutofill.value = true
    highlightedIndex.value = -1
  }
}

function onUsernameInput() {
  if (loading.value) return
  if (Date.now() < suppressAutofillUntil.value) return
  if (filteredSavedAccounts.value.length > 0) {
    showAutofill.value = true
    highlightedIndex.value = -1
  } else {
    showAutofill.value = false
  }
}

function toggleAutofillDropdown() {
  if (showAutofill.value) {
    hideAutofill()
  } else if (filteredSavedAccounts.value.length > 0) {
    showAutofill.value = true
    highlightedIndex.value = -1
  } else if (savedAccounts.value.length > 0) {
    loginForm.value.username = ''
    showAutofill.value = true
    highlightedIndex.value = -1
  }
}

function hideAutofill() {
  showAutofill.value = false
  highlightedIndex.value = -1
}

function selectSavedAccount(item) {
  suppressAutofillUntil.value = Date.now() + 300
  errMsg.value = ''
  loginForm.value.username = item.username

  const decodedPwd = item.passwordEnc ? decodePassword(item.passwordEnc) : ''
  if (decodedPwd) {
    loginForm.value.password = decodedPwd
    rememberPassword.value = true
    hideAutofill()
    nextTick(() => {
      loginSubmitRef.value?.$el?.focus?.()
    })
  } else {
    loginForm.value.password = ''
    rememberPassword.value = false
    hideAutofill()
    nextTick(() => {
      passwordInputRef.value?.focus?.()
    })
  }
}

function onUsernameKeydown(event) {
  if (!showAutofill.value || filteredSavedAccounts.value.length === 0) {
    if (event.key === 'ArrowDown' && filteredSavedAccounts.value.length > 0) {
      event.preventDefault()
      showAutofill.value = true
      highlightedIndex.value = 0
    } else if (event.key === 'Enter') {
      doLogin()
    }
    return
  }

  const len = filteredSavedAccounts.value.length
  if (event.key === 'ArrowDown') {
    event.preventDefault()
    highlightedIndex.value = (highlightedIndex.value + 1) % len
  } else if (event.key === 'ArrowUp') {
    event.preventDefault()
    highlightedIndex.value = highlightedIndex.value <= 0 ? len - 1 : highlightedIndex.value - 1
  } else if (event.key === 'Escape') {
    event.preventDefault()
    hideAutofill()
  } else if (event.key === 'Enter') {
    if (highlightedIndex.value >= 0 && highlightedIndex.value < len) {
      event.preventDefault()
      selectSavedAccount(filteredSavedAccounts.value[highlightedIndex.value])
    } else {
      doLogin()
    }
  }
}

function handleDocumentMouseDown(event) {
  if (!showAutofill.value) return
  const el = usernameBoxRef.value
  if (el && !el.contains(event.target)) {
    hideAutofill()
  }
}

function switchMode(nextMode) {
  mode.value = nextMode
  errMsg.value = ''
  hideAutofill()
}

onMounted(() => {
  savedAccounts.value = loadSavedAccounts()
  document.addEventListener('mousedown', handleDocumentMouseDown)
})

onBeforeUnmount(() => {
  document.removeEventListener('mousedown', handleDocumentMouseDown)
})

// ---------------- Existing Auth API Flows (100% Preserved) ----------------
async function doLogin() {
  errMsg.value = ''
  if (!loginForm.value.username || !loginForm.value.password) {
    errMsg.value = '请输入账号和密码'
    return
  }
  hideAutofill()
  loading.value = true
  try {
    const submittedUsername = loginForm.value.username
    const submittedPassword = loginForm.value.password
    const res = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify(loginForm.value)
    })
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify(res.user))
    saveAccountRecord({
      username: res.user?.username || submittedUsername,
      password: submittedPassword,
      savePwd: rememberPassword.value,
      role: res.user?.role || '',
      realName: res.user?.realName || res.user?.real_name || ''
    })
    emit('success', res.user)
  } catch (e) {
    errMsg.value = e.message
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  errMsg.value = ''
  if (!regForm.value.username || regForm.value.username.length < 3) {
    errMsg.value = '请输入至少 3 位账号'
    return
  }
  if (!regForm.value.password || regForm.value.password.length < 6) {
    errMsg.value = '请输入至少 6 位密码'
    return
  }
  loading.value = true
  try {
    const payload = {
      role: regForm.value.role,
      username: regForm.value.username,
      password: regForm.value.password,
      real_name: regForm.value.real_name,
      phone: regForm.value.phone,
      common_goods: regForm.value.common_goods_list.join(','),
      address: regForm.value.address,
      plate_no: regForm.value.plate_no,
      vehicle_type: regForm.value.vehicle_type,
      current_city: regForm.value.current_city,
      return_region: regForm.value.return_region
    }
    await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    })
    loginForm.value = { username: regForm.value.username, password: regForm.value.password }
    await doLogin()
  } catch (e) {
    errMsg.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ==========================================================================
   Split-Screen Enterprise Dispatch Authentication Layout
   ========================================================================== */
.auth-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(340px, 0.4fr) minmax(440px, 0.6fr);
  background: var(--bg-canvas);
}

/* ---------------- Left Brand Showcase Panel ---------------- */
.brand-panel {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 36px;
  overflow: hidden;
  color: var(--text-sidebar-strong);
  background:
    radial-gradient(640px 440px at 18% 16%, rgba(20, 184, 166, 0.16), transparent 65%),
    radial-gradient(520px 380px at 88% 84%, rgba(15, 118, 110, 0.22), transparent 70%),
    linear-gradient(155deg, #0c1720 0%, var(--bg-sidebar) 46%, #0d272c 100%);
  border-right: 1px solid rgba(148, 179, 200, 0.14);
}

.brand-grid-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image:
    linear-gradient(to right, rgba(148, 179, 200, 0.06) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(148, 179, 200, 0.06) 1px, transparent 1px);
  background-size: 40px 40px;
  mask-image: radial-gradient(ellipse 85% 85% at 50% 45%, #000 50%, transparent 100%);
}

.brand-inner {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.brand-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-mark {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.brand-mark svg {
  width: 48px;
  height: 48px;
}

.brand-titles {
  min-width: 0;
}

.brand-heading {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: -0.015em;
  line-height: 1.25;
  color: #f8fafc;
}

.brand-desc {
  margin: 6px 0 0;
  font-size: 13.5px;
  line-height: 1.55;
  color: #9db4c4;
}

.route-visual {
  width: 100%;
}

.route-svg {
  display: block;
  width: 100%;
  height: auto;
  filter: drop-shadow(0 12px 28px rgba(3, 12, 18, 0.34));
}

.capability-list {
  list-style: none;
  margin: 0;
  padding: 4px 0 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.capability-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.capability-icon {
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 9px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #5eead4;
  background: rgba(20, 184, 166, 0.12);
  border: 1px solid rgba(94, 234, 212, 0.22);
  margin-top: 1px;
}

.capability-icon svg {
  width: 18px;
  height: 18px;
}

.capability-copy {
  min-width: 0;
}

.capability-title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #f1f5f9;
  line-height: 1.35;
}

.capability-text {
  margin: 3px 0 0;
  font-size: 13px;
  line-height: 1.55;
  color: #9db4c4;
}

/* ---------------- Right Auth Form Panel ---------------- */
.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 32px;
  background: var(--bg-canvas);
  overflow-y: auto;
}

.auth-card {
  width: 100%;
  max-width: 446px;
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-xl);
  box-shadow: 0 14px 36px rgba(15, 23, 42, 0.08), 0 2px 6px rgba(15, 23, 42, 0.04);
  padding: 32px 32px 28px;
  transition: max-width var(--transition-tactile);
}

.auth-card--wide {
  max-width: 504px;
}

.auth-card-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 22px;
}

.card-brand-mark {
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.card-brand-mark svg {
  width: 34px;
  height: 34px;
}

.auth-card-title {
  margin: 0;
  font-size: 21px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.015em;
  line-height: 1.3;
}

.auth-card-subtitle {
  margin: 6px 0 0;
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.5;
}

/* Tactile Login / Register Switcher */
.mode-switcher {
  width: 100%;
  display: grid;
  grid-template-columns: 1fr 1fr;
  margin-bottom: 22px;
}

.mode-tab {
  width: 100%;
  padding: 9px 14px;
  font-size: 14px;
}

/* ---------------- Remembered Accounts Quick Strip ---------------- */
.saved-quick-section {
  margin-bottom: 16px;
  padding: 10px 12px 12px;
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  border-radius: 10px;
}

.saved-quick-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.saved-quick-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
}

.inline-icon {
  width: 14px;
  height: 14px;
  color: var(--accent-primary);
}

.text-action-btn {
  padding: 2px 6px;
  border: none;
  border-radius: 5px;
  background: transparent;
  color: var(--text-muted);
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: color var(--transition-tactile), background var(--transition-tactile);
}

.text-action-btn:hover {
  color: var(--accent-coral);
  background: var(--accent-coral-soft);
}

.saved-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.saved-chip {
  padding: 5px 8px 5px 11px;
  font-size: 12.5px;
  gap: 6px;
}

.saved-chip-name {
  max-width: 112px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.saved-chip-role {
  display: inline-flex;
  align-items: center;
  padding: 1px 6px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.4;
}

.saved-chip.is-active .saved-chip-role {
  background: rgba(255, 255, 255, 0.18);
  color: #f8fafc;
  border-color: transparent;
}

.saved-chip-remove {
  width: 18px;
  height: 18px;
  padding: 0;
  border: none;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  transition: background var(--transition-tactile), color var(--transition-tactile);
}

.saved-chip-remove svg {
  width: 11px;
  height: 11px;
}

.saved-chip-remove:hover {
  background: var(--accent-coral-soft);
  color: var(--accent-coral);
}

.saved-chip.is-active .saved-chip-remove {
  color: rgba(255, 255, 255, 0.78);
}

.saved-chip.is-active .saved-chip-remove:hover {
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
}

/* Role semantic tint badges */
.role-badge--admin {
  background: var(--accent-indigo-soft);
  color: var(--accent-indigo);
}

.role-badge--service {
  background: var(--accent-amber-soft);
  color: var(--accent-amber-hover);
}

.role-badge--shipper {
  background: var(--accent-blue-soft);
  color: var(--accent-blue);
}

.role-badge--driver {
  background: var(--accent-emerald-soft);
  color: var(--accent-emerald);
}

.role-badge--default {
  background: var(--bg-surface-subtle);
  color: var(--text-secondary);
}

/* ---------------- Username Input & Floating Autofill Popover ---------------- */
.username-field-wrap {
  position: relative;
  width: 100%;
}

.history-toggle-btn {
  width: 26px;
  height: 26px;
  padding: 0;
  margin-left: 2px;
  border: 1px solid var(--border-subtle);
  border-radius: 6px;
  background: var(--tactile-light-bg);
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  color: var(--text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background var(--transition-tactile), border-color var(--transition-tactile), transform var(--transition-tactile), color var(--transition-tactile);
}

.history-toggle-btn svg {
  width: 14px;
  height: 14px;
  transition: transform var(--transition-tactile);
}

.history-toggle-btn:hover {
  background: var(--tactile-light-hover-bg);
  border-color: var(--tactile-light-hover-border);
  color: var(--text-primary);
}

.history-toggle-btn.is-open {
  background: var(--tactile-light-active-bg);
  border-color: var(--tactile-light-active-border);
  box-shadow: var(--tactile-light-active-shadow);
  color: var(--accent-primary);
}

.history-toggle-btn.is-open svg {
  transform: rotate(180deg);
}

.autofill-popover {
  position: absolute;
  top: calc(100% + 6px);
  left: 0;
  right: 0;
  z-index: 40;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: 11px;
  box-shadow: var(--shadow-popover);
  overflow: hidden;
}

.autofill-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 12px 7px;
  background: var(--bg-surface-muted);
  border-bottom: 1px solid var(--border-subtle);
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.autofill-clear-btn {
  padding: 2px 6px;
  border: none;
  border-radius: 5px;
  background: transparent;
  color: var(--text-muted);
  font-family: var(--font-sans);
  font-size: 11.5px;
  font-weight: 600;
  cursor: pointer;
  transition: color var(--transition-tactile), background var(--transition-tactile);
}

.autofill-clear-btn:hover {
  background: var(--accent-coral-soft);
  color: var(--accent-coral);
}

.autofill-list {
  list-style: none;
  margin: 0;
  padding: 6px;
  max-height: 252px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.autofill-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 8px 8px 10px;
  border-radius: 8px;
  border: 1px solid transparent;
  cursor: pointer;
  transition: background var(--transition-tactile), border-color var(--transition-tactile);
}

.autofill-row:hover,
.autofill-row.is-highlighted {
  background: #edf5f4;
  border-color: var(--accent-primary-border);
}

.autofill-row.is-current {
  background: var(--accent-primary-soft);
}

.autofill-key-icon {
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  border-radius: 8px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  color: var(--accent-primary);
}

.autofill-key-icon svg {
  width: 16px;
  height: 16px;
}

.autofill-info {
  flex: 1;
  min-width: 0;
}

.autofill-primary {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.autofill-username {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--text-primary);
}

.autofill-realname {
  font-size: 12px;
  color: var(--text-muted);
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.autofill-role-tag {
  display: inline-flex;
  align-items: center;
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.45;
}

.autofill-secondary {
  margin-top: 2px;
  font-size: 12px;
  line-height: 1.3;
}

.autofill-dots {
  color: var(--text-muted);
  letter-spacing: 0.08em;
}

.autofill-no-pwd {
  color: var(--text-muted);
  font-size: 11.5px;
}

.autofill-del-btn {
  width: 26px;
  height: 26px;
  flex-shrink: 0;
  padding: 0;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: var(--text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background var(--transition-tactile), color var(--transition-tactile);
}

.autofill-del-btn svg {
  width: 13px;
  height: 13px;
}

.autofill-del-btn:hover {
  background: var(--accent-coral-soft);
  color: var(--accent-coral);
}

.autofill-pop-enter-active,
.autofill-pop-leave-active {
  transition: opacity 150ms cubic-bezier(0.2, 0.8, 0.2, 1), transform 150ms cubic-bezier(0.2, 0.8, 0.2, 1);
}

.autofill-pop-enter-from,
.autofill-pop-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ---------------- Form Spacing & Tactile Controls ---------------- */
.auth-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.auth-form :deep(.el-form-item__label) {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  padding-bottom: 6px;
  line-height: 1.35;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 13px;
}

.login-options-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 18px;
}

.remember-checkbox :deep(.el-checkbox__label) {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}

.role-group {
  width: 100%;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.role-group :deep(.el-radio-button) {
  width: 100%;
}

.role-group :deep(.el-radio-button__inner) {
  width: 100%;
  padding: 10px 14px;
  font-size: 13.5px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 4px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.14em;
}

/* Error Banner (Full Border + Soft Coral Tint, No One-Sided Bar) */
.auth-error-banner {
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 9px;
  background: var(--accent-coral-soft);
  border: 1px solid var(--accent-coral-border);
  color: var(--accent-coral-active);
  font-size: 13px;
  font-weight: 500;
  line-height: 1.45;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.error-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  margin-top: 1px;
  color: var(--accent-coral);
}

/* ---------------- Responsive Breakpoint ---------------- */
@media (max-width: 960px) {
  .auth-shell {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    padding: 32px 24px 28px;
    border-right: none;
    border-bottom: 1px solid rgba(148, 179, 200, 0.14);
  }

  .brand-inner {
    max-width: 520px;
    gap: 20px;
  }

  .route-visual {
    display: none;
  }

  .capability-list {
    gap: 12px;
  }

  .form-panel {
    padding: 28px 16px 36px;
  }

  .auth-card {
    padding: 26px 22px 24px;
  }
}
</style>
