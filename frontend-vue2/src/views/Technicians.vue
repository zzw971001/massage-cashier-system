<template>
  <div class="panel">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名/手机号" clearable style="width: 220px" @keyup.enter.native="load" />
      <el-select v-model="query.status" clearable placeholder="状态" style="width: 130px">
        <el-option label="可接单" value="ON_DUTY" />
        <el-option label="服务中" value="BUSY" />
        <el-option label="离岗" value="OFF_DUTY" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="load">查询</el-button>
      <el-button type="success" icon="el-icon-plus" @click="openForm()">新增技师</el-button>
    </div>

    <el-table :data="rows" border>
      <el-table-column prop="name" label="姓名" width="130" />
      <el-table-column prop="phone" label="手机号" width="150" />
      <el-table-column prop="skill" label="擅长项目" min-width="200" />
      <el-table-column label="状态" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="statusType(row.status)" size="mini">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openForm(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="form.id ? '编辑技师' : '新增技师'" :visible.sync="formVisible" width="460px">
      <el-form label-width="90px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="擅长项目"><el-input v-model="form.skill" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="可接单" value="ON_DUTY" />
            <el-option label="服务中" value="BUSY" />
            <el-option label="离岗" value="OFF_DUTY" />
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
import { technicianApi } from '../api'

export default {
  name: 'Technicians',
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
      const page = await technicianApi.page(params)
      this.rows = page.records || []
    },
    openForm(row) {
      this.form = row ? Object.assign({}, row) : { status: 'ON_DUTY' }
      this.formVisible = true
    },
    async save() {
      if (this.form.id) {
        await technicianApi.update(this.form.id, this.form)
      } else {
        await technicianApi.create(this.form)
      }
      this.$message.success('保存成功')
      this.formVisible = false
      await this.load()
    },
    statusText(status) {
      return { ON_DUTY: '可接单', BUSY: '服务中', OFF_DUTY: '离岗' }[status] || status
    },
    statusType(status) {
      return { ON_DUTY: 'success', BUSY: 'danger', OFF_DUTY: 'info' }[status] || ''
    }
  }
}
</script>
