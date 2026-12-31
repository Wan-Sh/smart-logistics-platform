<template>
  <div class="wallet-view">
    <div class="page-header">
      <div>
        <h2 class="page-title">
          {{ profile?.role === 'ADMIN' ? '平台资金托管与结算总流水' : '资金托管与结算流水' }}
        </h2>
        <p class="page-desc">
          {{ profile?.role === 'ADMIN' ? '实时监管全平台运费托管冻结、运单结算入账及理赔分账记录' : '查看账户余额变动、运费托管冻结与运单结算明细' }}
        </p>
      </div>
      <div class="header-actions">
        <button
          v-if="profile?.role === 'SHIPPER'"
          type="button"
          class="tactile-btn tactile-btn--primary"
          :disabled="recharging"
          @click="recharge"
        >
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19" />
            <line x1="5" y1="12" x2="19" y2="12" />
          </svg>
          <span>{{ recharging ? '充值处理中...' : '账户充值 +￥5,000' }}</span>
        </button>
        <button
          type="button"
          class="tactile-btn"
          :disabled="loading"
          @click="load"
        >
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8" />
            <path d="M21 3v5h-5" />
          </svg>
          <span>{{ loading ? '刷新中...' : '刷新流水' }}</span>
        </button>
      </div>
    </div>

    <!-- Summary Clickable KPI Cards (ADMIN) -->
    <div v-if="profile?.role === 'ADMIN'" class="kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'ESCROW_FREEZE' }"
        @click="jumpFilter('ESCROW_FREEZE', 'admin-frozen')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">当前托管中总额</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
              <path d="M7 11V7a5 5 0 0 1 10 0v4" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value">￥{{ formatMoney(platformStats.frozenAmount) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>在途运单担保托管资金</span>
          <span class="kpi-jump-hint">筛选冻结 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--emerald kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'ESCROW_SETTLE' }"
        @click="jumpFilter('ESCROW_SETTLE', 'admin-settled')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">累计已结算总额</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
              <polyline points="22 4 12 14.01 9 11.01" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value val-positive">￥{{ formatMoney(platformStats.settledAmount) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>已完成结算放款总额</span>
          <span class="kpi-jump-hint">筛选结算 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--indigo kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'ALL' }"
        @click="jumpFilter('ALL', 'admin-all')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">当前流水记录</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <line x1="8" y1="6" x2="21" y2="6" />
              <line x1="8" y1="12" x2="21" y2="12" />
              <line x1="8" y1="18" x2="21" y2="18" />
              <line x1="3" y1="6" x2="3.01" y2="6" />
              <line x1="3" y1="12" x2="3.01" y2="12" />
              <line x1="3" y1="18" x2="3.01" y2="18" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value">{{ logs.length }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>最近 100 笔平台账务明细</span>
          <span class="kpi-jump-hint">查看全部 ›</span>
        </div>
      </button>
    </div>

    <!-- Summary Clickable KPI Cards (SHIPPER / DRIVER) -->
    <div v-else-if="profile" class="kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'ALL' && activeKpi === 'balance' }"
        @click="jumpFilter('ALL', 'balance')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">当前可用余额</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4" />
              <path d="M3 5v14a2 2 0 0 0 2 2h16v-5" />
              <path d="M18 12a2 2 0 0 0 0 4h4v-4Z" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value val-primary">￥{{ formatMoney(profile.walletBalance) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>{{ profile.role === 'SHIPPER' ? '可用于运费托管及在线结算' : '已结算可支配运费余额' }}</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--emerald kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'IN' }"
        @click="jumpFilter('IN', 'in')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">累计入账金额</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18" />
              <polyline points="17 6 23 6 23 12" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value val-positive">+￥{{ formatMoney(totalIncome) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>充值、结算入账及退还合计</span>
          <span class="kpi-jump-hint">筛选入账 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--amber kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'OUT' }"
        @click="jumpFilter('OUT', 'out')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">累计冻结/支出</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6" />
              <polyline points="17 18 23 18 23 12" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value val-negative">-￥{{ formatMoney(totalOutflow) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>运费托管冻结及扣款合计</span>
          <span class="kpi-jump-hint">筛选支出 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--blue kpi-card--clickable"
        :class="{ 'is-active': activeFilter === 'ALL' && activeKpi !== 'balance' }"
        @click="jumpFilter('ALL', 'count')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">交易明细笔数</span>
          <span class="kpi-card__icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
              <polyline points="14 2 14 8 20 8" />
              <line x1="16" y1="13" x2="8" y2="13" />
              <line x1="16" y1="17" x2="8" y2="17" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value">{{ logs.length }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>按流水号实时排序归档</span>
          <span class="kpi-jump-hint">查看全部 ›</span>
        </div>
      </button>
    </div>

    <!-- Transaction Ledger Table -->
    <div ref="ledgerPanelRef" class="panel-card">
      <div class="panel-header">
        <div>
          <h3 class="panel-title">资金变动明细</h3>
          <p class="panel-subtitle">当前筛选共 {{ filteredLogs.length }} 条记录</p>
        </div>

        <div class="filter-pills">
          <button
            v-for="opt in filterOptions"
            :key="opt.value"
            type="button"
            class="tactile-pill"
            :class="{ 'is-active': activeFilter === opt.value }"
            @click="onPillClick(opt.value)"
          >
            {{ opt.label }}
          </button>
        </div>
      </div>

      <el-table
        :data="filteredLogs"
        v-loading="loading"
        stripe
        empty-text="当前筛选条件下暂无资金流水记录"
        :default-sort="{ prop: 'id', order: 'descending' }"
        style="width: 100%"
      >
        <el-table-column prop="id" label="流水号" width="96" sortable>
          <template #default="{ row }">
            <span class="num-mono id-cell">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column v-if="profile?.role === 'ADMIN'" label="关联账户" min-width="135">
          <template #default="{ row }">
            <div class="acct-cell">
              <span class="acct-name">{{ row.real_name || row.username || '-' }}</span>
              <span v-if="row.username && row.real_name" class="acct-sub">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="变动类型" min-width="145">
          <template #default="{ row }">
            <span :class="['status-pill', actionPillClass(row.action)]">
              {{ actionLabel(row.action) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="变动金额" min-width="135" align="right">
          <template #default="{ row }">
            <span
              class="num-mono amount-cell"
              :class="Number(row.amount) >= 0 ? 'amount-pos' : 'amount-neg'"
            >
              {{ Number(row.amount) >= 0 ? `+￥${formatMoney(row.amount)}` : `-￥${formatMoney(Math.abs(Number(row.amount)))}` }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="变动前余额" min-width="130" align="right">
          <template #default="{ row }">
            <span class="num-mono bal-before">￥{{ formatMoney(row.balance_before) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="变动后余额" min-width="130" align="right">
          <template #default="{ row }">
            <span class="num-mono bal-after">￥{{ formatMoney(row.balance_after) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="变动时间" width="152">
          <template #default="{ row }">
            <span class="num-mono time-cell">{{ formatDateTime(row.created_at) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="流水说明" min-width="230" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="remark-text">{{ formatRemark(row.remark) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { apiFetch, WALLET_ACTION_LABELS } from '../api'

const emit = defineEmits(['updated'])
const profile = ref(null)
const logs = ref([])
const loading = ref(false)
const recharging = ref(false)
const activeFilter = ref('ALL')
const activeKpi = ref('count')
const ledgerPanelRef = ref(null)
const platformStats = ref({ frozenAmount: 0, settledAmount: 0 })

const ACTION_LABELS = {
  ...WALLET_ACTION_LABELS,
  RECHARGE: '账户充值',
  ESCROW_FREEZE: '运费托管冻结',
  ESCROW_SETTLE: '运单结算入账',
  ESCROW_REFUND: '取消退还运费',
  CANCEL_REFUND: '取消退还运费',
  BREACH_REFUND: '爽约退还运费',
  CLAIM_PAYOUT: '理赔赔付入账',
  CLAIM_REFUND: '理赔全额退款'
}

const filterOptions = computed(() => {
  if (profile.value?.role === 'ADMIN') {
    return [
      { label: '全部记录', value: 'ALL' },
      { label: '托管冻结', value: 'ESCROW_FREEZE' },
      { label: '结算入账', value: 'ESCROW_SETTLE' },
      { label: '全部入账', value: 'IN' },
      { label: '全部支出', value: 'OUT' }
    ]
  }
  return [
    { label: '全部记录', value: 'ALL' },
    { label: '收入 / 入账', value: 'IN' },
    { label: '支出 / 冻结', value: 'OUT' }
  ]
})

const filteredLogs = computed(() => {
  const f = activeFilter.value
  if (f === 'ESCROW_FREEZE') {
    return logs.value.filter(r => r.action === 'ESCROW_FREEZE')
  }
  if (f === 'ESCROW_SETTLE') {
    return logs.value.filter(r => r.action === 'ESCROW_SETTLE')
  }
  if (f === 'IN') {
    return logs.value.filter(r => Number(r.amount) >= 0)
  }
  if (f === 'OUT') {
    return logs.value.filter(r => Number(r.amount) < 0)
  }
  return logs.value
})

const totalIncome = computed(() =>
  logs.value.reduce((acc, r) => acc + (Number(r.amount) > 0 ? Number(r.amount) : 0), 0)
)

const totalOutflow = computed(() =>
  logs.value.reduce((acc, r) => acc + (Number(r.amount) < 0 ? Math.abs(Number(r.amount)) : 0), 0)
)

function jumpFilter(filterVal, kpiKey) {
  activeFilter.value = filterVal
  activeKpi.value = kpiKey
  ledgerPanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
}

function onPillClick(filterVal) {
  activeFilter.value = filterVal
  if (filterVal === 'ALL') activeKpi.value = 'count'
  else if (filterVal === 'IN') activeKpi.value = 'in'
  else if (filterVal === 'OUT') activeKpi.value = 'out'
  else activeKpi.value = filterVal
}

function formatMoney(val) {
  const num = Number(val ?? 0)
  if (Number.isNaN(num)) return '0.00'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function formatDateTime(raw) {
  if (!raw) return '-'
  const normalized = typeof raw === 'string' ? raw.replace(' ', 'T') : raw
  const d = new Date(normalized)
  if (Number.isNaN(d.getTime())) return String(raw).slice(0, 16)
  const y = d.getFullYear()
  const mo = String(d.getMonth() + 1).padStart(2, '0')
  const da = String(d.getDate()).padStart(2, '0')
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${mo}-${da} ${hh}:${mm}`
}

function actionLabel(action) {
  if (!action) return '资金变动'
  return ACTION_LABELS[action] || '账户资金变动'
}

function actionPillClass(action) {
  if (action === 'ESCROW_SETTLE' || action === 'RECHARGE' || action === 'CLAIM_PAYOUT') return 'status-pill--success'
  if (action === 'ESCROW_FREEZE') return 'status-pill--danger'
  if (action === 'CANCEL_REFUND' || action === 'BREACH_REFUND' || action === 'ESCROW_REFUND' || action === 'CLAIM_REFUND') {
    return 'status-pill--warning'
  }
  return 'status-pill--neutral'
}

function formatRemark(text) {
  if (!text) return '-'
  return String(text)
    .replace(/\(PARTIAL\)/g, '（部分赔付）')
    .replace(/\(REFUND_ALL\)/g, '（全额退款）')
    .replace(/\(REJECTED\)/g, '（驳回理赔）')
}

async function load() {
  loading.value = true
  try {
    profile.value = await apiFetch('/api/profile')
    const data = await apiFetch('/api/wallet/logs')
    logs.value = Array.isArray(data) ? data : []
    if (profile.value?.role === 'ADMIN') {
      try {
        const st = await apiFetch('/api/stats/overview')
        platformStats.value = {
          frozenAmount: st.frozenAmount ?? 0,
          settledAmount: st.settledAmount ?? 0
        }
      } catch (_) {}
    }
  } catch (e) {
    ElMessage.error(e.message || '加载资金流水失败')
  } finally {
    loading.value = false
  }
}

async function recharge() {
  if (recharging.value) return
  recharging.value = true
  try {
    await apiFetch('/api/wallet/recharge', { method: 'POST', body: JSON.stringify({ amount: 5000 }) })
    ElMessage.success('充值 ￥5000 成功')
    await load()
    emit('updated')
  } catch (e) {
    ElMessage.error(e.message || '充值失败，请稍后重试')
  } finally {
    recharging.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.wallet-view {
  display: flex;
  flex-direction: column;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

/* Tactile 3-state clickable KPI cards */
.kpi-card--clickable {
  width: 100%;
  text-align: left;
  font-family: inherit;
  cursor: pointer;
  background: linear-gradient(180deg, #ffffff 0%, #f6f9fc 100%);
  border: 1px solid var(--border-default);
  box-shadow: 0 2px 5px rgba(15, 23, 42, 0.07), inset 0 1px 0 rgba(255, 255, 255, 0.95);
  transition: background var(--transition-tactile),
              border-color var(--transition-tactile),
              box-shadow var(--transition-tactile),
              transform var(--transition-tactile);
}

.kpi-card--clickable:hover:not(.is-active) {
  background: linear-gradient(180deg, #eff4f9 0%, #e4ecf4 100%);
  border-color: #aebfd1;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.09), inset 0 1px 0 rgba(255, 255, 255, 0.55);
}

.kpi-card--clickable:active,
.kpi-card--clickable.is-active {
  background: linear-gradient(180deg, #d7ece8 0%, #e4f3f0 100%);
  border-color: var(--accent-primary);
  box-shadow: inset 0 2px 5px rgba(9, 79, 74, 0.22), inset 0 1px 2px rgba(9, 79, 74, 0.14);
  transform: translateY(1px);
}

.kpi-card__meta--between {
  justify-content: space-between;
  width: 100%;
}

.kpi-jump-hint {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--accent-primary);
  white-space: nowrap;
}

.val-primary {
  color: var(--accent-primary);
}

.val-positive {
  color: var(--accent-emerald);
}

.val-negative {
  color: var(--accent-amber-hover);
}

.filter-pills {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.id-cell {
  font-weight: 600;
  color: var(--text-muted);
}

.acct-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.acct-name {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 13px;
}

.acct-sub {
  font-size: 11.5px;
  color: var(--text-muted);
}

.amount-cell {
  font-weight: 700;
  font-size: 13.5px;
}

.amount-pos {
  color: var(--accent-emerald);
}

.amount-neg {
  color: var(--accent-coral);
}

.bal-before {
  color: var(--text-muted);
}

.bal-after {
  font-weight: 700;
  color: var(--text-primary);
}

.time-cell {
  font-size: 12px;
  color: var(--text-muted);
}

.remark-text {
  color: var(--text-secondary);
}
</style>
