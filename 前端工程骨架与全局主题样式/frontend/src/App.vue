<template>
  <Login v-if="!user" @success="onLoginSuccess" />

  <div v-else class="app-shell">
    <!-- Mobile backdrop for responsive sidebar -->
    <div
      v-if="mobileMenuOpen"
      class="sidebar-backdrop"
      @click="mobileMenuOpen = false"
    />

    <!-- Fixed Left Deep-Petrol Sidebar -->
    <aside class="app-sidebar" :class="{ 'is-open': mobileMenuOpen }" aria-label="主导航">
      <div class="sidebar-brand">
        <div class="brand-mark" aria-hidden="true">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 2L3 7v10l9 5 9-5V7l-9-5z" />
            <path d="M3 7l9 5 9-5" />
            <path d="M12 12v10" />
          </svg>
        </div>
        <div class="brand-copy">
          <div class="brand-title">智能物流运输平台</div>
          <span class="role-badge" :class="`role-badge--${roleKey}`">{{ roleLabel }}</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section-label">导航</div>

        <button
          v-for="item in navItems"
          :key="item.key"
          type="button"
          class="tactile-nav-item"
          :class="{ 'is-active': activeNav === item.key }"
          :aria-current="activeNav === item.key ? 'page' : undefined"
          @click="selectNav(item.key)"
        >
          <span class="nav-icon" aria-hidden="true">
            <!-- Admin Overview Icon -->
            <svg v-if="item.icon === 'overview'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="3" width="7" height="9" rx="1.5" />
              <rect x="14" y="3" width="7" height="5" rx="1.5" />
              <rect x="14" y="12" width="7" height="9" rx="1.5" />
              <rect x="3" y="16" width="7" height="5" rx="1.5" />
            </svg>
            <!-- Shipper Cargo/Waybill Icon -->
            <svg v-else-if="item.icon === 'cargo'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
              <path d="m3.3 7 8.7 5 8.7-5" />
              <path d="M12 22V12" />
            </svg>
            <!-- Driver Truck/Dispatch Icon -->
            <svg v-else-if="item.icon === 'truck'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
              <path d="M15 18H9" />
              <path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14" />
              <circle cx="17" cy="18" r="2" />
              <circle cx="7" cy="18" r="2" />
            </svg>
            <!-- Customer Service & Arbitration Icon -->
            <svg v-else-if="item.icon === 'service'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 14h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a9 9 0 0 1 18 0v7a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3" />
            </svg>
            <!-- Wallet Ledger Icon -->
            <svg v-else-if="item.icon === 'wallet'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1" />
              <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
            </svg>
            <!-- Profile Icon -->
            <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="8" r="4" />
              <path d="M20 21a8 8 0 0 0-16 0" />
            </svg>
          </span>
          <span class="nav-label">{{ item.label }}</span>
          <span v-if="activeNav === item.key" class="nav-active-dot" aria-hidden="true" />
        </button>

        <!-- Quick support trigger inside sidebar for Shipper & Driver -->
        <div v-if="showAiAssistant" class="sidebar-quick-section">
          <div class="nav-section-label">快捷服务</div>
          <button
            type="button"
            class="tactile-nav-item sidebar-ai-btn"
            @click="openChat"
          >
            <span class="nav-icon" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                <path d="M8 10h.01" />
                <path d="M12 10h.01" />
                <path d="M16 10h.01" />
              </svg>
            </span>
            <span class="nav-label">智能客服</span>
          </button>
        </div>
      </nav>

      <!-- Sidebar Footer: User Account Summary (clickable shortcut to Profile) -->
      <div class="sidebar-footer">
        <button
          type="button"
          class="sidebar-user-card"
          :class="{ 'is-active': activeNav === 'profile' }"
          title="查看与编辑个人资料"
          @click="selectNav('profile')"
        >
          <span class="sidebar-avatar">{{ avatarChar }}</span>
          <div class="sidebar-user-meta">
            <div class="sidebar-user-name" :title="user.realName || user.username">
              {{ user.realName || user.username }}
            </div>
            <div class="sidebar-user-sub">
              <span>@{{ user.username }}</span>
              <span v-if="formattedBalance !== null" class="sidebar-balance num-mono">
                ¥{{ formattedBalance }}
              </span>
            </div>
          </div>
        </button>
      </div>
    </aside>

    <!-- Right Workspace Column: Slim Top Status Bar + Scrollable Main Canvas -->
    <div class="app-main-column">
      <header class="app-topbar">
        <div class="topbar-left">
          <button
            type="button"
            class="tactile-btn tactile-btn--sm mobile-menu-btn"
            aria-label="切换侧边导航"
            @click="mobileMenuOpen = !mobileMenuOpen"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <line x1="3" y1="6" x2="21" y2="6" />
              <line x1="3" y1="12" x2="21" y2="12" />
              <line x1="3" y1="18" x2="21" y2="18" />
            </svg>
          </button>

          <div class="topbar-breadcrumb">
            <span class="crumb-root">智能物流运输平台</span>
            <span class="crumb-sep" aria-hidden="true">/</span>
            <h1 class="crumb-current">{{ currentNavLabel }}</h1>
          </div>
        </div>

        <div class="topbar-right">
          <span class="system-status-pill">
            <span class="status-dot" aria-hidden="true" />
            <span class="status-text">调度系统在线</span>
          </span>

          <button
            v-if="showAiAssistant"
            type="button"
            class="tactile-btn tactile-btn--primary tactile-btn--sm"
            @click="openChat"
          >
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
            </svg>
            <span>智能客服</span>
          </button>

          <button
            type="button"
            class="tactile-btn tactile-btn--sm"
            @click="logout"
          >
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
              <polyline points="16 17 21 12 16 7" />
              <line x1="21" y1="12" x2="9" y2="12" />
            </svg>
            <span>退出登录</span>
          </button>
        </div>
      </header>

      <main class="app-canvas">
        <div class="app-canvas-inner">
          <template v-if="activeNav === 'main'">
            <ShipperWorkspace
              v-if="user.role === 'SHIPPER'"
              @show-route="openRoute"
              @balance-changed="refreshMe"
              @navigate="selectNav"
            />
            <DriverWorkspace
              v-else-if="user.role === 'DRIVER'"
              @show-route="openRoute"
              @balance-changed="refreshMe"
              @navigate="selectNav"
            />
            <ServiceWorkspace
              v-else-if="user.role === 'SERVICE'"
              @show-route="openRoute"
              @navigate="selectNav"
            />
            <AdminWorkspace
              v-else-if="user.role === 'ADMIN'"
              @show-route="openRoute"
              @navigate="selectNav"
            />
          </template>

          <WalletLogView
            v-else-if="activeNav === 'wallet' && user.role !== 'SERVICE'"
            @updated="refreshMe"
          />

          <ProfileView
            v-else-if="activeNav === 'profile'"
            @updated="refreshMe"
          />
        </div>
      </main>
    </div>

    <RouteMapDialog ref="routeRef" />
    <AiChatDrawer ref="chatRef" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Login from './Login.vue'
