<template>
  <div class="audit-list-container">
    <el-card class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <h2>订单审核</h2>
        </el-col>
        <el-col :span="18" style="text-align: right">
          <el-button type="primary" @click="handleQuery">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <el-table :data="orderList" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="shipperName" label="发货人" width="100" />
        <el-table-column prop="shipperPhone" label="发货电话" width="120" />
        <el-table-column prop="consigneeName" label="收货人" width="100" />
        <el-table-column prop="consigneePhone" label="收货电话" width="120" />
        <el-table-column prop="goodsDesc" label="货物描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="weight" label="重量(kg)" width="100">
          <template #default="{ row }">
            {{ row.weight || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleAudit(row, 'PASS')">
              审核通过
            </el-button>
            <el-button type="danger" size="small" @click="handleAudit(row, 'REJECT')">
              审核驳回
            </el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { orderAPI } from '../../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orderList = ref([])
const loading = ref(false)
const total = ref(0)

const queryParams = reactive({
  status: 'CREATED',
  page: 1,
  size: 10
})

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await orderAPI.list(queryParams)
    orderList.value = res.data.content || res.data || []
    total.value = res.data.totalElements || orderList.value.length
  } catch (error) {
    console.error('查询待审核订单失败:', error)
    ElMessage.error('查询失败')
    orderList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleAudit = (row, action) => {
  if (action === 'PASS') {
    ElMessageBox.confirm(`确定通过订单 "${row.orderNo}" 吗?`, '审核确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }).then(async () => {
      await doAudit(row.id, { action: 'PASS' })
    }).catch(() => {})
  } else {
    ElMessageBox.prompt('请输入驳回原因', '审核驳回', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '驳回原因不能为空'
    }).then(async ({ value }) => {
      await doAudit(row.id, { action: 'REJECT', reason: value })
    }).catch(() => {})
  }
}

const doAudit = async (id, data) => {
  try {
    await orderAPI.audit(id, data)
    ElMessage.success(data.action === 'PASS' ? '审核通过' : '审核驳回')
    handleQuery()
  } catch (error) {
    console.error('审核操作失败:', error)
    ElMessage.error(error.response?.data?.error || '审核失败')
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.audit-list-container {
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
