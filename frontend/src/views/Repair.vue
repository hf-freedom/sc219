<template>
  <div>
    <h2 style="margin-bottom: 20px;">维修管理</h2>
    <el-table :data="repairTasks" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="assetName" label="资产名称" />
      <el-table-column prop="description" label="维修描述" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'COMPLETED'" type="success" size="small" @click="complete(row.id)">
            完成维修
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

const repairTasks = ref([])

const getStatusType = (status) => {
  const map = { PENDING: 'warning', REPAIRING: 'primary', COMPLETED: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待维修', REPAIRING: '维修中', COMPLETED: '已完成' }
  return map[status] || status
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadTasks = async () => {
  const res = await api.getRepairTasks()
  if (res.data.code === 200) {
    repairTasks.value = res.data.data
  }
}

const complete = async (id) => {
  const res = await api.completeRepair(id)
  if (res.data.code === 200) {
    ElMessage.success('维修完成')
    loadTasks()
  } else {
    ElMessage.error(res.data.message)
  }
}

onMounted(() => {
  loadTasks()
})
</script>