import ShipperWorkspace from './components/ShipperWorkspace.vue'
import DriverWorkspace from './components/DriverWorkspace.vue'
import AdminWorkspace from './components/AdminWorkspace.vue'
import ServiceWorkspace from './components/ServiceWorkspace.vue'
import ProfileView from './components/ProfileView.vue'
import WalletLogView from './components/WalletLogView.vue'
import RouteMapDialog from './components/RouteMapDialog.vue'
import AiChatDrawer from './components/AiChatDrawer.vue'
import { apiFetch } from './api'

const user = ref(null)
const activeNav = ref('main')
const mobileMenuOpen = ref(false)
const routeRef = ref(null)
const chatRef = ref(null)

const roleLabel = computed(() => ({
  ADMIN: '管理端',
  SERVICE: '客服端',
  SHIPPER: '货主端',
  DRIVER: '司机端'
}[user.value?.role] || user.value?.role))

const roleKey = computed(() => String(user.value?.role || 'user').toLowerCase())

const showAiAssistant = computed(() =>
  user.value?.role === 'SHIPPER' || user.value?.role === 'DRIVER'
)

const navItems = computed(() => {
  const role = user.value?.role
  const mainMeta = {
    SHIPPER: { label: '货源与运单', icon: 'cargo' },
    DRIVER: { label: '接单与承运', icon: 'truck' },
    SERVICE: { label: '客服与仲裁', icon: 'service' },
    ADMIN: { label: '运营总览', icon: 'overview' }
  }[role] || { label: '首页', icon: 'overview' }

  const items = [
    { key: 'main', label: mainMeta.label, icon: mainMeta.icon }
  ]

  if (role !== 'SERVICE') {
    items.push({
      key: 'wallet',
      label: role === 'ADMIN' ? '平台资金流水' : '资金流水',
      icon: 'wallet'
    })
  }

  items.push({
    key: 'profile',
    label: '个人资料',
    icon: 'profile'
  })

  return items
})

