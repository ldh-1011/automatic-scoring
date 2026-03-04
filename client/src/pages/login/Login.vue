<template>
  <div class="min-h-screen bg-cover bg-center flex justify-center items-center px-4 sm:px-6 lg:px-8 relative"
    :style="{ backgroundImage: `url(${backgroundImage})` }">
    <!-- Overlay mờ cho background -->
    <div class="absolute inset-0 bg-black/40 backdrop-blur-sm"></div>

    <div
      class="relative bg-white/90 backdrop-blur-lg shadow-2xl rounded-3xl p-8 w-full max-w-4xl flex flex-col items-center gap-8">
      <!-- Logo -->
      <div class="flex flex-col sm:flex-row justify-center items-center gap-6">
        <img :src="logo" alt="Logo FPT" class="w-28 sm:w-36" />
        <img src="/src/assets/images/logo-udpm-dark.png" alt="Logo UDPM" class="w-28 sm:w-36" />
      </div>

      <!-- Title -->
      <h1 class="text-2xl sm:text-3xl font-bold text-selectedLogin tracking-wide text-center">
        ĐĂNG NHẬP HỆ THỐNG
      </h1>

      <!-- Các lựa chọn đăng nhập -->
      <div class="grid grid-cols-1 sm:grid-cols-3 gap-8 w-full">
        <!-- Admin -->
        <div class="flex flex-col items-center gap-4 group">
          <img src="/src/assets/images/Admin.png" alt="Admin"
            class="w-36 h-auto object-contain transition-transform duration-300 group-hover:scale-110 cursor-pointer"
            @click="handleRedirectLoginADMIN" />
          <button @click="handleRedirectLoginADMIN"
            class="w-full py-3 px-4 rounded-xl bg-selectedLogin text-white font-semibold flex items-center justify-center gap-2 hover:bg-opacity-90 active:scale-95 transition">
            <font-awesome-icon :icon="faUser" />
            Admin
          </button>
        </div>

        <!-- Giảng viên -->
        <div class="flex flex-col items-center gap-4 group">
          <img src="/src/assets/images/Manage.png" alt="Giảng viên"
            class="w-36 h-auto object-contain transition-transform duration-300 group-hover:scale-110 cursor-pointer"
            @click="openFacilityModal('manage')" />
          <button @click="openFacilityModal('manage')"
            class="w-full py-3 px-4 rounded-xl bg-selectedLogin text-white font-semibold flex items-center justify-center gap-2 hover:bg-opacity-90 active:scale-95 transition">
            <font-awesome-icon :icon="faUser" />
            Giảng viên
          </button>
        </div>

        <!-- Sinh viên -->
        <div class="flex flex-col items-center gap-4 group">
          <img src="/src/assets/images/Member.png" alt="Sinh viên"
            class="w-36 h-auto object-contain transition-transform duration-300 group-hover:scale-110 cursor-pointer"
            @click="openFacilityModal('member')" />
          <button @click="openFacilityModal('member')"
            class="w-full py-3 px-4 rounded-xl bg-selectedLogin text-white font-semibold flex items-center justify-center gap-2 hover:bg-opacity-90 active:scale-95 transition">
            <font-awesome-icon :icon="faUser" />
            Sinh viên
          </button>
        </div>
      </div>

      <!-- Footer Powered by -->
      <div class="mt-8 text-center flex flex-col sm:flex-row items-center justify-center gap-3 text-gray-700 text-sm">
        <span>Powered by</span>
        <span class="font-bold text-lg text-selectedLogin">FPLHN - UDPM</span>
        <img src="/src/assets/images/logo-udpm-dark.png" alt="logo" class="h-8" />
      </div>
    </div>

    <!-- Modal chọn cơ sở -->
    <FacilityModal :isOpen="isFacilityModalOpen" :loginType="loginType" @close="isFacilityModalOpen = false" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { faGoogle } from '@fortawesome/free-brands-svg-icons'
import FacilityModal from './FacilityLoginModal.vue'
import { URL_OAUTH2_GOOGLE_ADMIN } from '@/constants/url'
import backgroundImage from '/images/bg-simple.jpg'
import logo from '/images/Logo_FPT.png'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  ACCOUNT_EXPIRED,
  ACCOUNT_NOT_EXIST,
  ACCOUNT_NOT_EXIST_MESSAGE,
  ACCOUNT_NOT_HAVE_PERMISSION,
  ACCOUNT_NOT_HAVE_PERMISSION_MESSAGE,
  STUDENT_NEEDS_REGISTRATION,
  STUDENT_NEEDS_REGISTRATION_MESSAGE
} from '@/constants/cookie.constants'
import { cookieStorageAction } from '@/utils/storage'
import { toast } from 'vue3-toastify'
import { onMounted } from 'vue'
import { faUser } from '@fortawesome/free-solid-svg-icons' // icon người

const isFacilityModalOpen = ref(false)
const loginType = ref('')

//authen
const authStore = useAuthStore()

//router
const router = useRouter()

const isRegisterModalOpen = ref(false)

onMounted(() => {
  // if (authStore.accessToken) {
  //   const user = getUserInformation(authStore.accessToken)
  //   if (user.typeUse === USER_TYPE.ADMIN) {
  //     console.log("vào đây admin")
  //     router.push('/manage')
  //     return
  //   }
  // }

  const accountNotExistError = cookieStorageAction.get(ACCOUNT_NOT_EXIST)
  const accountNotHavePermission = cookieStorageAction.get(ACCOUNT_NOT_HAVE_PERMISSION)

  const accountExpried = cookieStorageAction.get(ACCOUNT_EXPIRED)
  const student_needs_registration = cookieStorageAction.get(STUDENT_NEEDS_REGISTRATION)
  if (accountNotExistError) {
    toast.error(ACCOUNT_NOT_EXIST_MESSAGE)
    cookieStorageAction.remove(ACCOUNT_NOT_EXIST)
  }
  if (accountNotHavePermission) {
    toast.error(ACCOUNT_NOT_HAVE_PERMISSION_MESSAGE)
    cookieStorageAction.remove(ACCOUNT_NOT_HAVE_PERMISSION)
  }
  if (accountExpried) {
    toast.error(ACCOUNT_EXPIRED_MESSAGE)
    cookieStorageAction.remove(ACCOUNT_EXPIRED)
  }
  // tài khoản student ko tồn tại
  if (student_needs_registration) {
    isRegisterModalOpen.value = true
    toast.info(STUDENT_NEEDS_REGISTRATION_MESSAGE)
    cookieStorageAction.remove(STUDENT_NEEDS_REGISTRATION)
  }
})

const handleRedirectLoginADMIN = () => {
  window.location.href = URL_OAUTH2_GOOGLE_ADMIN()
}

const openFacilityModal = (type) => {
  loginType.value = type
  isFacilityModalOpen.value = true
}

const buttonStyleLogin = computed(() => ({
  backgroundColor: '#4C9A85',
  color: '#fff',
  borderRadius: '12px',
  fontSize: '16px'
}))
</script>
