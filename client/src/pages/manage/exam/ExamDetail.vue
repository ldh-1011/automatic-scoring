<template>
  <BreadcrumbDefault label="Quản lý bài thi chi tiết">
    <!-- Bộ lọc -->
    <DivCustom label="Bộ lọc" customClasses="mb-4">
      <template #icon>
        <FilterOutlined />
      </template>
      <ExamDetailFilter @filter="handleFilter" />
    </DivCustom>

    <!-- Danh sách -->
    <DivCustom label="Danh sách các bài thi">
      <template #icon>
        <FileTextOutlined />
      </template>
      <ExamDetailTable :data="data" :page="page" :size="size" :total-items="totalItems" @page-change="handlePageChange"
        @add="handleAdd" @edit="handleEdit" @toggle-status="handleToggleStatus" @view-answer="handleViewAnswer" />
    </DivCustom>

    <!-- Modal thêm/sửa -->
    <ExamDetailModal v-model:open="openModal" :exam-id="currentExamId" :title="modalTitle" @success="handleSuccess"
      :class-subject-id="classSubjectId" />

    <!-- Modal xem đáp án -->
    <ExamAnswerModal v-model:open="openAnswerModal" :exam-id="selectedExamId" :exam-code="selectedExamCode" />
  </BreadcrumbDefault>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue"
import { useRoute } from "vue-router"
import ExamDetailTable from "./ExamDetailTable.vue"
import ExamDetailFilter from "./ExamDetailFilter.vue"
import ExamDetailModal from "./ExamDetailModal.vue"
import ExamAnswerModal from "./ExamAnswerModal.vue"
import BreadcrumbDefault from "@/components/custom/Div/BreadcrumbDefault.vue"
import DivCustom from "@/components/custom/Div/DivCustom.vue"
import { FilterOutlined, FileTextOutlined } from "@ant-design/icons-vue"

import {
  changeExamStatus,
  getAllExamPapers,
  TestExamPaperRequest,
  TestExamPaperResponse
} from '@/services/api/manage/exam.api.ts'
import { message } from 'ant-design-vue'
import _default from 'ant-design-vue/es/vc-slick/inner-slider'

// lấy classSubjectId từ route params
const route = useRoute()
const classSubjectId = route.params.id as string

// state
const data = ref<TestExamPaperResponse[]>([])
const page = ref(1)
const size = ref(10)
const totalItems = ref(0)
const filters = ref<Record<string, any>>({ classSubjectId })

// modal thêm/sửa
const openModal = ref(false)
const currentExamId = ref<string | null>(null)
const modalTitle = ref("Thêm bài thi")

// modal đáp án
const openAnswerModal = ref(false)
const selectedExamId = ref<string>("")
const selectedExamCode = ref("")

// filter
const handleFilter = (f: any) => {
  filters.value = { ...filters.value, ...f, classSubjectId }
  page.value = 1
  loadData()
}

// pagination
const handlePageChange = ({ page: p, pageSize }: any) => {
  page.value = p
  size.value = pageSize
  loadData()
}

// add new exam
const handleAdd = () => {
  currentExamId.value = null
  modalTitle.value = "Thêm bài thi"
  openModal.value = true
}

// edit exam
const handleEdit = (examId: string) => {
  currentExamId.value = examId
  modalTitle.value = "Sửa bài thi"
  openModal.value = true
}

// success after add/update
const handleSuccess = () => {
  openModal.value = false
  loadData()
}

// load data from API
const loadData = async () => {
  try {
    const params: TestExamPaperRequest = {
      page: page.value,
      size: size.value,
      ...filters.value,
      classSubjectId
    }

    const res = await getAllExamPapers(params)
    if (res.success) {
      const pageData = res.data
      data.value = pageData.data ?? pageData.content
      totalItems.value = pageData.totalElements
      page.value = pageData.currentPage + 1 // BE trả về 0-based
    }
  } catch (err) {
    console.error("Lỗi khi gọi API exam paper:", err)
  }
}

// toggle status
const handleToggleStatus = async (examId: string) => {
  try {
    await changeExamStatus(examId)
    message.success("Đổi trạng thái thành công")
    loadData()
  } catch (err) {
    message.error("Lỗi khi đổi trạng thái")
  }
}

// xem đáp án
const handleViewAnswer = (examId: string, examCode: string) => {
  selectedExamId.value = examId
  selectedExamCode.value = examCode
  openAnswerModal.value = true
}

onMounted(() => {
  loadData()
})
</script>
