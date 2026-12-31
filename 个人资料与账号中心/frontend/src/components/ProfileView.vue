<template>
  <div class="profile-page" v-if="profile">
    <!-- Top Profile Header Card -->
    <div class="panel-card profile-hero-card">
      <div class="hero-left">
        <div class="avatar">{{ avatarChar }}</div>
        <div class="identity">
          <div class="name-row">
            <h2 class="real-name">{{ profile.realName || profile.username }}</h2>
            <span :class="['status-pill', rolePillClass]">
              {{ ROLE_LABELS[profile.role] || profile.role }}
            </span>
          </div>
          <div class="account-meta">
            <span>登录账号：<strong class="num-mono">{{ profile.username }}</strong></span>
            <span v-if="profile.phone" class="meta-dot">·</span>
            <span v-if="profile.phone" class="num-mono">{{ profile.phone }}</span>
          </div>
        </div>
      </div>

      <div class="hero-metrics" v-if="profile.role === 'SHIPPER' || profile.role === 'DRIVER'">
        <div class="metric-item">
          <div class="metric-label">账户余额</div>
          <div class="metric-val price num-mono">￥{{ formatMoney(profile.walletBalance) }}</div>
        </div>
        <div class="metric-divider"></div>
        <div class="metric-item">
          <div class="metric-label">信用评分</div>
          <div class="metric-val credit num-mono">{{ profile.creditScore }}</div>
        </div>
      </div>

      <div class="hero-metrics" v-else>
        <div class="metric-item">
          <div class="metric-label">账号状态</div>
          <div class="metric-status">
            <span class="status-pill status-pill--success">正常启用</span>
          </div>
        </div>
        <div class="metric-divider"></div>
        <div class="metric-item">
          <div class="metric-label">权限</div>
          <div class="metric-val role-val">{{ ROLE_LABELS[profile.role] || profile.role }}</div>
        </div>
      </div>
    </div>

    <!-- Sectioned Profile Edit Card -->
    <div class="panel-card profile-form-card">
      <div class="panel-header">
        <div>
          <h3 class="panel-title">个人资料与业务配置</h3>
          <p class="panel-subtitle">完善联系信息与业务偏好，保存后将实时同步至运单与调度展示</p>
        </div>
        <button
          type="button"
          class="tactile-btn tactile-btn--sm"
          :disabled="loading || saving"
          @click="load"
        >
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8" />
            <path d="M21 3v5h-5" />
          </svg>
          <span>重新加载</span>
        </button>
      </div>

      <el-form label-position="top" class="profile-form">
        <div class="form-section">
          <div class="section-heading">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
              <circle cx="12" cy="7" r="4" />
            </svg>
            <span>基本联系资料</span>
          </div>

          <el-row :gutter="18">
            <el-col :xs="24" :sm="12">
              <el-form-item label="真实姓名 / 企业名称">
                <el-input v-model.trim="profile.realName" placeholder="请输入姓名或企业名称" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="联系电话">
                <el-input v-model.trim="profile.phone" placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="常用地址">
            <el-input v-model.trim="profile.address" placeholder="请输入常用发货、收货或驻地地址" />
          </el-form-item>

          <el-form-item v-if="profile.role === 'SHIPPER'" label="常用货物类型">
            <el-select
              v-model="goodsList"
              multiple
              filterable
              allow-create
              default-first-option
              clearable
              placeholder="请选择常用货物类型"
              style="width: 100%"
            >
              <el-option v-for="item in GOODS_OPTIONS" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>

          <el-form-item v-if="profile.role === 'DRIVER'" label="可承运货物类型">
            <el-select
              v-model="goodsList"
              multiple
              filterable
              allow-create
              default-first-option
              clearable
              placeholder="请选择可承运货物类型"
              style="width: 100%"
            >
              <el-option v-for="item in GOODS_OPTIONS" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
        </div>

        <div v-if="profile.driverProfile" class="form-section form-section--bordered">
          <div class="section-heading">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <rect x="1" y="3" width="15" height="13" rx="1" />
              <polygon points="16 8 20 8 23 11 23 16 16 16 16 8" />
              <circle cx="5.5" cy="18.5" r="2.5" />
              <circle cx="18.5" cy="18.5" r="2.5" />
            </svg>
            <span>车辆与运力档案</span>
          </div>

          <el-row :gutter="18">
            <el-col :xs="24" :sm="12">
              <el-form-item label="车牌号">
                <el-input v-model.trim="profile.driverProfile.plate_no" placeholder="请输入车牌号" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="车型">
                <el-select
                  v-model="profile.driverProfile.vehicle_type"
                  filterable
                  allow-create
                  default-first-option
                  clearable
                  placeholder="请选择车型"
                  style="width: 100%"
                >
                  <el-option v-for="item in VEHICLE_OPTIONS" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="18">
            <el-col :xs="24" :sm="12">
              <el-form-item label="当前城市">
                <el-select
                  v-model="profile.driverProfile.current_city"
                  filterable
                  clearable
                  placeholder="请选择当前所在城市"
                  style="width: 100%"
                >
                  <el-option v-for="city in CITY_OPTIONS" :key="city" :label="city" :value="city" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="返程意向区域">
                <el-select
                  v-model="profile.driverProfile.return_region"
                  clearable
                  placeholder="请选择返程意向区域"
                  style="width: 100%"
                >
                  <el-option v-for="reg in REGION_OPTIONS" :key="reg" :label="reg" :value="reg" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <div class="form-footer">
          <div class="security-note">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
            </svg>
            <span>账号凭证采用加密保护，如需重置登录密码请联系平台管理员</span>
          </div>

          <div class="form-actions">
            <button
              type="button"
              class="tactile-btn"
              :disabled="saving || loading"
              @click="resetProfile"
            >
              还原修改
            </button>
            <button
              type="button"
              class="tactile-btn tactile-btn--primary save-btn"
              :disabled="saving"
              @click="saveProfile"
            >
              <svg v-if="!saving" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z" />
                <polyline points="17 21 17 13 7 13 7 21" />
                <polyline points="7 3 7 8 15 8" />
              </svg>
              <span>{{ saving ? '保存中...' : '保存资料' }}</span>
            </button>
          </div>
        </div>
      </el-form>
    </div>
  </div>

  <div v-else-if="loading" class="profile-page">
    <div class="panel-card profile-state-card">正在加载个人资料...</div>
  </div>

  <div v-else-if="loadError" class="profile-page">
    <div class="panel-card profile-state-card profile-state-card--error">
      <span>{{ loadError }}</span>
      <button type="button" class="tactile-btn tactile-btn--sm" @click="load">重新加载</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { apiFetch, ROLE_LABELS } from '../api'

