<template>
  <div class="settlement-list-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>结算对账</span>
          <el-button type="primary" @click="loadSummary">刷新</el-button>
        </div>
      </template>
      
      <!-- 汇总统计 -->
      <el-row :gutter="20" class="summary-row">
        <el-col :span="8">
          <el-statistic title="总订单数" :value="summary.totalOrders || 0">
            <template #prefix>
              <el-icon><Box /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="总运费" :value="summary.totalFreight || 0" :precision="2" prefix="¥">
            <template #prefix>
              <el-icon><Money /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="8">
          <el-statistic title="平均运费" :value="summary.avgFreight || 0" :precision="2" prefix="¥">
            <template #prefix>
              <el-icon><TrendCharts /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
      
      <el-divider content-position="left">承运商维度结算</el-divider>
      
      <!-- 承运商结算列表 -->
      <el-table :data="summary.carrierStats || []" stripe>
        <el-table-column prop="carrierId" label="承运商ID" width="120" />
        <el-table-column prop="carrierName" label="承运商名称" min-width="150" />
        <el-table-column prop="orderCount" label="订单数" width="120">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.orderCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalFreight" label="结算运费" width="150">
          <template #default="{ row }">
            <span class="freight-text">¥{{ (row.totalFreight || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewCarrierDetail(row)">查看明细</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && (!summary.carrierStats || summary.carrierStats.length === 0)" description="暂无结算数据" />
    </el-card>

    <!-- 承运商明细弹窗 -->
    <el-dialog v-model="detailDialogVisible" :title="'承运商结算明细 - ' + (currentCarrier?.carrierName || '')" width="700px">
      <el-descriptions :column="2" border v-if="currentCarrier">
        <el-descriptions-item label="承运商ID">{{ currentCarrier.carrierId }}</el-descriptions-item>
        <el-descriptions-item label="承运商名称">{{ currentCarrier.carrierName }}</el-descriptions-item>
        <el-descriptions-item label="订单数">{{ currentCarrier.orderCount }}</el-descriptions-item>
        <el-descriptions-item label="结算运费">
          <span class="freight-text">¥{{ (currentCarrier.totalFreight || 0).toFixed(2) }}</span>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">订单列表</el-divider>
      
      <el-table :data="carrierOrders" v-loading="detailLoading" max-height="400">
        <el-table-column prop="orderNo" label="订单号" width="160" />
        <el-table-column prop="shipperName" label="发货人" width="120" />
        <el-table-column prop="consigneeName" label="收货人" width="120" />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { settlementAPI } from '../../api/settlement'
import { orderAPI } from '../../api/order'
import { ElMessage } from 'element-plus'
import { Box, Money, TrendCharts } from '@element-plus/icons-vue'

const loading = ref(false)
const detailLoading = ref(false)
const summary = ref({})
const detailDialogVisible = ref(false)
const currentCarrier = ref(null)
const carrierOrders = ref([])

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

const loadSummary = async () => {
  loading.value = true
  try {
    const res = await settlementAPI.getSummary()
    summary.value = res.data || {}
  } catch (error) {
    console.error('加载结算汇总失败:', error)
    ElMessage.error('加载结算数据失败')
  } finally {
    loading.value = false
  }
}

const viewCarrierDetail = async (row) => {
  currentCarrier.value = row
  detailDialogVisible.value = true
  detailLoading.value = true
  
  try {
    const res = await settlementAPI.getCarrierSettlement(row.carrierId)
    // 获取承运商的订单列表（通过查询所有订单筛选）
    const allOrdersRes = await orderAPI.list({ page: 0, size: 1000 })
    const allOrders = allOrdersRes.data?.content || []
    carrierOrders.value = allOrders.filter(o => o.carrierId === row.carrierId)
  } catch (error) {
    console.error('加载承运商明细失败:', error)
    ElMessage.error('加载明细失败')
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  loadSummary()
})
</script>

<style scoped>
.settlement-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.summary-row {
  margin-bottom: 30px;
}

.freight-text {
  color: #67c23a;
  font-weight: 600;
  font-size: 16px;
}
</style>
