<script setup lang="ts">
import { ROUTES_CONSTANTS } from '@/constants/path'
import {
  DoubleLeftOutlined,
  HomeOutlined,
  ReadOutlined,
  FileTextOutlined,
  CommentOutlined
} from '@ant-design/icons-vue'
import { ref } from 'vue'
import { useRoute } from 'vue-router'

const isCollapsed = ref(false)
const isMobileMenuOpen = ref(false)

const route = useRoute()

const menuItems = ref([
  {
    icon: HomeOutlined,
    label: 'Tổng quan',
    routeName: 'member-dashboard'
  },
  {
    icon: ReadOutlined,
    label: 'Lớp học',
    routeName: 'member-class'
  },
  {
    icon: FileTextOutlined,
    label: 'Bài thi',
    routeName: 'member-exam'
  },
  {
    icon: CommentOutlined,
    label: 'Phản hồi và nhận xét',
    routeName: 'member-feedback'
  }
])
</script>

<template>
  <!-- Nút mở menu Mobile -->
  <button
    v-if="!isMobileMenuOpen"
    @click="isMobileMenuOpen = true"
    class="fixed top-4 left-4 z-50 flex items-center justify-center w-10 h-10 rounded-full bg-gray-800 hover:bg-gray-700 text-white shadow-lg transition transform hover:scale-105 active:scale-95 lg:hidden"
  >
    <svg class="w-6 h-6" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
      <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16" />
    </svg>
  </button>

  <!-- SIDEBAR -->
  <aside
    class="fixed inset-0 lg:inset-y-0 lg:left-0 z-40 flex h-screen flex-col bg-white transition-all duration-300 ease-in-out lg:relative lg:translate-x-0"
    :class="{
      'hidden lg:block': !isMobileMenuOpen,
      'translate-x-0 w-[80%]': isMobileMenuOpen,
      'w-20': isCollapsed && !isMobileMenuOpen,
      'w-64': !isCollapsed && !isMobileMenuOpen
    }"
  >
    <!-- Logo và nút thu gọn -->
    <div class="flex items-center justify-between px-4 py-4 bg-white">
      <img
        src="../../../assets/images/logo-udpm-dark.png"
        alt="Logo"
        class="transition-all duration-300"
        :class="{ hidden: isCollapsed }"
        style="width: 180px; height: auto"
      />

      <button
        v-if="!isMobileMenuOpen"
        @click="isCollapsed = !isCollapsed"
        class="hidden lg:flex items-center justify-center w-10 h-10 rounded-full hover:bg-gray-300"
      >
        <DoubleLeftOutlined
          :style="{ transform: isCollapsed ? 'rotate(180deg)' : 'rotate(0deg)' }"
        />
      </button>

      <button
        v-if="isMobileMenuOpen"
        @click="isMobileMenuOpen = false"
        class="lg:hidden flex items-center justify-center w-8 h-8"
      >
        <svg
          class="w-6 h-6 text-black-2"
          viewBox="0 0 24 24"
          stroke="currentColor"
          stroke-width="2"
        >
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" />
        </svg>
      </button>
    </div>

    <!-- Menu chính -->
    <div class="px-4 py-2">
      <nav>
        <ul>
          <li v-for="(menuItem, index) in menuItems" :key="index">
            <router-link
              :to="{ name: menuItem.routeName }"
              class="group flex items-center gap-4 p-3 rounded-lg transition-all duration-200 hover:bg-hoverSideBar"
              :class="{ 'bg-selectedSideBar': route.name === menuItem.routeName }"
            >
              <component
                :is="menuItem.icon"
                class="w-6 h-6"
                :class="{
                  'text-iconSideBarSelected': route.name === menuItem.routeName,
                  'text-iconSideBarIsNoSelected group-hover:text-iconSideBarSelected':
                    route.name !== menuItem.routeName
                }"
              />

              <span
                v-if="!isCollapsed"
                class="text-sm font-bold"
                :class="{
                  'text-textSideBarSelected': route.name === menuItem.routeName,
                  'text-textSideBarIsNoSelected group-hover:text-textSideBarSelected':
                    route.name !== menuItem.routeName
                }"
              >
                {{ menuItem.label }}
              </span>
            </router-link>
          </li>
        </ul>
      </nav>
    </div>
  </aside>
</template>
<style scoped>
/* Smooth transition for sidebar width */
/* aside {
    transition: transform 0.2s ease-out, width 0.2s ease-out;
    will-change: transform, width, height;
  } */

/* Loại bỏ hiệu ứng hover trên logo */
.logo:hover {
  background: none;
}
</style>
