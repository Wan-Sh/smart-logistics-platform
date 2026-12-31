<template>
  <div class="service-workspace">
    <!-- 顶部客服核心 KPI -->
    <div class="kpi-grid service-kpi-grid">
      <button
        type="button"
        class="kpi-card kpi-card--clickable"
        :class="{ 'is-active': tab === 'handoffs' && handoffFilter === 'UNHANDLED' }"
        @click="jumpToHandoffs"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待处理人工求助</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--primary">{{ pendingHandoffs }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>累计会话 {{ handoffs.length }} 条</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--coral kpi-card--clickable"
        :class="{ 'is-active': tab === 'claims' && claimFilter === 'PENDING' }"
        @click="jumpToClaims"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待仲裁理赔</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--coral">{{ pendingClaims }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>累计理赔单 {{ claims.length }} 笔</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>

      <button
        type="button"
        class="kpi-card kpi-card--amber kpi-card--clickable"
        :class="{ 'is-active': tab === 'reviews' && reviewFilter === 'NEED_CB' }"
        @click="jumpToReviews"
      >
        <div class="kpi-card__top">
          <span class="kpi-card__label">待回访差评</span>
          <span class="kpi-card__icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z" />
            </svg>
          </span>
        </div>
        <div class="kpi-card__value num-mono kpi-val--amber">{{ pendingCallbacks }}</div>
        <div class="kpi-card__meta kpi-card__meta--split">
          <span>累计评价 {{ reviews.length }} 条</span>
          <span class="kpi-jump-hint">查看明细 ›</span>
        </div>
      </button>
    </div>

    <el-tabs v-model="tab" @tab-change="onTabChange">
      <!-- Tab 1: 人工求助（分栏坐席工作台） -->
      <el-tab-pane name="handoffs">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
            </svg>
            人工求助
            <span v-if="pendingHandoffs > 0" class="tab-count num-mono">{{ pendingHandoffs }}</span>
          </span>
        </template>

        <div ref="deskRef" class="support-desk">
          <!-- 左侧会话列表 -->
          <aside class="panel-card desk-sidebar">
            <div class="desk-sidebar-head">
              <div class="desk-head-title-row">
                <h3 class="panel-title">求助会话列表</h3>
                <button type="button" class="tactile-btn tactile-btn--sm" @click="loadHandoffs">
                  <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="23 4 23 10 17 10" />
                    <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10" />
                  </svg>
                  刷新
                </button>
              </div>
              <div class="desk-filter-pills">
                <button
                  v-for="f in HANDOFF_FILTERS"
                  :key="f.value"
                  type="button"
                  class="tactile-pill desk-pill"
                  :class="{ 'is-active': handoffFilter === f.value }"
                  @click="handoffFilter = f.value"
                >
                  {{ f.label }}
                </button>
              </div>
            </div>

            <div class="session-list">
              <div
                v-for="row in filteredHandoffs"
                :key="row.id"
                role="button"
                tabindex="0"
                class="tactile-card session-card"
                :class="{ 'is-active': curHandoff && curHandoff.id === row.id }"
                @click="openChat(row)"
                @keydown.enter.prevent="openChat(row)"
                @keydown.space.prevent="openChat(row)"
              >
                <div class="session-card__top">
                  <div class="session-user">
                    <span class="session-avatar" :class="row.role === 'SHIPPER' ? 'avatar--shipper' : 'avatar--driver'">
                      {{ (row.real_name || row.username || '?').slice(0, 1) }}
                    </span>
                    <div class="session-user-info">
                      <span class="session-name">{{ row.real_name || row.username }}</span>
                      <span class="session-role-tag">{{ ROLE_LABELS[row.role] || row.role }}</span>
                    </div>
                  </div>
                  <span class="status-pill session-status-pill" :class="sessionPillClass(row)">
                    {{ sessionStatusLabel(row) }}
                  </span>
                </div>
                <p class="session-preview">{{ row.last_message || row.question || '暂无消息内容' }}</p>
                <div class="session-card__foot num-mono">
                  <span>#{{ row.id }} · {{ row.msg_count || 1 }} 条消息</span>
                  <span>{{ formatShortTime(row.created_at) }}</span>
                </div>
              </div>

              <el-empty v-if="!filteredHandoffs.length" description="当前筛选下暂无求助会话" :image-size="68" />
            </div>
          </aside>

          <!-- 右侧多轮在线对话面板 -->
          <section class="panel-card desk-chat-panel">
            <template v-if="curHandoff">
              <div class="chat-panel-header">
                <div class="chat-peer-info">
                  <span class="session-avatar session-avatar--lg" :class="curHandoff.role === 'SHIPPER' ? 'avatar--shipper' : 'avatar--driver'">
                    {{ (curHandoff.real_name || curHandoff.username || '?').slice(0, 1) }}
                  </span>
                  <div>
                    <div class="chat-peer-title-row">
                      <strong class="chat-peer-name">{{ curHandoff.real_name || curHandoff.username }}</strong>
                      <span class="status-pill" :class="curHandoff.role === 'SHIPPER' ? 'status-pill--success' : 'status-pill--warning'">
                        {{ ROLE_LABELS[curHandoff.role] || curHandoff.role }}
                      </span>
                      <span class="status-pill" :class="sessionPillClass(curHandoff)">
                        {{ sessionStatusLabel(curHandoff) }}
                      </span>
                    </div>
                    <div class="chat-peer-meta num-mono">
                      <span>会话 #{{ curHandoff.id }}</span>
                      <span>联系电话：{{ curHandoff.phone || '—' }}</span>
                      <span>发起于 {{ formatTime(curHandoff.created_at) }}</span>
                    </div>
                  </div>
                </div>
                <div class="chat-header-actions">
                  <el-button
                    v-if="!curHandoff.handled"
                    size="small"
                    type="danger"
                    plain
                    @click="confirmCloseSession"
                  >
                    结束会话
                  </el-button>
                </div>
              </div>

              <div ref="chatListRef" class="svc-chat-box">
                <div v-for="m in chatMessages" :key="m.id" :class="['svc-msg', msgRoleClass(m.sender_role)]">
                  <div v-if="m.sender_role === 'SYSTEM'" class="svc-sys-pill">{{ m.content }}</div>
                  <div v-else class="svc-bubble-wrap">
                    <div class="svc-sender-meta">
                      <span class="svc-sender-name">{{ m.sender_name || (m.sender_role === 'SERVICE' ? '客服专员' : '求助用户') }}</span>
                      <span class="num-mono">{{ formatShortTime(m.created_at) }}</span>
                    </div>
                    <div class="svc-bubble">{{ m.content }}</div>
                  </div>
                </div>
                <div v-if="!chatMessages.length" class="svc-empty">暂无对话记录</div>
              </div>

              <div v-if="!curHandoff.handled" class="chat-composer">
                <div class="quick-reply-row">
                  <span class="quick-reply-label">常用语</span>
                  <button
                    v-for="(q, idx) in QUICK_REPLIES"
                    :key="idx"
                    type="button"
                    class="tactile-pill quick-reply-chip"
                    @click="chatInput = q"
                  >
                    {{ q }}
                  </button>
                </div>
                <div class="svc-input-bar">
                  <el-input
                    v-model="chatInput"
                    placeholder="请输入回复内容"
                    :disabled="sendingChat"
                    @keyup.enter="sendChatMsg"
                  />
                  <el-button type="primary" :loading="sendingChat" @click="sendChatMsg" style="min-width:86px">发送</el-button>
                </div>
              </div>
              <div v-else class="chat-closed-bar">
                <span class="status-pill status-pill--success">会话已办结</span>
                <span class="closed-hint">本次会话已结束，仅支持查看历史记录。</span>
              </div>
            </template>

            <div v-else class="chat-placeholder">
              <div class="chat-placeholder-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                </svg>
              </div>
              <h4>选择一个人工求助会话</h4>
              <p>点击左侧任一求助工单即可进入多轮实时对话与历史记录查看</p>
            </div>
          </section>
        </div>
      </el-tab-pane>

      <!-- Tab 2: 理赔仲裁 -->
      <el-tab-pane name="claims">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
            </svg>
            理赔仲裁
            <span v-if="pendingClaims > 0" class="tab-count num-mono">{{ pendingClaims }}</span>
          </span>
        </template>

        <section ref="claimsPanelRef" class="panel-card">
          <div class="panel-header">
            <div>
              <h3 class="panel-title">理赔仲裁工单</h3>
              <p class="panel-subtitle">核实异常运输举证材料并执行托管运费划转裁决</p>
            </div>
            <div class="quick-pill-list">
              <button
                v-for="f in CLAIM_FILTERS"
                :key="f.value"
                type="button"
                class="tactile-pill"
                :class="{ 'is-active': claimFilter === f.value }"
                @click="claimFilter = f.value"
              >
                {{ f.label }}
              </button>
            </div>
          </div>

          <el-table
            :data="filteredClaims"
            stripe
            :default-sort="{ prop: 'id', order: 'ascending' }"
            style="width:100%"
          >
            <el-table-column prop="id" label="ID" width="78" sortable>
              <template #default="{ row }"><span class="num-mono text-muted">{{ row.id }}</span></template>
            </el-table-column>
            <el-table-column prop="order_no" label="运单号" min-width="165">
              <template #default="{ row }"><span class="num-mono order-no-text">{{ row.order_no }}</span></template>
            </el-table-column>
            <el-table-column prop="applicant_name" label="申请人" min-width="115">
              <template #default="{ row }"><strong class="entity-name">{{ row.applicant_name }}</strong></template>
            </el-table-column>
            <el-table-column label="理赔类型" min-width="110">
              <template #default="{ row }">
                <span class="type-chip">{{ CLAIM_TYPE_LABELS[row.claim_type] || row.claim_type }}</span>
              </template>
            </el-table-column>
            <el-table-column label="索赔金额" min-width="112">
              <template #default="{ row }"><strong class="num-mono amount-danger">￥{{ row.amount }}</strong></template>
            </el-table-column>
            <el-table-column label="托管总额" min-width="112">
              <template #default="{ row }"><strong class="num-mono amount-primary">￥{{ row.deal_price }}</strong></template>
            </el-table-column>
            <el-table-column prop="evidence" label="举证说明" min-width="220" show-overflow-tooltip />
            <el-table-column label="状态" min-width="112">
              <template #default="{ row }">
                <span class="status-pill" :class="claimPillClass(row.status)">
                  {{ CLAIM_STATUS_LABELS[row.status] || row.status }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status==='PENDING'" size="small" type="danger" @click="openArb(row)">立即仲裁</el-button>
                <button v-else type="button" class="tactile-btn tactile-btn--sm" @click="openClaimDetail(row)">查看详情</button>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>

      <!-- Tab 3: 评价与回访 -->
      <el-tab-pane name="reviews">
        <template #label>
          <span class="tab-label-inner">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
            </svg>
            评价与回访
            <span v-if="pendingCallbacks > 0" class="tab-count num-mono">{{ pendingCallbacks }}</span>
          </span>
        </template>

        <section ref="reviewsPanelRef" class="panel-card">
          <div class="panel-header">
            <div>
              <h3 class="panel-title">服务评价与差评回访</h3>
              <p class="panel-subtitle">追踪运单评价情感倾向并及时登记负向评价电话回访</p>
            </div>
            <div class="quick-pill-list">
              <button
                v-for="f in REVIEW_FILTERS"
                :key="f.value"
                type="button"
                class="tactile-pill"
                :class="{ 'is-active': reviewFilter === f.value }"
                @click="reviewFilter = f.value"
              >
                {{ f.label }}
              </button>
            </div>
          </div>

          <el-table
            :data="filteredReviews"
            stripe
            :default-sort="{ prop: 'id', order: 'ascending' }"
            style="width:100%"
          >
            <el-table-column prop="id" label="ID" width="76" sortable>
              <template #default="{ row }"><span class="num-mono text-muted">{{ row.id }}</span></template>
            </el-table-column>
            <el-table-column prop="order_no" label="运单号" min-width="165">
              <template #default="{ row }"><span class="num-mono order-no-text">{{ row.order_no }}</span></template>
            </el-table-column>
            <el-table-column prop="reviewer_name" label="评价人" min-width="110">
              <template #default="{ row }"><strong class="entity-name">{{ row.reviewer_name }}</strong></template>
            </el-table-column>
            <el-table-column label="星级" min-width="92">
              <template #default="{ row }">
                <span class="star-score num-mono" :class="Number(row.score) <= 2 ? 'star-score--low' : ''">
                  <svg viewBox="0 0 24 24" width="13" height="13" fill="currentColor">
                    <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
                  </svg>
                  {{ row.score }} 星
                </span>
              </template>
            </el-table-column>
            <el-table-column label="情感倾向" min-width="102">
              <template #default="{ row }">
                <span class="status-pill" :class="sentimentPillClass(row.sentiment)">
                  {{ SENTIMENT_LABELS[row.sentiment] || row.sentiment }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="tags" label="评价标签" min-width="165" show-overflow-tooltip />
            <el-table-column prop="content" label="评语" min-width="220" show-overflow-tooltip />
            <el-table-column label="回访状态" min-width="108">
              <template #default="{ row }">
                <span v-if="row.need_callback && !row.callback_handled" class="status-pill status-pill--warning">待回访</span>
                <span v-else-if="row.callback_handled" class="status-pill status-pill--success">已回访</span>
                <span v-else class="text-muted">无需回访</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="124" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.need_callback && !row.callback_handled" size="small" type="warning" @click="openCallback(row)">登记回访</el-button>
                <button v-else-if="row.callback_handled" type="button" class="tactile-btn tactile-btn--sm" @click="openCallbackDetail(row)">查看记录</button>
                <span v-else class="text-muted">—</span>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </el-tab-pane>
    </el-tabs>

    <!-- 仲裁弹窗 -->
    <el-dialog v-model="arbDlg" title="理赔仲裁处理" width="580px" align-center>
      <div v-if="curClaim" class="dlg-summary">
        <div class="sum-item"><span class="sum-k">运单号</span><strong class="num-mono">{{ curClaim.order_no }}</strong></div>
        <div class="sum-item"><span class="sum-k">托管总额</span><strong class="num-mono amount-primary">￥{{ curClaim.deal_price }}</strong></div>
        <div class="sum-item"><span class="sum-k">申请索赔</span><strong class="num-mono amount-danger">￥{{ curClaim.amount }}</strong></div>
      </div>

      <el-form label-position="top" require-asterisk-position="right">
        <el-form-item label="仲裁方案" required>
          <div class="arb-options-grid">
            <button
              v-for="opt in ARB_OPTIONS"
              :key="opt.value"
              type="button"
              class="tactile-card arb-option-card"
              :class="{ 'is-active': arbForm.decision === opt.value }"
              @click="arbForm.decision = opt.value"
            >
              <span class="arb-option-title">{{ opt.title }}</span>
              <span class="arb-option-desc">{{ opt.desc }}</span>
            </button>
          </div>
        </el-form-item>

        <el-form-item v-if="arbForm.decision==='PARTIAL'" label="赔付货主金额" required>
          <div class="partial-payout-row">
            <el-input-number
              v-model="arbForm.payout_amount"
              :min="1"
              :max="Math.max(1, Number(curClaim?.deal_price || 100) - 1)"
              style="width:190px"
            />
            <span v-if="curClaim" class="payout-split-hint num-mono">
              余款 ￥{{ Math.max(0, Number(curClaim.deal_price || 0) - Number(arbForm.payout_amount || 0)) }} 将结算至司机账户
            </span>
          </div>
        </el-form-item>

        <el-form-item label="仲裁意见" required>
          <el-input
            v-model.trim="arbForm.admin_opinion"
            type="textarea"
            :rows="3"
            placeholder="请输入核实情况与仲裁依据"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="arbDlg=false">取消</el-button>
        <el-button type="primary" :loading="arbSubmitting" @click="doArbitrate" style="min-width:148px">确认仲裁并划转资金</el-button>
      </template>
    </el-dialog>

    <!-- 理赔详情弹窗 -->
    <el-dialog v-model="detailDlg" title="理赔仲裁详情" width="580px" align-center>
      <div v-if="curClaim" class="dlg-summary">
        <div class="sum-item"><span class="sum-k">运单号</span><strong class="num-mono">{{ curClaim.order_no }}</strong></div>
        <div class="sum-item"><span class="sum-k">申请人</span><strong>{{ curClaim.applicant_name }}</strong></div>
        <div class="sum-item">
          <span class="sum-k">仲裁状态</span>
          <span class="status-pill" :class="claimPillClass(curClaim.status)">
            {{ CLAIM_STATUS_LABELS[curClaim.status] || curClaim.status }}
          </span>
        </div>
      </div>
      <el-descriptions v-if="curClaim" :column="2" border size="small">
        <el-descriptions-item label="理赔类型">{{ CLAIM_TYPE_LABELS[curClaim.claim_type] || curClaim.claim_type }}</el-descriptions-item>
        <el-descriptions-item label="托管总额"><strong class="num-mono amount-primary">￥{{ curClaim.deal_price }}</strong></el-descriptions-item>
        <el-descriptions-item label="申请索赔"><strong class="num-mono amount-danger">￥{{ curClaim.amount }}</strong></el-descriptions-item>
        <el-descriptions-item label="实际赔付货主"><strong class="num-mono amount-emerald">￥{{ curClaim.payout_amount ?? 0 }}</strong></el-descriptions-item>
        <el-descriptions-item label="举证说明" :span="2">{{ curClaim.evidence || '无' }}</el-descriptions-item>
        <el-descriptions-item label="仲裁意见" :span="2">{{ curClaim.admin_opinion || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailDlg=false">关 闭</el-button>
      </template>
    </el-dialog>

    <!-- 差评回访登记弹窗 -->
    <el-dialog v-model="cbDlg" title="登记差评回访" width="560px" align-center>
      <div v-if="curReview" class="dlg-summary">
        <div class="sum-item"><span class="sum-k">运单号</span><strong class="num-mono">{{ curReview.order_no }}</strong></div>
        <div class="sum-item"><span class="sum-k">评价人</span><strong>{{ curReview.reviewer_name }}</strong></div>
        <div class="sum-item"><span class="sum-k">联系电话</span><strong class="num-mono">{{ curReview.reviewer_phone || '—' }}</strong></div>
        <div class="sum-item"><span class="sum-k">星级</span><strong class="num-mono amount-danger">{{ curReview.score }} 星</strong></div>
      </div>
      <div v-if="curReview" class="review-quote">
        <div class="rq-label">差评原文（标签：{{ curReview.tags || '无' }}）</div>
        <div class="rq-text">{{ curReview.content }}</div>
      </div>
      <el-form label-position="top" require-asterisk-position="right">
        <el-form-item label="回访说明" required>
          <el-input
            v-model.trim="cbNote"
            type="textarea"
            :rows="4"
            placeholder="请输入电话回访结果、安抚措施或处理说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cbDlg=false">取消</el-button>
        <el-button type="primary" :loading="cbSubmitting" @click="submitCallback" style="min-width:120px">确认登记</el-button>
      </template>
    </el-dialog>

    <!-- 回访记录详情弹窗 -->
    <el-dialog v-model="cbDetailDlg" title="差评回访记录" width="560px" align-center>
      <div v-if="curReview" class="dlg-summary">
        <div class="sum-item"><span class="sum-k">运单号</span><strong class="num-mono">{{ curReview.order_no }}</strong></div>
        <div class="sum-item"><span class="sum-k">评价人</span><strong>{{ curReview.reviewer_name }}</strong></div>
        <div class="sum-item"><span class="sum-k">联系电话</span><strong class="num-mono">{{ curReview.reviewer_phone || '—' }}</strong></div>
        <div class="sum-item"><span class="sum-k">状态</span><span class="status-pill status-pill--success">已回访</span></div>
      </div>
      <el-descriptions v-if="curReview" :column="2" border size="small">
        <el-descriptions-item label="评价星级"><strong class="num-mono">{{ curReview.score }} 星</strong></el-descriptions-item>
        <el-descriptions-item label="情感倾向">
          <span class="status-pill" :class="sentimentPillClass(curReview.sentiment)">
            {{ SENTIMENT_LABELS[curReview.sentiment] || curReview.sentiment }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="评价标签" :span="2">{{ curReview.tags || '无' }}</el-descriptions-item>
        <el-descriptions-item label="评价原文" :span="2">{{ curReview.content }}</el-descriptions-item>
        <el-descriptions-item label="回访说明" :span="2">{{ curReview.callback_note || '已完成回访' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="cbDetailDlg=false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiFetch, ROLE_LABELS, CLAIM_TYPE_LABELS, CLAIM_STATUS_LABELS, SENTIMENT_LABELS } from '../api'

const HANDOFF_FILTERS = [
  { label: '全部', value: 'ALL' },
  { label: '未办结', value: 'UNHANDLED' },
  { label: '待处理', value: 'PENDING' },
  { label: '服务中', value: 'ACTIVE' },
  { label: '已办结', value: 'DONE' }
]

const CLAIM_FILTERS = [
  { label: '全部工单', value: 'ALL' },
  { label: '待仲裁', value: 'PENDING' },
  { label: '已结案', value: 'RESOLVED' }
]

const REVIEW_FILTERS = [
  { label: '全部评价', value: 'ALL' },
  { label: '待回访', value: 'NEED_CB' },
  { label: '已回访', value: 'DONE_CB' },
  { label: '负面评价', value: 'NEGATIVE' }
]

const ARB_OPTIONS = [
  { value: 'REFUND_ALL', title: '全额退款给货主', desc: '托管运费全部退回货主钱包' },
  { value: 'PARTIAL', title: '部分赔付 + 余款结司机', desc: '按协商金额分账至双方钱包' },
  { value: 'REJECTED', title: '驳回理赔', desc: '维持原运费全额结算给承运司机' }
]

const QUICK_REPLIES = [
  '您好，已收到您的反馈，正在为您核实运单状态，请稍候。',
  '请问方便提供一下运单号吗？我马上帮您查一下。',
  '问题已为您登记处理，如有进展我们会第一时间通知您。'
]

const tab = ref('handoffs')
const handoffs = ref([])
const claims = ref([])
const reviews = ref([])

const handoffFilter = ref('ALL')
const claimFilter = ref('ALL')
const reviewFilter = ref('ALL')

const deskRef = ref(null)
const claimsPanelRef = ref(null)
const reviewsPanelRef = ref(null)

const curHandoff = ref(null)
const chatMessages = ref([])
const chatInput = ref('')
const sendingChat = ref(false)
const chatListRef = ref(null)

let chatPollTimer = null
let listPollTimer = null

const arbDlg = ref(false), detailDlg = ref(false), curClaim = ref(null), arbSubmitting = ref(false)
const arbForm = ref({ decision: 'PARTIAL', payout_amount: 500, admin_opinion: '' })
const cbDlg = ref(false), cbDetailDlg = ref(false), curReview = ref(null), cbNote = ref(''), cbSubmitting = ref(false)

const pendingHandoffs = computed(() => handoffs.value.filter(x => !x.handled).length)
const pendingClaims = computed(() => claims.value.filter(x => x.status === 'PENDING').length)
const pendingCallbacks = computed(() => reviews.value.filter(x => x.need_callback && !x.callback_handled).length)

const filteredHandoffs = computed(() => {
  if (handoffFilter.value === 'UNHANDLED') {
    return handoffs.value.filter(x => !x.handled)
  }
  if (handoffFilter.value === 'PENDING') {
    return handoffs.value.filter(x => !x.handled && Number(x.service_msg_count || 0) === 0)
  }
  if (handoffFilter.value === 'ACTIVE') {
    return handoffs.value.filter(x => !x.handled && Number(x.service_msg_count || 0) > 0)
  }
  if (handoffFilter.value === 'DONE') {
    return handoffs.value.filter(x => !!x.handled)
  }
  return handoffs.value
})

const filteredClaims = computed(() => {
  if (claimFilter.value === 'PENDING') return claims.value.filter(x => x.status === 'PENDING')
  if (claimFilter.value === 'RESOLVED') return claims.value.filter(x => x.status !== 'PENDING')
  return claims.value
})

const filteredReviews = computed(() => {
  if (reviewFilter.value === 'NEED_CB') return reviews.value.filter(x => x.need_callback && !x.callback_handled)
  if (reviewFilter.value === 'DONE_CB') return reviews.value.filter(x => !!x.callback_handled)
  if (reviewFilter.value === 'NEGATIVE') return reviews.value.filter(x => String(x.sentiment).toLowerCase() === 'negative')
  return reviews.value
})

function formatTime(t) {
  if (!t) return ''
  return String(t).replace('T', ' ').slice(0, 19)
}

function formatShortTime(t) {
  if (!t) return ''
  const s = String(t).replace('T', ' ')
  return s.length >= 16 ? s.slice(5, 16) : s
}

function sessionStatusLabel(row) {
  if (row.handled) return '已办结'
  return Number(row.service_msg_count || 0) > 0 ? '服务中' : '待处理'
}

function sessionPillClass(row) {
  if (row.handled) return 'status-pill--success'
  return Number(row.service_msg_count || 0) > 0 ? 'status-pill--primary' : 'status-pill--warning'
}

function claimPillClass(status) {
  if (status === 'PENDING') return 'status-pill--warning'
  if (status === 'REFUND_ALL') return 'status-pill--danger'
  if (status === 'PARTIAL') return 'status-pill--indigo'
  return 'status-pill--neutral'
}

function sentimentPillClass(sentiment) {
  const s = String(sentiment || '').toLowerCase()
  if (s === 'negative') return 'status-pill--danger'
  if (s === 'positive') return 'status-pill--success'
  return 'status-pill--neutral'
}

function msgRoleClass(role) {
  if (role === 'SERVICE') return 'staff'
  if (role === 'SYSTEM') return 'system'
  return 'user'
}

function scrollChatBottom() {
  nextTick(() => {
    if (chatListRef.value) {
      chatListRef.value.scrollTop = chatListRef.value.scrollHeight
    }
  })
}

async function loadHandoffs() {
  const list = await apiFetch('/api/chat-sessions')
  handoffs.value = list
  if (curHandoff.value) {
    const matched = list.find(x => x.id === curHandoff.value.id)
    if (matched) {
      curHandoff.value = { ...matched }
    }
  } else if (list.length > 0) {
    const firstOpen = list.find(x => !x.handled) || list[0]
    await openChat(firstOpen)
  }
}

async function loadAll() {
  const [hRes, cRes, rRes] = await Promise.allSettled([
    loadHandoffs(),
    apiFetch('/api/claims'),
    apiFetch('/api/reviews')
  ])
  if (cRes.status === 'fulfilled') {
    claims.value = Array.isArray(cRes.value) ? cRes.value : []
  } else {
    ElMessage.error(cRes.reason?.message || '理赔列表加载失败')
  }
  if (rRes.status === 'fulfilled') {
    reviews.value = Array.isArray(rRes.value) ? rRes.value : []
  } else {
    ElMessage.error(rRes.reason?.message || '评价列表加载失败')
  }
  if (hRes.status === 'rejected') {
    ElMessage.error(hRes.reason?.message || '人工求助会话加载失败')
  }
}

async function jumpToHandoffs() {
  tab.value = 'handoffs'
  handoffFilter.value = 'UNHANDLED'
  const firstOpen = handoffs.value.find(x => !x.handled)
  if (firstOpen && (!curHandoff.value || curHandoff.value.handled)) {
    await openChat(firstOpen)
  } else if (curHandoff.value && !curHandoff.value.handled) {
    startChatPoll()
  }
  await nextTick()
  deskRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function jumpToClaims() {
  tab.value = 'claims'
  claimFilter.value = 'PENDING'
  stopChatPoll()
  await nextTick()
  claimsPanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function jumpToReviews() {
  tab.value = 'reviews'
  reviewFilter.value = 'NEED_CB'
  stopChatPoll()
  await nextTick()
  reviewsPanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function fetchChatMessages(scrollIfChanged = true) {
  if (!curHandoff.value) return
  const prevLen = chatMessages.value.length
  const res = await apiFetch(`/api/chat-sessions/${curHandoff.value.id}/messages`)
  chatMessages.value = res.messages || []
  if (res.handled && !curHandoff.value.handled) {
    curHandoff.value.handled = 1
    stopChatPoll()
  }
  if (scrollIfChanged && chatMessages.value.length !== prevLen) {
    scrollChatBottom()
  }
}

function startChatPoll() {
  stopChatPoll()
  chatPollTimer = setInterval(async () => {
    if (tab.value !== 'handoffs' || !curHandoff.value || curHandoff.value.handled) return
    try {
      await fetchChatMessages(true)
    } catch (_) {}
  }, 2500)
}

function stopChatPoll() {
  if (chatPollTimer) {
    clearInterval(chatPollTimer)
    chatPollTimer = null
  }
}

function onTabChange(name) {
  if (name === 'handoffs') {
    if (curHandoff.value && !curHandoff.value.handled) {
      startChatPoll()
    }
  } else {
    stopChatPoll()
  }
}

async function openChat(row) {
  curHandoff.value = { ...row }
  chatInput.value = ''
  chatMessages.value = []
  try {
    await fetchChatMessages(false)
    scrollChatBottom()
  } catch (e) {
    ElMessage.error(e.message || '加载对话消息失败')
  }
  if (!row.handled) {
    startChatPoll()
  } else {
    stopChatPoll()
  }
}

async function sendChatMsg() {
  const text = chatInput.value.trim()
  if (!text || sendingChat.value || !curHandoff.value) return
  sendingChat.value = true
  chatInput.value = ''
  try {
    await apiFetch(`/api/chat-sessions/${curHandoff.value.id}/messages`, {
      method: 'POST',
      body: JSON.stringify({ content: text })
    })
    curHandoff.value.service_msg_count = Number(curHandoff.value.service_msg_count || 0) + 1
    await fetchChatMessages(true)
    await loadHandoffs()
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    sendingChat.value = false
  }
}

async function confirmCloseSession() {
  if (!curHandoff.value) return
  try {
    await ElMessageBox.confirm(
      '确认结束本次人工会话吗？',
      '结束会话确认',
      { confirmButtonText: '确认结束', cancelButtonText: '取消', type: 'warning' }
    )
    await apiFetch(`/api/chat-sessions/${curHandoff.value.id}/close`, {
      method: 'PATCH',
      body: JSON.stringify({ reply_note: '客服已完成在线接待并结束会话' })
    })
    curHandoff.value.handled = 1
    stopChatPoll()
    await fetchChatMessages(true)
    await loadHandoffs()
    ElMessage.success('人工会话已结束')
  } catch (_) {}
}

function openArb(row) {
  curClaim.value = row
  arbForm.value = {
    decision: 'PARTIAL',
    payout_amount: Math.min(Number(row.amount || 200), Math.max(1, Number(row.deal_price || 500) - 1)),
    admin_opinion: ''
  }
  arbDlg.value = true
}

function openClaimDetail(row) {
  curClaim.value = row
  detailDlg.value = true
}

async function doArbitrate() {
  if (!arbForm.value.admin_opinion) {
    ElMessage.warning('请填写仲裁意见')
    return
  }
  if (arbForm.value.decision === 'PARTIAL') {
    const deal = Number(curClaim.value?.deal_price || 0)
    const pay = Number(arbForm.value.payout_amount || 0)
    if (pay <= 0 || (deal > 1 && pay >= deal)) {
      ElMessage.warning('部分赔付金额需大于 0 且小于托管总额')
      return
    }
  }
  arbSubmitting.value = true
  try {
    await apiFetch(`/api/claims/${curClaim.value.id}/arbitrate`, { method: 'PATCH', body: JSON.stringify(arbForm.value) })
    ElMessage.success('仲裁完成，资金已按裁决方案划转')
    arbDlg.value = false
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '仲裁提交失败')
  } finally {
    arbSubmitting.value = false
  }
}

function openCallback(row) {
  curReview.value = row
  cbNote.value = ''
  cbDlg.value = true
}

function openCallbackDetail(row) {
  curReview.value = row
  cbDetailDlg.value = true
}

async function submitCallback() {
  if (!cbNote.value) {
    ElMessage.warning('请填写回访说明')
    return
  }
  cbSubmitting.value = true
  try {
    await apiFetch(`/api/reviews/${curReview.value.id}/callback`, {
      method: 'PATCH',
      body: JSON.stringify({ callback_note: cbNote.value })
    })
    ElMessage.success('差评回访已登记')
    cbDlg.value = false
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '回访登记失败')
  } finally {
    cbSubmitting.value = false
  }
}

onMounted(async () => {
  await loadAll()
  listPollTimer = setInterval(() => {
    if (tab.value === 'handoffs') {
      loadHandoffs().catch(() => {})
    }
  }, 5000)
})

onBeforeUnmount(() => {
  stopChatPoll()
  if (listPollTimer) {
    clearInterval(listPollTimer)
    listPollTimer = null
  }
})
</script>

<style scoped>
.service-workspace {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.service-kpi-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

@media (max-width: 820px) {
  .service-kpi-grid {
    grid-template-columns: 1fr;
  }
}

.kpi-val--primary { color: var(--accent-primary); }
.kpi-val--coral { color: var(--accent-coral); }
.kpi-val--amber { color: var(--accent-amber); }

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
  background: rgba(15, 23, 42, 0.09);
  color: inherit;
}

:deep(.el-tabs__item.is-active) .tab-count {
  background: rgba(255, 255, 255, 0.24);
  color: #ffffff;
}

/* Split-Pane Support Desk */
.support-desk {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr);
  gap: 16px;
  align-items: stretch;
}

@media (max-width: 1080px) {
  .support-desk {
    grid-template-columns: 1fr;
  }
}

.desk-sidebar,
.desk-chat-panel {
  margin-top: 0 !important;
  display: flex;
  flex-direction: column;
  height: 600px;
  padding: 0;
  overflow: hidden;
}

.desk-sidebar-head {
  padding: 16px 16px 12px;
  border-bottom: 1px solid var(--border-subtle);
  background: var(--bg-surface-muted);
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.desk-head-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.desk-filter-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.desk-pill {
  padding: 4px 10px;
  font-size: 12px;
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 9px;
  background: #f6f8fb;
}

.session-card {
  padding: 12px 13px;
  display: flex;
  flex-direction: column;
  gap: 7px;
  outline: none;
}

.session-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.session-user {
  display: flex;
  align-items: center;
  gap: 9px;
  min-width: 0;
}

.session-avatar {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
}

.session-avatar--lg {
  width: 38px;
  height: 38px;
  font-size: 15px;
}

.avatar--shipper {
  background: var(--accent-emerald-soft);
  color: var(--accent-emerald);
  border: 1px solid var(--accent-emerald-border);
}

.avatar--driver {
  background: var(--accent-amber-soft);
  color: var(--accent-amber-hover);
  border: 1px solid var(--accent-amber-border);
}

.session-user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.session-name {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-role-tag {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-muted);
  background: rgba(15, 23, 42, 0.06);
  padding: 1px 6px;
  border-radius: 999px;
  flex-shrink: 0;
}

.session-status-pill {
  padding: 2px 8px;
  font-size: 11.5px;
}

.session-preview {
  margin: 0;
  font-size: 12.5px;
  color: var(--text-secondary);
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.session-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 11.5px;
  color: var(--text-muted);
}

.session-card.is-active .session-name {
  color: #093534;
}

.session-card.is-active .session-preview,
.session-card.is-active .session-card__foot {
  color: #11524d;
}

.session-card.is-active .session-role-tag {
  background: rgba(15, 118, 110, 0.14);
  color: #0a4944;
}

/* Right Chat Panel */
.chat-panel-header {
  padding: 14px 18px;
  border-bottom: 1px solid var(--border-subtle);
  background: var(--bg-surface-muted);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.chat-peer-info {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.chat-peer-title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.chat-peer-name {
  font-size: 15px;
  color: var(--text-primary);
}

.chat-peer-meta {
  margin-top: 3px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 12px;
  color: var(--text-muted);
}

.svc-chat-box {
  flex: 1;
  overflow-y: auto;
  padding: 18px 20px;
  background: #f4f7fa;
  display: flex;
  flex-direction: column;
}

.svc-msg {
  display: flex;
  margin-bottom: 14px;
}

.svc-msg.user { justify-content: flex-start; }
.svc-msg.staff { justify-content: flex-end; }
.svc-msg.system { justify-content: center; }

.svc-sys-pill {
  background: #e4ebf2;
  color: #475569;
  font-size: 12px;
  font-weight: 500;
  padding: 4px 13px;
  border-radius: 999px;
}

.svc-bubble-wrap {
  max-width: 74%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.svc-msg.staff .svc-bubble-wrap {
  align-items: flex-end;
}

.svc-sender-meta {
  display: flex;
  gap: 8px;
  font-size: 11.5px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.svc-sender-name {
  font-weight: 600;
}

.svc-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 13.5px;
  line-height: 1.58;
  white-space: pre-wrap;
  word-break: break-word;
}

.svc-msg.user .svc-bubble {
  background: #ffffff;
  color: var(--text-primary);
  border: 1px solid var(--border-subtle);
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.05);
  border-top-left-radius: 4px;
}

.svc-msg.staff .svc-bubble {
  background: var(--accent-primary);
  color: #ffffff;
  box-shadow: 0 2px 6px rgba(15, 118, 110, 0.22);
  border-top-right-radius: 4px;
}

.svc-empty {
  text-align: center;
  color: var(--text-placeholder);
  font-size: 13px;
  margin: auto;
}

.chat-composer {
  padding: 12px 16px 14px;
  border-top: 1px solid var(--border-subtle);
  background: #ffffff;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-reply-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.quick-reply-label {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
  margin-right: 2px;
}

.quick-reply-chip {
  padding: 4px 10px;
  font-size: 11.5px;
  font-weight: 500;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
}

.svc-input-bar {
  display: flex;
  gap: 10px;
  align-items: center;
}

.chat-closed-bar {
  padding: 13px 18px;
  border-top: 1px solid var(--border-subtle);
  background: var(--bg-surface-muted);
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.closed-hint {
  font-size: 12.5px;
  color: var(--text-muted);
}

.chat-placeholder {
  margin: auto;
  text-align: center;
  padding: 40px 24px;
  color: var(--text-muted);
}

.chat-placeholder-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 14px;
  border-radius: 14px;
  background: var(--accent-primary-soft);
  border: 1px solid var(--accent-primary-border);
  color: var(--accent-primary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.chat-placeholder h4 {
  margin: 0 0 6px;
  font-size: 15px;
  color: var(--text-primary);
}

.chat-placeholder p {
  margin: 0;
  font-size: 13px;
}

/* Tables & Badges */
.quick-pill-list {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.text-muted {
  color: var(--text-placeholder);
  font-size: 12.5px;
}

.order-no-text {
  color: var(--text-primary);
  font-weight: 600;
  font-size: 13px;
}

.entity-name {
  color: var(--text-primary);
  font-weight: 600;
}

.type-chip {
  display: inline-block;
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  background: var(--bg-surface-muted);
  border: 1px solid var(--border-subtle);
}

.amount-danger { color: var(--accent-coral); }
.amount-primary { color: var(--accent-primary); }
.amount-emerald { color: var(--accent-emerald); }

.star-score {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-weight: 700;
  color: var(--accent-amber);
}

.star-score--low {
  color: var(--accent-coral);
}

/* Dialog Summary & Arbitration Controls */
.dlg-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 24px;
  padding: 13px 16px;
  margin-bottom: 16px;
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

.arb-options-grid {
  width: 100%;
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}

.arb-option-card {
  width: 100%;
  padding: 11px 14px;
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.arb-option-title {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--text-primary);
}

.arb-option-desc {
  font-size: 12px;
  color: var(--text-muted);
}

.arb-option-card.is-active .arb-option-title {
  color: var(--accent-primary-active);
}

.arb-option-card.is-active .arb-option-desc {
  color: var(--accent-primary);
}

.partial-payout-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.payout-split-hint {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--accent-primary);
  background: var(--accent-primary-soft);
  border: 1px solid var(--accent-primary-border);
  padding: 4px 10px;
  border-radius: 6px;
}

.review-quote {
  background: var(--accent-amber-soft);
  border: 1px solid var(--accent-amber-border);
  border-radius: var(--radius-md);
  padding: 12px 14px;
  margin-bottom: 16px;
}

.rq-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--accent-amber-hover);
  margin-bottom: 4px;
}

.rq-text {
  font-size: 13.5px;
  color: var(--text-primary);
  line-height: 1.6;
}
</style>
