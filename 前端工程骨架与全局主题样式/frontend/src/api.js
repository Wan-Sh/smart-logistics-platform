export async function apiFetch(url, options = {}) {
  const token = localStorage.getItem('token') || ''
  const headers = { ...(options.headers || {}) }
  if (token) headers['Authorization'] = 'Bearer ' + token
  if (options.body && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json'
  }
  const resp = await fetch(url, { ...options, headers })
  const text = await resp.text()
  let data = {}
  try {
    data = text ? JSON.parse(text) : {}
  } catch {
    data = { success: false, message: text || '响应解析失败' }
  }
  if (!resp.ok) {
    if (resp.status === 401 && !url.startsWith('/api/auth')) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
    const err = new Error(data.message || `请求失败 (${resp.status})`)
    err.status = resp.status
    err.data = data
    throw err
  }
  return data
}

export const STATE_LABELS = {
  WAITING: '待承运',
  SELECTED: '待发车',
  IN_TRANSIT: '运输中',
  ARRIVED: '已到达',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  TIMEOUT: '已超时',
  CLAIMING: '理赔中',
  CLOSED: '已关闭'
}

export const STATE_TYPES = {
  WAITING: 'warning',
  SELECTED: 'primary',
  IN_TRANSIT: 'primary',
  ARRIVED: 'success',
  COMPLETED: 'success',
  CANCELLED: 'info',
  TIMEOUT: 'info',
  CLAIMING: 'danger',
  CLOSED: 'info'
}

export const ROLE_LABELS = {
  ADMIN: '管理员',
  SERVICE: '客服',
  SHIPPER: '货主',
  DRIVER: '司机'
}

export const WALLET_ACTION_LABELS = {
  RECHARGE: '账户充值',
  ESCROW_FREEZE: '运费托管冻结',
  ESCROW_SETTLE: '运单结算入账',
  ESCROW_REFUND: '取消退还运费',
  BREACH_REFUND: '爽约退还运费',
  CLAIM_PAYOUT: '理赔赔付入账',
  CLAIM_REFUND: '理赔全额退款'
}

export const CLAIM_TYPE_LABELS = {
  DAMAGE: '货物破损',
  DELAY: '运输延误',
  LOSS: '货物丢失'
}

export const CLAIM_STATUS_LABELS = {
  PENDING: '待仲裁',
  REFUND_ALL: '全额退款',
  PARTIAL: '部分赔付',
  REJECTED: '已驳回'
}

export const ESCROW_LABELS = {
  NONE: '未托管',
  UNPAID: '未托管',
  FROZEN: '已托管',
  SETTLED: '已结算',
  REFUNDED: '已退款',
  SPLIT: '已分账'
}

export const SENTIMENT_LABELS = {
  POSITIVE: '正面',
  NEUTRAL: '中性',
  NEGATIVE: '负面',
  positive: '正面',
  neutral: '中性',
  negative: '负面'
}