const emit = defineEmits(['updated'])
const profile = ref(null)
const goodsList = ref([])
const loading = ref(false)
const saving = ref(false)
const loadError = ref('')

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

const avatarChar = computed(() => {
  const n = profile.value?.realName || profile.value?.username || '用'
  return String(n).slice(0, 1).toUpperCase()
})

const rolePillClass = computed(() => ({
  ADMIN: 'status-pill--primary',
  SERVICE: 'status-pill--indigo',
  SHIPPER: 'status-pill--success',
  DRIVER: 'status-pill--warning'
}[profile.value?.role] || 'status-pill--neutral'))

function formatMoney(val) {
  const num = Number(val ?? 0)
  if (Number.isNaN(num)) return '0.00'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    const data = await apiFetch('/api/profile')
    profile.value = {
      ...data,
      realName: data?.realName ?? '',
      phone: data?.phone ?? '',
      address: data?.address ?? ''
    }
    const raw = data?.commonGoods || ''
    goodsList.value = raw
      ? String(raw).split(/[,，、]/).map(s => s.trim()).filter(Boolean)
      : []
  } catch (e) {
    loadError.value = e.message || '个人资料加载失败'
    ElMessage.error(loadError.value)
  } finally {
    loading.value = false
  }
}

async function resetProfile() {
  await load()
  if (!loadError.value) {
    ElMessage.info('已还原为最新保存的资料')
  }
}

async function saveProfile() {
  if (saving.value || !profile.value) return
  saving.value = true
  try {
    const payload = {
      realName: profile.value.realName ?? '',
      phone: profile.value.phone ?? '',
      address: profile.value.address ?? '',
      commonGoods: goodsList.value.join(','),
      ...(profile.value.driverProfile || {})
    }
    await apiFetch('/api/profile', { method: 'PUT', body: JSON.stringify(payload) })
    ElMessage.success('个人资料已保存')
    emit('updated')
  } catch (e) {
    ElMessage.error(e.message || '保存个人资料失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.profile-page {
  max-width: 860px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.profile-hero-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  padding: 22px 24px;
  background: linear-gradient(135deg, #ffffff 0%, #f5faf9 100%);
  border-color: var(--border-subtle);
}

.hero-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(140deg, #0f1b24 0%, #0f766e 100%);
  color: #ffffff;
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(15, 27, 36, 0.22);
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.real-name {
  margin: 0;
  font-size: 19px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.25;
}

.account-meta {
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-muted);
}

.account-meta strong {
  color: var(--text-secondary);
  font-weight: 600;
}

.meta-dot {
  color: var(--border-strong);
}

.hero-metrics {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 12px 20px;
  border-radius: var(--radius-md);
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
}

.metric-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 84px;
}

.metric-label {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.metric-val {
  font-size: 19px;
  font-weight: 700;
  line-height: 1.2;
}

.metric-val.price {
  color: var(--accent-primary);
}

.metric-val.credit {
  color: var(--accent-emerald);
}

.metric-val.role-val {
  font-size: 15px;
  color: var(--text-primary);
}

.metric-status {
  margin-top: 2px;
}

.metric-divider {
  width: 1px;
  height: 32px;
  background: var(--border-subtle);
}

.profile-form-card {
  padding: 20px 24px 22px;
}

.form-section {
  display: flex;
  flex-direction: column;
}

.form-section--bordered {
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid var(--border-subtle);
}

.section-heading {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 14px;
}

.section-heading svg {
  color: var(--accent-primary);
}

.profile-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--text-secondary);
  padding-bottom: 6px;
}

.form-footer {
  margin-top: 16px;
  padding-top: 18px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.security-note {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: var(--text-muted);
}

.security-note svg {
  color: var(--accent-primary);
  flex-shrink: 0;
}

.form-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.save-btn {
  min-width: 132px;
}

.profile-state-card {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  min-height: 160px;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.profile-state-card--error {
  color: var(--accent-coral);
}
</style>
