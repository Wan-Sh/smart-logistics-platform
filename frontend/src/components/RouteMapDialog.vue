<template>
  <el-dialog
    v-model="visible"
    width="940px"
    align-center
    class="route-map-dialog"
    @opened="renderChart"
    @closed="onDialogClosed"
  >
    <template #header>
      <div class="map-dialog-hd">
        <div class="map-hd-left">
          <div class="map-hd-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="6" cy="19" r="3" />
              <path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15" />
              <circle cx="18" cy="5" r="3" />
            </svg>
          </div>
          <div>
            <div class="map-hd-title">全国干线路径规划与时效预测</div>
            <div v-if="routeQuery.origin && routeQuery.destination" class="map-hd-sub">
              {{ routeQuery.origin }} → {{ routeQuery.destination }} · 全国公路干线智能路径规划
            </div>
          </div>
        </div>

        <div class="map-hd-controls">
          <button
            type="button"
            class="tactile-pill"
            :class="{ 'is-active': showNetwork }"
            @click="toggleNetwork"
          >
            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="18" cy="5" r="3" />
              <circle cx="6" cy="12" r="3" />
              <circle cx="18" cy="19" r="3" />
              <line x1="8.59" y1="13.51" x2="15.42" y2="17.49" />
              <line x1="15.41" y1="6.51" x2="8.59" y2="10.49" />
            </svg>
            <span>{{ showNetwork ? '全国路网：已显示' : '全国路网：已隐藏' }}</span>
          </button>
        </div>
      </div>
    </template>

    <!-- Route summary strip -->
    <div v-if="routeData" class="route-summary">
      <div class="route-path-flow">
        <template v-for="(city, idx) in (routeData.path || [])" :key="`${city}-${idx}`">
          <span
            class="path-node"
            :class="{
              'is-origin': idx === 0,
              'is-dest': idx === (routeData.path || []).length - 1
            }"
          >
            <span class="node-dot"></span>
            <span>{{ city }}</span>
          </span>
          <svg
            v-if="idx < (routeData.path || []).length - 1"
            class="path-arrow"
            width="14"
            height="14"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
            stroke-linejoin="round"
          >
            <line x1="5" y1="12" x2="19" y2="12" />
            <polyline points="12 5 19 12 12 19" />
          </svg>
        </template>
      </div>

      <div class="route-metrics">
        <div class="metric-cell">
          <span class="metric-label">干线里程</span>
          <span class="metric-val num-mono">{{ formatMetric(routeData.distance_km) }} <small>km</small></span>
        </div>
        <div class="metric-sep"></div>
        <div class="metric-cell">
          <span class="metric-label">预计耗时</span>
          <span class="metric-val num-mono">{{ formatMetric(routeData.eta_hours) }} <small>小时</small></span>
        </div>
        <div class="metric-sep"></div>
        <div class="metric-cell">
          <span class="metric-label">核载货重</span>
          <span class="metric-val num-mono">{{ formatWeight(routeQuery.weight) }} <small>吨</small></span>
        </div>
        <div class="metric-sep"></div>
        <div class="metric-cell metric-cell--status">
          <span class="metric-label">时效预测</span>
          <span :class="['status-pill', isHighRisk ? 'status-pill--danger' : 'status-pill--success']">
            {{ isHighRisk ? '存在延误风险' : '时效正常' }}
          </span>
        </div>
      </div>
    </div>

    <!-- Map container -->
    <div class="map-stage">
      <div v-if="loading" class="map-overlay">
        <span>正在计算最优干线路线与时效...</span>
      </div>
      <div v-else-if="errorMsg" class="map-overlay map-overlay--error">
        <div class="map-error-box">
          <span>{{ errorMsg }}</span>
          <button
            type="button"
            class="tactile-btn tactile-btn--sm"
            @click="open(routeQuery.origin, routeQuery.destination, routeQuery.weight)"
          >
            重试规划
          </button>
        </div>
      </div>

      <div ref="chartEl" class="map-box"></div>

      <div v-if="routeData && !loading" class="map-legend">
        <span class="legend-item"><i class="lg-dot lg-origin"></i>起点</span>
        <span class="legend-item"><i class="lg-dot lg-mid"></i>途经枢纽</span>
        <span class="legend-item"><i class="lg-dot lg-dest"></i>终点</span>
        <span class="legend-item"><i class="lg-line"></i>推荐干线</span>
      </div>

      <button
        v-if="routeData && !loading"
        type="button"
        class="tactile-btn tactile-btn--sm map-reset-btn"
        @click="renderChart"
      >
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" />
          <path d="M3 3v5h5" />
        </svg>
        <span>重置视角</span>
      </button>
    </div>

    <div v-if="routeData?.delay_msg" :class="['route-tip', { 'route-tip--risk': isHighRisk }]">
      <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <circle cx="12" cy="12" r="10" />
        <line x1="12" y1="8" x2="12" y2="12" />
        <line x1="12" y1="16" x2="12.01" y2="16" />
      </svg>
      <span>{{ routeData.delay_msg }}</span>
    </div>

    <template #footer>
      <div class="map-dialog-ft">
        <span class="ft-hint">支持鼠标滚轮缩放及拖拽漫游查看干线枢纽详情</span>
        <button type="button" class="tactile-btn" @click="visible = false">关闭视图</button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, nextTick, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { apiFetch } from '../api'
