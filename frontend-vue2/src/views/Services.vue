<template>
  <div class="panel">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="项目名/类别" clearable style="width: 240px" @keyup.enter.native="load" />
      <el-select v-model="query.status" clearable placeholder="状态" style="width: 120px">
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
      <el-button type="success" icon="el-icon-plus" @click="openForm()">新增项目</el-button>
    </div>

    <el-table :data="rows" border>
      <el-table-column prop="name" label="项目名称" min-width="160" />
      <el-table-column prop="category" label="类别" width="120" />
      <el-table-column label="价格" width="100">
        <template slot-scope="{ row }"><span class="money">￥{{ row.price }}</span></template>
      </el-table-column>
      <el-table-column prop="durationMinutes" label="时长(分钟)" width="110" />
      <el-table-column label="状态" width="90">
        <template slot-scope="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="mini">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="180" />
      <el-table-column label="操作" width="130" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openForm(row)">编辑</el-button>
          <el-button type="text" class="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog :title="form.id ? '编辑项目' : '新增项目'" :visible.sync="formVisible" width="520px">
      <el-form label-width="100px">
        <el-form-item label="项目名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类别"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时长">
          <el-input-number v-model="form.durationMinutes" :min="1" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { serviceApi } from '../api'

export default {
  name: 'Services',
  data() {
    return {
      query: { current: 1, size: 20, keyword: '', status: '' },
      rows: [],
      total: 0,
      formVisible: false,
      form: {}
    }
  },
  created() {
    this.load()
  },
  methods: {
    async load() {
      const params = Object.assign({}, this.query)
      if (params.status === '') delete params.status
      const page = await serviceApi.page(params)
      this.rows = page.records || []
      this.total = page.total || 0
    },
    openForm(row) {
      this.form = row ? Object.assign({}, row) : { price: 0, durationMinutes: 60, status: 1 }
      this.formVisible = true
    },
    async save() {
      if (this.form.id) {
        await serviceApi.update(this.form.id, this.form)
      } else {
        await serviceApi.create(this.form)
      }
      this.$message.success('保存成功')
      this.formVisible = false
      await this.load()
    },
    remove(row) {
      this.$confirm('确认删除该项目？', '提示', { type: 'warning' }).then(async () => {
        await serviceApi.remove(row.id)
        this.$message.success('删除成功')
        await this.load()
      })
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
</style>
