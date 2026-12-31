<template>
  <div class="shipper-workspace">
    <!-- 顶部业务概览指标（可点击跳转筛选运单） -->
    <div class="kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--interactive"
        :class="{ 'is-active': stateFilter === '' }"
        @click="jumpToOrders('')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">全部运单</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
              <path d="m3.3 7 8.7 5 8.7-5" />
              <path d="M12 22V12" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ kpiStats.total }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>待承运 <strong class="num-mono">{{ kpiStats.waiting }}</strong> 单</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--blue kpi-card--interactive"
        :class="{ 'is-active': stateFilter === 'ACTIVE' }"
        @click="jumpToOrders('ACTIVE')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">运输进行中</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
              <path d="M15 18H9" />
              <path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14" />
              <circle cx="17" cy="18" r="2" />
              <circle cx="7" cy="18" r="2" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ kpiStats.active }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>已到达待签收 <strong class="num-mono">{{ kpiStats.arrived }}</strong> 单</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--amber kpi-card--interactive"
        :class="{ 'is-active': stateFilter === 'WAITING' }"
        @click="jumpToOrders('WAITING')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待选司机报价</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
              <circle cx="9" cy="7" r="4" />
              <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
              <path d="M16 3.13a4 4 0 0 1 0 7.75" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ kpiStats.totalBids }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>待承运 <strong class="num-mono">{{ kpiStats.waiting }}</strong> 单 · 理赔 <strong class="num-mono">{{ kpiStats.claiming }}</strong> 单</span>
          <span class="kpi-jump-hint">查看待承运 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--emerald kpi-card--interactive"
        :class="{ 'is-active': stateFilter === 'COMPLETED' }"
        @click="jumpToOrders('COMPLETED')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">成交托管运费</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2v20" />
              <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">¥{{ formatMoney(kpiStats.escrowAmount) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>已完结 <strong class="num-mono">{{ kpiStats.completed }}</strong> 单</span>
          <span class="kpi-jump-hint">查看已完成 ›</span>
        </div>
      </button>
    </div>

    <!-- 发布货源卡片 -->
    <section class="panel-card publish-panel">
      <div class="panel-header">
        <div>
          <h3 class="panel-title">
            <svg class="title-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 5v14" />
              <path d="M5 12h14" />
            </svg>
            发布货源
          </h3>
          <p class="panel-subtitle">配置起止城市与货物参数，支持智能运价核验及路线预览</p>
        </div>
        <div class="route-preview-chip">
          <span class="route-city">{{ form.origin_city || '未选起点' }}</span>
          <button
            type="button"
            class="tactile-btn tactile-btn--sm swap-btn"
            title="互换起止城市"
            @click="swapCities"
          >
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="m17 2 4 4-4 4" />
              <path d="M3 6h18" />
              <path d="m7 22-4-4 4-4" />
              <path d="M21 18H3" />
            </svg>
          </button>
          <span class="route-city">{{ form.destination_city || '未选终点' }}</span>
        </div>
      </div>

      <el-form label-position="top" require-asterisk-position="right" class="publish-form">
        <div class="publish-grid">
          <el-form-item label="出发城市" required>
            <el-select v-model="form.origin_city" filterable placeholder="请选择起点" style="width: 100%">
              <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>

          <el-form-item label="目的城市" required>
            <el-select v-model="form.destination_city" filterable placeholder="请选择终点" style="width: 100%">
              <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>

          <el-form-item label="货物名称" required>
            <el-input v-model.trim="form.cargo_name" placeholder="请输入货物名称" />
          </el-form-item>

          <el-form-item label="货物类别" required>
            <el-select v-model="form.cargo_type" placeholder="请选择类别" style="width: 100%">
              <el-option v-for="g in goodsTypes" :key="g" :label="g" :value="g" />
            </el-select>
          </el-form-item>
        </div>

        <div class="publish-grid-row2">
          <el-form-item>
            <template #label>
              <div class="unit-label-row">
                <span class="unit-label-title">货物重量 <span class="req-mark" aria-hidden="true">*</span></span>
                <div class="unit-toggle" role="group" aria-label="重量单位切换">
                  <button
                    type="button"
                    class="unit-toggle__btn"
                    :class="{ 'is-active': weightUnit === 't' }"
                    @click="setWeightUnit('t')"
                  >
                    吨
                  </button>
                  <button
                    type="button"
                    class="unit-toggle__btn"
                    :class="{ 'is-active': weightUnit === 'kg' }"
                    @click="setWeightUnit('kg')"
                  >
                    KG
                  </button>
                </div>
              </div>
            </template>
            <div class="unit-input-wrap">
              <el-input-number
                :key="'w-' + weightUnit"
                v-model="weightInput"
                :min="weightUnit === 'kg' ? 10 : 0.01"
                :max="weightUnit === 'kg' ? 30000 : 30"
                :step="weightUnit === 'kg' ? 100 : 0.5"
                controls-position="right"
                style="width: 100%"
              />
              <span v-if="weightUnit === 'kg'" class="unit-equiv num-mono">折合 ≈ {{ formatNumber(normalizedWeightTons) }} 吨</span>
            </div>
          </el-form-item>

          <el-form-item>
            <template #label>
              <div class="unit-label-row">
                <span class="unit-label-title">货物体积 <span class="req-mark" aria-hidden="true">*</span></span>
                <div class="unit-toggle" role="group" aria-label="体积单位切换">
                  <button
                    type="button"
                    class="unit-toggle__btn"
                    :class="{ 'is-active': volumeUnit === 'm3' }"
                    title="立方米 (m³)"
                    @click="setVolumeUnit('m3')"
                  >
                    立方米
                  </button>
                  <button
                    type="button"
                    class="unit-toggle__btn"
                    :class="{ 'is-active': volumeUnit === 'cm3' }"
                    title="立方厘米 (cm³)"
                    @click="setVolumeUnit('cm3')"
                  >
                    立方厘米
                  </button>
                </div>
              </div>
            </template>
            <div class="unit-input-wrap">
              <el-input-number
                :key="'v-' + volumeUnit"
                v-model="volumeInput"
                :min="volumeUnit === 'cm3' ? 10000 : 0.01"
                :max="volumeUnit === 'cm3' ? 80000000 : 80"
                :step="volumeUnit === 'cm3' ? 100000 : 1"
                controls-position="right"
                style="width: 100%"
              />
              <span v-if="volumeUnit === 'cm3'" class="unit-equiv num-mono">折合 ≈ {{ formatNumber(normalizedVolumeM3) }} m³</span>
            </div>
          </el-form-item>

          <el-form-item label="期望运费 (元)" required>
            <el-input-number v-model="form.estimated_price" :min="100" :step="100" controls-position="right" style="width: 100%" />
          </el-form-item>
        </div>

        <div class="publish-actions">
            <button type="button" class="tactile-btn btn-amber-tint" :disabled="estimating" @click="runPriceEstimate">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <rect x="4" y="2" width="16" height="20" rx="2" />
                <line x1="8" y1="6" x2="16" y2="6" />
                <line x1="8" y1="10" x2="8.01" y2="10" />
                <line x1="12" y1="10" x2="12.01" y2="10" />
                <line x1="16" y1="10" x2="16.01" y2="10" />
                <line x1="8" y1="14" x2="8.01" y2="14" />
                <line x1="12" y1="14" x2="12.01" y2="14" />
                <line x1="16" y1="14" x2="16.01" y2="14" />
                <line x1="8" y1="18" x2="12" y2="18" />
                <line x1="16" y1="18" x2="16.01" y2="18" />
              </svg>
              {{ estimating ? '估价中...' : '智能估价' }}
            </button>
            <button
              type="button"
              class="tactile-btn"
              @click="$emit('show-route', form.origin_city, form.destination_city, normalizedWeightTons)"
            >
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="6" cy="19" r="3" />
                <path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15" />
                <circle cx="18" cy="5" r="3" />
              </svg>
              路线预览
            </button>
            <button type="button" class="tactile-btn tactile-btn--primary" :disabled="publishing" @click="publishOrder">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="m22 2-7 20-4-9-9-4Z" />
                <path d="M22 2 11 13" />
              </svg>
              {{ publishing ? '发布中...' : '发布货源' }}
            </button>
          </div>
      </el-form>

      <!-- 智能运价/异常预警面板 -->
      <div
        v-if="aiEstimate"
        class="estimate-panel"
        :class="isEstimateWarning ? 'estimate-panel--warning' : 'estimate-panel--success'"
      >
        <div class="estimate-panel__head">
          <div class="estimate-panel__title-wrap">
            <span class="estimate-icon" aria-hidden="true">
              <svg v-if="isEstimateWarning" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z" />
                <path d="M12 9v4" />
                <path d="M12 17h.01" />
              </svg>
              <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10" />
                <path d="m9 12 2 2 4-4" />
              </svg>
            </span>
            <strong class="estimate-heading">智能运价测算结果</strong>
            <span class="status-pill" :class="isEstimateWarning ? 'status-pill--warning' : 'status-pill--success'">
              {{ isEstimateWarning ? '价格偏离提醒' : '报价区间合理' }}
            </span>
          </div>
          <button type="button" class="tactile-btn tactile-btn--sm" @click="applyMidPrice">
            采用中位价 ¥{{ formatMoney(aiEstimate.price_mid) }}
          </button>
        </div>

        <div class="estimate-metrics">
          <div class="estimate-metric">
            <span class="estimate-metric__label">参考运价区间</span>
            <span class="estimate-metric__val num-mono">¥{{ formatMoney(aiEstimate.price_low) }} ~ ¥{{ formatMoney(aiEstimate.price_high) }}</span>
          </div>
          <div class="estimate-metric">
            <span class="estimate-metric__label">中位参考价</span>
            <span class="estimate-metric__val num-mono">¥{{ formatMoney(aiEstimate.price_mid) }}</span>
          </div>
          <div class="estimate-metric">
            <span class="estimate-metric__label">干线测算里程</span>
            <span class="estimate-metric__val num-mono">{{ aiEstimate.distance_km }} km</span>
          </div>
        </div>

        <div v-if="aiEstimate.warning_msg" class="estimate-msg">
          {{ aiEstimate.warning_msg }}
        </div>
      </div>
    </section>

    <!-- 我的运单列表 -->
    <section ref="ordersSectionRef" class="panel-card">
      <div class="panel-header">
        <div>
          <h3 class="panel-title">
            <svg class="title-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <rect x="8" y="2" width="8" height="4" rx="1" ry="1" />
              <path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
              <path d="M12 11h4" />
              <path d="M12 16h4" />
              <path d="M8 11h.01" />
              <path d="M8 16h.01" />
            </svg>
            我的运单
            <span class="count-badge num-mono">{{ orders.length }}</span>
          </h3>
          <p class="panel-subtitle">跟踪货源竞价、资金托管、在途运输与签收评价全流程</p>
        </div>
        <button type="button" class="tactile-btn tactile-btn--sm" :disabled="loadingOrders" @click="loadOrders(true)">
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" />
            <path d="M21 3v5h-5" />
            <path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" />
            <path d="M8 16H3v5" />
          </svg>
          刷新运单
        </button>
      </div>

      <!-- 3-State Tactile Status Filter Bar -->
      <div class="toolbar-bar filter-toolbar">
        <div class="pill-group" role="group" aria-label="按运单状态筛选">
          <button
            v-for="item in quickStatePills"
            :key="item.value || 'ALL'"
            type="button"
            class="tactile-pill"
            :class="{ 'is-active': stateFilter === item.value }"
            @click="selectStateFilter(item.value)"
          >
            {{ item.label }}
            <span class="pill-count num-mono">{{ stateCount(item.value) }}</span>
          </button>
        </div>
        <div class="toolbar-right">
          <el-select
            v-model="stateFilter"
            size="small"
            clearable
            placeholder="更多状态筛选"
            style="width: 148px"
            @change="loadOrders()"
          >
            <el-option label="运输进行中" value="ACTIVE" />
            <el-option v-for="(label, code) in STATE_LABELS" :key="code" :label="label" :value="code" />
          </el-select>
        </div>
      </div>

      <el-table :data="orders" stripe style="width: 100%">
        <el-table-column prop="order_no" label="运单号" min-width="178">
          <template #default="{ row }">
            <span class="order-no num-mono">{{ row.order_no }}</span>
          </template>
        </el-table-column>

        <el-table-column label="运输路线" min-width="165">
          <template #default="{ row }">
            <span class="route-cell">
              <strong>{{ row.origin_city }}</strong>
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="route-arrow">
                <path d="M5 12h14" />
                <path d="m12 5 7 7-7 7" />
              </svg>
              <strong>{{ row.destination_city }}</strong>
            </span>
          </template>
        </el-table-column>

        <el-table-column label="货物信息" min-width="210" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="cargo-cell">
              <span class="cargo-name">{{ row.cargo_name }}</span>
              <span class="cargo-meta">
                {{ row.cargo_type }}<template v-if="row.weight"> · <span class="num-mono">{{ formatNumber(row.weight) }}t</span></template><template v-if="row.volume"> · <span class="num-mono">{{ formatNumber(row.volume) }}m³</span></template>
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="运费" min-width="115" align="right">
          <template #default="{ row }">
            <span class="price-text num-mono">¥{{ formatMoney(row.deal_price > 0 ? row.deal_price : row.estimated_price) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="托管状态" min-width="115">
          <template #default="{ row }">
            <span class="status-pill" :class="escrowPillClass(row.escrow_state)">
              {{ ESCROW_LABELS[row.escrow_state] || row.escrow_state }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="运单状态" min-width="118">
          <template #default="{ row }">
            <span class="status-pill" :class="statePillClass(row.state)">
              {{ STATE_LABELS[row.state] || row.state }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="承运司机" min-width="110">
          <template #default="{ row }">
            <span v-if="row.driver_name" class="driver-name">{{ row.driver_name }}</span>
            <span v-else class="muted-dash">—</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" min-width="335" fixed="right">
          <template #default="{ row }">
            <div class="op-group">
              <button
                type="button"
                class="tactile-btn tactile-btn--sm"
                @click="$emit('show-route', row.origin_city, row.destination_city, row.weight)"
              >
                路线
              </button>
              <button type="button" class="tactile-btn tactile-btn--sm" @click="openLogs(row)">
                日志
              </button>
              <button
                v-if="row.state === 'WAITING'"
                type="button"
                class="tactile-btn tactile-btn--sm tactile-btn--primary"
                @click="openBids(row)"
              >
                选择司机 ({{ row.bid_count || 0 }})
              </button>
              <button
                v-if="row.state === 'ARRIVED'"
                type="button"
                class="tactile-btn tactile-btn--sm btn-emerald-solid"
                @click="confirmOrd(row)"
              >
                确认收货
              </button>
              <button
                v-if="row.state === 'COMPLETED'"
                type="button"
                class="tactile-btn tactile-btn--sm btn-emerald-tint"
                @click="openReview(row)"
              >
                评价
              </button>
              <button
                v-if="row.state === 'SELECTED'"
                type="button"
                class="tactile-btn tactile-btn--sm btn-amber-tint"
                @click="breachOrd(row)"
              >
                司机爽约
              </button>
              <button
                v-if="row.state === 'IN_TRANSIT' || row.state === 'ARRIVED'"
                type="button"
                class="tactile-btn tactile-btn--sm btn-danger-tint"
                @click="openClaim(row)"
              >
                理赔
              </button>
              <button
                v-if="row.state === 'WAITING' || row.state === 'SELECTED'"
                type="button"
                class="tactile-btn tactile-btn--sm"
                @click="cancelOrd(row)"
              >
                取消
              </button>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <div class="empty-block">
            <p class="empty-title">暂无符合条件的运单记录</p>
            <p class="empty-desc">可在上方表单发布新货源，或切换状态筛选查看历史运单</p>
          </div>
        </template>
      </el-table>
    </section>

    <!-- 选择承运司机弹窗 -->
    <el-dialog v-model="bidDlg" title="选择承运司机" width="900px" align-center class="workspace-dialog">
      <div v-if="currentOrd" class="dlg-summary-grid">
        <div class="sum-cell">
          <span class="sum-k">运单号</span>
          <strong class="sum-v num-mono">{{ currentOrd.order_no }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">运输路线</span>
          <strong class="sum-v">{{ currentOrd.origin_city }} → {{ currentOrd.destination_city }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">货物规格</span>
          <strong class="sum-v">{{ currentOrd.cargo_name }}（<span class="num-mono">{{ currentOrd.weight }}</span> 吨）</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">期望运费</span>
          <strong class="sum-v price-text num-mono">¥{{ formatMoney(currentOrd.estimated_price) }}</strong>
        </div>
      </div>

      <el-table :data="bids" stripe style="width: 100%">
        <el-table-column prop="driver_name" label="承运司机" min-width="110">
          <template #default="{ row }">
            <strong class="driver-name">{{ row.driver_name }}</strong>
          </template>
        </el-table-column>
        <el-table-column prop="vehicle_type" label="车型" min-width="135" />
        <el-table-column label="承运报价" min-width="115" align="right">
          <template #default="{ row }">
            <strong class="price-text num-mono">¥{{ formatMoney(row.bid_price) }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="推荐匹配分" min-width="120">
          <template #default="{ row }">
            <span class="status-pill status-pill--success num-mono">{{ row.ai_score }} 分</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="推荐理由" min-width="230" show-overflow-tooltip />
        <el-table-column label="操作" width="145" fixed="right">
          <template #default="{ row }">
            <button type="button" class="tactile-btn tactile-btn--sm tactile-btn--primary" :disabled="selectingBid" @click="selectBid(row)">
              {{ selectingBid ? '处理中...' : '选定并托管' }}
            </button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-block">
            <p class="empty-title">暂未收到司机报价</p>
            <p class="empty-desc">货源已在大厅展示，请稍候或适当调整期望运费</p>
          </div>
        </template>
      </el-table>
    </el-dialog>

    <!-- 货损理赔弹窗 -->
    <el-dialog v-model="claimDlg" title="提交理赔申请" width="560px" align-center class="workspace-dialog">
      <div v-if="currentOrd" class="dlg-summary-grid dlg-summary-grid--3">
        <div class="sum-cell">
          <span class="sum-k">运单号</span>
          <strong class="sum-v num-mono">{{ currentOrd.order_no }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">运输路线</span>
          <strong class="sum-v">{{ currentOrd.origin_city }} → {{ currentOrd.destination_city }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">托管运费</span>
          <strong class="sum-v price-text num-mono">¥{{ formatMoney(currentOrd.deal_price) }}</strong>
        </div>
      </div>

      <el-form label-position="top" require-asterisk-position="right" class="dlg-form">
        <div class="dlg-form-row">
          <el-form-item label="异常类型" required>
            <el-select v-model="claimForm.claim_type" style="width: 100%">
              <el-option label="货物破损" value="DAMAGE" />
              <el-option label="运输延误" value="DELAY" />
            </el-select>
          </el-form-item>
          <el-form-item label="索赔金额 (元)" required>
            <el-input-number
              v-model="claimForm.amount"
              :min="1"
              :max="Number(currentOrd?.deal_price || 99999)"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
        </div>
        <el-form-item label="举证说明" required>
          <el-input
            v-model.trim="claimForm.evidence"
            type="textarea"
            :rows="4"
            placeholder="请描述货损情况、延误时长及凭据说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dlg-footer-actions">
          <button type="button" class="tactile-btn" @click="claimDlg = false">取消</button>
          <button type="button" class="tactile-btn tactile-btn--danger" @click="submitClaim">提交理赔</button>
        </div>
      </template>
    </el-dialog>

    <!-- 订单评价弹窗 -->
    <el-dialog v-model="revDlg" title="订单评价" width="580px" align-center class="workspace-dialog">
      <div v-if="currentOrd" class="dlg-summary-grid dlg-summary-grid--3">
        <div class="sum-cell">
          <span class="sum-k">运单号</span>
          <strong class="sum-v num-mono">{{ currentOrd.order_no }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">运输路线</span>
          <strong class="sum-v">{{ currentOrd.origin_city }} → {{ currentOrd.destination_city }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">承运司机</span>
          <strong class="sum-v">{{ currentOrd.driver_name || '—' }}</strong>
        </div>
      </div>

      <el-form label-position="top" require-asterisk-position="right" class="dlg-form">
        <el-form-item label="服务评分" required>
          <div class="rate-box">
            <el-rate
              v-model="revForm.score"
              size="large"
              show-text
              :texts="['很不满意', '不满意', '一般', '满意', '非常满意']"
            />
          </div>
        </el-form-item>
        <el-form-item label="评价内容" required>
          <el-input
            v-model.trim="revForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入本次运输的评价内容"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dlg-footer-actions">
          <button type="button" class="tactile-btn" @click="revDlg = false">取消</button>
          <button type="button" class="tactile-btn tactile-btn--primary" @click="submitReview">提交评价</button>
        </div>
      </template>
    </el-dialog>

    <!-- 运单状态日志弹窗 -->
    <el-dialog v-model="logDlg" title="运单状态日志" width="660px" align-center class="workspace-dialog">
      <div v-if="currentOrd" class="dlg-summary-grid dlg-summary-grid--3">
        <div class="sum-cell">
          <span class="sum-k">运单号</span>
          <strong class="sum-v num-mono">{{ currentOrd.order_no }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">运输路线</span>
          <strong class="sum-v">{{ currentOrd.origin_city }} → {{ currentOrd.destination_city }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">当前状态</span>
          <span class="status-pill" :class="statePillClass(currentOrd.state)">
            {{ STATE_LABELS[currentOrd.state] || currentOrd.state }}
          </span>
        </div>
      </div>

      <el-timeline v-if="orderLogs.length" class="log-timeline">
        <el-timeline-item
          v-for="l in orderLogs"
          :key="l.id"
          :timestamp="formatLogTime(l.created_at)"
          placement="top"
          type="primary"
        >
          <div class="log-card">
            <div class="log-state">
              <span class="status-pill status-pill--neutral">{{ formatLogState(l.old_state) }}</span>
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="route-arrow">
                <path d="M5 12h14" />
                <path d="m12 5 7 7-7 7" />
              </svg>
              <span class="status-pill" :class="statePillClass(l.new_state)">{{ formatLogState(l.new_state) }}</span>
            </div>
            <div class="log-remark">{{ formatLogRemark(l.remark) }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <div v-else class="empty-block">
        <p class="empty-title">暂无状态变更日志</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiFetch, STATE_LABELS, STATE_TYPES, ESCROW_LABELS } from '../api'

const emit = defineEmits(['show-route', 'balance-changed'])
const cities = ref(['上海', '北京', '广州', '深圳', '杭州', '南京', '武汉', '成都', '重庆', '西安', '郑州', '沈阳', '青岛', '济南'])
const goodsTypes = ['普货', '电子产品', '冷链', '易碎品', '日用品', '建材', '大件设备', '化工品']

const form = ref({
  origin_city: '上海',
  destination_city: '北京',
  cargo_name: '精密电子件',
  cargo_type: '电子产品',
  weight: 4.0,
  volume: 15.0,
  estimated_price: 3800
})
const weightUnit = ref('t')
const volumeUnit = ref('m3')
const weightInput = ref(4)
const volumeInput = ref(15)

const aiEstimate = ref(null)
const lastEstimateKey = ref('')
const orders = ref([])
const summaryOrders = ref([])
const stateFilter = ref('')
const currentOrd = ref(null)
const ordersSectionRef = ref(null)

const loadingOrders = ref(false)
const estimating = ref(false)
const publishing = ref(false)
const selectingBid = ref(false)

const bidDlg = ref(false)
const bids = ref([])
const claimDlg = ref(false)
const claimForm = ref({ claim_type: 'DAMAGE', amount: 500, evidence: '' })
const revDlg = ref(false)
const revForm = ref({ score: 5, content: '' })
const logDlg = ref(false)
const orderLogs = ref([])

const quickStatePills = [
  { value: '', label: '全部' },
  { value: 'ACTIVE', label: '进行中' },
  { value: 'WAITING', label: '待承运' },
  { value: 'SELECTED', label: '待发车' },
  { value: 'IN_TRANSIT', label: '运输中' },
  { value: 'ARRIVED', label: '已到达' },
  { value: 'CLAIMING', label: '理赔中' },
  { value: 'COMPLETED', label: '已完成' }
]

function roundClean(val, decimals = 4) {
  const num = Number(val)
  if (!Number.isFinite(num)) return 0
  return Number(num.toFixed(decimals))
}

function formatNumber(val) {
  const num = Number(val)
  if (!Number.isFinite(num)) return '0'
  return parseFloat(num.toFixed(4)).toString()
}

const normalizedWeightTons = computed(() => {
  const raw = Number(weightInput.value || 0)
  return weightUnit.value === 'kg' ? roundClean(raw / 1000, 4) : roundClean(raw, 4)
})

const normalizedVolumeM3 = computed(() => {
  const raw = Number(volumeInput.value || 0)
  return volumeUnit.value === 'cm3' ? roundClean(raw / 1000000, 6) : roundClean(raw, 4)
})

const currentEstimateKey = computed(() => {
  return [
    form.value.origin_city,
    form.value.destination_city,
    form.value.cargo_type,
    normalizedWeightTons.value,
    normalizedVolumeM3.value
  ].join('|')
})

watch([normalizedWeightTons, normalizedVolumeM3], ([w, v]) => {
  form.value.weight = w
  form.value.volume = v
}, { immediate: true })

function setWeightUnit(nextUnit) {
  if (weightUnit.value === nextUnit) return
  const current = Number(weightInput.value || 0)
  const converted = nextUnit === 'kg'
    ? roundClean(current * 1000, 1)
    : roundClean(current / 1000, 3)
  weightUnit.value = nextUnit
  weightInput.value = converted
}

function setVolumeUnit(nextUnit) {
  if (volumeUnit.value === nextUnit) return
  const current = Number(volumeInput.value || 0)
  const converted = nextUnit === 'cm3'
    ? Math.round(current * 1000000)
    : roundClean(current / 1000000, 4)
  volumeUnit.value = nextUnit
  volumeInput.value = converted
}

const isEstimateWarning = computed(() => {
  return Boolean(aiEstimate.value?.warning_level && aiEstimate.value.warning_level !== 'normal')
})

const kpiStats = computed(() => {
  const list = summaryOrders.value
  let waiting = 0
  let active = 0
  let arrived = 0
  let claiming = 0
  let completed = 0
  let totalBids = 0
  let escrowAmount = 0

  for (const o of list) {
    if (o.state === 'WAITING') {
      waiting++
      totalBids += Number(o.bid_count || 0)
    }
    if (o.state === 'SELECTED' || o.state === 'IN_TRANSIT' || o.state === 'ARRIVED') {
      active++
    }
    if (o.state === 'ARRIVED') arrived++
    if (o.state === 'CLAIMING') claiming++
    if (o.state === 'COMPLETED') completed++
    if (o.escrow_state === 'FROZEN' || o.escrow_state === 'SETTLED') {
      escrowAmount += Number(o.deal_price || 0)
    }
  }
  return {
    total: list.length,
    waiting,
    active,
    arrived,
    claiming,
    completed,
    totalBids,
    escrowAmount
  }
})

function stateCount(code) {
  if (!code) return summaryOrders.value.length
  if (code === 'ACTIVE') return kpiStats.value.active
  return summaryOrders.value.filter(o => o.state === code).length
}

function formatMoney(val) {
  const num = Number(val || 0)
  return Number.isFinite(num) ? num.toLocaleString('zh-CN', { maximumFractionDigits: 2 }) : '0'
}

function statePillClass(state) {
  if (state === 'WAITING') return 'status-pill--warning'
  if (state === 'SELECTED') return 'status-pill--indigo'
  if (state === 'IN_TRANSIT') return 'status-pill--primary'
  if (state === 'ARRIVED') return 'status-pill--blue'
  if (state === 'COMPLETED') return 'status-pill--success'
  if (state === 'CLAIMING') return 'status-pill--danger'
  const t = STATE_TYPES[state]
  if (t === 'success') return 'status-pill--success'
  if (t === 'warning') return 'status-pill--warning'
  if (t === 'danger') return 'status-pill--danger'
  if (t === 'primary') return 'status-pill--primary'
  return 'status-pill--neutral'
}

function escrowPillClass(escrow) {
  if (escrow === 'SETTLED') return 'status-pill--success'
  if (escrow === 'FROZEN') return 'status-pill--primary'
  if (escrow === 'REFUNDED') return 'status-pill--info'
  if (escrow === 'SPLIT') return 'status-pill--warning'
  return 'status-pill--neutral'
}

function swapCities() {
  const prevOrigin = form.value.origin_city
  form.value.origin_city = form.value.destination_city
  form.value.destination_city = prevOrigin
}

function applyMidPrice() {
  if (aiEstimate.value?.price_mid) {
    form.value.estimated_price = Math.round(Number(aiEstimate.value.price_mid))
  }
}

function selectStateFilter(val) {
  stateFilter.value = val
  loadOrders()
}

async function jumpToOrders(filterVal) {
  stateFilter.value = filterVal
  await loadOrders()
  ordersSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function loadOrders(refreshSummary = false) {
  loadingOrders.value = true
  try {
    const isActiveGroup = stateFilter.value === 'ACTIVE'
    const url = stateFilter.value && !isActiveGroup
      ? `/api/orders?state=${encodeURIComponent(stateFilter.value)}`
      : '/api/orders'
    const data = await apiFetch(url)
    if (!stateFilter.value) {
      summaryOrders.value = data
      orders.value = data
    } else if (isActiveGroup) {
      summaryOrders.value = data
      orders.value = data.filter(o => o.state === 'SELECTED' || o.state === 'IN_TRANSIT' || o.state === 'ARRIVED')
    } else {
      orders.value = data
      if (refreshSummary) {
        summaryOrders.value = await apiFetch('/api/orders')
      }
    }
  } catch (err) {
    ElMessage.error(err?.message || '加载运单列表失败')
  } finally {
    loadingOrders.value = false
  }
}

async function runPriceEstimate() {
  if (!form.value.origin_city || !form.value.destination_city) {
    ElMessage.warning('请选择起点和终点城市')
    return
  }
  if (form.value.origin_city === form.value.destination_city) {
    ElMessage.warning('起点和终点城市不能相同')
    return
  }
  if (!normalizedWeightTons.value || normalizedWeightTons.value <= 0) {
    ElMessage.warning('请填写有效的货物重量')
    return
  }
  if (!normalizedVolumeM3.value || normalizedVolumeM3.value <= 0) {
    ElMessage.warning('请填写有效的货物体积')
    return
  }
  estimating.value = true
  try {
    aiEstimate.value = await apiFetch('/api/ai/pricing', {
      method: 'POST',
      body: JSON.stringify({
        ...form.value,
        weight: normalizedWeightTons.value,
        volume: normalizedVolumeM3.value,
        quoted_price: form.value.estimated_price
      })
    })
    lastEstimateKey.value = currentEstimateKey.value
  } catch (err) {
    ElMessage.error(err?.message || '智能估价请求失败')
  } finally {
    estimating.value = false
  }
}

async function publishOrder() {
  if (!form.value.origin_city || !form.value.destination_city) {
    ElMessage.warning('请选择起点和终点城市')
    return
  }
  if (form.value.origin_city === form.value.destination_city) {
    ElMessage.warning('起点和终点城市不能相同')
    return
  }
  if (!form.value.cargo_name) {
    ElMessage.warning('请填写货物名称')
    return
  }
  if (!normalizedWeightTons.value || normalizedWeightTons.value <= 0) {
    ElMessage.warning('请填写有效的货物重量')
    return
  }
  if (!normalizedVolumeM3.value || normalizedVolumeM3.value <= 0) {
    ElMessage.warning('请填写有效的货物体积')
    return
  }
  if (!form.value.estimated_price || form.value.estimated_price <= 0) {
    ElMessage.warning('请填写有效的期望运费')
    return
  }
  publishing.value = true
  try {
    if (!aiEstimate.value || lastEstimateKey.value !== currentEstimateKey.value) {
      await runPriceEstimate()
    }
    const payload = {
      ...form.value,
      weight: normalizedWeightTons.value,
      volume: normalizedVolumeM3.value,
      distance_km: aiEstimate.value?.distance_km || 1000,
      ai_price_low: aiEstimate.value?.price_low || form.value.estimated_price * 0.9,
      ai_price_high: aiEstimate.value?.price_high || form.value.estimated_price * 1.15
    }
    await apiFetch('/api/orders', { method: 'POST', body: JSON.stringify(payload) })
    ElMessage.success('货源发布成功')
    await loadOrders(true)
  } catch (err) {
    ElMessage.error(err?.message || '货源发布失败')
  } finally {
    publishing.value = false
  }
}

async function openBids(row) {
  try {
    currentOrd.value = row
    bids.value = await apiFetch(`/api/orders/${row.id}/bids`)
    bidDlg.value = true
  } catch (err) {
    ElMessage.error(err?.message || '获取司机报价失败')
  }
}

async function selectBid(bid) {
  if (selectingBid.value) return
  try {
    await ElMessageBox.confirm(`确认选定 ${bid.driver_name}（报价 ￥${bid.bid_price}）并从余额扣款托管？`, '确认托管')
    selectingBid.value = true
    await apiFetch(`/api/orders/${currentOrd.value.id}/select-bid`, { method: 'POST', body: JSON.stringify({ bid_id: bid.id }) })
    ElMessage.success('已选定司机并完成运费托管')
    bidDlg.value = false
    await loadOrders(true)
    emit('balance-changed')
  } catch (err) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err?.message || '选定司机失败')
    }
  } finally {
    selectingBid.value = false
  }
}

async function confirmOrd(row) {
  try {
    await ElMessageBox.confirm(`确认货物已签收？托管运费 ￥${row.deal_price} 将立即结算给承运司机。`, '确认收货')
    await apiFetch(`/api/orders/${row.id}/confirm`, { method: 'POST' })
    ElMessage.success('确认收货成功，运费已结算给司机')
    await loadOrders(true)
    emit('balance-changed')
  } catch (err) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err?.message || '确认收货失败')
    }
  }
}

async function cancelOrd(row) {
  try {
    await ElMessageBox.confirm('确认取消该运单？（若已托管运费将自动全额退回余额）', '取消运单')
    await apiFetch(`/api/orders/${row.id}/cancel`, { method: 'POST', body: JSON.stringify({ reason: '货主计划变更' }) })
    ElMessage.success('运单已取消')
    await loadOrders(true)
    emit('balance-changed')
  } catch (err) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err?.message || '取消运单失败')
    }
  }
}

async function breachOrd(row) {
  try {
    await ElMessageBox.confirm('确认举报司机爽约？将退还托管运费、释放货源并扣除司机10点信用分。', '司机爽约处理')
    await apiFetch(`/api/orders/${row.id}/breach`, { method: 'POST', body: JSON.stringify({ reason: '未按时到达装货点' }) })
    ElMessage.success('已处理司机爽约并退还托管运费')
    await loadOrders(true)
    emit('balance-changed')
  } catch (err) {
    if (err !== 'cancel' && err !== 'close') {
      ElMessage.error(err?.message || '爽约处理失败')
    }
  }
}

function openClaim(row) {
  currentOrd.value = row
  claimForm.value = { claim_type: 'DAMAGE', amount: Math.min(500, Number(row.deal_price || 500)), evidence: '' }
  claimDlg.value = true
}

async function submitClaim() {
  if (!claimForm.value.amount || claimForm.value.amount <= 0) {
    ElMessage.warning('请填写有效的索赔金额')
    return
  }
  if (!claimForm.value.evidence) {
    ElMessage.warning('请填写举证说明')
    return
  }
  try {
    await apiFetch('/api/claims', { method: 'POST', body: JSON.stringify({ order_id: currentOrd.value.id, ...claimForm.value }) })
    ElMessage.success('理赔申请已提交，托管运费已冻结待客服仲裁')
    claimDlg.value = false
    await loadOrders(true)
  } catch (err) {
    ElMessage.error(err?.message || '理赔提交失败')
  }
}

function openReview(row) {
  currentOrd.value = row
  revForm.value = { score: 5, content: '' }
  revDlg.value = true
}

async function submitReview() {
  if (!revForm.value.score) {
    ElMessage.warning('请选择服务评分')
    return
  }
  if (!revForm.value.content) {
    ElMessage.warning('请填写评价内容')
    return
  }
  try {
    await apiFetch('/api/reviews', { method: 'POST', body: JSON.stringify({ order_id: currentOrd.value.id, ...revForm.value }) })
    ElMessage.success('评价提交成功，感谢您的反馈')
    revDlg.value = false
  } catch (err) {
    ElMessage.error(err?.message || '评价提交失败')
  }
}

async function openLogs(row) {
  try {
    currentOrd.value = row
    const d = await apiFetch(`/api/orders/${row.id}`)
    orderLogs.value = d.logs || []
    logDlg.value = true
  } catch (err) {
    ElMessage.error(err?.message || '获取运单日志失败')
  }
}

function formatLogState(s) {
  if (!s || s === 'NEW') return '新创建'
  return STATE_LABELS[s] || s
}

function formatLogTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 19)
}

function formatLogRemark(text) {
  if (!text) return ''
  return String(text)
    .replace(/\(PARTIAL\)/g, '（部分赔付）')
    .replace(/\(REFUND_ALL\)/g, '（全额退款）')
    .replace(/\(REJECTED\)/g, '（驳回理赔）')
}

onMounted(async () => {
  try {
    const c = await apiFetch('/api/ai/cities')
    if (c.cities?.length) cities.value = c.cities.map(x => x.name)
  } catch {}
  await loadOrders()
})
</script>

<style scoped>
.shipper-workspace {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.shipper-workspace .panel-card + .panel-card {
  margin-top: 0;
}

.shipper-workspace .kpi-grid {
  margin-bottom: 0;
}

.kpi-card--interactive {
  width: 100%;
  text-align: left;
  font-family: var(--font-sans);
  cursor: pointer;
  background: linear-gradient(180deg, #ffffff 0%, #f6f9fc 100%);
  border: 1px solid var(--border-default);
  box-shadow: 0 2px 5px rgba(15, 23, 42, 0.07), inset 0 1px 0 rgba(255, 255, 255, 0.95);
  transition: background var(--transition-tactile),
              border-color var(--transition-tactile),
              box-shadow var(--transition-tactile),
              transform var(--transition-tactile);
}

.kpi-card--interactive:hover {
  background: linear-gradient(180deg, #f1f5f9 0%, #e5ecf4 100%);
  border-color: #aebfd1;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.09), inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

.kpi-card--interactive:active,
.kpi-card--interactive.is-active {
  background: linear-gradient(180deg, #d6ebe7 0%, #e3f2ef 100%);
  border-color: var(--accent-primary);
  box-shadow: inset 0 2px 6px rgba(9, 79, 74, 0.24), inset 0 1px 2px rgba(9, 79, 74, 0.16);
  transform: translateY(1px);
}

.kpi-card--interactive.is-active .kpi-card__label,
.kpi-card--interactive.is-active .kpi-card__meta {
  color: var(--accent-primary-active);
}

.kpi-card__meta--between {
  justify-content: space-between;
  width: 100%;
}

.kpi-jump-hint {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--accent-primary);
  opacity: 0.85;
  white-space: nowrap;
}

.kpi-card--interactive:hover .kpi-jump-hint,
.kpi-card--interactive.is-active .kpi-jump-hint {
  opacity: 1;
}

.title-icon {
  color: var(--accent-primary);
  flex-shrink: 0;
}

.count-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 22px;
  padding: 0 7px;
  border-radius: var(--radius-pill);
  background: var(--accent-primary-soft);
  border: 1px solid var(--accent-primary-border);
  color: var(--accent-primary);
  font-size: 12px;
  font-weight: 700;
}

/* Route preview header chip */
.route-preview-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 10px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.route-city {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-primary);
}

.swap-btn {
  height: 26px;
  padding: 0 8px;
  color: var(--accent-primary);
}

/* Structured Cargo Publish Grid */
.publish-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.publish-form :deep(.el-form-item__label) {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-secondary);
  line-height: 28px;
  height: 28px;
  padding: 0;
  margin-bottom: 6px;
  width: 100%;
  display: inline-flex;
  align-items: center;
  justify-content: flex-start;
  text-align: left;
}

.unit-label-row {
  display: inline-flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  width: 100%;
}

.unit-label-title {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  white-space: nowrap;
}

.req-mark {
  color: var(--accent-coral);
  font-weight: 700;
}

.unit-toggle {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 2px;
  border-radius: 7px;
  background: #e6ecf3;
  border: 1px solid #d5dfe9;
  box-shadow: inset 0 1px 2px rgba(15, 23, 42, 0.08);
}

.unit-toggle__btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 21px;
  padding: 0 7px;
  border-radius: 5px;
  font-family: var(--font-sans);
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-secondary);
  background: var(--tactile-light-bg);
  border: 1px solid #d4dde8;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.95);
  cursor: pointer;
  user-select: none;
  white-space: nowrap;
  transition: background var(--transition-tactile),
              border-color var(--transition-tactile),
              box-shadow var(--transition-tactile),
              color var(--transition-tactile);
}

.unit-toggle__btn:hover:not(.is-active) {
  background: var(--tactile-light-hover-bg);
  border-color: #b7c5d4;
  color: var(--text-primary);
}

.unit-toggle__btn:active,
.unit-toggle__btn.is-active {
  background: var(--tactile-primary-active-bg);
  border-color: var(--tactile-primary-active-border);
  box-shadow: var(--tactile-primary-active-shadow);
  color: #ffffff;
}

.unit-input-wrap {
  width: 100%;
  position: relative;
}

.unit-equiv {
  display: block;
  margin-top: 4px;
  font-size: 11.5px;
  font-weight: 600;
  color: var(--accent-primary);
  line-height: 1.2;
}

.publish-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px 16px;
  align-items: start;
}

.publish-grid-row2 {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px 16px;
  align-items: start;
  margin-top: 14px;
}

.publish-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: nowrap;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid var(--border-subtle);
}

