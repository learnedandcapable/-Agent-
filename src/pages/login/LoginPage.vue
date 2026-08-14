<template>
  <div class="login-page">
    <!-- 左侧品牌视觉区 -->
    <div class="login-page__brand">
      <div class="login-page__brand-content">
        <div class="login-page__logo">
          <LucideIcon icon-name="Bot" :size="36" />
        </div>
        <h1 class="login-page__title">{{ configStore.platformName }}</h1>
        <p class="login-page__subtitle">{{ t('login.brandSubtitle') }}</p>
        <div class="login-page__features">
          <div v-for="f in features" :key="f.title" class="login-page__feature">
            <LucideIcon :icon-name="f.icon" :size="20" />
            <div>
              <div class="login-page__feature-title">{{ f.title }}</div>
              <div class="login-page__feature-desc">{{ f.desc }}</div>
            </div>
          </div>
        </div>
      </div>
      <div class="login-page__decoration">
        <div class="login-page__circle login-page__circle--1" />
        <div class="login-page__circle login-page__circle--2" />
        <div class="login-page__circle login-page__circle--3" />
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-page__form-wrapper">
      <div class="login-page__form">
        <h2 class="login-page__form-title">{{ t('login.welcomeBack') }}</h2>
        <p class="login-page__form-subtitle">{{ t('login.subtitle') }}</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item :label="t('login.username')" prop="username">
            <el-input
              v-model="form.username"
              :placeholder="t('login.usernamePlaceholder')"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item :label="t('login.password')" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              :placeholder="t('login.passwordPlaceholder')"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <div class="login-page__form-options">
            <el-checkbox v-model="form.remember">{{ t('login.remember') }}</el-checkbox>
            <el-button text type="primary">{{ t('login.forgetPassword') }}</el-button>
          </div>
          <el-button
            type="primary"
            class="login-page__submit"
            :loading="loading"
            @click="handleLogin"
          >
            {{ t('login.submit') }}
          </el-button>
          <div class="login-page__tips">
            <span>{{ t('login.demoAccount') }}</span>
          </div>
        </el-form>

        <div class="login-page__footer">
          {{ t('login.copyright') }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const configStore = useConfigStore()
const { t } = useI18n()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin123',
  remember: true,
})

const rules = computed<FormRules>(() => ({
  username: [{ required: true, message: t('login.usernameRequired'), trigger: 'blur' }],
  password: [{ required: true, message: t('login.passwordRequired'), trigger: 'blur' }],
}))

const features = computed(() => [
  { icon: 'Bot', title: t('login.feature1Title'), desc: t('login.feature1Desc') },
  { icon: 'Plug', title: t('login.feature2Title'), desc: t('login.feature2Desc') },
  { icon: 'ShieldCheck', title: t('login.feature3Title'), desc: t('login.feature3Desc') },
])

const handleLogin = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    loading.value = true
    await userStore.login({ username: form.username, password: form.password })
    ElMessage.success(t('login.loginSuccess'))
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch (err) {
    if (err !== 'cancel' && !(err instanceof Error)) {
      ElMessage.error(t('login.loginFail'))
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  width: 100%;
  height: 100%;
  background-color: var(--color-bg);
}

.login-page__brand {
  position: relative;
  flex: 1;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 50%, #2563eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.login-page__brand-content {
  position: relative;
  z-index: 2;
  color: #ffffff;
  padding: 40px;
  max-width: 480px;
}

.login-page__logo {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
}

.login-page__title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px;
}

.login-page__subtitle {
  font-size: 15px;
  opacity: 0.85;
  margin: 0 0 48px;
}

.login-page__features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.login-page__feature {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 10px;
  backdrop-filter: blur(8px);
}

.login-page__feature-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 2px;
}

.login-page__feature-desc {
  font-size: 12px;
  opacity: 0.75;
}

.login-page__decoration {
  position: absolute;
  inset: 0;
  z-index: 1;
}

.login-page__circle {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(6, 182, 212, 0.3), transparent 70%);
  filter: blur(40px);
}

.login-page__circle--1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
}

.login-page__circle--2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  left: -80px;
  background: radial-gradient(circle, rgba(37, 99, 235, 0.4), transparent 70%);
}

.login-page__circle--3 {
  width: 200px;
  height: 200px;
  bottom: 100px;
  right: 80px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.3), transparent 70%);
}

.login-page__form-wrapper {
  width: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--color-bg-elevated);
}

.login-page__form {
  width: 100%;
  max-width: 360px;
  padding: 40px;
}

.login-page__form-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.login-page__form-subtitle {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0 0 32px;
}

.login-page__form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.login-page__submit {
  width: 100%;
  height: 42px;
  font-size: 15px;
  font-weight: 500;
}

.login-page__tips {
  margin-top: 16px;
  text-align: center;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.login-page__footer {
  margin-top: 48px;
  text-align: center;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

@media (max-width: 1024px) {
  .login-page__brand {
    display: none;
  }
  .login-page__form-wrapper {
    width: 100%;
  }
}
</style>
