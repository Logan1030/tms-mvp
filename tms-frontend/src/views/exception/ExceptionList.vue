<template>
  <div class="exception-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>异常处理</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="订单号">
          <el-input v-model="queryForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable style="width: 120px">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="RESOLVED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadExceptions">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderId" label="订单ID" width="100" />
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="exceptionTypeText" label="异常类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getExceptionTypeTag(row.exceptionType)">
              {{ row.exceptionTypeText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'RESOLVED' ? 'success' : 'warning'">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="100" />
        <el-table-column prop="handleResult" label="处理结果" width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="登记时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button 
              v-if="row.status === 'PENDING'" 
              type="success" 
              size="small" 
              @click="handleException(row)">
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadExceptions"
        @current-change="loadExceptions"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="异常详情" width="600px">
      <el-descriptions :column="2" border v-if="currentException">
        <el-descriptions-item label="订单ID">{{ currentException.orderId }}</el-descriptions-item>
        <el-descriptions-item label="异常类型">
          <el-tag :type="getExceptionTypeTag(currentException.exceptionType)">
            {{ currentException.exceptionTypeText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentException.status === 'RESOLVED' ? 'success' : 'warning'">
            {{ currentException.statusText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="登记时间">
          {{ formatDate(currentException.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentException.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentException.handler || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">
          {{ formatDate(currentException.handleTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentException.handleResult || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button 
          v-if="currentException && currentException.status === 'PENDING'" 
          type="primary" 
          @click="handleFromDetail">
          处理异常
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理异常弹窗 -->
    <el-dialog v-model="handleDialogVisible" title="处理异常" width="500px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理人" required>
          <el-input v-model="handleForm.handler" placeholder="请输入处理人姓名" />
        </el-form-item>
        <el-form-item label="处理结果" required>
          <el-input 
            v-model="handleForm.handleResult" 
            type="textarea" 
            rows="4" 
            placeholder="请输入处理结果描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { exceptionAPI } from '../../api/exception'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const queryForm = reactive({
  orderNo: '',
  status: ''
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailDialogVisible = ref(false)
const handleDialogVisible = ref(false)
const currentException = ref(null)

const handleForm = reactive({
  handler: '',
  handleResult: ''
})

const getExceptionTypeTag = (type) => {
  const tagMap = {
    DAMAGE: 'danger',
    RETAIN: 'warning',
    REJECT: 'danger',
    OTHER: 'info'
  }
  return tagMap[type] || 'info'
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadExceptions = async () => {
  loading.value = true
  try {
    // 获取所有异常（简化版本，暂不过滤）
    const allExceptions = []
    
    // 这里可以扩展为后端支持分页和筛选
    // 目前 MVP 先获取所有数据
    const res = await exceptionAPI.listByOrder(null)
    let data = res.data || []
    
    // 前端筛选
    if (queryForm.status) {
      data = data.filter(e => e.status === queryForm.status)
    }
    
    pagination.total = data.length
    const start = (pagination.page - 1) * pagination.size
    tableData.value = data.slice(start, start + pagination.size)
  } catch (error) {
    console.error('加载异常列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryForm.orderNo = ''
  queryForm.status = ''
  pagination.page = 1
  loadExceptions()
}

const viewDetail = (row) => {
  currentException.value = row
  detailDialogVisible.value = true
}

const handleException = (row) => {
  currentException.value = row
  handleForm.handler = ''
  handleForm.handleResult = ''
  handleDialogVisible.value = true
}

const handleFromDetail = () => {
  detailDialogVisible.value = false
  handleDialogVisible.value = true
}

const confirmHandle = async () => {
  if (!handleForm.handler || !handleForm.handleResult) {
    ElMessage.warning('请填写完整的处理信息')
    return
  }
  
  try {
    await exceptionAPI.resolve(currentException.value.id, {
      handler: handleForm.handler,
      handleResult: handleForm.handleResult
    })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    loadExceptions()
  } catch (error) {
    console.error('处理异常失败:', error)
    ElMessage.error(error.response?.data?.error || '处理失败')
  }
}

onMounted(() => {
  loadExceptions()
})
</script>

<style scoped>
.exception-list-container {
  padding: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
}

.query-form {
  margin-bottom: 20px;
}
</style>
