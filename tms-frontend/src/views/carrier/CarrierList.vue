<template>
  <div class="carrier-list-container">
    <el-card class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <h2>承运商管理</h2>
        </el-col>
        <el-col :span="18" style="text-align: right">
          <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="width: 150px; margin-right: 10px" @change="handleQuery">
            <el-option label="全部" value="" />
            <el-option label="正常" value="ACTIVE" />
            <el-option label="停用" value="INACTIVE" />
          </el-select>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
          <el-button type="success" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增承运商
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <el-table :data="carrierList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="承运商名称" min-width="150" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="120" />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="licenseNo" label="资质证照号" width="130" />
        <el-table-column prop="statusText" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="承运商名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入承运商名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="资质证照号" prop="licenseNo">
          <el-input v-model="form.licenseNo" placeholder="请输入资质证照号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="停用" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { carrierAPI } from '../../api/carrier'
import { ElMessage, ElMessageBox } from 'element-plus'

const carrierList = ref([])
const loading = ref(false)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增承运商')
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  status: '',
  page: 1,
  size: 10
})

const form = reactive({
  id: null,
  name: '',
  contactName: '',
  contactPhone: '',
  address: '',
  licenseNo: '',
  status: 'ACTIVE'
})

const rules = {
  name: [{ required: true, message: '请输入承运商名称', trigger: 'blur' }]
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await carrierAPI.list(queryParams)
    carrierList.value = res.data.content || res.data || []
    total.value = res.data.totalElements || carrierList.value.length
  } catch (error) {
    console.error('查询承运商失败:', error)
    ElMessage.error('查询承运商失败')
    carrierList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  dialogTitle.value = '新增承运商'
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑承运商'
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.contactName = row.contactName
  form.contactPhone = row.contactPhone
  form.address = row.address
  form.licenseNo = row.licenseNo
  form.status = row.status
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除承运商 "${row.name}" 吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await carrierAPI.delete(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除承运商失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const submitForm = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await carrierAPI.update(form.id, form)
          ElMessage.success('更新成功')
        } else {
          await carrierAPI.create(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error('保存承运商失败:', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.contactName = ''
  form.contactPhone = ''
  form.address = ''
  form.licenseNo = ''
  form.status = 'ACTIVE'
  formRef.value?.resetFields()
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.carrier-list-container {
  padding: 20px;
}

.toolbar-card {
  margin-bottom: 20px;
}

.toolbar-card h2 {
  margin: 0;
}

.table-card {
  min-height: calc(100vh - 200px);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
