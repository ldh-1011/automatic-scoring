<template>
  <BreadcrumbDefault label="Quản lý bài kiểm tra">
    <ExamFilter @filter="handleFilter" />
    <ExamTable :data="data" :page="page" :size="size" :total-items="totalItems" @page-change="handlePageChange"
      @view="handleView" @toggle-status="handleToggleStatus" />
  </BreadcrumbDefault>
</template>

<script lang="ts" setup>
import { ref, onMounted } from "vue"
import { useRouter } from "vue-router"
import ExamTable from "./ExamTable.vue"
import ExamFilter from "./ExamFilter.vue"
import BreadcrumbDefault from "@/components/custom/Div/BreadcrumbDefault.vue"
import {
  getAllClassSubjects,
  type TestClassSubjectRequest,
  type TestClassSubjectResponse
} from "@/services/api/manage/exam.api.ts"
import { ROUTES_CONSTANTS } from "@/constants/path"

const router = useRouter()
const data = ref<TestClassSubjectResponse[]>([])
const page = ref(1)
const size = ref(10)
const totalItems = ref(0)
const filters = ref<TestClassSubjectRequest>({})

const fetchData = async () => {
  try {
    const res = await getAllClassSubjects({
      page: page.value,
      size: size.value,
      ...filters.value
    })
    const paged = res.data.data as {
      data: TestClassSubjectResponse[]
      totalElements: number
      totalPages: number
      currentPage: number
    }
    data.value = paged.data
    totalItems.value = paged.totalElements
    page.value = Math.max(paged.currentPage, 1)
  } catch (err) {
    console.error("Lỗi fetchData:", err)
  }
}

const handlePageChange = ({ page: newPage, pageSize }: { page: number; pageSize: number }) => {
  page.value = Math.max(newPage, 1)
  size.value = pageSize
  fetchData()
}

const handleFilter = (newFilters: TestClassSubjectRequest) => {
  filters.value = newFilters
  page.value = 1
  fetchData()
}

const handleView = (id: string | number) => {
  router.push({
    name: ROUTES_CONSTANTS.MANAGE.children.EXAM_DETAIL.name,
    params: { id: String(id) }
  })
}

const handleToggleStatus = async () => {
  await fetchData()
}

onMounted(() => {
  fetchData()
})
</script>
