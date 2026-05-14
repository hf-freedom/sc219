<template>
  <el-container style="height: 100vh;">
    <el-header style="background: #409EFF; color: white; font-size: 24px; font-weight: bold; display: flex; align-items: center;">
      企业资产借用系统
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f5f7fa;">
        <el-menu
          :default-active="activeMenu"
          router
          style="border: none;"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>首页统计</span>
          </el-menu-item>
          <el-menu-item index="/assets">
            <el-icon><Box /></el-icon>
            <span>资产管理</span>
          </el-menu-item>
          <el-menu-item index="/borrow">
            <el-icon><Document /></el-icon>
            <span>借用审批</span>
          </el-menu-item>
          <el-menu-item index="/return">
            <el-icon><Check /></el-icon>
            <span>归还验收</span>
          </el-menu-item>
          <el-menu-item index="/repair">
            <el-icon><Tools /></el-icon>
            <span>维修管理</span>
          </el-menu-item>
          <el-menu-item index="/compensation">
            <el-icon><Money /></el-icon>
            <span>赔偿记录</span>
          </el-menu-item>
          <el-menu-item index="/reminders">
            <el-icon><Bell /></el-icon>
            <span>逾期提醒</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background: #fff;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { House, Box, Document, Check, Tools, Money, Bell } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
* {
  margin: 0;
  padding: 0;
}

html, body {
  height: 100%;
}
</style>