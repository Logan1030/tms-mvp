<template>
  <div class="log-list-container">
    <el-card class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <h2>操作日志</h2>
        </el-col>
        <el-col :span="18" style="text-align: right">
          <el-select v-model="queryParams.action" placeholder="操作类型" clearable style="width: 150px; margin-right: 10px" @change="handleQuery">
            <el-option label="全部" value="" />
            <el-option label="登录" value="LOGIN" />
            <el-option label="创建用户" value="CREATE_USER" />
            <el-option label="更新用户" value="UPDATE_USER" />
            <el-option label="删除用户" value="DELETE_USER" />
            <el-option label="创建订单" value="CREATE_ORDER" />
            <el-option label="审核订单" value="AUDIT_ORDER" />
            <el-option label="分配运力" value="ASSIGN_ORDER" />
          </el-select>
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 340px; margin-right: 10px"
            @change="handleDateChange"
          />
          <el-button type="primary" @click="handleQuery">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="table-card">
      <el-table :data="logList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作用户" width="120" />
        <el-table-column prop="action" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)">{{ getActionText(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetType" label="目标类型" width="100" />
        <el-table-column prop="targetId" label="目标ID" width="80" />
        <el-table-column prop="detail" label="操作详情" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="130" />
        <el-table-column prop="createdAt" label="操作时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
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
import { logAPI } from '../../api/log'

const logList = ref([])
const loading = ref(false)
const total = ref(0)
const dateRange = ref([])

const queryParams = reactive({
  action: '',
  startTime: null,
  endTime: null,
  page: 1,
  size: 20
})

const getActionType = (action) => {
  const typeMap = {
    LOGIN: 'success',
    LOGOUT: 'info',
    CREATE_USER: 'success',
    UPDATE_USER: 'warning',
    DELETE_USER: 'danger',
    CREATE_ORDER: 'success',
    UPDATE_ORDER: 'warning',
    AUDIT_ORDER: 'primary',
    ASSIGN_ORDER: 'primary'
  }
  return typeMap[action] || 'info'
}

const getActionText = (action) => {
  const textMap = {
    LOGIN: '登录',
    LOGOUT: '登出',
    CREATE_USER: '创建用户',
    UPDATE_USER: '更新用户',
    DELETE_USER: '删除用户',
    CREATE_ORDER: '创建订单',
    UPDATE_ORDER: '更新订单',
    AUDIT_ORDER: '审核订单',
    ASSIGN_ORDER: '分配运力'
  }
  return textMap[action] || action
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    queryParams.startTime = val[0]
    queryParams.endTime = val[1]
  } else {
    queryParams.startTime = null
    queryParams.endTime = null
  }
  handleQuery()
}

const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      page: queryParams.page - 1,
      size: queryParams.size
    }
    if (queryParams.action) {
      params.action = queryParams.action
    }
    if (queryParams.startTime) {
      params.startTime = queryParams.startTime
    }
    if (queryParams.endTime) {
      params.endTime = queryParams.endTime
    }
    
    const res = await logAPI.list(params)
    logList.value = res.data.content || res.data || []
    total.value = res.data.totalElements || logList.value.length
  } catch (error) {
    console.error('查询日志失败:', error)
    logList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.log-list-container {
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
