<template>
  <div class="cashier">
    <el-row :gutter="14">
      <el-col :span="15">
        <div class="panel">
          <div class="toolbar">
            <el-select v-model="selectedServiceId" filterable placeholder="选择服务项目" style="width: 280px">
              <el-option
                v-for="item in services"
                :key="item.id"
                :label="`${item.name} / ￥${item.price}`"
                :value="item.id"
              />
            </el-select>
            <el-button type="primary" icon="el-icon-plus" @click="addService">加入订单</el-button>
          </div>

          <el-table :data="cart" border height="430">
            <el-table-column prop="name" label="项目" min-width="160" />
            <el-table-column prop="category" label="类别" width="110" />
            <el-table-column label="单价" width="100">
              <template slot-scope="{ row }">￥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" width="140">
              <template slot-scope="{ row }">
                <el-input-number v-model="row.quantity" :min="1" :step="1" size="mini" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="110">
              <template slot-scope="{ row }">￥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template slot-scope="{ $index }">
                <el-button type="text" class="danger" @click="cart.splice($index, 1)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :span="9">
        <div class="panel">
          <el-form label-width="82px">
            <el-form-item label="会员">
              <el-select v-model="form.memberId" filterable clearable placeholder="散客可不选" style="width: 100%">
                <el-option
                  v-for="member in members"
                  :key="member.id"
                  :label="`${member.name} / ${member.phone} / 余额￥${member.balance}`"
                  :value="member.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="房间">
              <el-select v-model="form.roomId" filterable placeholder="选择空闲房间" style="width: 100%">
                <el-option v-for="room in rooms" :key="room.id" :label="`${room.name} / ${room.type}`" :value="room.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="技师">
              <el-select v-model="form.technicianId" filterable placeholder="选择可接单技师" style="width: 100%">
                <el-option
                  v-for="tech in technicians"
                  :key="tech.id"
                  :label="`${tech.name} / ${tech.skill || '通用'}`"
                  :value="tech.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="优惠">
              <el-input-number v-model="form.discountAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="3" />
            </el-form-item>
          </el-form>

          <div class="settle-box">
            <div><span>项目合计</span><b>￥{{ totalAmount.toFixed(2) }}</b></div>
            <div><span>优惠金额</span><b>￥{{ Number(form.discountAmount || 0).toFixed(2) }}</b></div>
            <div class="payable"><span>应收</span><b>￥{{ payableAmount.toFixed(2) }}</b></div>
          </div>

          <el-button type="success" icon="el-icon-s-check" class="settle-btn" @click="createOrder">开单并收款</el-button>
        </div>
      </el-col>
    </el-row>

    <el-dialog title="订单收款" :visible.sync="payDialog" width="460px">
      <el-form label-width="90px">
        <el-form-item label="订单号">{{ createdDetail.order && createdDetail.order.orderNo }}</el-form-item>
        <el-form-item label="应收金额"><span class="money">￥{{ payForm.receivedAmount }}</span></el-form-item>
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
        <el-button @click="payDialog = false">稍后收款</el-button>
        <el-button type="primary" @click="payOrder">确认收款</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { memberApi, orderApi, roomApi, serviceApi, technicianApi } from '../api'

export default {
  name: 'Cashier',
  data() {
    return {
      services: [],
      rooms: [],
      technicians: [],
      members: [],
      selectedServiceId: null,
      cart: [],
      form: {
        memberId: null,
        roomId: null,
        technicianId: null,
        discountAmount: 0,
        remark: ''
      },
      createdDetail: { order: null, items: [] },
      payDialog: false,
      payForm: {
        paymentMethod: 'CASH',
        receivedAmount: 0,
        operatorName: 'cashier'
      }
    }
  },
  computed: {
    totalAmount() {
      return this.cart.reduce((sum, item) => sum + Number(item.price) * Number(item.quantity || 1), 0)
    },
    payableAmount() {
      return Math.max(this.totalAmount - Number(this.form.discountAmount || 0), 0)
    }
  },
  created() {
    this.loadOptions()
  },
  methods: {
    async loadOptions() {
      const result = await Promise.all([
        serviceApi.available(),
        roomApi.available(),
        technicianApi.available(),
        memberApi.page({ current: 1, size: 100 })
      ])
      this.services = result[0]
      this.rooms = result[1]
      this.technicians = result[2]
      this.members = result[3].records || []
    },
    addService() {
      const service = this.services.find(item => item.id === this.selectedServiceId)
      if (!service) return
      const exists = this.cart.find(item => item.id === service.id)
      if (exists) {
        exists.quantity += 1
      } else {
        this.cart.push(Object.assign({}, service, { quantity: 1 }))
      }
      this.selectedServiceId = null
    },
    async createOrder() {
      if (!this.form.roomId || !this.form.technicianId || this.cart.length === 0) {
        this.$message.warning('请选择房间、技师和服务项目')
        return
      }
      const payload = {
        memberId: this.form.memberId,
        roomId: this.form.roomId,
        technicianId: this.form.technicianId,
        discountAmount: this.form.discountAmount,
        remark: this.form.remark,
        items: this.cart.map(item => ({
          serviceItemId: item.id,
          quantity: item.quantity
        }))
      }
      this.createdDetail = await orderApi.create(payload)
      this.payForm.receivedAmount = Number(this.createdDetail.order.payableAmount).toFixed(2)
      this.payDialog = true
    },
    async payOrder() {
      await orderApi.pay(this.createdDetail.order.id, this.payForm)
      this.$message.success('收款完成')
      this.payDialog = false
      this.reset()
      await this.loadOptions()
    },
    reset() {
      this.cart = []
      this.form = {
        memberId: null,
        roomId: null,
        technicianId: null,
        discountAmount: 0,
        remark: ''
      }
    }
  }
}
</script>

<style scoped>
.cashier .danger {
  color: #c45656;
}

.settle-box {
  border-top: 1px solid #ebeef5;
  margin-top: 8px;
  padding-top: 12px;
}

.settle-box > div {
  display: flex;
  justify-content: space-between;
  line-height: 34px;
}

.payable {
  font-size: 20px;
  color: #c45656;
}

.settle-btn {
  width: 100%;
  margin-top: 14px;
}
</style>
