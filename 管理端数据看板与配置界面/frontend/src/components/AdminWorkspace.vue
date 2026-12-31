<template>
  <div class="admin-workspace">
    <!-- 顶部核心指标概览 -->
    <div class="kpi-grid admin-kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--clickable"
        :class="{ 'is-active': isKpiActive('total', '') }"
        @click="jumpToOrders('', 'total')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">运单总量</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z" />
              <polyline points="3.27 6.96 12 12.01 20.73 6.96" />
              <line x1="12" y1="22.08" x2="12" y2="12" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono">{{ overview.total || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>平台累计发布运单</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--amber kpi-card--clickable"
        :class="{ 'is-active': isKpiActive('waiting', 'WAITING') }"
        @click="jumpToOrders('WAITING', 'waiting')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待承运</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="9" />
              <polyline points="12 7 12 12 15.5 14" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--amber">{{ overview.waiting || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>等待司机报价接单</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--emerald kpi-card--clickable"
        :class="{ 'is-active': isKpiActive('completed', 'COMPLETED') }"
        @click="jumpToOrders('COMPLETED', 'completed')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">已完成</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
              <polyline points="22 4 12 14.01 9 11.01" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--emerald">{{ overview.completed || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>已签收并完成结算</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--coral kpi-card--clickable"
        :class="{ 'is-active': isKpiActive('claiming', 'CLAIMING') }"
        @click="jumpToOrders('CLAIMING', 'claiming')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">理赔中</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--coral">{{ overview.claiming || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>异常纠纷处理中</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--blue kpi-card--clickable"
        :class="{ 'is-active': isKpiActive('settled', 'COMPLETED') }"
        @click="jumpToOrders('COMPLETED', 'settled')"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">已结算运额</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <rect x="2" y="5" width="20" height="14" rx="2" />
              <line x1="2" y1="10" x2="22" y2="10" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--primary">￥{{ overview.settledAmount || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>托管资金累计结清</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--indigo kpi-card--clickable"
        :class="{ 'is-active': callbackDlg }"
        @click="openPendingCallbacks"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待回访差评</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              <line x1="12" y1="8" x2="12" y2="11" />
              <line x1="12" y1="14" x2="12.01" y2="14" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--coral">{{ overview.pendingCallbacks || 0 }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>负面反馈待跟进</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>
    </div>

    <!-- 主业务工作区标签 -->
    <el-tabs v-model="tab" class="admin-tabs" @tab-change="onTab">
      <!-- Tab 1: 数据总览 -->
      <el-tab-pane name="charts">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="20" x2="18" y2="10" />
              <line x1="12" y1="20" x2="12" y2="4" />
              <line x1="6" y1="20" x2="6" y2="14" />
            </svg>
            数据总览
          </span>
        </template>

        <div class="charts-grid">
          <section class="panel-card chart-panel">
            <div class="panel-header">
              <div>
                <h3 class="panel-title">运单状态分布</h3>
                <p class="panel-subtitle">全平台各阶段运单数量与占比</p>
              </div>
              <span class="status-pill status-pill--primary num-mono">共 {{ overview.total || 0 }} 单</span>
            </div>
            <div ref="pieEl" class="chart-canvas"></div>
          </section>

          <section class="panel-card chart-panel">
            <div class="panel-header">
              <div>
                <h3 class="panel-title">未来 7 日货流预测</h3>
                <p class="panel-subtitle">主要干线区域每日预测发运单量趋势</p>
              </div>
              <el-button size="small" type="warning" plain @click="closeTimeout">清理超时未接单</el-button>
            </div>
            <div ref="demandEl" class="chart-canvas"></div>
          </section>
        </div>

        <section v-if="benchmarks" class="panel-card bench-panel">
          <div class="panel-header">
            <div>
              <h3 class="panel-title">智能引擎离线评估指标</h3>
              <p class="panel-subtitle">车货匹配、运价评估、干线时效与区域货流预测模型基准对比</p>
            </div>
            <span class="status-pill status-pill--success">评估数据已就绪</span>
          </div>
          <el-table :data="benchmarkRows" stripe style="width:100%">
            <el-table-column prop="module" label="能力模块" width="170">
              <template #default="{ row }">
                <span class="module-name">{{ row.module }}</span>
              </template>
            </el-table-column>
            <el-table-column label="核心指标" min-width="340">
              <template #default="{ row }">
                <div class="bench-metric">
                  <span class="bench-label">{{ row.primaryLabel }}：</span>
                  <strong class="bench-primary num-mono">{{ row.primaryVal }}</strong>
                  <span class="bench-baseline">对比{{ row.baselineText }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="辅助综合指标" min-width="240">
              <template #default="{ row }">
                <div class="bench-metric">
                  <span class="bench-label">{{ row.secondaryLabel }}：</span>
                  <strong class="bench-secondary num-mono">{{ row.secondaryVal }}</strong>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>

      <!-- Tab 2: 运单管理 -->
      <el-tab-pane name="orders">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
              <polyline points="14 2 14 8 20 8" />
              <line x1="16" y1="13" x2="8" y2="13" />
              <line x1="16" y1="17" x2="8" y2="17" />
            </svg>
            运单管理
            <span class="tab-count num-mono">{{ orders.length }}</span>
          </span>
        </template>

        <section ref="ordersPanelRef" class="panel-card">
          <div class="quick-filter-row">
            <span class="quick-filter-label">快捷状态</span>
            <div class="quick-pill-list">
              <button
                v-for="item in ORDER_QUICK_STATES"
                :key="item.value"
                type="button"
                class="tactile-pill"
                :class="{ 'is-active': orderFilter.state === item.value }"
                @click="selectOrderQuickState(item.value)"
              >
                {{ item.label }}
              </button>
            </div>
          </div>

          <div class="toolbar-bar">
            <div class="filter-left">
              <el-select v-model="orderFilter.state" clearable placeholder="运单状态" size="small" style="width:124px" @change="onOrderStateChange">
                <el-option v-for="(label, key) in STATE_LABELS" :key="key" :label="label" :value="key" />
              </el-select>
              <el-select v-model="orderFilter.origin" clearable filterable placeholder="出发城市" size="small" style="width:128px" @change="loadOrders">
                <el-option v-for="c in cityNames" :key="c" :label="c" :value="c" />
              </el-select>
              <el-select v-model="orderFilter.dest" clearable filterable placeholder="目的城市" size="small" style="width:128px" @change="loadOrders">
                <el-option v-for="c in cityNames" :key="c" :label="c" :value="c" />
              </el-select>
              <el-select v-model="orderFilter.cargoType" clearable placeholder="货物类型" size="small" style="width:124px" @change="loadOrders">
                <el-option v-for="g in CARGO_TYPES" :key="g" :label="g" :value="g" />
              </el-select>
              <el-input
                v-model.trim="orderFilter.keyword"
                clearable
                placeholder="搜索运单号或货名"
                size="small"
                style="width:205px"
                @input="onKeywordInput"
                @clear="loadOrders"
              />
              <el-button size="small" @click="resetOrderFilter">重置筛选</el-button>
            </div>
            <el-button size="small" type="warning" plain @click="closeTimeout">清理超时未接单</el-button>
          </div>

          <el-table
            :data="orders"
            stripe
            :default-sort="{ prop: 'id', order: 'ascending' }"
            style="width:100%"
          >
            <el-table-column prop="id" label="ID" width="74" sortable>
              <template #default="{ row }"><span class="num-mono text-muted">{{ row.id }}</span></template>
            </el-table-column>
            <el-table-column prop="order_no" label="运单号" min-width="165">
              <template #default="{ row }"><span class="num-mono order-no-text">{{ row.order_no }}</span></template>
            </el-table-column>
            <el-table-column label="运输路线" min-width="145">
              <template #default="{ row }">
                <span class="route-cell">
                  <strong>{{ row.origin_city }}</strong>
                  <svg class="route-arrow" viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <line x1="5" y1="12" x2="19" y2="12" />
                    <polyline points="13 6 19 12 13 18" />
                  </svg>
                  <strong>{{ row.destination_city }}</strong>
                </span>
              </template>
            </el-table-column>
            <el-table-column label="货物信息" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <span class="cargo-name">{{ row.cargo_name }}</span>
                <span class="cargo-type-chip">{{ row.cargo_type }}</span>
              </template>
            </el-table-column>
            <el-table-column label="货主" min-width="115" show-overflow-tooltip>
              <template #default="{ row }">{{ row.shipper_name || '—' }}</template>
            </el-table-column>
            <el-table-column label="承运司机" min-width="100">
              <template #default="{ row }">{{ row.driver_name || '—' }}</template>
            </el-table-column>
            <el-table-column label="运费" min-width="100">
              <template #default="{ row }">
                <span class="price-text num-mono">￥{{ row.deal_price > 0 ? row.deal_price : row.estimated_price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="托管状态" min-width="102">
              <template #default="{ row }">
                <span class="status-pill" :class="escrowPillClass(row.escrow_state)">
                  {{ ESCROW_LABELS[row.escrow_state] || row.escrow_state }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" min-width="102">
              <template #default="{ row }">
                <span class="status-pill" :class="statePillClass(row.state)">
                  {{ STATE_LABELS[row.state] || row.state }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="144" fixed="right">
              <template #default="{ row }">
                <div class="action-btn-group">
                  <button type="button" class="tactile-btn tactile-btn--sm" @click="openRoute(row)">路线</button>
                  <button type="button" class="tactile-btn tactile-btn--sm" @click="openLogs(row)">日志</button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>

      <!-- Tab 3: 用户管理 -->
      <el-tab-pane name="users">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
              <circle cx="9" cy="7" r="4" />
              <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
              <path d="M16 3.13a4 4 0 0 1 0 7.75" />
            </svg>
            用户管理
            <span class="tab-count num-mono">{{ users.length }}</span>
          </span>
        </template>

        <section class="panel-card">
          <div class="panel-header">
            <div>
              <h3 class="panel-title">平台账户管理</h3>
              <p class="panel-subtitle">按角色筛选并管理各端账户状态与信用档案</p>
            </div>
            <div class="quick-pill-list">
              <button
                v-for="r in USER_ROLE_FILTERS"
                :key="r.value"
                type="button"
                class="tactile-pill"
                :class="{ 'is-active': userRoleFilter === r.value }"
                @click="userRoleFilter = r.value"
              >
                {{ r.label }}
              </button>
            </div>
          </div>

          <el-table
            :data="filteredUsers"
            stripe
            :default-sort="{ prop: 'id', order: 'ascending' }"
            style="width:100%"
          >
            <el-table-column prop="id" label="ID" width="80" sortable>
              <template #default="{ row }"><span class="num-mono text-muted">{{ row.id }}</span></template>
            </el-table-column>
            <el-table-column prop="username" label="账号" min-width="145">
              <template #default="{ row }"><span class="num-mono account-text">{{ row.username }}</span></template>
            </el-table-column>
            <el-table-column prop="real_name" label="姓名 / 企业" min-width="170">
              <template #default="{ row }"><strong class="entity-name">{{ row.real_name }}</strong></template>
            </el-table-column>
            <el-table-column label="角色" min-width="116">
              <template #default="{ row }">
                <span class="status-pill" :class="rolePillClass(row.role)">
                  {{ ROLE_LABELS[row.role] || row.role }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="信用分" min-width="105">
              <template #default="{ row }">
                <span v-if="row.role==='ADMIN' || row.role==='SERVICE'" class="text-muted">—</span>
                <span v-else class="num-mono credit-score">{{ row.credit_score }}</span>
              </template>
            </el-table-column>
            <el-table-column label="账户余额" min-width="135">
              <template #default="{ row }">
                <span v-if="row.role==='ADMIN' || row.role==='SERVICE'" class="text-muted">—</span>
                <strong v-else class="num-mono price-text">￥{{ row.wallet_balance }}</strong>
              </template>
            </el-table-column>
            <el-table-column label="状态" min-width="110">
              <template #default="{ row }">
                <span class="status-pill" :class="row.status === 1 ? 'status-pill--success' : 'status-pill--danger'">
                  {{ row.status === 1 ? '正常' : '已冻结' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.role!=='ADMIN'" size="small" :type="row.status===1?'danger':'success'" plain @click="toggleUser(row)">
                  {{ row.status===1?'冻结':'解冻' }}
                </el-button>
                <span v-else class="text-muted">—</span>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>

      <!-- Tab 4: 客服知识库 -->
      <el-tab-pane name="kb">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
              <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
            </svg>
            客服知识库
            <span class="tab-count num-mono">{{ kbs.length }}</span>
          </span>
        </template>

        <section class="panel-card">
          <div class="panel-header">
            <div>
              <h3 class="panel-title">客服问答知识库</h3>
              <p class="panel-subtitle">维护平台常见问题标准回复，自动支撑智能客服检索应答</p>
            </div>
          </div>

          <div class="kb-form-box">
            <div class="kb-form-grid">
              <div class="kb-field">
                <label class="kb-label">标题 <span class="req-star">*</span></label>
                <el-input v-model.trim="kbForm.title" placeholder="请输入知识标题" />
              </div>
              <div class="kb-field">
                <label class="kb-label">关键词 <span class="req-star">*</span></label>
                <el-input v-model.trim="kbForm.keywords" placeholder="多个关键词用逗号分隔" />
              </div>
              <div class="kb-field kb-field--wide">
                <label class="kb-label">标准回复正文 <span class="req-star">*</span></label>
                <el-input v-model.trim="kbForm.content" placeholder="请输入标准回复内容" />
              </div>
              <div class="kb-field kb-field--action">
                <el-button type="primary" @click="addKb">新增条目</el-button>
              </div>
            </div>
          </div>

          <el-table
            :data="kbs"
            stripe
            :default-sort="{ prop: 'id', order: 'ascending' }"
            style="width:100%"
          >
            <el-table-column prop="id" label="ID" width="80" sortable>
              <template #default="{ row }"><span class="num-mono text-muted">{{ row.id }}</span></template>
            </el-table-column>
            <el-table-column prop="title" label="标题" min-width="200">
              <template #default="{ row }"><strong class="entity-name">{{ row.title }}</strong></template>
            </el-table-column>
            <el-table-column prop="keywords" label="关键词" min-width="200">
              <template #default="{ row }">
                <div class="kw-chip-list">
                  <span v-for="(kw, idx) in splitKeywords(row.keywords)" :key="idx" class="kw-chip">{{ kw }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="正文内容" min-width="320" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="danger" plain @click="delKb(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>

      <!-- Tab 5: 智能模型配置 -->
      <el-tab-pane name="llm">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="4" y="4" width="16" height="16" rx="2" />
              <rect x="9" y="9" width="6" height="6" />
              <line x1="9" y1="1" x2="9" y2="4" />
              <line x1="15" y1="1" x2="15" y2="4" />
              <line x1="9" y1="20" x2="9" y2="23" />
              <line x1="15" y1="20" x2="15" y2="23" />
              <line x1="20" y1="9" x2="23" y2="9" />
              <line x1="20" y1="14" x2="23" y2="14" />
              <line x1="1" y1="9" x2="4" y2="9" />
              <line x1="1" y1="14" x2="4" y2="14" />
            </svg>
            智能模型配置
          </span>
        </template>

        <div class="llm-wrap">
          <section class="panel-card llm-card">
            <div class="llm-banner">
              <div class="llm-banner-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 2L2 7l10 5 10-5-10-5z" />
                  <path d="M2 17l10 5 10-5" />
                  <path d="M2 12l10 5 10-5" />
                </svg>
              </div>
              <div class="llm-banner-body">
                <div class="llm-banner-top">
                  <h3 class="llm-title">外部大模型接口配置</h3>
                  <span class="status-pill" :class="llmForm.enabled ? 'status-pill--success' : 'status-pill--neutral'">
                    {{ llmForm.enabled ? '已启用外部模型' : '内置知识库模式' }}
                  </span>
                </div>
                <p class="llm-desc">支持标准对话接口协议，用于智能客服问答、评价情感分析与区域调度建议，未开启时自动使用平台知识库与内置规则。</p>
              </div>
            </div>

            <el-form label-width="110px" require-asterisk-position="right" class="llm-form">
              <el-form-item label="启用大模型">
                <el-switch v-model="llmForm.enabled" active-text="开启" inactive-text="关闭" />
              </el-form-item>

              <el-form-item label="服务商预设">
                <div class="provider-preset-wrap">
                  <el-select v-model="llmForm.provider" style="width:100%" @change="onProviderChange">
                    <el-option v-for="p in LLM_PROVIDERS" :key="p.value" :label="p.label" :value="p.value" />
                  </el-select>
                  <div class="provider-pills">
                    <button
                      v-for="p in LLM_PROVIDERS"
                      :key="p.value"
                      type="button"
                      class="tactile-pill provider-pill-btn"
                      :class="{ 'is-active': isProviderActive(p.value) }"
                      @click="selectProviderPreset(p.value)"
                    >
                      {{ p.shortLabel }}
                    </button>
                  </div>
                </div>
              </el-form-item>

              <el-form-item v-if="isMimoSelected" label="MiMo 快捷项">
                <div class="mimo-helper-panel">
                  <div class="mimo-helper-row">
                    <span class="mimo-helper-label">推荐模型</span>
                    <div class="provider-pills">
                      <button
                        v-for="m in MIMO_MODELS"
                        :key="m"
                        type="button"
                        class="tactile-pill provider-pill-btn num-mono"
                        :class="{ 'is-active': llmForm.model === m }"
                        @click="selectMimoModel(m)"
                      >
                        {{ m }}
                      </button>
                    </div>
                  </div>
                  <div class="mimo-helper-row">
                    <span class="mimo-helper-label">接入端点</span>
                    <div class="provider-pills">
                      <button
                        v-for="ep in MIMO_ENDPOINTS"
                        :key="ep.url"
                        type="button"
                        class="tactile-pill provider-pill-btn"
                        :class="{ 'is-active': normalizeUrl(llmForm.base_url) === ep.url }"
                        @click="selectMimoEndpoint(ep.url)"
                      >
                        {{ ep.label }}
                      </button>
                    </div>
                  </div>
                  <p class="mimo-helper-tip">
                    如使用小米 Token Plan 订阅密钥（以 <code class="num-mono">tp-</code> 开头），请切换为订阅接口 <code class="num-mono">https://token-plan-cn.xiaomimimo.com/v1</code>；下方接口地址与模型名称仍支持自由编辑。
                  </p>
                </div>
              </el-form-item>

              <el-form-item label="接口地址" required>
                <el-input v-model.trim="llmForm.base_url" placeholder="例如 https://api.deepseek.com/v1" />
              </el-form-item>

              <el-form-item label="模型名称" required>
                <el-input v-model.trim="llmForm.model" placeholder="例如 deepseek-chat" />
              </el-form-item>

              <el-form-item label="API 密钥" required>
                <div class="api-key-row">
                  <el-input
                    v-model.trim="llmForm.api_key"
                    type="password"
                    show-password
                    :placeholder="llmMeta.has_api_key ? `已保存密钥（${llmMeta.api_key_masked}），留空则保持不变` : '请输入 API 密钥'"
                  />
                  <el-button v-if="llmMeta.has_api_key" type="danger" plain @click="clearLlmKey">清空密钥</el-button>
                </div>
              </el-form-item>

              <el-form-item>
                <div class="llm-action-row">
                  <el-button :loading="llmTesting" @click="testLlm">测试连通性</el-button>
                  <el-button type="primary" :loading="llmSaving" @click="saveLlm" style="min-width:128px">保存并生效</el-button>
                </div>
              </el-form-item>
            </el-form>

            <el-alert
              v-if="llmTestRes"
              :title="llmTestRes.message"
              :type="llmTestRes.ok ? 'success' : 'error'"
              show-icon
              :closable="false"
              style="margin-top:8px"
            />
          </section>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 路线预览弹窗 -->
    <RouteMapDialog ref="routeMapRef" />

    <!-- 状态日志弹窗 -->
    <el-dialog v-model="logDlg" title="运单状态日志" width="580px" align-center>
      <div v-if="curOrder" class="dlg-summary">
        <div class="sum-item">
          <span class="sum-k">运单号</span>
          <strong class="num-mono">{{ curOrder.order_no }}</strong>
        </div>
        <div class="sum-item">
          <span class="sum-k">运输路线</span>
          <strong>{{ curOrder.origin_city }} → {{ curOrder.destination_city }}</strong>
        </div>
        <div class="sum-item">
          <span class="sum-k">当前状态</span>
          <span class="status-pill" :class="statePillClass(curOrder.state)">
            {{ STATE_LABELS[curOrder.state] || curOrder.state }}
          </span>
        </div>
      </div>

      <el-timeline v-if="orderLogs.length" class="log-timeline">
        <el-timeline-item
          v-for="l in orderLogs"
          :key="l.id"
          :timestamp="formatTime(l.created_at)"
          placement="top"
          type="primary"
        >
          <div class="log-item-card">
            <div class="log-transition">
              <span class="log-state-chip">{{ logStateLabel(l.old_state) }}</span>
              <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="route-arrow">
                <line x1="5" y1="12" x2="19" y2="12" />
                <polyline points="13 6 19 12 13 18" />
              </svg>
              <span class="log-state-chip log-state-chip--new">{{ logStateLabel(l.new_state) }}</span>
            </div>
            <div v-if="l.remark" class="log-remark">{{ l.remark }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无状态变更日志" :image-size="64" />
      <template #footer>
        <el-button type="primary" @click="logDlg=false">关 闭</el-button>
      </template>
    </el-dialog>

    <!-- 待回访差评明细弹窗 -->
    <el-dialog v-model="callbackDlg" title="待回访差评明细" width="820px" align-center>
      <div class="dlg-summary">
        <div class="sum-item">
          <span class="sum-k">待回访差评</span>
          <strong class="num-mono kpi-val--coral">{{ pendingCallbackRows.length }} 条</strong>
        </div>
        <div class="sum-item">
          <span class="sum-k">已完成回访</span>
          <strong class="num-mono kpi-val--emerald">{{ handledCallbackRows.length }} 条</strong>
        </div>
        <div class="sum-item">
          <span class="sum-k">处理说明</span>
          <span>请前往客服端「评价与回访」处理电话回访</span>
        </div>
      </div>

      <el-table v-loading="callbackLoading" :data="negativeReviews" stripe style="width:100%" max-height="380">
        <el-table-column prop="order_no" label="运单号" min-width="150">
          <template #default="{ row }"><span class="num-mono order-no-text">{{ row.order_no }}</span></template>
        </el-table-column>
        <el-table-column prop="reviewer_name" label="评价人" min-width="105">
          <template #default="{ row }"><strong class="entity-name">{{ row.reviewer_name || '—' }}</strong></template>
        </el-table-column>
        <el-table-column prop="reviewer_phone" label="联系电话" min-width="120">
          <template #default="{ row }"><span class="num-mono">{{ row.reviewer_phone || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="星级" width="76">
          <template #default="{ row }"><strong class="num-mono kpi-val--coral">{{ row.score }} 星</strong></template>
        </el-table-column>
        <el-table-column prop="content" label="差评原文" min-width="210" show-overflow-tooltip />
        <el-table-column label="回访状态" width="102">
          <template #default="{ row }">
            <span class="status-pill" :class="row.callback_handled ? 'status-pill--success' : 'status-pill--warning'">
              {{ row.callback_handled ? '已回访' : '待回访' }}
            </span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button type="primary" @click="callbackDlg = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { apiFetch, STATE_LABELS, STATE_TYPES, ROLE_LABELS, ESCROW_LABELS } from '../api'
import RouteMapDialog from './RouteMapDialog.vue'

const CHART_PALETTE = ['#0f766e', '#2563eb', '#d97706', '#059669', '#6366f1', '#e11d48']

const ORDER_QUICK_STATES = [
  { label: '全部运单', value: '' },
  { label: '待承运', value: 'WAITING' },
  { label: '运输中', value: 'IN_TRANSIT' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '理赔中', value: 'CLAIMING' }
]

const USER_ROLE_FILTERS = [
  { label: '全部角色', value: '' },
  { label: '管理员', value: 'ADMIN' },
  { label: '客服', value: 'SERVICE' },
  { label: '货主', value: 'SHIPPER' },
  { label: '司机', value: 'DRIVER' }
]

const tab = ref('charts')
const overview = ref({})
const benchmarks = ref(null)
const orders = ref([])
const ordersPanelRef = ref(null)
const activeKpiKey = ref('')
const cityNames = ref([])
const CARGO_TYPES = ['普货', '电子产品', '冷链', '易碎品', '日用品', '建材', '大件设备', '农产品']
const orderFilter = ref({ state: '', origin: '', dest: '', cargoType: '', keyword: '' })
const userRoleFilter = ref('')
let kwTimer = null
const routeMapRef = ref(null)
const logDlg = ref(false), curOrder = ref(null), orderLogs = ref([])
const callbackDlg = ref(false), callbackLoading = ref(false), negativeReviews = ref([])
const users = ref([])
const kbs = ref([])
const kbForm = ref({ title: '', keywords: '', content: '' })

const pendingCallbackRows = computed(() => negativeReviews.value.filter(r => !r.callback_handled))
const handledCallbackRows = computed(() => negativeReviews.value.filter(r => !!r.callback_handled))

const LLM_PROVIDERS = [
  { value: 'deepseek', label: 'DeepSeek', shortLabel: 'DeepSeek', base_url: 'https://api.deepseek.com/v1', model: 'deepseek-chat' },
  { value: 'mimo', label: '小米 MiMo', shortLabel: '小米 MiMo', base_url: 'https://api.xiaomimimo.com/v1', model: 'mimo-v2-flash' },
  { value: 'qwen', label: '通义千问（阿里云百炼）', shortLabel: '通义千问', base_url: 'https://dashscope.aliyuncs.com/compatible-mode/v1', model: 'qwen-plus' },
  { value: 'zhipu', label: '智谱清言（GLM）', shortLabel: '智谱 GLM', base_url: 'https://open.bigmodel.cn/api/paas/v4', model: 'glm-4-flash' },
  { value: 'moonshot', label: 'Kimi（Moonshot）', shortLabel: 'Kimi', base_url: 'https://api.moonshot.cn/v1', model: 'moonshot-v1-8k' },
  { value: 'siliconflow', label: '硅基流动（SiliconFlow）', shortLabel: '硅基流动', base_url: 'https://api.siliconflow.cn/v1', model: 'Qwen/Qwen2.5-7B-Instruct' },
  { value: 'ollama', label: '本地 Ollama 服务', shortLabel: 'Ollama', base_url: 'http://host.docker.internal:11434/v1', model: 'qwen2.5:7b' },
  { value: 'custom', label: '自定义兼容接口', shortLabel: '自定义', base_url: '', model: '' }
]

const MIMO_MODELS = ['mimo-v2-flash', 'mimo-v2.6-pro', 'mimo-v2.5-pro']
const MIMO_ENDPOINTS = [
  { label: '按量付费（api.xiaomimimo.com）', url: 'https://api.xiaomimimo.com/v1' },
  { label: 'Token Plan（token-plan-cn）', url: 'https://token-plan-cn.xiaomimimo.com/v1' }
]

const llmForm = ref({
  enabled: false,
  provider: 'deepseek',
  base_url: 'https://api.deepseek.com/v1',
  model: 'deepseek-chat',
  api_key: ''
})
const llmMeta = ref({ has_api_key: false, api_key_masked: '' })
const llmSaving = ref(false)
const llmTesting = ref(false)
const llmTestRes = ref(null)

const filteredUsers = computed(() => {
  if (!userRoleFilter.value) return users.value
  return users.value.filter(u => u.role === userRoleFilter.value)
})

const benchmarkRows = computed(() => {
  const b = benchmarks.value
  if (!b) return []
  return [
    {
      module: '车货智能匹配',
      primaryLabel: '首位命中率 Top-1',
      primaryVal: `${b.exp_matching?.lightgbm_proposed?.top1_accuracy_pct ?? '-'}%`,
      baselineText: `规则基线 ${b.exp_matching?.rule_filtering_baseline?.top1_accuracy_pct ?? '-'}%`,
      secondaryLabel: '前三排序质量 NDCG@3',
      secondaryVal: `${b.exp_matching?.lightgbm_proposed?.ndcg_at_3 ?? '-'}`
    },
    {
      module: '智能运价评估',
      primaryLabel: '平均绝对误差 MAE',
      primaryVal: `${b.exp_pricing?.lightgbm_proposed?.mae ?? '-'} 元`,
      baselineText: `线性基线 ${b.exp_pricing?.linear_mileage_baseline?.mae ?? '-'} 元`,
      secondaryLabel: '拟合优度 R²',
      secondaryVal: `${b.exp_pricing?.lightgbm_proposed?.r2 ?? '-'}`
    },
    {
      module: '干线时效预测',
      primaryLabel: '到达时间误差 MAE',
      primaryVal: `${b.exp_route_eta?.astar_gbdt_proposed?.mae_hours ?? '-'} 小时`,
      baselineText: `匀速基线 ${b.exp_route_eta?.constant_speed_baseline?.mae_hours ?? '-'} 小时`,
      secondaryLabel: '延误预警综合值 F1',
      secondaryVal: `${b.exp_route_eta?.astar_gbdt_proposed?.delay_f1 ?? '-'}`
    },
    {
      module: '区域货流预测',
      primaryLabel: '均方根误差 RMSE',
      primaryVal: `${b.exp_demand?.lightgbm_timeseries_proposed?.rmse ?? '-'} 单`,
      baselineText: `7 日均线 ${b.exp_demand?.moving_average_7d_baseline?.rmse ?? '-'} 单`,
      secondaryLabel: '平均相对误差 MAPE',
      secondaryVal: `${b.exp_demand?.lightgbm_timeseries_proposed?.mape_pct ?? '-'}%`
    }
  ]
})

const pieEl = ref(null), demandEl = ref(null)
let pieChart = null, demandChart = null

function statePillClass(state) {
  const t = STATE_TYPES[state]
  if (t === 'success') return 'status-pill--success'
  if (t === 'warning') return 'status-pill--warning'
  if (t === 'danger') return 'status-pill--danger'
  if (t === 'primary') return 'status-pill--primary'
  return 'status-pill--neutral'
}

function escrowPillClass(escrow) {
  if (escrow === 'SETTLED') return 'status-pill--success'
  if (escrow === 'FROZEN') return 'status-pill--info'
  if (escrow === 'REFUNDED') return 'status-pill--warning'
  if (escrow === 'SPLIT') return 'status-pill--indigo'
  return 'status-pill--neutral'
}

function rolePillClass(role) {
  if (role === 'ADMIN') return 'status-pill--primary'
  if (role === 'SERVICE') return 'status-pill--indigo'
  if (role === 'SHIPPER') return 'status-pill--success'
  if (role === 'DRIVER') return 'status-pill--warning'
  return 'status-pill--neutral'
}

function splitKeywords(raw) {
  if (!raw) return []
  return String(raw).split(/[,，、;；]/).map(s => s.trim()).filter(Boolean)
}

const isMimoSelected = computed(() =>
  llmForm.value.provider === 'mimo' ||
  String(llmForm.value.base_url || '').toLowerCase().includes('xiaomimimo.com')
)

function normalizeUrl(url) {
  return String(url || '').trim().replace(/\/+$/, '')
}

function isProviderActive(val) {
  if (val === 'mimo') return isMimoSelected.value
  if (isMimoSelected.value) return false
  return llmForm.value.provider === val
}

function isKpiActive(key, stateVal) {
  if (tab.value !== 'orders') return false
  if (orderFilter.value.state !== stateVal) return false
  if (stateVal === 'COMPLETED') {
    if (key === 'settled') return activeKpiKey.value === 'settled'
    return activeKpiKey.value !== 'settled'
  }
  return true
}

async function jumpToOrders(stateVal, kpiKey) {
  activeKpiKey.value = kpiKey
  orderFilter.value.state = stateVal
  if (tab.value !== 'orders') {
    tab.value = 'orders'
  }
  await loadOrders()
  await nextTick()
  ordersPanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function onOrderStateChange() {
  activeKpiKey.value = ''
  loadOrders()
}

function selectOrderQuickState(stateVal) {
  activeKpiKey.value = ''
  orderFilter.value.state = stateVal
  loadOrders()
}

function selectProviderPreset(val) {
  llmForm.value.provider = val
  onProviderChange(val)
}

function selectMimoModel(modelName) {
  llmForm.value.provider = 'mimo'
  llmForm.value.model = modelName
  llmTestRes.value = null
}

function selectMimoEndpoint(endpointUrl) {
  llmForm.value.provider = 'mimo'
  llmForm.value.base_url = endpointUrl
  llmTestRes.value = null
}

async function loadLlmConfig() {
  try {
    const cfg = await apiFetch('/api/llm-config')
    const baseUrl = cfg.base_url || 'https://api.deepseek.com/v1'
    const inferredProvider = baseUrl.toLowerCase().includes('xiaomimimo.com')
      ? 'mimo'
      : (cfg.provider || 'deepseek')
    llmForm.value = {
      enabled: !!cfg.enabled,
      provider: inferredProvider,
      base_url: baseUrl,
      model: cfg.model || 'deepseek-chat',
      api_key: ''
    }
    llmMeta.value = {
      has_api_key: !!cfg.has_api_key,
      api_key_masked: cfg.api_key_masked || ''
    }
  } catch {}
}

function onProviderChange(val) {
  const preset = LLM_PROVIDERS.find(p => p.value === val)
  if (preset && preset.value !== 'custom') {
    llmForm.value.base_url = preset.base_url
    llmForm.value.model = preset.model
  }
  llmTestRes.value = null
}

async function saveLlm() {
  if (!llmForm.value.base_url || !llmForm.value.model) {
    ElMessage.warning('请完整填写接口地址和模型名称')
    return
  }
  if (llmForm.value.enabled && !llmForm.value.api_key && !llmMeta.value.has_api_key) {
    ElMessage.warning('启用外部大模型前请填写 API 密钥')
    return
  }
  llmSaving.value = true
  try {
    const res = await apiFetch('/api/llm-config', {
      method: 'PUT',
      body: JSON.stringify(llmForm.value)
    })
    ElMessage.success(res.message || '配置已保存并立即生效')
    await loadLlmConfig()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    llmSaving.value = false
  }
}

async function clearLlmKey() {
  llmSaving.value = true
  try {
    await apiFetch('/api/llm-config', {
      method: 'PUT',
      body: JSON.stringify({
        ...llmForm.value,
        enabled: false,
        api_key: '',
        clear_api_key: true
      })
    })
    llmTestRes.value = null
    ElMessage.success('已清空 API 密钥')
    await loadLlmConfig()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    llmSaving.value = false
  }
}

async function testLlm() {
  if (!llmForm.value.base_url || !llmForm.value.model) {
    ElMessage.warning('请先填写接口地址和模型名称')
    return
  }
  if (!llmForm.value.api_key && !llmMeta.value.has_api_key) {
    ElMessage.warning('请先填写 API 密钥')
    return
  }
  llmTesting.value = true
  llmTestRes.value = null
  try {
    llmTestRes.value = await apiFetch('/api/llm-config/test', {
      method: 'POST',
      body: JSON.stringify({
        base_url: llmForm.value.base_url,
        model: llmForm.value.model,
        api_key: llmForm.value.api_key
      })
    })
  } catch (e) {
    llmTestRes.value = { ok: false, message: '测试请求失败：' + (e.message || '网络异常') }
  } finally {
    llmTesting.value = false
  }
}

function formatTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 19)
}

function logStateLabel(s) {
  if (!s || s === 'NONE') return '新创建'
  return STATE_LABELS[s] || s
}

async function loadOrders() {
  try {
    const q = new URLSearchParams()
    if (orderFilter.value.state) q.set('state', orderFilter.value.state)
    if (orderFilter.value.origin) q.set('origin', orderFilter.value.origin)
    if (orderFilter.value.dest) q.set('dest', orderFilter.value.dest)
    if (orderFilter.value.cargoType) q.set('cargoType', orderFilter.value.cargoType)
    if (orderFilter.value.keyword) q.set('keyword', orderFilter.value.keyword)
    const qs = q.toString()
    orders.value = await apiFetch('/api/orders' + (qs ? '?' + qs : ''))
  } catch (e) {
    ElMessage.error(e.message || '加载运单列表失败')
  }
}

function onKeywordInput() {
  if (kwTimer) clearTimeout(kwTimer)
  kwTimer = setTimeout(loadOrders, 300)
}

function resetOrderFilter() {
  activeKpiKey.value = ''
  orderFilter.value = { state: '', origin: '', dest: '', cargoType: '', keyword: '' }
  loadOrders()
}

function openRoute(row) {
  routeMapRef.value?.open(row.origin_city, row.destination_city, row.weight || 3)
}

async function openLogs(row) {
  curOrder.value = row
  try {
    const detail = await apiFetch(`/api/orders/${row.id}`)
    orderLogs.value = detail.logs || []
    logDlg.value = true
  } catch (e) {
    ElMessage.error(e.message || '加载状态日志失败')
  }
}

async function openPendingCallbacks() {
  callbackDlg.value = true
  callbackLoading.value = true
  try {
    const list = await apiFetch('/api/reviews?negativeOnly=true')
    negativeReviews.value = Array.isArray(list) ? list : []
  } catch (e) {
    ElMessage.error(e.message || '加载差评回访明细失败')
  } finally {
    callbackLoading.value = false
  }
}

function hexToRgba(hex, alpha) {
  const clean = hex.replace('#', '')
  const r = parseInt(clean.slice(0, 2), 16)
  const g = parseInt(clean.slice(2, 4), 16)
  const b = parseInt(clean.slice(4, 6), 16)
  return `rgba(${r}, ${g}, ${b}, ${alpha})`
}

function handleResize() {
  pieChart?.resize()
  demandChart?.resize()
}

async function loadAll() {
  overview.value = await apiFetch('/api/stats/overview')
  users.value = await apiFetch('/api/users')
  kbs.value = await apiFetch('/api/kb')
  await loadOrders()
  await loadLlmConfig()
  if (!cityNames.value.length) {
    try {
      const c = await apiFetch('/api/ai/cities')
      cityNames.value = (c.cities || []).map(x => x.name)
    } catch {}
  }
  try { benchmarks.value = await apiFetch('/api/ai/benchmarks') } catch {}
  await nextTick()
  renderCharts()
}

async function renderCharts() {
  if (tab.value !== 'charts') return
  if (pieEl.value) {
    if (pieChart) pieChart.dispose()
    pieChart = echarts.init(pieEl.value)
    const pieData = (overview.value.byState || []).map(x => ({
      name: STATE_LABELS[x.state] || x.state,
      value: x.cnt
    }))
    pieChart.setOption({
      color: CHART_PALETTE,
      tooltip: {
        trigger: 'item',
        backgroundColor: '#0f1b24',
        borderColor: '#233b4c',
        borderWidth: 1,
        padding: [10, 14],
        textStyle: { color: '#f8fafc', fontSize: 13 },
        formatter: '{b}：<b>{c}</b> 单 ({d}%)'
      },
      legend: {
        orient: 'horizontal',
        left: 'center',
        bottom: 4,
        itemWidth: 10,
        itemHeight: 10,
        icon: 'circle',
        itemGap: 14,
        textStyle: { color: '#334155', fontSize: 12.5, fontWeight: 500 }
      },
      series: [{
        type: 'pie',
        center: ['50%', '43%'],
        radius: ['42%', '64%'],
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#ffffff',
          borderWidth: 2
        },
        emphasis: {
          scale: true,
          scaleSize: 5,
          label: { show: true, fontWeight: 700 }
        },
        label: {
          show: true,
          formatter: '{d}%',
          fontSize: 12,
          color: '#334155'
        },
        labelLine: {
          length: 12,
          length2: 10,
          lineStyle: { color: '#cbd5e1' }
        },
        data: pieData
      }]
    })
  }
  if (demandEl.value) {
    const fc = await apiFetch('/api/ai/demand', { method: 'POST', body: JSON.stringify({ days: 7, with_llm_advice: false }) })
    if (demandChart) demandChart.dispose()
    demandChart = echarts.init(demandEl.value)
    const regions = fc.regions || []
    const getDaily = r => r.daily_forecast || r.daily || []
    const rawDates = getDaily(regions[0] || {}).map(d => d.date)
    const xDays = rawDates.length
      ? rawDates.map(d => (d && d.length >= 10 ? d.slice(5) : d))
      : Array.from({ length: 7 }, (_, i) => {
          const dt = new Date(Date.now() + (i + 1) * 86400000)
          return `${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}`
        })
    const series = regions.map((r, idx) => {
      const color = CHART_PALETTE[idx % CHART_PALETTE.length]
      return {
        name: r.region,
        type: 'line',
        smooth: 0.35,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: true,
        lineStyle: { width: 2.5, color },
        itemStyle: { color, borderColor: '#ffffff', borderWidth: 1.5 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: hexToRgba(color, 0.16) },
            { offset: 1, color: hexToRgba(color, 0.01) }
          ])
        },
        data: getDaily(r).map(d => d.predicted_orders ?? d.orders ?? 0)
      }
    })
    demandChart.setOption({
      color: CHART_PALETTE,
      tooltip: {
        trigger: 'axis',
        backgroundColor: '#0f1b24',
        borderColor: '#233b4c',
        borderWidth: 1,
        padding: [10, 14],
        textStyle: { color: '#f8fafc', fontSize: 12.5 },
        axisPointer: {
          type: 'line',
          lineStyle: { color: '#94a3b8', type: 'dashed', width: 1 }
        }
      },
      legend: {
        top: 2,
        left: 0,
        icon: 'roundRect',
        itemWidth: 12,
        itemHeight: 4,
        itemGap: 16,
        textStyle: { color: '#334155', fontSize: 12, fontWeight: 500 }
      },
      grid: { left: 48, right: 20, top: 62, bottom: 26 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xDays,
        axisLine: { lineStyle: { color: '#cbd5e1' } },
        axisTick: { show: false },
        axisLabel: { color: '#475569', fontSize: 12, margin: 10 }
      },
      yAxis: {
        type: 'value',
        name: '预测单量 (单)',
        nameGap: 14,
        nameTextStyle: { color: '#64748b', fontSize: 12, align: 'left' },
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: '#475569', fontSize: 12 },
        splitLine: { lineStyle: { color: '#e2e8f0', type: 'dashed' } }
      },
      series
    })
  }
}

function onTab(name) {
  if (name === 'charts') nextTick(renderCharts)
}

async function closeTimeout() {
  try {
    const res = await apiFetch('/api/orders/close-timeout', { method: 'POST' })
    ElMessage.success(`已关闭超时未接单运单：${res.closedCount} 笔`)
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '清理超时运单失败')
  }
}

async function toggleUser(row) {
  try {
    const next = row.status === 1 ? 0 : 1
    await apiFetch(`/api/users/${row.id}/status`, { method: 'PATCH', body: JSON.stringify({ status: next }) })
    ElMessage.success(next === 0 ? '已冻结该账号' : '已解冻该账号')
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '账号状态更新失败')
  }
}

async function addKb() {
  if (!kbForm.value.title || !kbForm.value.keywords || !kbForm.value.content) {
    ElMessage.warning('请完整填写标题、关键词和正文内容')
    return
  }
  try {
    await apiFetch('/api/kb', { method: 'POST', body: JSON.stringify(kbForm.value) })
    kbForm.value = { title: '', keywords: '', content: '' }
    ElMessage.success('知识条目已新增')
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '新增知识条目失败')
  }
}

async function delKb(row) {
  try {
    await apiFetch(`/api/kb/${row.id}`, { method: 'DELETE' })
    ElMessage.success('已删除')
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '删除知识条目失败')
  }
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (kwTimer) {
    clearTimeout(kwTimer)
    kwTimer = null
  }
  if (pieChart) {
    pieChart.dispose()
    pieChart = null
  }
  if (demandChart) {
    demandChart.dispose()
    demandChart = null
  }
})
</script>

