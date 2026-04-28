<template>
  <div class="panel">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="订单号/会员/房间/技师" clearable style="width: 260px" @keyup.enter.native="load" />
      <el-select v-model="query.status" clearable placeholder="订单状态" style="width: 140px">
        <el-option label="待收款" value="UNPAID" />
        <el-option label="已支付" value="PAID" />
        <el-option label="已取消" value="CANCELED" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
    </div>

    <el-table :data="rows" border>
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="memberName" label="会员" width="120">
        <template slot-scope="{ row }">{{ row.memberName || '散客' }}</template>
      </el-table-column>
      <el-table-column prop="roomName" label="房间" width="110" />
      <el-table-column prop="technicianName" label="技师" width="110" />
      <el-table-column label="金额" width="110">
        <template slot-scope="{ row }"><span class="money">￥{{ row.payableAmount }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="statusType(row.status)" size="mini">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="开单时间" width="170" />
      <el-table-column label="操作" width="230" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openDetail(row)">明细</el-button>
          <el-button v-if="row.status === 'UNPAID'" type="text" @click="openPay(row)">收款</el-button>
          <el-button v-if="row.status === 'UNPAID'" type="text" class="danger" @click="cancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      background
      layout="total, prev, pager, next"
      :total="total"
      :current-page.sync="query.current"
      :page-size="query.size"
      @current-change="load"
      class="pager"
    />

    <el-drawer title="订单明细" :visible.sync="detailVisible" size="520px">
      <div class="drawer-body" v-if="detail.order">
        <div class="detail-row"><span>订单号</span><b>{{ detail.order.orderNo }}</b></div>
        <div class="detail-row"><span>会员</span><b>{{ detail.order.memberName || '散客' }}</b></div>
        <div class="detail-row"><span>房间</span><b>{{ detail.order.roomName }}</b></div>
        <div class="detail-row"><span>技师</span><b>{{ detail.order.technicianName }}</b></div>
        <el-table :data="detail.items" border size="mini" class="item-table">
          <el-table-column prop="serviceName" label="项目" />
          <el-table-column prop="quantity" label="数量" width="70" />
          <el-table-column prop="lineAmount" label="小计" width="90" />
        </el-table>
        <div class="total-line">应收：￥{{ detail.order.payableAmount }}</div>
      </div>
    </el-drawer>

    <el-dialog title="订单收款" :visible.sync="payVisible" width="430px">
      <el-form label-width="90px">
        <el-form-item label="订单号">{{ currentOrder.orderNo }}</el-form-item>
        <el-form-item label="应收金额"><span class="money">￥{{ currentOrder.payableAmount }}</span></el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="payForm.paymentMethod" style="width: 100%">
            <el-option label="现金" value="CASH" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="银行卡" value="CARD" />
            <el-option label="会员余额" value="MEMBER_BALANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="收银员">
          <el-input v-model="payForm.operatorName" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" @click="pay">确认收款</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { orderApi } from '../api'

export default {
  name: 'Orders',
  data() {
    return {
      query: { current: 1, size: 20, keyword: '', status: '' },
      rows: [],
      total: 0,
      detailVisible: false,
      detail: { order: null, items: [] },
      payVisible: false,
      currentOrder: {},
      payForm: { paymentMethod: 'CASH', operatorName: 'cashier' }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const page = await orderApi.page(this.query)
      this.rows = page.records || []
      this.total = page.total || 0
    },
    async openDetail(row) {
      this.detail = await orderApi.detail(row.id)
      this.detailVisible = true
    },
    openPay(row) {
      this.currentOrder = row
      this.payForm = { paymentMethod: 'CASH', operatorName: 'cashier', receivedAmount: row.payableAmount }
      this.payVisible = true
    },
    async pay() {
      await orderApi.pay(this.currentOrder.id, this.payForm)
      this.$message.success('收款完成')
      this.payVisible = false
      await this.load()
    },
    cancel(row) {
      this.$confirm('确认取消该订单？', '提示', { type: 'warning' }).then(async () => {
        await orderApi.cancel(row.id)
        this.$message.success('订单已取消')
        await this.load()
      })
    },
    statusText(status) {
      return { UNPAID: '待收款', PAID: '已支付', CANCELED: '已取消' }[status] || status
    },
    statusType(status) {
      return { UNPAID: 'warning', PAID: 'success', CANCELED: 'info' }[status] || ''
    }
  }
}
</script>

<style scoped>
.danger {
  color: #c45656;
}

.pager {
  margin-top: 14px;
  text-align: right;
}

.drawer-body {
  padding: 0 20px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  line-height: 32px;
  border-bottom: 1px solid #ebeef5;
}

.item-table {
  margin-top: 14px;
}

.total-line {
  text-align: right;
  font-size: 18px;
  font-weight: 700;
  margin-top: 16px;
}
</style>
