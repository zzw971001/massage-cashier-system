<template>
  <div class="panel">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="会员号/姓名/手机号" clearable style="width: 260px" @keyup.enter.native="load" />
      <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
      <el-button type="success" icon="el-icon-plus" @click="openForm()">新增会员</el-button>
    </div>

    <el-table :data="rows" border>
      <el-table-column prop="memberNo" label="会员号" width="150" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="150" />
      <el-table-column prop="levelName" label="等级" width="110" />
      <el-table-column label="余额" width="120">
        <template slot-scope="{ row }"><span class="money">￥{{ row.balance }}</span></template>
      </el-table-column>
      <el-table-column prop="totalRecharge" label="累计充值" width="120" />
      <el-table-column prop="totalConsume" label="累计消费" width="120" />
      <el-table-column prop="remark" label="备注" min-width="160" />
      <el-table-column label="操作" width="170" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openForm(row)">编辑</el-button>
          <el-button type="text" @click="openRecharge(row)">充值</el-button>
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

    <el-dialog :title="form.id ? '编辑会员' : '新增会员'" :visible.sync="formVisible" width="520px">
      <el-form label-width="90px">
        <el-form-item label="会员号"><el-input v-model="form.memberNo" placeholder="不填自动生成" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="等级"><el-input v-model="form.levelName" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog title="会员充值" :visible.sync="rechargeVisible" width="420px">
      <el-form label-width="90px">
        <el-form-item label="会员">{{ currentMember.name }} / 余额￥{{ currentMember.balance }}</el-form-item>
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeForm.amount" :min="1" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="收款方式">
          <el-select v-model="rechargeForm.paymentMethod" style="width: 100%">
            <el-option label="现金" value="CASH" />
            <el-option label="微信" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="银行卡" value="CARD" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="rechargeVisible = false">取消</el-button>
        <el-button type="primary" @click="recharge">确认充值</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { memberApi } from '../api'

export default {
  name: 'Members',
  data() {
    return {
      query: { current: 1, size: 20, keyword: '' },
      rows: [],
      total: 0,
      formVisible: false,
      form: {},
      rechargeVisible: false,
      currentMember: {},
      rechargeForm: { amount: 100, paymentMethod: 'CASH', operatorName: 'cashier' }
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const page = await memberApi.page(this.query)
      this.rows = page.records || []
      this.total = page.total || 0
    },
    openForm(row) {
      this.form = row ? Object.assign({}, row) : { levelName: '普通会员', status: 1 }
      this.formVisible = true
    },
    async save() {
      if (this.form.id) {
        await memberApi.update(this.form.id, this.form)
      } else {
        await memberApi.create(this.form)
      }
      this.$message.success('保存成功')
      this.formVisible = false
      await this.load()
    },
    openRecharge(row) {
      this.currentMember = row
      this.rechargeForm = { amount: 100, paymentMethod: 'CASH', operatorName: 'cashier' }
      this.rechargeVisible = true
    },
    async recharge() {
      await memberApi.recharge(this.currentMember.id, this.rechargeForm)
      this.$message.success('充值成功')
      this.rechargeVisible = false
      await this.load()
    }
  }
}
</script>

<style scoped>
.pager {
  margin-top: 14px;
  text-align: right;
}
</style>
