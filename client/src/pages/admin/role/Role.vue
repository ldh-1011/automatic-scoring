<template>
  <BreadcrumbDefault label="Quản lý chức vụ">
    <RoleFilter :q="data.searchQuery" @update:q="updateSearchQuery" :facility="data.facilitySearch"
      @update:facility="updateSearchFacility" />

    <RoleTable :data="data?.roleData" :searchQuery="data.searchQuery" :facilitySearch="data.facilitySearch"
      :paginationParams="{ page: data.page, size: data.size }" @page-change="handlePageChange"
      :totalItems="data.totalItems" :size="data.size" :page="data.page" :role="data.roleData" />
  </BreadcrumbDefault>
</template>

<script setup lang="ts">
import { onMounted, reactive, watch } from 'vue'
import RoleTable from './RoleTable.vue'
import RoleFilter from './RoleFilter.vue'
import { getAllRoles, ParamsGetRole, RoleResponse } from '@/services/api/admin/role/role.api'
import { debounce } from 'lodash'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'

const data = reactive({
  searchQuery: '',
  facilitySearch: '',
  roleData: [] as RoleResponse[],
  page: 1,
  id: null as string | null,
  size: 10,
  totalItems: 0
})

// Nhận dữ liệu từ RoleFilter
const updateSearchQuery = (newQuery: string) => {
  data.searchQuery = newQuery.trim()
}

const updateSearchFacility = (newQuery: string) => {
  data.facilitySearch = newQuery.trim()
}

const getAllDataRoles = async () => {
  try {
    const params: ParamsGetRole = {
      page: data.page,
      size: data.size,
      q: data.searchQuery || '',
      facilityName: data.facilitySearch ?? undefined
    }
    const response = await getAllRoles(params)
    data.roleData = response.data.data || []
    data.totalItems = response.data.totalElements
  } catch (error) {
    console.error('Failed to fetch roles:', error)
  }
}

onMounted(() => {
  getAllDataRoles()
})

// Phân trang
const handlePageChange = ({ page, pageSize }: { page: number; pageSize?: number }) => {
  data.page = page
  if (pageSize) {
    data.size = pageSize
  }
  getAllDataRoles()
}

// Gọi API khi thay đổi bộ lọc (debounced)
const debouncedFetchRoles = debounce(getAllDataRoles, 300)

watch(
  () => [data.searchQuery, data.facilitySearch],
  () => {
    data.page = 1
    debouncedFetchRoles()
  }
)
</script>
<style scoped>
:deep(.ant-btn) {
  background-color: var(--selected-header) !important;
  color: var(--selected-text) !important;
  border-color: var(--selected-header) !important;
}

:deep(.ant-btn:hover),
:deep(.ant-btn:focus) {
  background-color: var(--selected-header-hover) !important;
  border-color: var(--selected-header-hover) !important;
}
</style>
