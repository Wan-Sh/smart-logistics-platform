<template>
  <div class="driver-workspace">
    <!-- 顶部承运概览指标（可点击跳转对应视图） -->
    <div class="kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--interactive"
        :class="{ 'is-active': subTab === 'hall' }"
        @click="jumpToWorkspace('hall')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">大厅可报货源</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
              <path d="m3.3 7 8.7 5 8.7-5" />
              <path d="M12 22V12" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ hallOrders.length }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>热门高需求线路 <strong class="num-mono">{{ hotRoutes.length }}</strong> 条</span>
          <span class="kpi-jump-hint">进入大厅 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--amber kpi-card--interactive"
        :class="{ 'is-active': subTab === 'mine' && mineStateFilter === 'SELECTED' }"
        @click="jumpToWorkspace('mine', 'SELECTED')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待发车任务</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="10" />
              <polyline points="12 6 12 12 16 14" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ driverStats.selected }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>已中标待确认发车</span>
          <span class="kpi-jump-hint">查看任务 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--blue kpi-card--interactive"
        :class="{ 'is-active': subTab === 'mine' && mineStateFilter === 'IN_TRANSIT' }"
        @click="jumpToWorkspace('mine', 'IN_TRANSIT')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">在途运输中</span>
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
        <div class="kpi-card__value num-mono">{{ driverStats.inTransit }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>已到达待签收 <strong class="num-mono">{{ driverStats.arrived }}</strong> 单</span>
          <span class="kpi-jump-hint">查看在途 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--emerald kpi-card--interactive"
        :class="{ 'is-active': subTab === 'mine' && mineStateFilter === 'COMPLETED' }"
        @click="jumpToWorkspace('mine', 'COMPLETED')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">承运成交运费</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2v20" />
              <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">¥{{ formatMoney(driverStats.dealAmount) }}</div>
        <div class="kpi-card__meta kpi-card__meta--between">
          <span>累计承运 <strong class="num-mono">{{ myOrders.length }}</strong> 单</span>
          <span class="kpi-jump-hint">查看已完成 ›</span>
        </div>
      </button>
    </div>

    <!-- 热门线路与高需求推荐 -->
    <section class="panel-card">
      <div class="panel-header">
        <div>
          <h3 class="panel-title">
            <svg class="title-icon title-icon--amber" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="22 7 13.5 15.5 8.5 10.5 2 17" />
              <polyline points="16 7 22 7 22 13" />
            </svg>
            热门线路与高需求推荐
          </h3>
          <p class="panel-subtitle">基于近 7 日干线需求预测，点击推荐卡片可直接筛选大厅对应线路货源</p>
        </div>
        <div class="header-actions">
          <button
            v-if="filter.origin || filter.dest"
            type="button"
            class="tactile-btn tactile-btn--sm"
            @click="resetFilter"
          >
            清除线路筛选
          </button>
          <button type="button" class="tactile-btn tactile-btn--sm" :disabled="loadingHot" @click="loadHotRoutes">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" />
              <path d="M21 3v5h-5" />
              <path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" />
              <path d="M8 16H3v5" />
            </svg>
            {{ loadingHot ? '刷新中...' : '刷新推荐' }}
          </button>
        </div>
      </div>

      <div v-if="hotRoutes.length" class="hot-route-grid">
        <button
          v-for="(r, i) in hotRoutes"
          :key="i"
          type="button"
          class="tactile-card hot-route-card"
          :class="{ 'is-active': isHotRouteActive(r) }"
          @click="applyHotRoute(r)"
        >
          <div class="hot-route-card__top">
            <span class="hot-route-name">
              <template v-if="r.origin && r.dest">
                <strong>{{ r.origin }}</strong>
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="route-arrow">
                  <path d="M5 12h14" />
                  <path d="m12 5 7 7-7 7" />
                </svg>
                <strong>{{ r.dest }}</strong>
              </template>
              <strong v-else>{{ r.route }}</strong>
            </span>
            <span class="hot-demand-badge num-mono">
              预计 {{ r.predicted_orders || r.demand_index || r.forecast_orders || '高' }} 单
            </span>
          </div>
          <div class="hot-route-card__foot">
            <span class="hot-route-hint">
              {{ isHotRouteActive(r) ? '当前已筛选此线路' : '点击筛选大厅货源' }}
            </span>
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="hot-chevron">
              <path d="m9 18 6-6-6-6" />
            </svg>
          </div>
        </button>
      </div>
      <div v-else class="hot-empty">
        {{ loadingHot ? '正在加载热门干线预测数据...' : '暂无热门线路推荐，点击右上角刷新重试' }}
      </div>
    </section>

    <!-- 货源大厅 / 我的承运任务 主面板 -->
    <section ref="workspacePanelRef" class="panel-card">
      <div class="workspace-tab-bar">
        <div class="tactile-tab-group" role="tablist" aria-label="司机工作台切换">
          <button
            type="button"
            role="tab"
            :aria-selected="subTab === 'hall'"
            class="tactile-tab"
            :class="{ 'is-active': subTab === 'hall' }"
            @click="switchSubTab('hall')"
          >
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="11" cy="11" r="8" />
              <path d="m21 21-4.3-4.3" />
            </svg>
            货源大厅
            <span class="tab-badge num-mono">{{ hallOrders.length }}</span>
          </button>
          <button
            type="button"
            role="tab"
            :aria-selected="subTab === 'mine'"
            class="tactile-tab"
            :class="{ 'is-active': subTab === 'mine' }"
            @click="switchSubTab('mine')"
          >
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
              <path d="M15 18H9" />
              <path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.624l-3.48-4.35A1 1 0 0 0 17.52 8H14" />
              <circle cx="17" cy="18" r="2" />
              <circle cx="7" cy="18" r="2" />
            </svg>
            我的承运任务
            <span class="tab-badge num-mono">{{ myOrders.length }}</span>
          </button>
        </div>

        <button
          type="button"
          class="tactile-btn tactile-btn--sm"
          @click="subTab === 'hall' ? loadHall() : loadMine()"
        >
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" />
            <path d="M21 3v5h-5" />
            <path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" />
            <path d="M8 16H3v5" />
          </svg>
          {{ subTab === 'hall' ? '刷新大厅' : '刷新任务' }}
        </button>
      </div>

      <!-- Tab 1: 货源大厅 -->
      <div v-show="subTab === 'hall'" class="tab-content">
        <div class="toolbar-bar hall-filter-bar">
          <div class="hall-filter-inputs">
            <div class="filter-field">
              <span class="filter-label">出发城市</span>
              <el-select v-model="filter.origin" size="small" filterable clearable placeholder="全部城市" style="width: 122px" @change="loadHall">
                <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
              </el-select>
            </div>
            <div class="filter-field">
              <span class="filter-label">目的城市</span>
              <el-select v-model="filter.dest" size="small" filterable clearable placeholder="全部城市" style="width: 122px" @change="loadHall">
                <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
              </el-select>
            </div>
            <div class="filter-field">
              <span class="filter-label">货物类型</span>
              <el-select v-model="filter.cargoType" size="small" clearable placeholder="全部类型" style="width: 118px" @change="loadHall">
                <el-option v-for="g in cargoTypeOptions" :key="g" :label="g" :value="g" />
              </el-select>
            </div>
            <div class="filter-field">
              <span class="filter-label">关键词</span>
              <el-input
                v-model.trim="filter.keyword"
                size="small"
                clearable
                placeholder="搜索运单号或货名"
                style="width: 155px"
                @input="onKeywordInput"
                @keyup.enter="loadHall"
                @clear="loadHall"
              />
            </div>
          </div>

          <div class="hall-filter-pills">
            <span class="filter-label">发布时间</span>
            <button
              v-for="opt in dayOptions"
              :key="String(opt.value)"
              type="button"
              class="tactile-pill pill-compact"
              :class="{ 'is-active': filter.days === opt.value }"
              @click="selectDaysFilter(opt.value)"
            >
              {{ opt.label }}
            </button>
            <button type="button" class="tactile-btn tactile-btn--sm" @click="resetFilter">重置</button>
          </div>
        </div>

        <el-table :data="hallOrders" stripe style="width: 100%">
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

          <el-table-column label="货物 / 规格" min-width="210" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="cargo-cell">
                <span class="cargo-name">{{ row.cargo_name }}</span>
                <span class="cargo-meta">
                  <span v-if="row.cargo_type">{{ row.cargo_type }} · </span>
                  <span class="num-mono">{{ formatNumber(row.weight) }} 吨</span>
                  <template v-if="row.volume"> · <span class="num-mono">{{ formatNumber(row.volume) }} m³</span></template>
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="参考运费" min-width="125" align="right">
            <template #default="{ row }">
              <span class="price-text num-mono">¥{{ formatMoney(row.estimated_price) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="已报名司机" min-width="120">
            <template #default="{ row }">
              <span class="status-pill status-pill--neutral num-mono">{{ row.bid_count || 0 }} 人</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="215" fixed="right">
            <template #default="{ row }">
              <div class="op-group">
                <button
                  type="button"
                  class="tactile-btn tactile-btn--sm"
                  @click="$emit('show-route', row.origin_city, row.destination_city, row.weight)"
                >
                  查看路线
                </button>
                <button
                  type="button"
                  class="tactile-btn tactile-btn--sm tactile-btn--primary"
                  @click="openBidDlg(row)"
                >
                  报价承运
                </button>
              </div>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <p class="empty-title">当前筛选条件下暂无可报价货源</p>
              <p class="empty-desc">尝试放宽城市或发布时间筛选，或点击热门线路查看高需求货源</p>
              <button v-if="hasHallFilter" type="button" class="tactile-btn tactile-btn--sm empty-btn" @click="resetFilter">
                重置筛选条件
              </button>
            </div>
          </template>
        </el-table>
      </div>

      <!-- Tab 2: 我的承运任务 -->
      <div v-show="subTab === 'mine'" class="tab-content">
        <div class="toolbar-bar mine-filter-bar">
          <div class="pill-group" role="group" aria-label="按承运任务状态筛选">
            <button
              v-for="item in mineStatePills"
              :key="item.value || 'ALL'"
              type="button"
              class="tactile-pill pill-compact"
              :class="{ 'is-active': mineStateFilter === item.value }"
              @click="mineStateFilter = item.value"
            >
              {{ item.label }}
              <span class="pill-count num-mono">{{ mineStateCount(item.value) }}</span>
            </button>
          </div>
        </div>

        <el-table :data="filteredMyOrders" stripe style="width: 100%">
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

          <el-table-column label="货物 / 规格" min-width="195" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="cargo-cell">
                <span class="cargo-name">{{ row.cargo_name || '干线货物' }}</span>
                <span v-if="row.weight || row.volume" class="cargo-meta num-mono">
                  <template v-if="row.weight">{{ formatNumber(row.weight) }} 吨</template><template v-if="row.weight && row.volume"> · </template><template v-if="row.volume">{{ formatNumber(row.volume) }} m³</template>
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="成交托管运费" min-width="135" align="right">
            <template #default="{ row }">
              <span class="price-text num-mono">¥{{ formatMoney(row.deal_price) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" min-width="125">
            <template #default="{ row }">
              <span class="status-pill" :class="statePillClass(row.state)">
                {{ STATE_LABELS[row.state] || row.state }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="235" fixed="right">
            <template #default="{ row }">
              <div class="op-group">
                <button
                  type="button"
                  class="tactile-btn tactile-btn--sm"
                  @click="$emit('show-route', row.origin_city, row.destination_city, row.weight)"
                >
                  查看路线
                </button>
                <button
                  v-if="row.state === 'SELECTED'"
                  type="button"
                  class="tactile-btn tactile-btn--sm tactile-btn--primary"
                  @click="startOrder(row)"
                >
                  确认发车
                </button>
                <button
                  v-if="row.state === 'IN_TRANSIT'"
                  type="button"
                  class="tactile-btn tactile-btn--sm btn-emerald-solid"
                  @click="arriveOrder(row)"
                >
                  标记已到达
                </button>
              </div>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <p class="empty-title">暂无承运任务记录</p>
              <p class="empty-desc">前往「货源大厅」选择合适货源提交承运报价，货主选定后将显示在此处</p>
            </div>
          </template>
        </el-table>
      </div>
    </section>

    <!-- 提交承运报价弹窗 -->
    <el-dialog v-model="bidDlg" title="提交承运报价" width="540px" align-center class="workspace-dialog">
      <div v-if="targetOrd" class="dlg-summary-grid">
        <div class="sum-cell">
          <span class="sum-k">运单号</span>
          <strong class="sum-v num-mono">{{ targetOrd.order_no }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">运输路线</span>
          <strong class="sum-v">{{ targetOrd.origin_city }} → {{ targetOrd.destination_city }}</strong>
        </div>
        <div class="sum-cell">
          <span class="sum-k">参考运费</span>
          <strong class="sum-v price-text num-mono">¥{{ formatMoney(targetOrd.estimated_price) }}</strong>
        </div>
      </div>

      <el-form label-position="top" require-asterisk-position="right" class="dlg-form">
        <el-form-item label="我的报价 (元)" required>
          <div class="bid-price-row">
            <el-input-number
              v-model="bidForm.bid_price"
              :min="100"
              :step="50"
              controls-position="right"
              style="width: 210px"
            />
            <div v-if="targetOrd?.estimated_price" class="quick-bid-pills">
              <button
                type="button"
                class="tactile-pill pill-compact"
                :class="{ 'is-active': bidForm.bid_price === Math.round(Number(targetOrd.estimated_price) * 0.95) }"
                @click="bidForm.bid_price = Math.round(Number(targetOrd.estimated_price) * 0.95)"
              >
                -5% 优先中标
              </button>
              <button
                type="button"
                class="tactile-pill pill-compact"
                :class="{ 'is-active': bidForm.bid_price === Number(targetOrd.estimated_price) }"
                @click="bidForm.bid_price = Number(targetOrd.estimated_price)"
              >
                按参考价
              </button>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="承运说明">
          <el-input
            v-model="bidForm.note"
            type="textarea"
            :rows="3"
            placeholder="请输入承运说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dlg-footer-actions">
          <button type="button" class="tactile-btn" @click="bidDlg = false">取消</button>
          <button type="button" class="tactile-btn tactile-btn--primary" :disabled="submittingBid" @click="submitBid">
            {{ submittingBid ? '提交中...' : '提交报名' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { apiFetch, STATE_LABELS, STATE_TYPES } from '../api'

defineEmits(['show-route'])
const subTab = ref('hall')
const cities = ref([
  '北京', '天津', '石家庄', '太原', '呼和浩特', '沈阳', '大连', '长春', '哈尔滨',
  '上海', '南京', '苏州', '杭州', '宁波', '合肥', '福州', '厦门', '南昌',
  '济南', '青岛', '郑州', '武汉', '长沙', '广州', '深圳', '南宁', '海口',
  '重庆', '成都', '贵阳', '昆明', '西安', '兰州', '乌鲁木齐'
])
const cargoTypeOptions = ['普货', '日用品', '电子产品', '冷链', '易碎品', '建材', '农产品', '大件设备', '化工品']
const dayOptions = [
  { value: '', label: '全部时间' },
  { value: 1, label: '24小时内' },
  { value: 3, label: '近 3 天' },
  { value: 7, label: '近 7 天' }
]
const mineStatePills = [
  { value: '', label: '全部任务' },
  { value: 'SELECTED', label: '待发车' },
  { value: 'IN_TRANSIT', label: '运输中' },
  { value: 'ARRIVED', label: '已到达' },
  { value: 'COMPLETED', label: '已完成' }
]

const filter = ref({ origin: '', dest: '', cargoType: '', days: '', keyword: '' })
const mineStateFilter = ref('')
const workspacePanelRef = ref(null)
const hallOrders = ref([])
const myOrders = ref([])
const hotRoutes = ref([])
const loadingHot = ref(false)
const submittingBid = ref(false)
const bidDlg = ref(false)
const targetOrd = ref(null)
const bidForm = ref({ bid_price: 3500, note: '' })

const driverStats = computed(() => {
  let selected = 0
  let inTransit = 0
  let arrived = 0
  let dealAmount = 0
  for (const o of myOrders.value) {
    if (o.state === 'SELECTED') selected++
    if (o.state === 'IN_TRANSIT') inTransit++
    if (o.state === 'ARRIVED') arrived++
    if (o.state !== 'CANCELLED') dealAmount += Number(o.deal_price || 0)
  }
  return { selected, inTransit, arrived, dealAmount }
})

const hasHallFilter = computed(() => {
  return Boolean(filter.value.origin || filter.value.dest || filter.value.cargoType || filter.value.days || filter.value.keyword)
})

const filteredMyOrders = computed(() => {
  if (!mineStateFilter.value) return myOrders.value
  return myOrders.value.filter(o => o.state === mineStateFilter.value)
})

function mineStateCount(code) {
  if (!code) return myOrders.value.length
  return myOrders.value.filter(o => o.state === code).length
}

function formatMoney(val) {
  const num = Number(val || 0)
  return Number.isFinite(num) ? num.toLocaleString('zh-CN', { maximumFractionDigits: 2 }) : '0'
}

function formatNumber(val) {
  const num = Number(val)
  if (!Number.isFinite(num)) return '0'
  return parseFloat(num.toFixed(4)).toString()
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

function isHotRouteActive(r) {
  if (!r.origin && !r.dest) return false
  return filter.value.origin === (r.origin || '') && filter.value.dest === (r.dest || '')
}

function switchSubTab(tabName) {
  subTab.value = tabName
  if (tabName === 'hall') loadHall()
  else loadMine()
}

function jumpToWorkspace(tabName, stateVal = null) {
  subTab.value = tabName
  if (tabName === 'mine') {
    if (stateVal !== null) mineStateFilter.value = stateVal
    loadMine()
  } else {
    loadHall()
  }
  workspacePanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function loadHall() {
  try {
    const params = new URLSearchParams({ scope: 'hall' })
    if (filter.value.origin) params.set('origin', filter.value.origin)
    if (filter.value.dest) params.set('dest', filter.value.dest)
    if (filter.value.cargoType) params.set('cargoType', filter.value.cargoType)
    if (filter.value.days) params.set('days', String(filter.value.days))
    if (filter.value.keyword) params.set('keyword', filter.value.keyword)
    hallOrders.value = await apiFetch('/api/orders?' + params.toString())
  } catch (err) {
    ElMessage.error(err?.message || '加载货源大厅失败')
  }
}

let kwTimer = null
function onKeywordInput() {
  clearTimeout(kwTimer)
  kwTimer = setTimeout(() => loadHall(), 300)
}

function selectDaysFilter(val) {
  filter.value.days = val
  loadHall()
}

function resetFilter() {
  filter.value = { origin: '', dest: '', cargoType: '', days: '', keyword: '' }
  loadHall()
}

function applyHotRoute(r) {
  subTab.value = 'hall'
  filter.value.origin = r.origin || ''
  filter.value.dest = r.dest || ''
  loadHall()
}

async function loadMine() {
  try {
    myOrders.value = await apiFetch('/api/orders?scope=mine')
  } catch (err) {
    ElMessage.error(err?.message || '加载承运任务失败')
  }
}

async function loadHotRoutes() {
  loadingHot.value = true
  try {
    const fc = await apiFetch('/api/ai/demand', { method: 'POST', body: JSON.stringify({ days: 7, with_llm_advice: false }) })
    hotRoutes.value = fc.hot_routes || []
  } catch {
  } finally {
    loadingHot.value = false
  }
}

function openBidDlg(row) {
  targetOrd.value = row
  bidForm.value = { bid_price: Number(row.estimated_price || 3000), note: '' }
  bidDlg.value = true
}

async function submitBid() {
  if (submittingBid.value) return
  if (!bidForm.value.bid_price || bidForm.value.bid_price <= 0) {
    ElMessage.warning('请输入有效的承运报价')
    return
  }
  submittingBid.value = true
  try {
    await apiFetch(`/api/orders/${targetOrd.value.id}/bids`, { method: 'POST', body: JSON.stringify(bidForm.value) })
    ElMessage.success('报价报名成功，等待货主选定')
    bidDlg.value = false
    await loadHall()
  } catch (err) {
    ElMessage.error(err?.message || '报价提交失败')
  } finally {
    submittingBid.value = false
  }
}

async function startOrder(row) {
  try {
    await apiFetch(`/api/orders/${row.id}/start`, { method: 'POST' })
    ElMessage.success('已确认发车，运单进入「运输中」')
    await loadMine()
  } catch (err) {
    ElMessage.error(err?.message || '确认发车失败')
  }
}

async function arriveOrder(row) {
  try {
    await apiFetch(`/api/orders/${row.id}/arrive`, { method: 'POST' })
    ElMessage.success('已标记到达目的地，等待货主确认收货结算')
    await loadMine()
  } catch (err) {
    ElMessage.error(err?.message || '标记到达失败')
  }
}

onMounted(async () => {
  try {
    const c = await apiFetch('/api/ai/cities')
    if (c.cities?.length) cities.value = c.cities.map(x => x.name)
  } catch {}
  loadHall()
  loadMine()
  loadHotRoutes()
})

onBeforeUnmount(() => {
  clearTimeout(kwTimer)
})
</script>

<style scoped>
.driver-workspace {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.driver-workspace .panel-card + .panel-card {
  margin-top: 0;
}

.driver-workspace .kpi-grid {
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

.title-icon--amber {
  color: var(--accent-amber);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Hot Route Tactile Cards Grid */
.hot-route-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(225px, 1fr));
  gap: 12px;
}

.hot-route-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px 14px;
  text-align: left;
  font-family: var(--font-sans);
  width: 100%;
}

.hot-route-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.hot-route-name {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: var(--text-primary);
}

.hot-demand-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: var(--radius-pill);
  font-size: 11.5px;
  font-weight: 700;
  background: var(--accent-amber-soft);
  border: 1px solid var(--accent-amber-border);
  color: var(--accent-amber-hover);
  white-space: nowrap;
}

.hot-route-card.is-active .hot-demand-badge {
  background: var(--accent-primary);
  border-color: var(--accent-primary-active);
  color: #ffffff;
}

.hot-route-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-muted);
}

.hot-route-card.is-active .hot-route-card__foot {
  color: var(--accent-primary-active);
  font-weight: 600;
}

.hot-chevron {
  flex-shrink: 0;
  opacity: 0.7;
}

.hot-empty {
  padding: 16px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px dashed var(--border-default);
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
}

/* Workspace Tab Bar */
.workspace-tab-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-subtle);
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 19px;
  padding: 0 6px;
  border-radius: var(--radius-pill);
  font-size: 11.5px;
  font-weight: 700;
  background: rgba(15, 23, 42, 0.08);
  color: inherit;
}

.tactile-tab.is-active .tab-badge {
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
}

/* Hall Filter Toolbar */
.hall-filter-bar {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
  padding: 12px 14px;
}

.hall-filter-inputs {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hall-filter-pills {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  padding-top: 8px;
  border-top: 1px dashed var(--border-subtle);
}

.filter-field {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.filter-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-secondary);
  white-space: nowrap;
}

.pill-compact {
  padding: 4px 11px;
  font-size: 12.5px;
}

.mine-filter-bar {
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

/* Table Cells */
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

.op-group {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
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

.empty-btn {
  margin-top: 12px;
}

/* Dialog */
.dlg-summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px 16px;
  padding: 14px 16px;
  margin-bottom: 18px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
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

.bid-price-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-bid-pills {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dlg-footer-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .dlg-summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
