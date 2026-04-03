<template>
  <div class="order-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>订单详情</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>
      
      <div v-if="order">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(order.status)">{{ order.statusText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发货人">{{ order.shipperName }}</el-descriptions-item>
          <el-descriptions-item label="发货电话">{{ order.shipperPhone }}</el-descriptions-item>
          <el-descriptions-item label="发货地址" :span="2">{{ order.shipperAddress }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ order.consigneeName }}</el-descriptions-item>
          <el-descriptions-item label="收货电话">{{ order.consigneePhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.consigneeAddress }}</el-descriptions-item>
          <el-descriptions-item label="货物描述" :span="2">{{ order.goodsDesc }}</el-descriptions-item>
          <el-descriptions-item label="重量">{{ order.weight }} kg</el-descriptions-item>
          <el-descriptions-item label="体积">{{ order.volume }} m³</el-descriptions-item>
          <el-descriptions-item label="件数">{{ order.pieces }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ order.createdBy }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ order.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">承运信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="承运商">{{ order.carrierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="车牌号">{{ order.vehicleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="司机电话">{{ order.driverPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预计送达">{{ formatDate(order.estimatedDelivery) }}</el-descriptions-item>
          <el-descriptions-item label="实际送达">{{ formatDate(order.actualDelivery) }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="action-buttons">
          <el-button type="primary" @click="handleEdit">编辑订单</el-button>
          <el-button type="success" v-if="order.status === 'IN_TRANSIT'" @click="signDialogVisible = true">签收确认</el-button>
          <el-button type="warning" v-if="order.status === 'IN_TRANSIT'" @click="exceptionDialogVisible = true">登记异常</el-button>
        </div>
      </div>
      
      <el-empty v-else description="订单不存在" />
    </el-card>

    <el-card class="timeline-card" v-loading="timelineLoading">
      <template #header>
        <div class="card-header">
          <span>物流轨迹</span>
          <el-button type="primary" size="small" @click="addTrackingVisible = true">
            添加轨迹
          </el-button>
        </div>
      </template>
      
      <el-timeline v-if="trackingList.length > 0">
        <el-timeline-item
          v-for="item in trackingList"
          :key="item.id"
          :timestamp="formatDate(item.operateTime)"
          :type="getTimelineType(item.status)">
          <h4>{{ item.statusText }}</h4>
          <p>{{ item.location || '' }} {{ item.location && item.description ? '-' : '' }} {{ item.description || '' }}</p>
          <p class="operator">操作人: {{ item.operator || '系统' }}</p>
        </el-timeline-item>
      </el-timeline>
      
      <el-empty v-else description="暂无轨迹记录" />
    </el-card>

    <el-card class="exception-card" v-loading="exceptionLoading">
      <template #header>
        <div class="card-header">
          <span>异常记录</span>
        </div>
      </template>
      
      <el-table :data="exceptionList" stripe>
        <el-table-column prop="exceptionTypeText" label="异常类型" width="100" />
        <el-table-column prop="description" label="描述" min-width="150" />
        <el-table-column prop="statusText" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'RESOLVED' ? 'success' : 'warning'" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="100" />
        <el-table-column prop="createdAt" label="登记时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="exceptionList.length === 0" description="暂无异常记录" />
    </el-card>

    <!-- 签收确认弹窗 -->
    <el-dialog v-model="signDialogVisible" title="签收确认" width="500px">
      <el-form :model="signForm" label-width="100px">
        <el-form-item label="签收人" required>
          <el-input v-model="signForm.signerName" placeholder="请输入签收人姓名" />
        </el-form-item>
        <el-form-item label="签收凭证">
          <el-input v-model="signForm.signImage" placeholder="请输入签收凭证URL" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="signForm.remark" type="textarea" rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSign">确认签收</el-button>
      </template>
    </el-dialog>

    <!-- 异常登记弹窗 -->
    <el-dialog v-model="exceptionDialogVisible" title="登记异常" width="500px">
      <el-form :model="exceptionForm" label-width="100px">
        <el-form-item label="异常类型" required>
          <el-select v-model="exceptionForm.exceptionType" style="width: 100%">
            <el-option label="货物损坏" value="DAMAGE" />
            <el-option label="滞留" value="RETAIN" />
            <el-option label="拒收" value="REJECT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="exceptionForm.description" type="textarea" rows="4" placeholder="请输入异常描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exceptionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmException">确认登记</el-button>
      </template>
    </el-dialog>

    <!-- 添加轨迹弹窗 -->
    <el-dialog v-model="addTrackingVisible" title="添加轨迹" width="500px">
      <el-form :model="trackingForm" label-width="100px">
        <el-form-item label="状态" required>
          <el-select v-model="trackingForm.status" style="width: 100%">
            <el-option label="已揽收" value="ASSIGNED" />
            <el-option label="运输中" value="IN_TRANSIT" />
            <el-option label="派送中" value="IN_TRANSIT" />
            <el-option label="已签收" value="DELIVERED" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="trackingForm.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="trackingForm.description" type="textarea" rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="trackingForm.operator" placeholder="请输入操作人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addTrackingVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddTracking">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { orderAPI } from '../../api/order'
import { trackingAPI } from '../../api/tracking'
import { exceptionAPI } from '../../api/exception'
import { ElMessage } from 'element-plus'

// 添加 sign 方法到 orderAPI
orderAPI.sign = (id, data) => {
  const request = require('../../api/request').default
  return request({
    url: `/orders/${id}/sign`,
    method: 'post',
    data
  })
}

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const timelineLoading = ref(false)
const exceptionLoading = ref(false)
const order = ref(null)
const trackingList = ref([])
const exceptionList = ref([])
const addTrackingVisible = ref(false)
const signDialogVisible = ref(false)
const exceptionDialogVisible = ref(false)

const signForm = reactive({
  signerName: '',
  signImage: '',
  remark: ''
})

const exceptionForm = reactive({
  exceptionType: 'DAMAGE',
  description: ''
})

const trackingForm = reactive({
  status: 'IN_TRANSIT',
  location: '',
  description: '',
  operator: ''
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

const getTimelineType = (status) => {
  const typeMap = {
    CREATED: 'primary',
    AUDITED: 'success',
    ASSIGNED: 'primary',
    IN_TRANSIT: 'warning',
    DELIVERED: 'success',
    REJECTED: 'danger'
  }
  return typeMap[status] || 'info'
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const handleBack = () => {
  router.back()
}

const handleEdit = () => {
  router.push(`/orders/create?id=${route.params.id}`)
}

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await orderAPI.detail(route.params.id)
    order.value = res.data
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

const loadTracking = async () => {
  timelineLoading.value = true
  try {
    const res = await trackingAPI.listByOrder(route.params.id)
    trackingList.value = res.data || []
  } catch (error) {
    console.error('加载轨迹失败:', error)
    trackingList.value = []
  } finally {
    timelineLoading.value = false
  }
}

const loadExceptions = async () => {
  exceptionLoading.value = true
  try {
    const res = await exceptionAPI.listByOrder(route.params.id)
    exceptionList.value = res.data || []
  } catch (error) {
    console.error('加载异常失败:', error)
    exceptionList.value = []
  } finally {
    exceptionLoading.value = false
  }
}

const confirmSign = async () => {
  if (!signForm.signerName) {
    ElMessage.warning('请输入签收人姓名')
    return
  }
  try {
    await orderAPI.sign(route.params.id, {
      signerName: signForm.signerName,
      signImage: signForm.signImage,
      remark: signForm.remark
    })
    ElMessage.success('签收确认成功')
    signDialogVisible.value = false
    signForm.signerName = ''
    signForm.signImage = ''
    signForm.remark = ''
    loadOrder()
  } catch (error) {
    console.error('签收失败:', error)
    ElMessage.error(error.response?.data?.error || '签收失败')
  }
}

const confirmException = async () => {
  try {
    await exceptionAPI.create({
      orderId: parseInt(route.params.id),
      exceptionType: exceptionForm.exceptionType,
      description: exceptionForm.description
    })
    ElMessage.success('异常登记成功')
    exceptionDialogVisible.value = false
    exceptionForm.exceptionType = 'DAMAGE'
    exceptionForm.description = ''
    loadExceptions()
  } catch (error) {
    console.error('登记异常失败:', error)
    ElMessage.error(error.response?.data?.error || '登记失败')
  }
}

const confirmAddTracking = async () => {
  try {
    await trackingAPI.add({
      orderId: parseInt(route.params.id),
      status: trackingForm.status,
      location: trackingForm.location,
      description: trackingForm.description,
      operator: trackingForm.operator || '操作员',
      operateTime: new Date()
    })
    ElMessage.success('轨迹添加成功')
    addTrackingVisible.value = false
    trackingForm.status = 'IN_TRANSIT'
    trackingForm.location = ''
    trackingForm.description = ''
    trackingForm.operator = ''
    loadTracking()
  } catch (error) {
    console.error('添加轨迹失败:', error)
    ElMessage.error(error.response?.data?.error || '添加失败')
  }
}

onMounted(() => {
  loadOrder()
  loadTracking()
  loadExceptions()
})
</script>

<style scoped>
.order-detail-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-buttons {
  margin-top: 20px;
  text-align: center;
}

.timeline-card,
.exception-card {
  margin-top: 20px;
}

.operator {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}
</style>
