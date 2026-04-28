<template>
  <div>
    <el-row :gutter="14">
      <el-col :span="6" v-for="item in cards" :key="item.label">
        <div class="metric panel">
          <div class="metric-label">{{ item.label }}</div>
          <div class="metric-value">{{ item.value }}</div>
        </div>
      </el-col>
    </el-row>
    <div class="panel status-panel">
      <div class="section-title">门店状态</div>
      <el-row :gutter="14">
        <el-col :span="8">
          <div class="status-box"><span>空闲房间</span><b>{{ summary.freeRoomCount || 0 }}</b></div>
        </el-col>
        <el-col :span="8">
          <div class="status-box"><span>使用中房间</span><b>{{ summary.busyRoomCount || 0 }}</b></div>
        </el-col>
        <el-col :span="8">
          <div class="status-box"><span>可接单技师</span><b>{{ summary.availableTechnicianCount || 0 }}</b></div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { dashboardApi } from '../api'

export default {
  name: 'Dashboard',
  data() {
    return {
      summary: {}
    }
  },
  computed: {
    cards() {
      return [
        { label: '今日收款', value: '￥' + Number(this.summary.todayRevenue || 0).toFixed(2) },
        { label: '今日订单', value: this.summary.todayOrderCount || 0 },
        { label: '待收款订单', value: this.summary.unpaidOrderCount || 0 },
        { label: '有效会员', value: this.summary.memberCount || 0 }
      ]
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.summary = await dashboardApi.summary()
    }
  }
}
</script>

<style scoped>
.metric {
  min-height: 92px;
}

.metric-label {
  color: #788294;
  font-size: 13px;
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  margin-top: 14px;
}

.status-panel {
  margin-top: 14px;
}

.section-title {
  font-weight: 700;
  margin-bottom: 16px;
}

.status-box {
  border: 1px solid #e6e8ee;
  border-radius: 8px;
  padding: 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.status-box span {
  color: #788294;
}

.status-box b {
  font-size: 26px;
}
</style>
