<template>
  <div class="order-create-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑订单' : '新建订单' }}</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-divider content-position="left">发货人信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="发货人姓名" prop="shipperName">
              <el-input v-model="form.shipperName" placeholder="请输入发货人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发货人电话" prop="shipperPhone">
              <el-input v-model="form.shipperPhone" placeholder="请输入发货人电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="发货人地址" prop="shipperAddress">
          <el-input v-model="form.shipperAddress" placeholder="请输入发货人地址" />
        </el-form-item>
        
        <el-divider content-position="left">收货人信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="收货人姓名" prop="consigneeName">
              <el-input v-model="form.consigneeName" placeholder="请输入收货人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货人电话" prop="consigneePhone">
              <el-input v-model="form.consigneePhone" placeholder="请输入收货人电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="收货人地址" prop="consigneeAddress">
          <el-input v-model="form.consigneeAddress" placeholder="请输入收货人地址" />
        </el-form-item>
        
        <el-divider content-position="left">货物信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="货物描述" prop="goodsDesc">
              <el-input v-model="form.goodsDesc" placeholder="请输入货物描述" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="重量(kg)">
              <el-input-number v-model="form.weight" :min="0" :precision="2" placeholder="重量" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="体积(m³)">
              <el-input-number v-model="form.volume" :min="0" :precision="3" placeholder="体积" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="件数">
              <el-input-number v-model="form.pieces" :min="1" placeholder="件数" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">备注信息</el-divider>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '创建订单' }}
          </el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { orderAPI } from '../../api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const submitting = ref(false)
const orderId = ref(null)

const form = reactive({
  shipperName: '',
  shipperPhone: '',
  shipperAddress: '',
  consigneeName: '',
  consigneePhone: '',
  consigneeAddress: '',
  goodsDesc: '',
  weight: null,
  volume: null,
  pieces: 1,
  remark: ''
})

const rules = {
  shipperName: [{ required: true, message: '请输入发货人姓名', trigger: 'blur' }],
  consigneeName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }]
}

const isEdit = computed(() => !!orderId.value)

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value) {
          await orderAPI.update(orderId.value, form)
          ElMessage.success('订单更新成功')
        } else {
          form.createdBy = localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : 'admin'
          await orderAPI.create(form)
          ElMessage.success('订单创建成功')
        }
        router.push('/orders')
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleBack = () => {
  router.back()
}

const loadOrder = async (id) => {
  try {
    const res = await orderAPI.detail(id)
    Object.assign(form, {
      shipperName: res.data.shipperName,
      shipperPhone: res.data.shipperPhone,
      shipperAddress: res.data.shipperAddress,
      consigneeName: res.data.consigneeName,
      consigneePhone: res.data.consigneePhone,
      consigneeAddress: res.data.consigneeAddress,
      goodsDesc: res.data.goodsDesc,
      weight: res.data.weight,
      volume: res.data.volume,
      pieces: res.data.pieces,
      remark: res.data.remark
    })
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

onMounted(() => {
  const id = route.query.id
  if (id) {
    orderId.value = parseInt(id)
    loadOrder(id)
  }
})
</script>

<style scoped>
.order-create-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