import { chinaOutlineGeoJson } from '../data/chinaOutline'

if (!echarts.getMap('china_outline')) {
  echarts.registerMap('china_outline', chinaOutlineGeoJson)
}

const visible = ref(false)
const showNetwork = ref(true)
const loading = ref(false)
const errorMsg = ref('')
const routeData = ref(null)
const routeQuery = ref({ origin: '', destination: '', weight: 3 })
const allCities = ref([])
const allEdges = ref([])
const chartEl = ref(null)
let chartInst = null
let openSeq = 0

function normalizeWeight(weight) {
  const num = Number(weight)
  if (!Number.isFinite(num) || num <= 0) return 3
  return Number(num.toFixed(3))
}

function formatWeight(val) {
  const num = Number(val)
  if (!Number.isFinite(num) || num <= 0) return '3'
  return String(Number(num.toFixed(3)))
}

function formatMetric(val) {
  const num = Number(val)
  if (!Number.isFinite(num)) return '-'
  return String(Number(num.toFixed(1)))
}

const isHighRisk = computed(() => {
  if (!routeData.value) return false
  const r = routeData.value.delay_risk
  return r === 1 || r === 'HIGH' || r === true
})

function extractLonLat(pt) {
  if (!pt) return null
  if (Array.isArray(pt) && pt.length >= 2) return [Number(pt[0]), Number(pt[1])]
  if (typeof pt === 'object' && pt.lon != null && pt.lat != null) return [Number(pt.lon), Number(pt.lat)]
  return null
}

function handleResize() {
  if (chartInst) chartInst.resize()
}

function toggleNetwork() {
  showNetwork.value = !showNetwork.value
  renderChart()
}

async function open(origin, destination, weight = 3) {
  const seq = ++openSeq
  const safeWeight = normalizeWeight(weight)
  visible.value = true
  loading.value = true
  errorMsg.value = ''
  routeData.value = null
  routeQuery.value = { origin: origin || '', destination: destination || '', weight: safeWeight }
  try {
    if (allCities.value.length === 0 || allEdges.value.length === 0) {
      const c = await apiFetch('/api/ai/cities')
      allCities.value = c.cities || []
      allEdges.value = c.edges || []
    }
    const res = await apiFetch('/api/ai/route-eta', {
      method: 'POST',
      body: JSON.stringify({ origin_city: origin, destination_city: destination, weight: safeWeight })
    })
    if (seq !== openSeq) return
    routeData.value = res
    await nextTick()
    renderChart()
  } catch (e) {
    if (seq !== openSeq) return
    console.error(e)
    errorMsg.value = '路径规划数据加载失败：' + (e.message || '请稍后重试')
  } finally {
    if (seq === openSeq) loading.value = false
  }
}

