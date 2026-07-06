<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">物</div>
        <div>
          <strong>智慧物业</strong>
          <span>管理控制台</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="side-menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/users">用户管理</el-menu-item>
          <el-menu-item index="/system/roles">角色管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="base">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/base/communities">小区管理</el-menu-item>
          <el-menu-item index="/base/buildings">楼栋管理</el-menu-item>
          <el-menu-item index="/base/houses">房屋管理</el-menu-item>
          <el-menu-item index="/base/owners">业主管理</el-menu-item>
          <el-menu-item index="/base/owner-houses">业主房屋关联</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="service">
          <template #title>
            <el-icon><Service /></el-icon>
            <span>物业服务</span>
          </template>
          <el-menu-item index="/service/repairs">报修管理</el-menu-item>
          <el-menu-item index="/service/complaints">投诉建议</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="finance">
          <template #title>
            <el-icon><Wallet /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/fee-items">费用项目</el-menu-item>
          <el-menu-item index="/finance/bills">账单管理</el-menu-item>
          <el-menu-item index="/finance/payments">缴费记录</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>
    <section class="main-area">
      <header class="topbar">
        <div>
          <span class="page-path">实训项目</span>
          <strong>智慧物业管理系统</strong>
        </div>
        <div class="user-box">
          <span>{{ auth.user?.nickname || '管理员' }}</span>
          <el-button size="small" @click="logout">退出</el-button>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { DataBoard, OfficeBuilding, Service, Setting, Wallet } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

async function logout() {
  await auth.logout()
  router.push('/login')
}
</script>

// [bug-sidebar] fix(前端): 修复侧边栏菜单折叠状态丢失
