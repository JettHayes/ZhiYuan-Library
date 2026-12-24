<template>
  <div class="login-card">
    <div class="login-card__head">
      <h1 class="login-card__title">欢迎登录</h1>
      <p class="login-card__sub">连接后端 <code>POST /api/auth/login</code> 的基础登录模板</p>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请输入密码"
          autocomplete="current-password"
        />
      </el-form-item>

      <div class="login-card__actions">
        <GlassButton variant="primary" size="md" block native-type="submit" :loading="submitting">
          登录
        </GlassButton>
        <GlassButton variant="secondary" size="md" block @click="router.push('/')">
          返回首页
        </GlassButton>
      </div>
    </el-form>

    <p class="login-card__footer">
      还没有账号？
      <router-link :to="registerLocation" class="login-card__link">立即注册</router-link>
    </p>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import GlassButton from '@/components/ui/GlassButton.vue'
import request from '@/utils/request'
import { useUserStore } from '@/store/user'
import toast from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const registerLocation = computed(() => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  return redirect ? { path: '/register', query: { redirect } } : '/register'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = await request.post('/auth/login', form, { skipAuth: true })
    userStore.setUserInfo(data, true)
    toast.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;

.login-card {
  width: 100%;
  max-width: 380px;
}

.login-card__head {
  margin-bottom: 20px;
}

.login-card__title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.login-card__sub {
  margin: 0;
  font-size: $text-sm;
  color: var(--color-text-secondary);
}

.login-card__actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.login-card__footer {
  margin: 18px 0 0;
  text-align: center;
  font-size: $text-sm;
  color: var(--color-text-secondary);
}

.login-card__link {
  color: var(--color-primary);
  font-weight: 600;
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}
</style>
