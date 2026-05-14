<template>
  <div>
    <div style="display: flex; justify-content: space-between; margin-bottom: 20px;">
      <h2>资产管理</h2>
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        新增资产
      </el-button>
    </div>
    <el-table :data="assets" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="资产名称" />
      <el-table-column prop="category" label="类别" />
      <el-table-column prop="specification" label="规格" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="borrowCount" label="借用次数" width="100" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 'IDLE'" type="primary" size="small" @click="borrowAsset(row)">
            申请借用
          </el-button>
          <el-button v-else-if="row.status === 'APPROVING'" type="warning" size="small" disabled>
            审批中
          </el-button>
          <el-button v-else-if="row.status === 'BORROWED'" type="primary" size="small" disabled>
            已借出
          </el-button>
          <el-button v-else-if="row.status === 'REPAIRING'" type="danger" size="small" disabled>
            维修中
          </el-button>
          <el-button v-if="row.status === 'IDLE'" type="danger" size="small" @click="scrapAsset(row.id)">
            报废
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" title="新增资产" width="500px">
      <el-form :model="newAsset" label-width="80px">
        <el-form-item label="资产名称">
          <el-input v-model="newAsset.name" />
        </el-form-item>
        <el-form-item label="类别">
          <el-input v-model="newAsset.category" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="newAsset.specification" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addAsset">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showBorrowDialog" title="申请借用" width="500px">
      <el-form :model="borrowForm" label-width="100px">
        <el-form-item label="员工工号">
          <el-input v-model="borrowForm.employeeId" />
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="borrowForm.employeeName" />
        </el-form-item>
        <el-form-item label="预计归还时间">
          <el-date-picker v-model="borrowForm.expectedReturnTime" type="datetime" placeholder="选择日期时间" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBorrowDialog = false">取消</el-button>
        <el-button type="primary" @click="submitBorrow">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'
import { Plus } from '@element-plus/icons-vue'

const assets = ref([])
const showAddDialog = ref(false)
const showBorrowDialog = ref(false)
const newAsset = ref({ name: '', category: '', specification: '' })
const borrowForm = ref({ assetId: null, employeeId: '', employeeName: '', expectedReturnTime: null })
const selectedAsset = ref(null)

const getStatusType = (status) => {
  const map = { IDLE: 'success', APPROVING: 'warning', BORROWED: 'primary', REPAIRING: 'danger', SCRAPPED: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { IDLE: '空闲', APPROVING: '审批中', BORROWED: '借出', REPAIRING: '维修中', SCRAPPED: '报废' }
  return map[status] || status
}

const loadAssets = async () => {
  const res = await api.getAssets()
  if (res.data.code === 200) {
    assets.value = res.data.data
  }
}

const addAsset = async () => {
  if (!newAsset.value.name) {
    ElMessage.warning('请输入资产名称')
    return
  }
  const res = await api.createAsset(newAsset.value)
  if (res.data.code === 200) {
    ElMessage.success('新增成功')
    showAddDialog.value = false
    newAsset.value = { name: '', category: '', specification: '' }
    loadAssets()
  } else {
    ElMessage.error(res.data.message)
  }
}

const borrowAsset = (asset) => {
  selectedAsset.value = asset
  borrowForm.value.assetId = asset.id
  showBorrowDialog.value = true
}

const submitBorrow = async () => {
  if (!borrowForm.value.employeeId || !borrowForm.value.employeeName || !borrowForm.value.expectedReturnTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  const res = await api.borrowAsset(borrowForm.value)
  if (res.data.code === 200) {
    ElMessage.success('申请成功，等待审批')
    showBorrowDialog.value = false
    borrowForm.value = { assetId: null, employeeId: '', employeeName: '', expectedReturnTime: null }
    loadAssets()
  } else {
    ElMessage.error(res.data.message)
  }
}

const scrapAsset = async (id) => {
  const res = await api.scrapAsset(id)
  if (res.data.code === 200) {
    ElMessage.success('报废成功')
    loadAssets()
  } else {
    ElMessage.error(res.data.message)
  }
}

onMounted(() => {
  loadAssets()
})
</script>