function renderChart() {
  if (!chartEl.value || !routeData.value) return
  if (chartInst) chartInst.dispose()
  chartInst = echarts.init(chartEl.value)
  window.addEventListener('resize', handleResize)

  const path = routeData.value.path || []
  const rawCoords = routeData.value.coords || []
  const pathCoords = rawCoords.map(extractLonLat).filter(Boolean)

  const pathPoints = path.map((name, idx) => {
    const ll = pathCoords[idx]
    const isOrigin = idx === 0
    const isDest = idx === path.length - 1
    const nodeColor = isOrigin ? '#f59e0b' : (isDest ? '#059669' : '#0f766e')
    const roleLabel = isOrigin ? '起点枢纽' : (isDest ? '终点枢纽' : '途经枢纽')
    return {
      name,
      value: ll ? [ll[0], ll[1], roleLabel] : [116.4, 39.9, '枢纽'],
      itemStyle: {
        color: nodeColor,
        shadowBlur: 10,
        shadowColor: isOrigin ? 'rgba(245, 158, 11, 0.45)' : (isDest ? 'rgba(5, 150, 105, 0.45)' : 'rgba(15, 118, 110, 0.4)')
      }
    }
  })

  const pathSet = new Set(path)
  const bgCities = allCities.value
    .filter(c => !pathSet.has(c.name))
    .map(c => ({ name: c.name, value: [c.lon, c.lat] }))

  const networkLines = showNetwork.value
    ? allEdges.value.map(e => ({
        fromName: e.from,
        toName: e.to,
        coords: e.coords
      }))
    : []

  const lineSegments = []
  for (let i = 0; i < pathCoords.length - 1; i++) {
    lineSegments.push({
      fromName: path[i],
      toName: path[i + 1],
      coords: [pathCoords[i], pathCoords[i + 1]]
    })
  }

  chartInst.setOption({
    backgroundColor: '#f3f7f8',
    tooltip: {
      trigger: 'item',
      backgroundColor: '#0f1b24',
      borderColor: '#233b4c',
      borderWidth: 1,
      textStyle: { color: '#f8fafc', fontSize: 12.5 },
      formatter: p => {
        if (p.seriesName === '全国干线路网') return `高速干线：${p.data.fromName} — ${p.data.toName}`
        if (p.seriesType === 'lines') return `推荐干线段：${p.data.fromName} → ${p.data.toName}`
        const v = p.value || []
        const roleTxt = v[2] ? ` · ${v[2]}` : ''
        return `${p.name}${roleTxt}<br/>东经 ${Number(v[0] || 0).toFixed(2)}°，北纬 ${Number(v[1] || 0).toFixed(2)}°`
      }
    },
    geo: {
      map: 'china_outline',
      roam: true,
      zoom: 1.18,
      center: [105.5, 35.8],
      itemStyle: {
        areaColor: '#e8f1f3',
        borderColor: '#94b4be',
        borderWidth: 1.35,
        shadowColor: 'rgba(15, 27, 36, 0.08)',
        shadowBlur: 10
      },
      emphasis: {
        itemStyle: { areaColor: '#cce7e3' },
        label: { show: false }
      }
    },
    series: [
      {
        name: '全国干线路网',
        type: 'lines',
        coordinateSystem: 'geo',
        zlevel: 1,
        lineStyle: {
          color: '#a9bec7',
          width: 1.1,
          opacity: 0.72,
          type: 'dashed'
        },
        emphasis: {
          lineStyle: {
            color: '#475569',
            width: 1.8,
            opacity: 0.95
          }
        },
        data: networkLines
      },
      {
        name: '全国物流枢纽',
        type: 'scatter',
        coordinateSystem: 'geo',
        zlevel: 2,
        data: bgCities,
        symbolSize: 6,
        itemStyle: { color: '#7a94a2' },
        label: { show: true, formatter: '{b}', position: 'right', color: '#4f6875', fontSize: 10.5 }
      },
      {
        name: '推荐最优干线',
        type: 'lines',
        coordinateSystem: 'geo',
        zlevel: 3,
        effect: {
          show: true,
          period: 3.2,
          trailLength: 0.3,
          symbol: 'arrow',
          symbolSize: 8,
          color: '#14b8a6'
        },
        lineStyle: {
          color: '#0f766e',
          width: 3.5,
          opacity: 0.94,
          curveness: 0.08
        },
        data: lineSegments
      },
      {
        name: '起讫与途经枢纽',
        type: 'effectScatter',
        coordinateSystem: 'geo',
        zlevel: 4,
        data: pathPoints,
        symbolSize: 12,
        rippleEffect: { brushType: 'stroke', scale: 3.1 },
        label: {
          show: true,
          formatter: '{b}',
          position: 'top',
          distance: 8,
          color: '#0f172a',
          backgroundColor: 'rgba(255, 255, 255, 0.94)',
          borderColor: '#cbd5e1',
          borderWidth: 1,
          borderRadius: 5,
          padding: [3, 7],
          fontWeight: 700,
          fontSize: 12
        }
      }
    ]
  })
}