const currentNavLabel = computed(() => {
  const hit = navItems.value.find(item => item.key === activeNav.value)
  return hit ? hit.label : '首页'
})

const avatarChar = computed(() => {
  const n = user.value?.realName || user.value?.username || '用'
  return String(n).slice(0, 1).toUpperCase()
})

const formattedBalance = computed(() => {
  if (!user.value) return null
  if (user.value.role !== 'SHIPPER' && user.value.role !== 'DRIVER') return null
  const raw = user.value.walletBalance ?? user.value.balance
  if (raw === undefined || raw === null) return null
  const num = Number(raw)
  if (Number.isNaN(num)) return null
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
})

function selectNav(key) {
  const valid = navItems.value.some(item => item.key === key)
  if (!valid) return
  activeNav.value = key
  mobileMenuOpen.value = false
  if (typeof window !== 'undefined') {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

function openChat() {
  mobileMenuOpen.value = false
  chatRef.value?.open()
}

function onLoginSuccess(u) {
  user.value = u
  activeNav.value = 'main'
  mobileMenuOpen.value = false
  refreshMe(false)
}

async function refreshMe(logoutOnError = true) {
  try {
    const me = await apiFetch('/api/profile')
    user.value = me
    localStorage.setItem('user', JSON.stringify(me))
  } catch {
    if (logoutOnError) {
      logout()
    }
  }
}

function openRoute(origin, dest, weight) {
  const normalizedWeight = weight === undefined || weight === null || Number.isNaN(Number(weight))
    ? 3
    : Number(weight)
  routeRef.value?.open(origin, dest, normalizedWeight)
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  user.value = null
  mobileMenuOpen.value = false
}

onMounted(async () => {
  if (localStorage.getItem('token')) {
    await refreshMe()
  }
})
</script>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background-color: var(--bg-canvas);
}

/* ---- Fixed Left Sidebar (Deep Slate / Petrol) ---- */
.app-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: linear-gradient(180deg, #12212d 0%, #0f1b24 55%, #0c161e 100%);
  border-right: 1px solid var(--border-sidebar);
  display: flex;
  flex-direction: column;
  z-index: 40;
  color: var(--text-sidebar);
  box-shadow: 4px 0 20px rgba(9, 17, 24, 0.14);
  transition: transform 200ms cubic-bezier(0.2, 0.8, 0.2, 1);
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px 16px 16px;
  border-bottom: 1px solid var(--border-sidebar);
}

.brand-mark {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(180deg, #159489 0%, #0f766e 100%);
  border: 1px solid rgba(94, 234, 212, 0.35);
  box-shadow: 0 3px 10px rgba(15, 118, 110, 0.40), inset 0 1px 0 rgba(255, 255, 255, 0.28);
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.brand-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.brand-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-sidebar-strong);
  letter-spacing: 0.02em;
  line-height: 1.2;
  white-space: nowrap;
}

.role-badge {
  align-self: flex-start;
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.02em;
  border: 1px solid rgba(148, 179, 200, 0.25);
  background: rgba(148, 179, 200, 0.12);
  color: #cbd5e1;
}

.role-badge--admin {
  background: rgba(99, 102, 241, 0.20);
  border-color: rgba(165, 180, 252, 0.38);
  color: #c7d2fe;
}

.role-badge--shipper {
  background: rgba(20, 184, 166, 0.20);
  border-color: rgba(94, 234, 212, 0.36);
  color: #99f6e4;
}

.role-badge--driver {
  background: rgba(245, 158, 11, 0.20);
  border-color: rgba(252, 211, 77, 0.36);
  color: #fde68a;
}

.role-badge--service {
  background: rgba(59, 130, 246, 0.22);
  border-color: rgba(147, 197, 253, 0.38);
  color: #bfdbfe;
}

/* ---- Sidebar Navigation ---- */
.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-section-label {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-sidebar-muted);
  padding: 2px 6px 4px;
  letter-spacing: 0.04em;
}

.nav-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #94b3c8;
  flex-shrink: 0;
  transition: color var(--transition-tactile);
}

