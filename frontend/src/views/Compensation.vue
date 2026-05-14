<template>
  <div>
    <h2 style="margin-bottom: 20px;">赔偿记录</h2>
    <el-table :data="compensations" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="assetName" label="资产名称" />
      <el-table-column prop="employeeName" label="赔偿人" />
      <el-table-column prop="employeeId" label="工号" width="100" />
      <el-table-column prop="damageDescription" label="损坏描述" />
      <el-table-column prop="amount" label="赔偿金额" width="120">
        <template #default="{ row }">
          ¥{{ row.amount }}
        </template>
      </el-table-column>
      <el-table-column label="是否支付" width="100">
        <template #default="{ row }">
          <el-tag :type="row.isPaid ? 'success' : 'warning'">
            {{ row.isPaid ? '已支付' : '待支付' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const compensations = ref([])

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadCompensations = async () => {
  const res = await api.getCompensations()
  if (res.data.code === 200) {
    compensations.value = res.data.data
  }
}

onMounted(() => {
  loadCompensations()
})
</script>