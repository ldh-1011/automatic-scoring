<template>
  <BreadcrumbDefault label="Quản lý phúc khảo">
    <RegradingFilter @filter="handleFilter" />

    <RegradingTable :data="data" :page="page" :size="size" :totalItems="totalItems" @page-change="handlePageChange"
      @view="handleView" />
  </BreadcrumbDefault>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import RegradingFilter from './RegradingFilter.vue'
import RegradingTable from './RegradingTable.vue'
import BreadcrumbDefault from '@/components/custom/Div/BreadcrumbDefault.vue'
import {
  getAllRegrading,
  RegradingStudentRequest,
  RegradingStudentResponse
} from '@/services/api/manage/regrading.api'
import { useRouter } from 'vue-router'

const router = useRouter()

const data = ref<RegradingStudentResponse[]>([])
const page = ref(1)
const size = ref(10)
const totalItems = ref(0)
const filterParams = ref<Partial<RegradingStudentRequest>>({})

const fetchData = async () => {
  try {
    const res = await getAllRegrading({
      page: page.value, // BE 0-based
      size: size.value,
      ...filterParams.value
    })

    data.value = res.data.data.data
    console.log("re", data.value)
    totalItems.value = res.data.data.totalElements

    // Đồng bộ lại page cho FE thành 1-based
    page.value = res.data.data.currentPage + 1
  } catch (e) {
    console.error('Fetch error:', e)
  }
}


const handlePageChange = ({ page: newPage, pageSize }: any) => {
  page.value = newPage
  size.value = pageSize
  fetchData()
}

const handleFilter = (params: Partial<RegradingStudentRequest>) => {
  filterParams.value = params
  page.value = 1
  fetchData()
}

const handleView = (classSubjectCode: string) => {
  router.push({
    name: 'manage-regrading-detail',
    params: { classSubjectCode }
  })
}

onMounted(() => {
  fetchData()
})
</script>
