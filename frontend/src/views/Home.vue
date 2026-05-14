<template>
  <div>
    <h2 style="margin-bottom: 20px;">资产统计</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>总资产数</span>
              <el-icon color="#409EFF" size="20"><Box /></el-icon>
            </div>
          </template>
          <div style="font-size: 32px; font-weight: bold; color: #409EFF;">{{ statistics.totalAssets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>空闲资产</span>
              <el-icon color="#67C23A" size="20"><CircleCheck /></el-icon>
            </div>
          </template>
          <div style="font-size: 32px; font-weight: bold; color: #67C23A;">{{ statistics.idleAssets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>借出资产</span>
              <el-icon color="#E6A23C" size="20"><Clock /></el-icon>
            </div>
          </template>
          <div style="font-size: 32px; font-weight: bold; color: #E6A23C;">{{ statistics.borrowedAssets }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>维修中资产</span>
              <el-icon color="#F56C6C" size="20"><Tools /></el-icon>
            </div>
          </template>
          <div style="font-size: 32px; font-weight: bold; color: #F56C6C;">{{ statistics.repairingAssets }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>借用总次数</span>
            </div>
          </template>
          <div style="font-size: 28px; font-weight: bold;">{{ statistics.totalBorrowCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>资产使用率</span>
            </div>
          </template>
          <div style="font-size: 28px; font-weight: bold;">{{ statistics.usageRate }}%</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>逾期率 / 损坏率</span>
            </div>
          </template>
          <div style="font-size: 28px; font-weight: bold;">
            <span style="color: #E6A23C;">{{ statistics.overdueRate }}%</span>
            <span style="margin: 0 10px; color: #999;">/</span>
            <span style="color: #F56C6C;">{{ statistics.damageRate }}%</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { Box, CircleCheck, Clock, Tools } from '@element-plus/icons-vue'

const statistics = ref({
  totalAssets: 0,
  idleAssets: 0,
  borrowedAssets: 0,
  repairingAssets: 0,
  scrappedAssets: 0,
  totalBorrowCount: 0,
  usageRate: 0,
  overdueRate: 0,
  damageRate: 0
})

const loadStatistics = async () => {
  const res = await api.getStatistics()
  if (res.data.code === 200) {
    statistics.value = res.data.data
  }
}

onMounted(() => {
  loadStatistics()
})
</script>