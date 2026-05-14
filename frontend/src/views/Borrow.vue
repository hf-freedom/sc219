<template>
  <div>
    <h2 style="margin-bottom: 20px;">借用审批</h2>
    <el-table :data="borrowRecords" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="assetName" label="资产名称" />
      <el-table-column prop="employeeName" label="借用人" />
      <el-table-column prop="employeeId" label="工号" width="100" />
      <el-table-column label="审批状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getApprovalType(row.approvalStatus)">
            {{ getApprovalText(row.approvalStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="expectedReturnTime" label="预计归还时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.expectedReturnTime) }}
        </template>
      </el-table-column>
      <el-table-column label="是否逾期" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.isOverdue" type="danger">逾期</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.approvalStatus === 'PENDING'" type="success" size="small" @click="approve(row.id, true)">
            通过
          </el-button>
          <el-button v-if="row.approvalStatus === 'PENDING'" type="danger" size="small" @click="approve(row.id, false)">
            拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const borrowRecords = ref([])

const getApprovalType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getApprovalText = (status) => {
  const map = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已拒绝' }
  return map[status] || status
}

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

const approve = async (id, approved) => {
  const res = await api.approveBorrow({ borrowRecordId: id, approved, remark: '' })
  if (res.data.code === 200) {
    ElMessage.success(approved ? '审批通过' : '已拒绝')
    loadRecords()
  } else {
    ElMessage.error(res.data.message)
  }
}

onMounted(() => {
  loadRecords()
})
</script>