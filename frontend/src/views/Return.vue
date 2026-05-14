<template>
  <div>
    <h2 style="margin-bottom: 20px;">归还验收</h2>
    <el-table :data="borrowedRecords" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="assetName" label="资产名称" />
      <el-table-column prop="employeeName" label="借用人" />
      <el-table-column prop="borrowTime" label="借用时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.borrowTime) }}
        </template>
      </el-table-column>
      <el-table-column label="是否逾期" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.isOverdue" type="danger">逾期</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="showReturnDialog(row)">
            验收归还
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="归还验收" width="600px">
      <el-form :model="returnForm" label-width="100px">
        <el-form-item label="归还备注">
          <el-input v-model="returnForm.remark" type="textarea" />
        </el-form-item>
        <el-form-item label="是否损坏">
          <el-switch v-model="returnForm.hasDamage" />
        </el-form-item>
        <template v-if="returnForm.hasDamage">
          <el-form-item label="损坏描述">
            <el-input v-model="returnForm.damageDescription" type="textarea" />
          </el-form-item>
          <el-form-item label="赔偿金额">
            <el-input-number v-model="returnForm.compensationAmount" :min="0" :precision="2" />
            <span style="margin-left: 10px; color: #999;">（0元则生成维修任务）</span>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReturn">确认归还</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const borrowRecords = ref([])
const showDialog = ref(false)
const returnForm = ref({
  borrowRecordId: null,
  remark: '',
  hasDamage: false,
  damageDescription: '',
  compensationAmount: 0
})

const borrowedRecords = computed(() => {
  return borrowRecords.value.filter(r => r.approvalStatus === 'APPROVED' && !r.actualReturnTime)
})

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadRecords = async () => {
  const res = await api.getBorrowRecords()
  if (res.data.code === 200) {
    borrowRecords.value = res.data.data
  }
}

const showReturnDialog = (record) => {
  returnForm.value = {
    borrowRecordId: record.id,
    remark: '',
    hasDamage: false,
    damageDescription: '',
    compensationAmount: 0
  }
  showDialog.value = true
}

const submitReturn = async () => {
  const res = await api.returnAsset(returnForm.value)
  if (res.data.code === 200) {
    ElMessage.success('归还成功')
    showDialog.value = false
    loadRecords()
  } else {
    ElMessage.error(res.data.message)
  }
}

onMounted(() => {
  loadRecords()
})
</script>