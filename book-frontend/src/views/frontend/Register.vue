<template>
  <div class="register-card">
    <div class="register-card__head">
      <h1 class="register-card__title">创建账号</h1>
      <p class="register-card__sub">连接后端 <code>POST /api/auth/register</code> 的基础注册模板</p>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          placeholder="3-50 个字符"
          maxlength="50"
          autocomplete="username"
        />
      </el-form-item>

      <el-form-item label="昵称（可选）" prop="name">
        <el-input
          v-model="form.name"
          placeholder="最长 50 个字符，可留空"
          maxlength="50"
          autocomplete="nickname"
        />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="6-64 位密码（UTF-8 不超过 72 字节）"
          maxlength="64"
          autocomplete="new-password"
        />
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          show-password
          placeholder="请再次输入密码"
          maxlength="64"
          autocomplete="new-password"
        />
      </el-form-item>

      <div class="register-card__actions">
        <GlassButton variant="primary" size="md" block native-type="submit" :loading="submitting">
          注册
        </GlassButton>
        <GlassButton variant="secondary" size="md" block @click="router.push('/')">
          返回首页
        </GlassButton>
      </div>
    </el-form>

    <p class="register-card__footer">
      已有账号？
      <router-link :to="loginLocation" class="register-card__link">立即登录</router-link>
    </p>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import GlassButton from '@/components/ui/GlassButton.vue'
import request from '@/utils/request'
import toast from '@/utils/toast'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({
  username: '',
  name: '',
  password: '',
  confirmPassword: ''
})

const loginLocation = computed(() => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  return redirect ? { path: '/login', query: { redirect } } : '/login'
})

const utf8ByteLength = value => new TextEncoder().encode(value).length

const validateUsername = (_rule, value, callback) => {
  const trimmed = typeof value === 'string' ? value.trim() : ''
  if (!trimmed) {
    callback(new Error('请输入用户名'))
    return
  }
  if (trimmed.length < 3 || trimmed.length > 50) {
    callback(new Error('用户名长度须在 3 到 50 个字符之间'))
    return
  }
  callback()
}

const validateNickname = (_rule, value, callback) => {
  const trimmed = typeof value === 'string' ? value.trim() : ''
  if (trimmed.length > 50) {
    callback(new Error('昵称长度不能超过 50 个字符'))
    return
  }
  callback()
}

const validatePassword = (_rule, value, callback) => {
  if (!value || !value.trim()) {
    callback(new Error('请输入密码'))
    return
  }
  if (value.length < 6 || value.length > 64) {
    callback(new Error('密码长度须在 6 到 64 个字符之间'))
    return
  }
  if (utf8ByteLength(value) > 72) {
    callback(new Error('密码 UTF-8 编码长度不能超过 72 字节'))
    return
  }
  if (form.confirmPassword) {
    formRef.value?.validateField('confirmPassword').catch(() => {})
  }
  callback()
}

const validateConfirmPassword = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
    return
  }
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const rules = {
  username: [{ required: true, validator: validateUsername, trigger: 'blur' }],
  name: [{ validator: validateNickname, trigger: 'blur' }],
  password: [{ required: true, validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }]
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      username: form.username.trim(),
      password: form.password
    }
    const nickname = form.name.trim()
    if (nickname) {
      payload.name = nickname
    }
    await request.post('/auth/register', payload, { skipAuth: true })
    toast.success('注册成功，请登录')
    router.replace(loginLocation.value)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;

.register-card {
  width: 100%;
  max-width: 380px;
}

.register-card__head {
  margin-bottom: 20px;
}

.register-card__title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.register-card__sub {
  margin: 0;
  font-size: $text-sm;
  color: var(--color-text-secondary);
}

.register-card__actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.register-card__footer {
  margin: 18px 0 0;
  text-align: center;
  font-size: $text-sm;
  color: var(--color-text-secondary);
}

.register-card__link {
  color: var(--color-primary);
  font-weight: 600;
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}
</style>
