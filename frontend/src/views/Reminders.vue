<template>
  <div>
    <h2 style="margin-bottom: 20px;">逾期提醒</h2>
    <el-table :data="reminders" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="assetName" label="资产名称" />
      <el-table-column prop="employeeName" label="员工姓名" />
      <el-table-column prop="employeeId" label="工号" width="100" />
      <el-table-column prop="message" label="提醒消息" />
      <el-table-column prop="remindTime" label="提醒时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.remindTime) }}
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="reminders.length === 0" description="暂无逾期提醒" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const reminders = ref([])

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadReminders = async () => {
  const res = await api.getReminders()
  if (res.data.code === 200) {
    reminders.value = res.data.data
  }
}

onMounted(() => {
  loadReminders()
})
</script>