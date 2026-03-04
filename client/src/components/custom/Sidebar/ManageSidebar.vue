<script setup lang="ts">
import { ROUTES_CONSTANTS } from '@/constants/path'
import { DoubleLeftOutlined } from '@ant-design/icons-vue'
import { ref } from 'vue'
import { useRoute } from 'vue-router'

const isCollapsed = ref(false)
const isMobileMenuOpen = ref(false)

const route = useRoute()

const menuItems = ref([
  {
    icon: `<svg fill="#000000" viewBox="0 0 52 52" data-name="Layer 1" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <path d="M50,12.5H44v-4a2,2,0,0,0-2-2H10a2,2,0,0,0-2,2v4H2a2,2,0,0,0-2,2V48a2,2,0,0,0,2,2H50a2,2,0,0,0,2-2V14.5A2,2,0,0,0,50,12.5ZM10,10.5H42v2H10Zm36,36H6V16.5H10V46a2,2,0,0,0,2,2H40a2,2,0,0,0,2-2V16.5h4Z"></path><path d="M14,20.5a2,2,0,0,0,0,4H38a2,2,0,0,0,0-4Z"></path><path d="M14,28.5a2,2,0,0,0,0,4H38a2,2,0,0,0,0-4Z"></path><path d="M14,36.5a2,2,0,0,0,0,4H26a2,2,0,0,0,0-4Z"></path></g></svg>`,
    label: 'Quản lý lớp môn',
    routeName: ROUTES_CONSTANTS.MANAGE.children.CLASS.name
  },
  {
    icon: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <path d="M9 12H9.01M12 12H12.01M15 12H15.01M9 8H9.01M12 8H12.01M15 8H15.01M5 21H19C20.1046 21 21 20.1046 21 19V7C21 5.89543 20.1046 5 19 5H5C3.89543 5 3 5.89543 3 7V19C3 20.1046 3.89543 21 5 21Z" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> </g></svg>`,
    label: 'Quản lý bài kiểm tra',
    routeName: ROUTES_CONSTANTS.MANAGE.children.EXAM.name
  },
  {
    icon: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <path d="M3 3V21H21" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> <path d="M19 15L14 10L11 13L7 9" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> </g></svg>`,
    label: 'Quản lý kết quả',
    routeName: ROUTES_CONSTANTS.MANAGE.children.RESULT.name
  },
    {
    icon: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <path d="M11 4H4V11H11V4Z" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> <path d="M20 13H13V20H20V13Z" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> <path d="M11 13H4V20H11V13Z" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> <path d="M16.5 4.5V9.5M19 7H14" stroke="#000000" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path> </g></svg>`,
    label: 'Quản lý phúc khảo',
    routeName: ROUTES_CONSTANTS.MANAGE.children.REGRADING.name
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
              <span
                v-html="menuItem.icon"
                class="w-6 h-6"
                :class="{
                  'text-iconSideBarSelected': route.name === menuItem.routeName,
                  'text-iconSideBarIsNoSelected group-hover:text-iconSideBarSelected':
                    route.name !== menuItem.routeName
                }"
              ></span>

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
.logo:hover {
  background: none;
}
</style>