function onDialogClosed() {
  window.removeEventListener('resize', handleResize)
  if (chartInst) {
    chartInst.dispose()
    chartInst = null
  }
}

onBeforeUnmount(() => {
  onDialogClosed()
})

defineExpose({ open })
</script>

<style scoped>
.map-dialog-hd {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding-right: 26px;
  flex-wrap: wrap;
}

.map-hd-left {
  display: flex;
  align-items: center;
  gap: 11px;
}

.map-hd-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #0f1b24 0%, #0f766e 100%);
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(15, 27, 36, 0.18);
}

.map-hd-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.25;
}

.map-hd-sub {
  margin-top: 2px;
  font-size: 12px;
  color: var(--text-muted);
}

.map-hd-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.route-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 12px 16px;
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
}

.route-path-flow {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.path-node {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: var(--radius-pill);
  font-size: 13px;
  font-weight: 700;
  background: var(--bg-surface);
  color: var(--text-primary);
  border: 1px solid var(--border-subtle);
}

.node-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--accent-primary);
}

.path-node.is-origin {
  background: var(--accent-amber-soft);
  border-color: var(--accent-amber-border);
  color: #92400e;
}

.path-node.is-origin .node-dot {
  background: #f59e0b;
}

.path-node.is-dest {
  background: var(--accent-emerald-soft);
  border-color: var(--accent-emerald-border);
  color: #065f46;
}

.path-node.is-dest .node-dot {
  background: #059669;
}

.path-arrow {
  color: var(--text-placeholder);
  flex-shrink: 0;
}

.route-metrics {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.metric-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.metric-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-muted);
}

.metric-val {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.25;
}

.metric-val small {
  font-family: var(--font-sans);
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.metric-sep {
  width: 1px;
  height: 26px;
  background: var(--border-subtle);
}

.map-stage {
  position: relative;
  margin-top: 12px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-default);
  background: #f3f7f8;
}

.map-box {
  width: 100%;
  height: 460px;
}

.map-overlay {
  position: absolute;
  inset: 0;
  z-index: 6;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(243, 247, 248, 0.88);
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-secondary);
}

.map-overlay--error {
  color: var(--accent-coral);
}

.map-error-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  border-radius: var(--radius-md);
  background: var(--bg-surface);
  border: 1px solid var(--accent-coral-border);
  box-shadow: var(--shadow-card);
}

.map-legend {
  position: absolute;
  left: 12px;
  bottom: 12px;
  z-index: 5;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 6px 12px;
  border-radius: var(--radius-md);
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid var(--border-subtle);
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.08);
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-secondary);
}

.legend-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.lg-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.lg-origin { background: #f59e0b; }
.lg-mid { background: #0f766e; }
.lg-dest { background: #059669; }

.lg-line {
  width: 14px;
  height: 3px;
  border-radius: 2px;
  background: #0f766e;
  display: inline-block;
}

.map-reset-btn {
  position: absolute;
  right: 12px;
  bottom: 12px;
  z-index: 5;
}

.route-tip {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  background: var(--bg-surface-muted);
  padding: 10px 14px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-subtle);
}

.route-tip--risk {
  background: var(--accent-amber-soft);
  border-color: var(--accent-amber-border);
  color: #92400e;
}

.map-dialog-ft {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.ft-hint {
  font-size: 12px;
  color: var(--text-muted);
}
</style>