/* Tactile semantic variants aligned with theme.css 3-state tokens */
.btn-amber-tint {
  color: var(--accent-amber-hover);
  background: linear-gradient(180deg, #fffdf5 0%, #fef3d6 100%);
  border-color: #f4c86a;
  box-shadow: 0 2px 4px rgba(217, 119, 6, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.9);
}
.btn-amber-tint:hover:not(:disabled) {
  color: #92400e;
  background: linear-gradient(180deg, #fdecc4 0%, #fbe1a8 100%);
  border-color: #e6ad3c;
  box-shadow: 0 1px 2px rgba(217, 119, 6, 0.16);
}
.btn-amber-tint:active:not(:disabled) {
  color: #ffffff;
  background: linear-gradient(180deg, #7c350a 0%, #92400e 100%);
  border-color: #78350f;
  box-shadow: inset 0 2px 6px rgba(69, 26, 3, 0.48);
}

.btn-emerald-solid {
  color: #ffffff;
  background: linear-gradient(180deg, #10b981 0%, #059669 100%);
  border-color: #047857;
  box-shadow: 0 2px 5px rgba(5, 150, 105, 0.28), inset 0 1px 0 rgba(255, 255, 255, 0.26);
}
.btn-emerald-solid:hover:not(:disabled) {
  color: #ffffff;
  background: linear-gradient(180deg, #059669 0%, #047857 100%);
  border-color: #065f46;
  box-shadow: 0 1px 3px rgba(5, 150, 105, 0.26);
}
.btn-emerald-solid:active:not(:disabled) {
  color: #ffffff;
  background: linear-gradient(180deg, #054a37 0%, #065f46 100%);
  border-color: #064e3b;
  box-shadow: inset 0 2px 6px rgba(2, 44, 34, 0.50);
}

.btn-emerald-tint {
  color: var(--accent-emerald-hover);
  background: linear-gradient(180deg, #f3fdf8 0%, #e0f8ec 100%);
  border-color: #86dfbc;
  box-shadow: 0 2px 4px rgba(5, 150, 105, 0.10), inset 0 1px 0 rgba(255, 255, 255, 0.9);
}
.btn-emerald-tint:hover:not(:disabled) {
  color: #065f46;
  background: linear-gradient(180deg, #dcf5e8 0%, #c8eedb 100%);
  border-color: #5bc99e;
  box-shadow: 0 1px 2px rgba(5, 150, 105, 0.15);
}
.btn-emerald-tint:active:not(:disabled) {
  color: #ffffff;
  background: linear-gradient(180deg, #054a37 0%, #065f46 100%);
  border-color: #064e3b;
  box-shadow: inset 0 2px 6px rgba(2, 44, 34, 0.48);
}

.btn-danger-tint {
  color: var(--accent-coral);
  background: linear-gradient(180deg, #fff8f8 0%, #fee7e7 100%);
  border-color: #f6b0b0;
  box-shadow: 0 2px 4px rgba(220, 38, 38, 0.10), inset 0 1px 0 rgba(255, 255, 255, 0.9);
}
.btn-danger-tint:hover:not(:disabled) {
  color: #991b1b;
  background: linear-gradient(180deg, #fddada 0%, #fbc5c5 100%);
  border-color: #ec8787;
  box-shadow: 0 1px 2px rgba(220, 38, 38, 0.15);
}
.btn-danger-tint:active:not(:disabled) {
  color: #ffffff;
  background: linear-gradient(180deg, #881414 0%, #991b1b 100%);
  border-color: #7f1d1d;
  box-shadow: inset 0 2px 6px rgba(69, 10, 10, 0.50);
}

/* Smart Pricing / Anomaly Panel (full border + tinted surface, zero left-bar ornament) */
.estimate-panel {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: var(--radius-md);
  border: 1px solid var(--accent-emerald-border);
  background: var(--accent-emerald-soft);
  color: #064e3b;
}

.estimate-panel--warning {
  border-color: var(--accent-amber-border);
  background: var(--accent-amber-soft);
  color: #78350f;
}

.estimate-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.estimate-panel__title-wrap {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.estimate-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: var(--accent-emerald);
}

.estimate-panel--warning .estimate-icon {
  color: var(--accent-amber);
}

.estimate-heading {
  font-size: 14px;
  font-weight: 700;
}

.estimate-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(5, 150, 105, 0.16);
}

.estimate-panel--warning .estimate-metrics {
  border-color: rgba(217, 119, 6, 0.22);
}

.estimate-metric {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.estimate-metric__label {
  font-size: 12px;
  color: #047857;
  font-weight: 600;
}

.estimate-panel--warning .estimate-metric__label {
  color: #92400e;
}

.estimate-metric__val {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
}

.estimate-msg {
  margin-top: 10px;
  font-size: 13px;
  line-height: 1.55;
  color: inherit;
}

/* Filter toolbar */
.filter-toolbar {
  padding: 10px 12px;
}

.pill-group {
  display: flex;
  align-items: center;
  gap: 7px;
  flex-wrap: wrap;
}

.pill-count {
  font-size: 11.5px;
  opacity: 0.82;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Table cell styling */
.order-no {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-primary);
}

.route-cell {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-primary);
}

.route-arrow {
  color: var(--accent-primary);
  flex-shrink: 0;
}

.cargo-cell {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.cargo-name {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 13px;
}

.cargo-meta {
  font-size: 12px;
  color: var(--text-muted);
}

.price-text {
  font-weight: 700;
  color: var(--accent-primary);
}

.driver-name {
  font-weight: 600;
  color: var(--text-primary);
}

.muted-dash {
  color: var(--text-placeholder);
}

.op-group {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.empty-block {
  padding: 28px 16px;
  text-align: center;
}

.empty-title {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}

.empty-desc {
  margin: 4px 0 0;
  font-size: 12.5px;
  color: var(--text-muted);
}

/* Dialog Summary Grid & Forms */
.dlg-summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px 16px;
  padding: 14px 16px;
  margin-bottom: 18px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.dlg-summary-grid--3 {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.sum-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
}

.sum-k {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
}

.sum-v {
  font-size: 13.5px;
  color: var(--text-primary);
}

.dlg-form :deep(.el-form-item__label) {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
}

.dlg-form-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.rate-box {
  width: 100%;
  padding: 10px 14px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.dlg-footer-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* Timeline Logs */
.log-timeline {
  padding: 6px 8px 0 4px;
  max-height: 380px;
  overflow-y: auto;
}

.log-card {
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-md);
  padding: 10px 14px;
}

.log-state {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.log-remark {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
}

@media (max-width: 1200px) {
  .publish-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .publish-actions {
    grid-column: 1 / -1;
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .publish-grid,
  .estimate-metrics,
  .dlg-summary-grid,
  .dlg-summary-grid--3,
  .dlg-form-row {
    grid-template-columns: 1fr;
  }
}
</style>