.tactile-nav-item:hover .nav-icon {
  color: #e2eef6;
}

.tactile-nav-item.is-active .nav-icon {
  color: #2dd4bf;
}

.nav-label {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-active-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #2dd4bf;
  box-shadow: 0 0 8px rgba(45, 212, 191, 0.72);
  flex-shrink: 0;
}

.sidebar-quick-section {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid var(--border-sidebar);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sidebar-ai-btn .nav-icon {
  color: #5eead4;
}

/* ---- Sidebar Footer Profile Summary ---- */
.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--border-sidebar);
  background: rgba(8, 16, 22, 0.36);
}

.sidebar-user-card {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 11px;
  border-radius: 10px;
  font-family: var(--font-sans);
  text-align: left;
  cursor: pointer;
  background: linear-gradient(180deg, #1b3040 0%, #152634 100%);
  border: 1px solid rgba(148, 179, 200, 0.18);
  box-shadow: 0 2px 4px rgba(3, 10, 16, 0.34), inset 0 1px 0 rgba(255, 255, 255, 0.08);
  transition: background var(--transition-tactile),
              border-color var(--transition-tactile),
              box-shadow var(--transition-tactile),
              transform var(--transition-tactile);
}

.sidebar-user-card:hover:not(.is-active) {
  background: linear-gradient(180deg, #152634 0%, #111f2b 100%);
  border-color: rgba(148, 179, 200, 0.26);
  box-shadow: 0 1px 2px rgba(3, 10, 16, 0.30), inset 0 1px 0 rgba(255, 255, 255, 0.04);
}

.sidebar-user-card:active,
.sidebar-user-card.is-active {
  background: linear-gradient(180deg, #072928 0%, #0b3c3a 100%);
  border-color: rgba(45, 212, 191, 0.42);
  box-shadow: inset 0 2px 6px rgba(2, 12, 14, 0.65), inset 0 1px 2px rgba(2, 12, 14, 0.45);
  transform: translateY(1px);
}

.sidebar-avatar {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: linear-gradient(135deg, #14b8a6 0%, #0f766e 100%);
  color: #ffffff;
  font-size: 14px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.25);
}

.sidebar-user-meta {
  min-width: 0;
  flex: 1;
}

.sidebar-user-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-sidebar-strong);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sidebar-user-sub {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--text-sidebar-muted);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
}

.sidebar-balance {
  color: #5eead4;
  font-weight: 600;
}

/* ---- Right Column: Top Status Bar + Main Canvas ---- */
.app-main-column {
  flex: 1;
  min-width: 0;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.app-topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  height: var(--topbar-height);
  padding: 0 26px;
  background: var(--bg-header);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.mobile-menu-btn {
  display: none;
  padding: 0 9px;
}

.topbar-breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.crumb-root {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-muted);
  white-space: nowrap;
}

.crumb-sep {
  color: var(--border-strong);
  font-size: 13px;
}

.crumb-current {
  margin: 0;
  font-size: 15.5px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.01em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.system-status-pill {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 11px;
  border-radius: 999px;
  background: var(--accent-emerald-soft);
  border: 1px solid var(--accent-emerald-border);
  font-size: 12px;
  font-weight: 600;
  color: var(--accent-emerald-hover);
  white-space: nowrap;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--accent-emerald);
}

/* ---- Main Scrollable Canvas ---- */
.app-canvas {
  flex: 1;
  padding: 22px 26px 32px;
  min-width: 0;
}

.app-canvas-inner {
  width: 100%;
  max-width: 1520px;
  margin: 0 auto;
}

/* ---- Responsive Sidebar Drawer ---- */
.sidebar-backdrop {
  display: none;
}

@media (max-width: 960px) {
  .app-sidebar {
    transform: translateX(-100%);
  }

  .app-sidebar.is-open {
    transform: translateX(0);
  }

  .sidebar-backdrop {
    display: block;
    position: fixed;
    inset: 0;
    background: rgba(15, 23, 42, 0.45);
    z-index: 35;
  }

  .app-main-column {
    margin-left: 0;
  }

  .mobile-menu-btn {
    display: inline-flex;
  }

  .crumb-root,
  .crumb-sep {
    display: none;
  }

  .app-topbar {
    padding: 0 16px;
  }

  .app-canvas {
    padding: 16px 16px 28px;
  }
}

@media (max-width: 600px) {
  .system-status-pill {
    display: none;
  }
}
</style>
