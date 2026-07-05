<template>
  <main class="login-shell">
    <section class="login-panel">
      <div class="login-copy">
        <p class="kicker">Smart Property</p>
        <h1>智慧物业管理系统</h1>
        <p>覆盖小区、房屋、业主、报修、投诉和缴费流程，适合实训答辩快速演示。</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @keyup.enter="submit">
        <div class="form-title">
          <span>账号登录</span>
          <small>默认：admin / admin123</small>
        </div>
        <el-form-item prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" size="large" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-button class="full-button" type="primary" size="large" :loading="loading" @click="submit">
          登录系统
        </el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: 'admin123'
})
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>
