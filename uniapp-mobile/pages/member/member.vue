<template>
  <view class="page">
    <view class="filter">
      <input v-model="keyword" placeholder="姓名/手机号/会员号" />
      <button size="mini" @click="load">查询</button>
    </view>
    <view class="card" v-for="item in rows" :key="item.id">
      <view class="row">
        <text class="name">{{ item.name }}</text>
        <text class="money">￥{{ item.balance }}</text>
      </view>
      <view class="line">{{ item.memberNo }} / {{ item.phone }} / {{ item.levelName }}</view>
      <button size="mini" type="primary" @click="openRecharge(item)">充值</button>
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
      const page = await request({ url: '/members', data: { current: 1, size: 50, keyword: this.keyword } })
      this.rows = page.records || []
    },
    openRecharge(item) {
      uni.showModal({
        title: '会员充值',
        editable: true,
        placeholderText: '输入充值金额',
        success: async res => {
          if (!res.confirm) return
          const amount = Number(res.content)
          if (!amount || amount <= 0) {
            uni.showToast({ title: '金额不正确', icon: 'none' })
            return
          }
          await request({
            url: `/members/${item.id}/recharge`,
            method: 'POST',
            data: { amount, paymentMethod: 'CASH', operatorName: 'mobile' }
          })
          uni.showToast({ title: '充值成功' })
          this.load()
        }
      })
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

.name {
  font-weight: 700;
  font-size: 30rpx;
}

.line {
  color: #5f697a;
  margin: 12rpx 0;
}
</style>