<style scoped>
.admin-workspace {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.admin-kpi-grid {
  grid-template-columns: repeat(6, minmax(0, 1fr));
}

@media (max-width: 1280px) {
  .admin-kpi-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .admin-kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.kpi-val--amber { color: var(--accent-amber); }
.kpi-val--emerald { color: var(--accent-emerald); }
.kpi-val--coral { color: var(--accent-coral); }
.kpi-val--primary { color: var(--accent-primary); }

.kpi-card--clickable {
  width: 100%;
  text-align: left;
  font-family: inherit;
  cursor: pointer;
  background: linear-gradient(180deg, #ffffff 0%, #f7fafc 100%);
  border: 1px solid var(--border-default);
  box-shadow: 0 2px 5px rgba(15, 23, 42, 0.07), inset 0 1px 0 rgba(255, 255, 255, 0.95);
  transition: background var(--transition-tactile),
              border-color var(--transition-tactile),
              box-shadow var(--transition-tactile),
              transform var(--transition-tactile);
}

.kpi-card--clickable:hover:not(.is-active) {
  background: linear-gradient(180deg, #f1f5f9 0%, #e5ecf4 100%);
  border-color: #aebfd1;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.10), inset 0 1px 0 rgba(255, 255, 255, 0.55);
}

.kpi-card--clickable:active,
.kpi-card--clickable.is-active {
  background: linear-gradient(180deg, #d6ebe7 0%, #e5f3f0 100%);
  border-color: var(--accent-primary);
  box-shadow: inset 0 2px 5px rgba(9, 79, 74, 0.22), inset 0 1px 2px rgba(9, 79, 74, 0.14);
  transform: translateY(1px);
}

.kpi-card__meta--split {
  justify-content: space-between;
  width: 100%;
}

.kpi-jump-hint {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--accent-primary);
  white-space: nowrap;
  opacity: 0.78;
  transition: opacity var(--transition-tactile), transform var(--transition-tactile);
}

.kpi-card--clickable:hover .kpi-jump-hint,
.kpi-card--clickable.is-active .kpi-jump-hint {
  opacity: 1;
  transform: translateX(1px);
}

.kpi-card--clickable.is-active .kpi-card__label,
.kpi-card--clickable.is-active .kpi-card__meta {
  color: #11524d;
}

.kpi-card--clickable.is-active .kpi-jump-hint {
  color: #093534;
}

.tab-label-inner {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.tab-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 18px;
  padding: 0 6px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  background: rgba(15, 23, 42, 0.08);
  color: inherit;
}

:deep(.el-tabs__item.is-active) .tab-count {
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
}

/* Charts Layout */
.charts-grid {
  display: grid;
  grid-template-columns: minmax(0, 10fr) minmax(0, 14fr);
  gap: 16px;
}

@media (max-width: 1080px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
}

.chart-panel {
  margin-top: 0 !important;
}

.chart-canvas {
  width: 100%;
  height: 330px;
}

.bench-panel {
  margin-top: 16px;
}

.module-name {
  font-weight: 700;
  color: var(--text-primary);
}

.bench-metric {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.bench-label {
  color: var(--text-secondary);
}

.bench-primary {
  color: var(--accent-primary);
  font-size: 13.5px;
}

.bench-secondary {
  color: var(--accent-emerald);
  font-size: 13.5px;
}

.bench-baseline {
  font-size: 12px;
  color: var(--text-muted);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  padding: 1px 8px;
  border-radius: 999px;
}

/* Quick Filter Pills & Toolbar */
.quick-filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
}

.quick-filter-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-muted);
}

.quick-pill-list {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-left {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

/* Table Cells */
.text-muted {
  color: var(--text-placeholder);
}

.order-no-text {
  color: var(--text-primary);
  font-weight: 600;
  font-size: 13px;
}

.account-text {
  color: var(--text-primary);
  font-weight: 500;
}

.entity-name {
  color: var(--text-primary);
  font-weight: 600;
}

.route-cell {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--text-primary);
}

.route-arrow {
  color: var(--accent-primary);
  flex-shrink: 0;
}

.cargo-name {
  color: var(--text-primary);
  font-weight: 500;
}

.cargo-type-chip {
  display: inline-block;
  margin-left: 6px;
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 11.5px;
  color: var(--text-muted);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.price-text {
  font-weight: 700;
  color: var(--accent-primary);
}

.credit-score {
  font-weight: 700;
  color: var(--text-primary);
}

.action-btn-group {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

/* Knowledge Base Form */
.kb-form-box {
  padding: 14px 16px;
  margin-bottom: 16px;
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-md);
}

.kb-form-grid {
  display: grid;
  grid-template-columns: minmax(160px, 1fr) minmax(160px, 1fr) minmax(240px, 1.8fr) auto;
  gap: 12px;
  align-items: end;
}

@media (max-width: 1024px) {
  .kb-form-grid {
    grid-template-columns: 1fr 1fr;
  }
  .kb-field--wide {
    grid-column: 1 / -1;
  }
}

.kb-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.kb-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-secondary);
}

.req-star {
  color: var(--accent-coral);
}

.kw-chip-list {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.kw-chip {
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  color: var(--accent-primary);
  background: var(--accent-primary-soft);
  border: 1px solid var(--accent-primary-border);
}

/* LLM Configuration */
.llm-wrap {
  display: flex;
  justify-content: center;
  padding: 6px 0 20px;
}

.llm-card {
  width: 100%;
  max-width: 760px;
}

.llm-banner {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px 18px;
  border-radius: var(--radius-md);
  background: var(--accent-primary-soft);
  border: 1px solid var(--accent-primary-border);
}

.llm-banner-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid var(--accent-primary-border);
  color: var(--accent-primary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.llm-banner-body {
  flex: 1;
  min-width: 0;
}

.llm-banner-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.llm-title {
  margin: 0;
  font-size: 15.5px;
  font-weight: 700;
  color: var(--text-primary);
}

.llm-desc {
  margin: 0;
  font-size: 12.5px;
  color: #1d4e4a;
  line-height: 1.55;
}

.llm-form {
  margin-top: 20px;
}

.provider-preset-wrap {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.provider-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.provider-pill-btn {
  padding: 4px 10px;
  font-size: 12px;
}

.mimo-helper-panel {
  width: 100%;
  padding: 12px 14px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.mimo-helper-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.mimo-helper-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  min-width: 54px;
}

.mimo-helper-tip {
  margin: 0;
  font-size: 12px;
  color: var(--text-muted);
  line-height: 1.55;
}

.mimo-helper-tip code {
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--accent-primary-soft);
  color: var(--accent-primary);
  border: 1px solid var(--accent-primary-border);
  font-size: 11.5px;
}

.api-key-row {
  display: flex;
  gap: 8px;
  width: 100%;
}

.llm-action-row {
  display: flex;
  gap: 10px;
  align-items: center;
}

/* Dialog Summary & Logs */
.dlg-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 24px;
  padding: 13px 16px;
  margin-bottom: 18px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
  font-size: 13px;
  color: var(--text-primary);
}

.sum-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sum-k {
  color: var(--text-muted);
  font-size: 12px;
  font-weight: 600;
}

.log-timeline {
  padding-left: 6px;
}

.log-item-card {
  padding: 10px 12px;
  border-radius: var(--radius-md);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.log-transition {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.log-state-chip {
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  background: #ffffff;
  border: 1px solid var(--border-subtle);
}

.log-state-chip--new {
  color: var(--accent-primary);
  background: var(--accent-primary-soft);
  border-color: var(--accent-primary-border);
}

.log-remark {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--text-muted);
  line-height: 1.5;
}
</style>
