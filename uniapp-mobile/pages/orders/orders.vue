<template>
  <view class="page">
    <view class="filter">
      <input v-model="keyword" placeholder="订单号/会员/房间" />
      <button size="mini" @click="load">查询</button>
    </view>
    <view class="card order" v-for="item in rows" :key="item.id">
      <view class="row">
        <text class="order-no">{{ item.orderNo }}</text>
        <text :class="['tag', item.status]">{{ statusText(item.status) }}</text>
      </view>
      <view class="line">会员：{{ item.memberName || '散客' }}</view>
      <view class="line">房间：{{ item.roomName }} / 技师：{{ item.technicianName }}</view>
      <view class="row">
        <text class="money">￥{{ item.payableAmount }}</text>
        <view v-if="item.status === 'UNPAID'">
          <button size="mini" type="primary" @click="pay(item)">收款</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { request } from '../../common/request'

export default {
  data() {
    return {
      keyword: '',
      rows: []
    }
  },
  onShow() {
    this.load()
  },
  methods: {
    async load() {
      const page = await request({ url: '/orders', data: { current: 1, size: 50, keyword: this.keyword } })
      this.rows = page.records || []
    },
    pay(item) {
      uni.showActionSheet({
        itemList: ['现金', '微信', '支付宝', '银行卡', '会员余额'],
        success: async res => {
          const methods = ['CASH', 'WECHAT', 'ALIPAY', 'CARD', 'MEMBER_BALANCE']
          await request({
            url: `/orders/${item.id}/pay`,
            method: 'POST',
            data: { paymentMethod: methods[res.tapIndex], receivedAmount: item.payableAmount, operatorName: 'mobile' }
          })
          uni.showToast({ title: '收款完成' })
          this.load()
        }
      })
    },
    statusText(status) {
      return { UNPAID: '待收款', PAID: '已支付', CANCELED: '已取消' }[status] || status
    }
  }
}
</script>

<style>
.filter {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.filter input {
  flex: 1;
  background: #fff;
  border: 1rpx solid #e6e8ee;
  border-radius: 8rpx;
  padding: 0 20rpx;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-no {
  font-weight: 700;
}

.line {
  color: #5f697a;
  margin-top: 12rpx;
}

.tag {
  font-size: 22rpx;
  padding: 6rpx 12rpx;
  border-radius: 8rpx;
  background: #e9edf3;
}

.UNPAID {
  background: #fdf3df;
  color: #b7791f;
}

.PAID {
  background: #e1f3eb;
  color: #28805f;
}
</style>
