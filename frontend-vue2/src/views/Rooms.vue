<template>
  <div class="panel">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="房间名称" clearable style="width: 220px" @keyup.enter.native="load" />
      <el-select v-model="query.status" clearable placeholder="状态" style="width: 130px">
        <el-option label="空闲" value="FREE" />
        <el-option label="使用中" value="USING" />
        <el-option label="清洁中" value="CLEANING" />
        <el-option label="停用" value="DISABLED" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
      <el-button type="success" icon="el-icon-plus" @click="openForm()">新增房间</el-button>
    </div>

    <el-table :data="rows" border>
      <el-table-column prop="name" label="房间名称" min-width="160" />
      <el-table-column prop="type" label="类型" width="130" />
      <el-table-column label="状态" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="statusType(row.status)" size="mini">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="currentOrderId" label="当前订单ID" width="130" />
      <el-table-column label="操作" width="190" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openForm(row)">编辑</el-button>
          <el-button v-if="row.status === 'CLEANING'" type="text" @click="markFree(row)">设为空闲</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="form.id ? '编辑房间' : '新增房间'" :visible.sync="formVisible" width="460px">
      <el-form label-width="90px">
        <el-form-item label="房间名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="form.type" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="空闲" value="FREE" />
            <el-option label="使用中" value="USING" />
            <el-option label="清洁中" value="CLEANING" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { roomApi } from '../api'

export default {
  name: 'Rooms',
  data() {
    return {
      query: { current: 1, size: 50, keyword: '', status: '' },
      rows: [],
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
      if (!params.status) delete params.status
      const page = await roomApi.page(params)
      this.rows = page.records || []
    },
    openForm(row) {
      this.form = row ? Object.assign({}, row) : { status: 'FREE', type: '足疗房' }
      this.formVisible = true
    },
    async save() {
      if (this.form.id) {
        await roomApi.update(this.form.id, this.form)
      } else {
        await roomApi.create(this.form)
      }
      this.$message.success('保存成功')
      this.formVisible = false
      await this.load()
    },
    async markFree(row) {
      await roomApi.markFree(row.id)
      this.$message.success('房间已设为空闲')
      await this.load()
    },
    statusText(status) {
      return { FREE: '空闲', USING: '使用中', CLEANING: '清洁中', DISABLED: '停用' }[status] || status
    },
    statusType(status) {
      return { FREE: 'success', USING: 'danger', CLEANING: 'warning', DISABLED: 'info' }[status] || ''
    }
  }
}
</script>
