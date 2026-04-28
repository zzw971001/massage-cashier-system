<template>
  <view class="page">
    <view class="hero">
      <view>
        <view class="hero-title">今日营业</view>
        <view class="hero-sub">收银、会员、房间状态</view>
      </view>
      <button size="mini" @click="load">刷新</button>
    </view>

    <view class="grid">
      <view class="card metric">
        <text class="muted">今日收款</text>
        <text class="value money">￥{{ Number(summary.todayRevenue || 0).toFixed(2) }}</text>
      </view>
      <view class="card metric">
        <text class="muted">待收款</text>
        <text class="value">{{ summary.unpaidOrderCount || 0 }}</text>
      </view>
      <view class="card metric">
        <text class="muted">空闲房间</text>
        <text class="value">{{ summary.freeRoomCount || 0 }}</text>
      </view>
      <view class="card metric">
        <text class="muted">可接单技师</text>
        <text class="value">{{ summary.availableTechnicianCount || 0 }}</text>
      </view>
    </view>

    <view class="card menu" @click="go('/pages/orders/orders')">订单流水</view>
    <view class="card menu" @click="go('/pages/member/member')">会员查询与充值</view>
    <view class="card menu" @click="go('/pages/rooms/rooms')">房间状态</view>
  </view>
</template>

<script>
import { request } from '../../common/request'

export default {
  data() {
    return {
      summary: {}
    }
  },
  onShow() {
    this.load()
  },
  methods: {
    async load() {
      this.summary = await request({ url: '/dashboard/summary' })
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style>
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.hero-title {
  font-size: 38rpx;
  font-weight: 700;
}

.hero-sub {
  font-size: 24rpx;
  color: #7b8495;
  margin-top: 6rpx;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.value {
  font-size: 36rpx;
  font-weight: 700;
}

.menu {
  font-size: 30rpx;
  font-weight: 700;
}
</style>
