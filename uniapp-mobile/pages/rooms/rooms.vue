<template>
  <view class="page">
    <view class="card room" v-for="item in rows" :key="item.id">
      <view>
        <view class="name">{{ item.name }}</view>
        <view class="line">{{ item.type }} / {{ statusText(item.status) }}</view>
      </view>
      <button v-if="item.status === 'CLEANING'" size="mini" @click="markFree(item)">设为空闲</button>
    </view>
  </view>
</template>

<script>
import { request } from '../../common/request'

export default {
  data() {
    return {
      rows: []
    }
  },
  onShow() {
    this.load()
  },
  methods: {
    async load() {
      const page = await request({ url: '/rooms', data: { current: 1, size: 100 } })
      this.rows = page.records || []
    },
    async markFree(item) {
      await request({ url: `/rooms/${item.id}/free`, method: 'PUT' })
      uni.showToast({ title: '已设为空闲' })
      this.load()
    },
    statusText(status) {
      return { FREE: '空闲', USING: '使用中', CLEANING: '清洁中', DISABLED: '停用' }[status] || status
    }
  }
}
</script>

<style>
.room {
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
  margin-top: 8rpx;
}
</style>
