<template>
  <div class="order-list-container">
    <el-card class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <h2>订单管理</h2>
        </el-col>
        <el-col :span="18" style="text-align: right">
          <el-select v-model="queryParams.status" placeholder="订单状态" clearable style="width: 150px; margin-right: 10px" @change="handleQuery">
            <el-option label="全部" value="" />
            <el-option label="已创建" value="CREATED" />
            <el-option label="已审核" value="AUDITED" />
            <el-option label="已分配" value="ASSIGNED" />
            <el-option label="运输中" value="IN_TRANSIT" />
            <el-option label="已签收" value="DELIVERED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
          <el-button type="success" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新建订单
          </el-button>
          <el-button @click="handleLogout">
            <el-icon><SwitchButton /></el-icon> 退出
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
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="warning" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 'AUDITED'" 
              type="success" 
              size="small" 
              @click="handleAssign(row)">
              分配运力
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

    <el-dialog v-model="assignDialogVisible" title="分配运力" width="500px">
      <el-form :model="assignForm" label-width="100px" ref="assignFormRef">
        <el-form-item label="订单号">
          <el-input v-model="assignForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="承运商" prop="carrierId" required>
          <el-select v-model="assignForm.carrierId" placeholder="选择承运商" style="width: 100%" @change="onCarrierChange">
            <el-option
              v-for="carrier in carrierList"
              :key="carrier.id"
              :label="carrier.name"
              :value="carrier.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="assignForm.vehicleNo" placeholder="请输入车牌号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssign">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '../../stores/app'
import { orderAPI } from '../../api/order'
import { carrierAPI } from '../../api/carrier'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const appStore = useAppStore()

const orderList = ref([])
const carrierList = ref([])
const loading = ref(false)
const total = ref(0)
const assignDialogVisible = ref(false)
const assignFormRef = ref(null)

const queryParams = reactive({
  status: '',
  page: 1,
  size: 10
})

const assignForm = reactive({
  orderId: null,
  orderNo: '',
  carrierId: null,
  carrierName: '',
  vehicleNo: ''
})

const getStatusType = (status) => {
  const typeMap = {
    CREATED: 'info',
    AUDITED: 'warning',
    ASSIGNED: 'primary',
    IN_TRANSIT: 'success',
    DELIVERED: 'success',
    REJECTED: 'danger'
  }
  return typeMap[status] || 'info'
}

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
    console.error('查询订单失败:', error)
    orderList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const loadCarriers = async () => {
  try {
    const res = await carrierAPI.list({ status: 'ACTIVE', page: 0, size: 100 })
    carrierList.value = res.data.content || res.data || []
  } catch (error) {
    console.error('加载承运商列表失败:', error)
  }
}

const handleCreate = () => {
  router.push('/orders/create')
}

const handleView = (row) => {
  router.push(`/orders/${row.id}`)
}

const handleEdit = (row) => {
  router.push(`/orders/create?id=${row.id}`)
}

const handleAssign = (row) => {
  assignForm.orderId = row.id
  assignForm.orderNo = row.orderNo
  assignForm.carrierId = null
  assignForm.carrierName = ''
  assignForm.vehicleNo = ''
  assignDialogVisible.value = true
}

const onCarrierChange = (carrierId) => {
  const carrier = carrierList.value.find(c => c.id === carrierId)
  if (carrier) {
    assignForm.carrierName = carrier.name
  }
}

const confirmAssign = async () => {
  if (!assignForm.carrierId) {
    ElMessage.error('请选择承运商')
    return
  }
  try {
    await orderAPI.assign(assignForm.orderId, {
      carrierId: assignForm.carrierId,
      carrierName: assignForm.carrierName,
      vehicleNo: assignForm.vehicleNo
    })
    ElMessage.success('运力分配成功')
    assignDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('分配运力失败:', error)
    ElMessage.error(error.response?.data?.error || '分配失败')
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定退出登录吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    appStore.logout()
    router.push('/login')
  }).catch(() => {})
}

onMounted(() => {
  handleQuery()
  loadCarriers()
})
</script>

<style scoped>
.order-list-container {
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
